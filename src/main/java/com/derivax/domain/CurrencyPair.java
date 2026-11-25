
package com.derivax.domain;

import java.util.Currency;
import java.util.Objects;

/**
 * Represents a foreign exchange currency pair.
 *
 * Example:
 * USD/ZAR
 *
 * USD = base currency
 * ZAR = quote currency
 *
 * If USD/ZAR = 18.50, then
 * 1 USD costs 18.50 ZAR.
 */
public record CurrencyPair(
        Currency base,
        Currency quote
) {

    /**
     * Validates the currency pair.
     */
    public CurrencyPair {

        // Both currencies are required.
        Objects.requireNonNull(
            base,
            "Base currency cannot be null"
        );

        Objects.requireNonNull(
            quote,
            "Quote currency cannot be null"
        );

        // A currency cannot be paired with itself.
        if (base.equals(quote)) {
            throw new IllegalArgumentException(
                "Base and quote currencies must differ"
            );
        }
    }

    /**
     * Creates a currency pair from currency codes.
     *
     * Example:
     * CurrencyPair.of("USD", "ZAR")
     */
    public static CurrencyPair of(
            String baseCode,
            String quoteCode
    ) {
        return new CurrencyPair(
            Currency.getInstance(baseCode),
            Currency.getInstance(quoteCode)
        );
    }

    /**
     * Returns the pair as a readable symbol.
     *
     * Example: USD/ZAR
     */
    public String symbol() {
        return base.getCurrencyCode()
            + "/"
            + quote.getCurrencyCode();
    }
}
