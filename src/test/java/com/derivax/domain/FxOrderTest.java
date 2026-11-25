
package com.derivax.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FxOrderTest {

    private static final UUID ORDER_ID =
        UUID.fromString(
            "123e4567-e89b-12d3-a456-426614174000"
        );

    private static final Instant TIME =
        Instant.parse("2026-11-23T00:00:00Z");

    /**
     * A valid BUY order should be created successfully.
     */
    @Test
    void shouldCreateBuyOrder() {

        FxOrder order = new FxOrder(
            ORDER_ID,
            CurrencyPair.of("USD", "ZAR"),
            OrderSide.BUY,
            new BigDecimal("10000"),
            TIME
        );

        assertEquals(ORDER_ID, order.id());
        assertEquals("USD/ZAR", order.pair().symbol());
        assertEquals(OrderSide.BUY, order.side());

        assertEquals(
            0,
            order.quantity().compareTo(
                new BigDecimal("10000")
            )
        );

        assertEquals(TIME, order.createdAt());
    }

    /**
     * A SELL order should also be valid.
     */
    @Test
    void shouldCreateSellOrder() {

        FxOrder order = new FxOrder(
            ORDER_ID,
            CurrencyPair.of("EUR", "USD"),
            OrderSide.SELL,
            new BigDecimal("5000"),
            TIME
        );

        assertEquals(OrderSide.SELL, order.side());
        assertEquals("EUR/USD", order.pair().symbol());
    }

    /**
     * Quantity cannot be zero.
     */
    @Test
    void shouldRejectZeroQuantity() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new FxOrder(
                ORDER_ID,
                CurrencyPair.of("USD", "ZAR"),
                OrderSide.BUY,
                BigDecimal.ZERO,
                TIME
            )
        );
    }

    /**
     * Quantity cannot be negative.
     */
    @Test
    void shouldRejectNegativeQuantity() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new FxOrder(
                ORDER_ID,
                CurrencyPair.of("USD", "ZAR"),
                OrderSide.BUY,
                new BigDecimal("-100"),
                TIME
            )
        );
    }

    /**
     * Every order needs a direction.
     */
    @Test
    void shouldRejectNullSide() {

        assertThrows(
            NullPointerException.class,
            () -> new FxOrder(
                ORDER_ID,
                CurrencyPair.of("USD", "ZAR"),
                null,
                new BigDecimal("10000"),
                TIME
            )
        );
    }

    /**
     * Every order needs a currency pair.
     */
    @Test
    void shouldRejectNullPair() {

        assertThrows(
            NullPointerException.class,
            () -> new FxOrder(
                ORDER_ID,
                null,
                OrderSide.BUY,
                new BigDecimal("10000"),
                TIME
            )
        );
    }
}
