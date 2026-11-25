
package com.derivax.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Represents a single Forex OHLC candlestick.
 *
 * OHLC:
 * O = Open
 * H = High
 * L = Low
 * C = Close
 *
 * The timestamp represents the beginning
 * of the candle's time interval.
 *
 * This record is immutable.
 */
public record FxCandle(
        CurrencyPair pair,
        Instant timestamp,
        BigDecimal open,
        BigDecimal high,
        BigDecimal low,
        BigDecimal close
) {

    /**
     * Compact constructor validates OHLC data.
     */
    public FxCandle {

        Objects.requireNonNull(
            pair, "Currency pair cannot be null"
        );

        Objects.requireNonNull(
            timestamp, "Timestamp cannot be null"
        );

        Objects.requireNonNull(
            open, "Open price cannot be null"
        );

        Objects.requireNonNull(
            high, "High price cannot be null"
        );

        Objects.requireNonNull(
            low, "Low price cannot be null"
        );

        Objects.requireNonNull(
            close, "Close price cannot be null"
        );

        // All Forex prices must be positive.
        if (open.signum() <= 0 ||
            high.signum() <= 0 ||
            low.signum() <= 0 ||
            close.signum() <= 0) {

            throw new IllegalArgumentException(
                "OHLC prices must be greater than zero"
            );
        }

        // High must be >= open, close, and low.
        if (high.compareTo(open) < 0 ||
            high.compareTo(close) < 0 ||
            high.compareTo(low) < 0) {

            throw new IllegalArgumentException(
                "High must be the highest price"
            );
        }

        // Low must be <= open, close, and high.
        if (low.compareTo(open) > 0 ||
            low.compareTo(close) > 0 ||
            low.compareTo(high) > 0) {

            throw new IllegalArgumentException(
                "Low must be the lowest price"
            );
        }
    }

    /**
     * Returns true if the candle closed higher
     * than it opened.
     */
    public boolean isBullish() {
        return close.compareTo(open) > 0;
    }

    /**
     * Returns true if the candle closed lower
     * than it opened.
     */
    public boolean isBearish() {
        return close.compareTo(open) < 0;
    }

    /**
     * Returns the full price range of the candle.
     */
    public BigDecimal range() {
        return high.subtract(low);
    }

    /**
     * Returns the absolute candle body size.
     */
    public BigDecimal bodySize() {
        return close.subtract(open).abs();
    }
}
