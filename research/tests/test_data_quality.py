
"""
DerivaX Research Lab
DVX-R01.2 — Data Quality Unit Tests

Run from the project root:
research/.venv/Scripts/python.exe -m pytest research/tests -v
"""

import sys
from pathlib import Path

import pandas as pd
import pytest


# Make the research package importable.
RESEARCH_ROOT = Path(__file__).resolve().parents[1]

if str(RESEARCH_ROOT) not in sys.path:
    sys.path.insert(0, str(RESEARCH_ROOT))

from data.data_quality import audit_candles, load_candles


def make_valid_candles() -> pd.DataFrame:
    """Return three valid hourly Forex candles."""
    return pd.DataFrame(
        {
            "time": pd.to_datetime(
                [
                    "2025-11-24 00:00",
                    "2025-11-24 01:00",
                    "2025-11-24 02:00",
                ]
            ),
            "open": [1.1000, 1.1010, 1.1020],
            "high": [1.1020, 1.1030, 1.1040],
            "low": [1.0990, 1.1000, 1.1010],
            "close": [1.1010, 1.1020, 1.1030],
        }
    )


def test_valid_candles_pass_audit():
    df = make_valid_candles()
    result = audit_candles(df)

    assert result["total_candles"] == 3
    assert result["invalid_ohlc"] == 0
    assert result["duplicate_timestamps"] == 0
    assert result["gaps_over_one_hour"] == 0
    assert result["missing_values"] == 0


def test_duplicate_timestamp_detection():
    df = make_valid_candles()

    df.loc[2, "time"] = df.loc[1, "time"]

    result = audit_candles(df)

    assert result["duplicate_timestamps"] == 1


def test_invalid_high_detection():
    df = make_valid_candles()

    # High cannot be below the opening price.
    df.loc[0, "high"] = 1.0900

    result = audit_candles(df)

    assert result["invalid_ohlc"] == 1


def test_invalid_low_detection():
    df = make_valid_candles()

    # Low cannot exceed the closing price.
    df.loc[0, "low"] = 1.2000

    result = audit_candles(df)

    assert result["invalid_ohlc"] == 1


def test_non_positive_price_detection():
    df = make_valid_candles()

    df.loc[1, "close"] = 0

    result = audit_candles(df)

    assert result["invalid_ohlc"] == 1


def test_missing_price_detection():
    df = make_valid_candles()

    df.loc[1, "close"] = float("nan")

    result = audit_candles(df)

    assert result["invalid_ohlc"] == 1
    assert result["missing_values"] == 1


def test_hourly_gap_detection():
    df = make_valid_candles()

    # Introduce a two-hour interval.
    df.loc[2, "time"] = pd.Timestamp(
        "2025-11-24 03:00"
    )

    result = audit_candles(df)

    assert result["gaps_over_one_hour"] == 1
    assert result["largest_gap"] == pd.Timedelta(
        hours=2
    )


def test_audit_does_not_modify_dataframe():
    df = make_valid_candles()
    original = df.copy(deep=True)

    audit_candles(df)

    pd.testing.assert_frame_equal(df, original)


def test_load_candles_from_csv(tmp_path):
    csv_file = tmp_path / "EURUSD.csv"

    csv_file.write_text(
        "time,open,high,low,close\n"
        "2025-11-24 00:00,1.1000,1.1020,1.0990,1.1010\n"
        "2025-11-24 01:00,1.1010,1.1030,1.1000,1.1020\n",
        encoding="utf-8",
    )

    df = load_candles(csv_file)

    assert len(df) == 2
    assert list(df.columns) == [
        "time",
        "open",
        "high",
        "low",
        "close",
    ]
    assert df.loc[0, "close"] == pytest.approx(
        1.1010
    )


def test_missing_csv_raises_error(tmp_path):
    missing_file = tmp_path / "missing.csv"

    with pytest.raises(FileNotFoundError):
        load_candles(missing_file)


def test_missing_required_column_raises_error(tmp_path):
    csv_file = tmp_path / "invalid.csv"

    csv_file.write_text(
        "time,open,high,low\n"
        "2025-11-24 00:00,1.1000,1.1020,1.0990\n",
        encoding="utf-8",
    )

    with pytest.raises(
        ValueError,
        match="Missing required columns",
    ):
        load_candles(csv_file)


def test_invalid_timestamp_detection(tmp_path):
    csv_file = tmp_path / "invalid_time.csv"

    csv_file.write_text(
        "time,open,high,low,close\n"
        "not-a-date,1.1000,1.1020,1.0990,1.1010\n",
        encoding="utf-8",
    )

    df = load_candles(csv_file)
    result = audit_candles(df)

    assert result["invalid_timestamps"] == 1
    assert result["missing_values"] == 1
