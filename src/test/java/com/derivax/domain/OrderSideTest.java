
package com.derivax.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderSideTest {

    @Test
    void shouldContainBuyAndSell() {
        assertArrayEquals(
            new OrderSide[]{
                OrderSide.BUY,
                OrderSide.SELL
            },
            OrderSide.values()
        );
    }

    @Test
    void shouldParseBuy() {
        assertEquals(
            OrderSide.BUY,
            OrderSide.valueOf("BUY")
        );
    }

    @Test
    void shouldRejectInvalidSide() {
        assertThrows(
            IllegalArgumentException.class,
            () -> OrderSide.valueOf("BUYY")
        );
    }
}
