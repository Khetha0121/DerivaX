
package com.derivax.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents an instruction to buy or sell
 * the base currency of a Forex pair.
 *
 * Example:
 * BUY 10,000 USD in USD/ZAR.
 *
 * This record represents an order request,
 * not an executed trade.
 */
public record FxOrder(
        UUID id,
        CurrencyPair pair,
        OrderSide side,
        BigDecimal quantity,
        Instant createdAt
) {

    /**
     * Compact constructor.
     *
     * Ensures every FxOrder contains valid data.
     */
    public FxOrder {

        Objects.requireNonNull(
            id,
            "Order ID cannot be null"
        );

        Objects.requireNonNull(
            pair,
            "Currency pair cannot be null"

        );

        Objects.requireNonNull(
            side,
            "Order side cannot be null"
        );

        Objects.requireNonNull(
            quantity,
            "Order quantity cannot be null"
        );

        Objects.requireNonNull(
            createdAt,
            "Creation timestamp cannot be null"
        );

        // Quantity represents units of the base currency.
        if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Order quantity must be greater than zero"
            );
        }
    }
}
