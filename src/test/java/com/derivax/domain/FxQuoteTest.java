
package com.derivax.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class FxQuoteTest {

    // Shared example timestamp for deterministic tests.
    private static final Instant TIME =
        Instant.parse("2026-11-23T00:00:00Z");

    /**
     * Tests whether a valid market quote can be created.
     */
    @Test
    void shouldCreateValidQuote() {

        FxQuote quote = new FxQuote(
            CurrencyPair.of("USD", "ZAR"),
            new BigDecimal("18.4950"),
            new BigDecimal("18.5050"),
            TIME
        );

        assertEquals("USD/ZAR", quote.pair().symbol());

        assertEquals(
            0,
            quote.bid().compareTo(
                new BigDecimal("18.4950")
            )
        );

        assertEquals(
            0,
            quote.ask().compareTo(
                new BigDecimal("18.5050")
            )
        );

        assertEquals(TIME, quote.timestamp());
    }

    /**
     * Tests the calculation of the bid-ask spread.
     */
    @Test
    void shouldCalculateSpread() {

        FxQuote quote = validQuote();

        assertEquals(
            0,
            quote.spread().compareTo(
                new BigDecimal("0.0100")
            )
        );
    }

    /**
     * Tests the calculation of the midpoint price.
     */
    @Test
    void shouldCalculateMidPrice() {

        FxQuote quote = validQuote();

        assertEquals(
            0,
            quote.midPrice().compareTo(
                new BigDecimal("18.5000")
            )
        );
    }

    /**
     * A market quote cannot have a negative bid.
     */
    @Test
    void shouldRejectNegativeBid() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new FxQuote(
                CurrencyPair.of("USD", "ZAR"),
                new BigDecimal("-18.50"),
                new BigDecimal("18.51"),
                TIME
            )
        );
    }

    /**
     * Ask must not be lower than bid.
     */
    @Test
    void shouldRejectAskBelowBid() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new FxQuote(
                CurrencyPair.of("USD", "ZAR"),
                new BigDecimal("18.60"),
                new BigDecimal("18.50"),
                TIME
            )
        );
    }

    /**
     * A quote must always have a timestamp.
     */
    @Test
    void shouldRejectMissingTimestamp() {

        assertThrows(
            NullPointerException.class,
            () -> new FxQuote(
                CurrencyPair.of("USD", "ZAR"),
                new BigDecimal("18.49"),
                new BigDecimal("18.51"),
                null
            )
        );
    }

    /**
     * Helper method used by multiple tests.
     *
     * This avoids repeating the same setup code.
     */
    private FxQuote validQuote() {

        return new FxQuote(
            CurrencyPair.of("USD", "ZAR"),
            new BigDecimal("18.4950"),
            new BigDecimal("18.5050"),
            TIME
        );
    }
}
