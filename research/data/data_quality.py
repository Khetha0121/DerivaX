
"""
DerivaX Research Lab
DVX-R01.2 — Historical Forex Data Quality

Loads and audits historical OHLC candles.

Notes:
- Timestamps remain timezone-naive.
- Gaps are reported, not automatically treated as errors.
- The original DataFrame is never modified by the audit.
"""

from pathlib import Path

import pandas as pd


REQUIRED_COLUMNS = [
    "time",
    "open",
    "high",
    "low",
    "close",
]

PRICE_COLUMNS = [
    "open",
    "high",
    "low",
    "close",
]


def load_candles(csv_path: str | Path) -> pd.DataFrame:
    """
    Load historical candles from a CSV file.

    Invalid timestamps become NaT.
    Invalid numeric values become NaN.

    These observations are preserved for auditing.
    """
    path = Path(csv_path)

    if not path.is_file():
        raise FileNotFoundError(
            f"Dataset not found: {path}"
        )

    df = pd.read_csv(path)

    missing_columns = [
        column
        for column in REQUIRED_COLUMNS
        if column not in df.columns
    ]

    if missing_columns:
        raise ValueError(
            f"Missing required columns: {missing_columns}"
        )

    df = df[REQUIRED_COLUMNS].copy()

    # Do not assume the source timezone is UTC.
    df["time"] = pd.to_datetime(
        df["time"],
        format="%Y-%m-%d %H:%M",
        errors="coerce",
    )

    for column in PRICE_COLUMNS:
        df[column] = pd.to_numeric(
            df[column],
            errors="coerce",
        )

    return df


def audit_candles(df: pd.DataFrame) -> dict:
    """
    Audit an OHLC DataFrame without modifying it.

    Returns a dictionary of diagnostic statistics.
    """
    missing_columns = [
        column
        for column in REQUIRED_COLUMNS
        if column not in df.columns
    ]

    if missing_columns:
        raise ValueError(
            f"Missing required columns: {missing_columns}"
        )

    prices = df[PRICE_COLUMNS]

    # Detect missing or non-positive prices.
    invalid_price_values = (
        prices.isna().any(axis=1)
        | prices.le(0).any(axis=1)
    )

    # High must be >= open, low and close.
    invalid_high = (
        df["high"]
        < df[["open", "low", "close"]].max(axis=1)
    )

    # Low must be <= open, high and close.
    invalid_low = (
        df["low"]
        > df[["open", "high", "close"]].min(axis=1)
    )

    invalid_ohlc = (
        invalid_price_values
        | invalid_high
        | invalid_low
    )

    # Sort valid timestamps for interval analysis.
    valid_times = (
        df["time"]
        .dropna()
        .sort_values()
    )

    intervals = valid_times.diff()

    # Intervals longer than one hour are reported.
    # Weekend market closures can create valid gaps.
    gaps = intervals[
        intervals > pd.Timedelta(hours=1)
    ]

    return {
        "total_candles": len(df),
        "start_time": df["time"].min(),
        "end_time": df["time"].max(),
        "invalid_timestamps": int(
            df["time"].isna().sum()
        ),
        "duplicate_timestamps": int(
            valid_times.duplicated().sum()
        ),
        "invalid_ohlc": int(
            invalid_ohlc.sum()
        ),
        "missing_values": int(
            df.isna().sum().sum()
        ),
        "gaps_over_one_hour": int(
            len(gaps)
        ),
        "largest_gap": (
            gaps.max()
            if not gaps.empty
            else pd.Timedelta(0)
        ),
    }
