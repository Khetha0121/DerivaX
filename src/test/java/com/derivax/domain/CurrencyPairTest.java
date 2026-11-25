
package com.derivax.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CurrencyPairTest {

    @Test
    void shouldCreateValidCurrencyPair() {

        CurrencyPair pair = CurrencyPair.of(
            "USD",
            "ZAR"
        );

        assertEquals("USD/ZAR", pair.symbol());
    }

    @Test
    void shouldRejectSameCurrency() {

        assertThrows(
            IllegalArgumentException.class,
            () -> CurrencyPair.of("USD", "USD")
        );
    }

    @Test
    void shouldRejectInvalidCurrencyCode() {

        assertThrows(
            IllegalArgumentException.class,
            () -> CurrencyPair.of("INVALID", "ZAR")
        );
    }
}
