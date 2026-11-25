
package com.derivax.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Represents a bid-ask quotation for an FX currency pair.
 */
public record FxQuote(
        CurrencyPair pair,
        BigDecimal bid,
        BigDecimal ask,
        Instant timestamp
) {

    // Compact constructor: validates each new quote.
    public FxQuote {

        Objects.requireNonNull(pair, "Currency pair is required");
        Objects.requireNonNull(bid, "Bid price is required");
        Objects.requireNonNull(ask, "Ask price is required");
        Objects.requireNonNull(timestamp, "Timestamp is required");

        if (bid.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Bid price must be positive"
            );
        }

        if (ask.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Ask price must be positive"
            );
        }

        if (ask.compareTo(bid) < 0) {
            throw new IllegalArgumentException(
                "Ask price cannot be below bid price"
            );
        }
    }

    /**
     * Difference between ask and bid.
     */
    public BigDecimal spread() {
        return ask.subtract(bid);
    }

    /**
     * Average of bid and ask.
     */
    public BigDecimal midPrice() {
        return bid.add(ask)
                  .divide(BigDecimal.valueOf(2));
    }
}
