
package com.derivax.market;

import com.derivax.domain.CurrencyPair;
import com.derivax.domain.FxQuote;

/**
 * Contract for obtaining FX market quotations.
 *
 * Implementations might retrieve quotes from:
 * - An in-memory simulated feed
 * - An external market data API
 * - A historical data replay
 */
public interface FxMarketDataProvider {

    /**
     * Returns the latest available quote for a pair.
     *
     * Implementations should throw an exception if
     * no quotation is available for the requested pair.
     */
    FxQuote getLatestQuote(CurrencyPair pair);
}
