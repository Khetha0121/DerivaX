
package com.derivax.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class FxCandleTest {

    private static final CurrencyPair EUR_USD =
        CurrencyPair.of("EUR", "USD");

    private static final Instant TIME =
        Instant.parse("2026-11-23T10:00:00Z");

    @Test
    void shouldCreateValidCandle() {

        FxCandle candle = new FxCandle(
            EUR_USD,
            TIME,
            new BigDecimal("1.0840"),
            new BigDecimal("1.0860"),
            new BigDecimal("1.0835"),
            new BigDecimal("1.0855")
        );

        assertEquals(EUR_USD, candle.pair());
        assertEquals(TIME, candle.timestamp());

        assertEquals(
            0,
            candle.close().compareTo(
                new BigDecimal("1.0855")
            )
        );
    }

    @Test
    void shouldIdentifyBullishCandle() {

        FxCandle candle = new FxCandle(
            EUR_USD,
            TIME,
            new BigDecimal("1.0840"),
            new BigDecimal("1.0860"),
            new BigDecimal("1.0835"),
            new BigDecimal("1.0855")
        );

        assertTrue(candle.isBullish());
        assertFalse(candle.isBearish());
    }

    @Test
    void shouldIdentifyBearishCandle() {

        FxCandle candle = new FxCandle(
            EUR_USD,
            TIME,
            new BigDecimal("1.0855"),
            new BigDecimal("1.0860"),
            new BigDecimal("1.0835"),
            new BigDecimal("1.0840")
        );

        assertTrue(candle.isBearish());
        assertFalse(candle.isBullish());
    }

    @Test
    void shouldCalculatePriceRange() {

        FxCandle candle = new FxCandle(
            EUR_USD,
            TIME,
            new BigDecimal("1.0840"),
            new BigDecimal("1.0860"),
            new BigDecimal("1.0835"),
            new BigDecimal("1.0855")
        );

        assertEquals(
            0,
            candle.range().compareTo(
                new BigDecimal("0.0025")
            )
        );
    }

    @Test
    void shouldCalculateBodySize() {

        FxCandle candle = new FxCandle(
            EUR_USD,
            TIME,
            new BigDecimal("1.0840"),
            new BigDecimal("1.0860"),
            new BigDecimal("1.0835"),
            new BigDecimal("1.0855")
        );

        assertEquals(
            0,
            candle.bodySize().compareTo(
                new BigDecimal("0.0015")
            )
        );
    }

    @Test
    void shouldRejectHighBelowClose() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new FxCandle(
                EUR_USD,
                TIME,
                new BigDecimal("1.0840"),
                new BigDecimal("1.0850"),
                new BigDecimal("1.0835"),
                new BigDecimal("1.0860")
            )
        );
    }

    @Test
    void shouldRejectLowAboveOpen() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new FxCandle(
                EUR_USD,
                TIME,
                new BigDecimal("1.0840"),
                new BigDecimal("1.0860"),
                new BigDecimal("1.0850"),
                new BigDecimal("1.0855")
            )
        );
    }

    @Test
    void shouldRejectNegativePrice() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new FxCandle(
                EUR_USD,
                TIME,
                new BigDecimal("-1.0840"),
                new BigDecimal("1.0860"),
                new BigDecimal("1.0835"),
                new BigDecimal("1.0855")
            )
        );
    }

    @Test
    void shouldRejectNullPair() {

        assertThrows(
            NullPointerException.class,
            () -> new FxCandle(
                null,
                TIME,
                new BigDecimal("1.0840"),
                new BigDecimal("1.0860"),
                new BigDecimal("1.0835"),
                new BigDecimal("1.0855")
            )
        );
    }

    @Test
    void shouldRejectNullTimestamp() {

        assertThrows(
            NullPointerException.class,
            () -> new FxCandle(
                EUR_USD,
                null,
                new BigDecimal("1.0840"),
                new BigDecimal("1.0860"),
                new BigDecimal("1.0835"),
                new BigDecimal("1.0855")
            )
        );
    }
}
