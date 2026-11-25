
package com.derivax.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Represents a European-style option contract.
 *
 * A European option can only be exercised at expiration.
 *
 * We use a Java record because an option contract's
 * defining properties should not change after creation.
 *
 * Fields:
 * symbol     - Underlying asset ticker, e.g. "AAPL"
 * type       - CALL or PUT
 * strike     - Agreed exercise price
 * expiration - Date the option expires
 */
public record EuropeanOption(

        String symbol,

        OptionType type,

        // BigDecimal avoids binary floating-point precision issues
        // when representing financial prices.
        BigDecimal strike,

        LocalDate expiration

) {

    /**
     * Compact canonical constructor.
     *
     * Java automatically assigns the record fields after
     * this validation block finishes successfully.
     *
     * If a value is invalid, we throw an exception to
     * prevent an invalid contract from being created.
     */
    public EuropeanOption {

        // The underlying asset must have a valid symbol.
        if (symbol == null || symbol.isBlank()) {
            throw new IllegalArgumentException(
                "Symbol cannot be null or empty"
            );
        }

        // Every option must be either a CALL or PUT.
        if (type == null) {
            throw new IllegalArgumentException(
                "Option type cannot be null"
            );
        }

        // A strike price must exist and be greater than zero.
        //
        // BigDecimal objects cannot be compared using > or <.
        // compareTo() returns:
        //   -1 if the value is smaller
        //    0 if the values are equal
        //    1 if the value is larger
        if (strike == null ||
                strike.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                "Strike price must be greater than zero"
            );
        }

        // The option must have an expiration date.
        if (expiration == null) {
            throw new IllegalArgumentException(
                "Expiration date cannot be null"
            );
        }
    }
}
