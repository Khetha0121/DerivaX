
"""
DerivaX Research Lab
DVX-R01.4: HistData Historical Forex Importer

Responsibilities:
1. Read HistData MetaTrader M1 archives.
2. Validate minute-level OHLC observations.
3. Aggregate valid observations into hourly candles.
4. Flag incomplete hours.
5. Export candles, coverage reports and source metadata.

Timestamp convention:
The source timestamps are preserved as timezone-naive.
No UTC conversion is performed until the source timezone
has been independently verified.
"""

from pathlib import Path
from zipfile import ZipFile
import hashlib
import json
import re

import pandas as pd


SOURCE_COLUMNS = [
    "date", "clock", "open", "high",
    "low", "close", "volume",
]

PRICE_COLUMNS = ["open", "high", "low", "close"]


def load_histdata_zip(zip_path: str | Path) -> tuple[pd.DataFrame, str]:
    """
    Load a HistData MetaTrader M1 CSV from a ZIP archive.

    Returns:
        DataFrame containing minute observations.
        Text of the source status report, if present.
    """
    path = Path(zip_path)

    if not path.is_file():
        raise FileNotFoundError(f"Archive not found: {path}")

    with ZipFile(path) as archive:
        csv_files = [
            name for name in archive.namelist()
            if re.fullmatch(
                r"DAT_MT_[A-Z]{6}_M1_\d{4}\.csv",
                Path(name).name,
                flags=re.IGNORECASE,
            )
        ]

        if len(csv_files) != 1:
            raise ValueError(
                "Expected exactly one HistData M1 CSV "
                f"inside {path.name}; found {len(csv_files)}"
            )

        csv_name = csv_files[0]

        # Read the CSV directly from the compressed archive.
        with archive.open(csv_name) as source:
            df = pd.read_csv(
                source,
                header=None,
                names=SOURCE_COLUMNS,
                dtype={"date": str, "clock": str},
            )

        report_name = str(Path(csv_name).with_suffix(".txt"))
        status_report = ""

        if report_name in archive.namelist():
            status_report = archive.read(
                report_name
            ).decode("utf-8", errors="replace")

    # Parse the source date and clock without assuming UTC.
    df["time"] = pd.to_datetime(
        df["date"] + " " + df["clock"],
        format="%Y.%m.%d %H:%M",
        errors="coerce",
    )

    # Preserve invalid values as NaN for the audit.
    for column in PRICE_COLUMNS + ["volume"]:
        df[column] = pd.to_numeric(
            df[column],
            errors="coerce",
        )

    return (
        df[["time", *PRICE_COLUMNS, "volume"]].copy(),
        status_report,
    )


def validate_minutes(df: pd.DataFrame) -> tuple[pd.DataFrame, dict]:
    """
    Identify invalid minute observations.

    The importer excludes invalid rows from aggregation
    but records their number in the audit.

    Duplicate timestamps are also excluded, keeping the
    first occurrence. This is an explicit policy, not
    an assertion that the first record is correct.
    """
    required = ["time", *PRICE_COLUMNS]

    missing = [col for col in required if col not in df.columns]
    if missing:
        raise ValueError(f"Missing columns: {missing}")

    prices = df[PRICE_COLUMNS]

    invalid_time = df["time"].isna()

    invalid_price = (
        prices.isna().any(axis=1)
        | prices.le(0).any(axis=1)
    )

    invalid_high = (
        df["high"]
        < df[["open", "low", "close"]].max(axis=1)
    )

    invalid_low = (
        df["low"]
        > df[["open", "high", "close"]].min(axis=1)
    )

    invalid_ohlc = (
        invalid_price | invalid_high | invalid_low
    )

    invalid_rows = invalid_time | invalid_ohlc

    # Sort before removing duplicate timestamps.
    valid = (
        df.loc[~invalid_rows]
        .sort_values("time", kind="stable")
        .copy()
    )

    duplicate_count = int(
        valid["time"].duplicated().sum()
    )

    valid = (
        valid.drop_duplicates(
            subset=["time"],
            keep="first",
        )
        .reset_index(drop=True)
    )

    audit = {
        "source_rows": int(len(df)),
        "invalid_timestamps": int(invalid_time.sum()),
        "invalid_ohlc_rows": int(invalid_ohlc.sum()),
        "excluded_invalid_rows": int(invalid_rows.sum()),
        "duplicate_valid_timestamps": duplicate_count,
        "accepted_minutes": int(len(valid)),
        "first_timestamp": (
            str(valid["time"].min()) if len(valid) else None
        ),
        "last_timestamp": (
            str(valid["time"].max()) if len(valid) else None
        ),
    }

    return valid, audit


def aggregate_hourly(minutes: pd.DataFrame) -> pd.DataFrame:
    """
    Aggregate validated M1 candles into H1 candles.

    An hourly candle contains:
        open: first minute open
        high: maximum minute high
        low: minimum minute low
        close: last minute close
        minute_count: observed minute timestamps

    An hour is marked complete only when it contains
    exactly 60 distinct minute observations.

    A complete flag indicates timestamp coverage,
    not proof of price accuracy.
    """
    columns = [
        "time", *PRICE_COLUMNS,
        "minute_count", "is_complete",
    ]

    if minutes.empty:
        return pd.DataFrame(columns=columns)

    if minutes["time"].isna().any():
        raise ValueError("Minute timestamps contain NaT")

    if minutes["time"].duplicated().any():
        raise ValueError(
            "Duplicate minute timestamps must be resolved "
            "before hourly aggregation"
        )

    ordered = minutes.sort_values("time").copy()

    # Floor timestamps to the beginning of each hour.
    ordered["hour"] = ordered["time"].dt.floor("h")

    hourly = (
        ordered.groupby("hour", sort=True)
        .agg(
            open=("open", "first"),
            high=("high", "max"),
            low=("low", "min"),
            close=("close", "last"),
            minute_count=("time", "count"),
        )
        .reset_index()
        .rename(columns={"hour": "time"})
    )

    hourly["is_complete"] = (
        hourly["minute_count"] == 60
    )

    return hourly[columns]


def build_gap_report(minutes: pd.DataFrame) -> pd.DataFrame:
    """
    Identify intervals between observed minute timestamps.

    The report includes weekends and market closures.
    Those intervals require separate classification.
    """
    columns = [
        "previous_time", "next_time",
        "gap_minutes", "missing_minutes",
    ]

    if minutes.empty:
        return pd.DataFrame(columns=columns)

    times = (
        minutes["time"]
        .dropna()
        .drop_duplicates()
        .sort_values()
        .reset_index(drop=True)
    )

    intervals = times.diff()

    mask = intervals > pd.Timedelta(minutes=1)

    gaps = pd.DataFrame({
        "previous_time": times.shift(1)[mask],
        "next_time": times[mask],
        "gap_minutes": (
            intervals[mask] / pd.Timedelta(minutes=1)
        ),
    })

    gaps["missing_minutes"] = (
        gaps["gap_minutes"] - 1
    ).astype(int)

    return gaps.reset_index(drop=True)[columns]


def process_archive(
    zip_path: str | Path,
    output_dir: str | Path,
) -> dict:
    """
    Process one source archive and write research outputs.

    The original ZIP remains unchanged.
    """
    zip_path = Path(zip_path)
    output_dir = Path(output_dir)
    output_dir.mkdir(parents=True, exist_ok=True)

    match = re.search(
        r"EURUSD_M1(\d{4})\.zip$",
        zip_path.name,
        flags=re.IGNORECASE,
    )

    if not match:
        raise ValueError(
            "Expected a EURUSD HistData archive filename "
            "ending with M1YYYY.zip"
        )

    year = match.group(1)

    raw_minutes, source_report = load_histdata_zip(zip_path)
    valid_minutes, minute_audit = validate_minutes(raw_minutes)

    hourly = aggregate_hourly(valid_minutes)
    gaps = build_gap_report(valid_minutes)

    prefix = f"EURUSD_1H_{year}"

    # Full hourly audit retains the coverage fields.
    hourly.to_csv(
        output_dir / f"{prefix}_coverage.csv",
        index=False,
        date_format="%Y-%m-%d %H:%M",
    )

    # Only complete hours enter the initial
    # backtesting candidate dataset.
    complete = hourly.loc[
        hourly["is_complete"],
        ["time", *PRICE_COLUMNS],
    ]

    complete.to_csv(
        output_dir / f"{prefix}_complete.csv",
        index=False,
        date_format="%Y-%m-%d %H:%M",
    )

    gaps.to_csv(
        output_dir / f"{prefix}_gaps.csv",
        index=False,
    )

    # Preserve the source's own gap documentation.
    (output_dir / f"{prefix}_source_status.txt").write_text(
        source_report,
        encoding="utf-8",
    )

    # Record the original archive's SHA-256 hash.
    sha256 = hashlib.file_digest(
        zip_path.open("rb"), "sha256"
    ).hexdigest()

    audit = {
        "instrument": "EURUSD",
        "source": "HistData MetaTrader M1",
        "source_archive": zip_path.name,
        "source_sha256": sha256,
        "source_timezone": "UNVERIFIED",
        "year": year,
        **minute_audit,
        "observed_hours": int(len(hourly)),
        "complete_hours": int(
            hourly["is_complete"].sum()
        ),
        "incomplete_hours": int(
            (~hourly["is_complete"]).sum()
        ),
        "detected_minute_gaps": int(len(gaps)),
        "largest_gap_minutes": (
            float(gaps["gap_minutes"].max())
            if not gaps.empty else 0.0
        ),
        "backtesting_approved": False,
    }

    (output_dir / f"{prefix}_audit.json").write_text(
        json.dumps(audit, indent=2),
        encoding="utf-8",
    )

    return audit


if __name__ == "__main__":
    import argparse

    parser = argparse.ArgumentParser(
        description="Import HistData EUR/USD M1 archives"
    )

    parser.add_argument(
        "archive",
        help="Path to the HistData ZIP archive",
    )

    parser.add_argument(
        "--output",
        default="research/datasets/processed",
        help="Directory for processed outputs",
    )

    args = parser.parse_args()

    result = process_archive(args.archive, args.output)

    print(json.dumps(result, indent=2))
