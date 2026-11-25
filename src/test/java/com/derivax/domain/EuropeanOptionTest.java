
package com.derivax.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the EuropeanOption domain model.
 *
 * These tests verify that:
 * 1. Valid option contracts can be created.
 * 2. Invalid strike prices are rejected.
 * 3. Missing option types are rejected.
 * 4. Missing expiration dates are rejected.
 *
 * JUnit automatically discovers methods annotated with @Test.
 */
class EuropeanOptionTest {

    /**
     * Verify that a valid European call option
     * can be created with the expected properties.
     */
    @Test
    void shouldCreateValidCallOption() {

        // Arrange: Create an example call option.
        EuropeanOption option = new EuropeanOption(
            "AAPL",
            OptionType.CALL,
            new BigDecimal("150.00"),
            LocalDate.of(2027, 6, 18)
        );

        // Assert: Verify the underlying asset symbol.
        assertEquals("AAPL", option.symbol());

        // Assert: Verify the option type.
        assertEquals(OptionType.CALL, option.type());

        // Assert: Compare strike prices numerically.
        //
        // compareTo() treats 150.0 and 150.00 as equal.
        // BigDecimal.equals() also considers decimal scale.
        assertEquals(
            0,
            new BigDecimal("150.00")
                .compareTo(option.strike())
        );

        // Assert: Verify the expiration date.
        assertEquals(
            LocalDate.of(2027, 6, 18),
            option.expiration()
        );
    }

    /**
     * Verify that negative strike prices are rejected.
     */
    @Test
    void shouldRejectNegativeStrikePrice() {

        // assertThrows expects the constructor
        // to throw an IllegalArgumentException.
        assertThrows(
            IllegalArgumentException.class,
            () -> new EuropeanOption(
                "AAPL",
                OptionType.PUT,
                new BigDecimal("-50.00"),
                LocalDate.of(2027, 6, 18)
            )
        );
    }

    /**
     * Verify that an option cannot have a null type.
     */
    @Test
    void shouldRejectNullOptionType() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new EuropeanOption(
                "AAPL",
                null,
                new BigDecimal("150.00"),
                LocalDate.of(2027, 6, 18)
            )
        );
    }

    /**
     * Verify that every option has an expiration date.
     */
    @Test
    void shouldRejectNullExpiration() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new EuropeanOption(
                "AAPL",
                OptionType.CALL,
                new BigDecimal("150.00"),
                null
            )
        );
    }
}
