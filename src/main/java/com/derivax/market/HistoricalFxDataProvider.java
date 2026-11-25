
package com.derivax.market;

import com.derivax.domain.CurrencyPair;
import com.derivax.domain.FxCandle;
import com.derivax.domain.FxTimeframe;

import java.time.Instant;
import java.util.List;

/**
 * Contract for retrieving historical Forex OHLC candles.
 *
 * Implementations may use:
 * - External historical market data APIs
 * - PostgreSQL
 * - Simulated data for testing
 */
public interface HistoricalFxDataProvider {

    /**
     * Retrieves historical candles for a currency pair.
     *
     * The time range is [from, to):
     * from is inclusive, to is exclusive.
     *
     * Candles should be returned in chronological order.
     */
    List<FxCandle> getCandles(
        CurrencyPair pair,
        FxTimeframe timeframe,
        Instant from,
        Instant to
    );
}
