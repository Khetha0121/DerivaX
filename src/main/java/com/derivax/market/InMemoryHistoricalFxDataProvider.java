
package com.derivax.market;

import com.derivax.domain.CurrencyPair;
import com.derivax.domain.FxCandle;
import com.derivax.domain.FxTimeframe;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * In-memory historical FX candle provider.
 *
 * Used for testing and development.
 * Does not retrieve live market data.
 */
public class InMemoryHistoricalFxDataProvider
        implements HistoricalFxDataProvider {

    private final List<StoredCandle> candles =
        new ArrayList<>();

    /**
     * Stores a candle with its timeframe.
     */
    public void addCandle(
            FxTimeframe timeframe,
            FxCandle candle
    ) {
        Objects.requireNonNull(
            timeframe, "Timeframe cannot be null"
        );

        Objects.requireNonNull(
            candle, "Candle cannot be null"
        );

        candles.add(new StoredCandle(timeframe, candle));
    }

    /**
     * Returns matching candles sorted by timestamp.
     */
    @Override
    public List<FxCandle> getCandles(
            CurrencyPair pair,
            FxTimeframe timeframe,
            Instant from,
            Instant to
    ) {
        Objects.requireNonNull(pair, "Pair cannot be null");
        Objects.requireNonNull(timeframe, "Timeframe cannot be null");
        Objects.requireNonNull(from, "From cannot be null");
        Objects.requireNonNull(to, "To cannot be null");

        if (!from.isBefore(to)) {
            throw new IllegalArgumentException(
                "From must be before to"
            );
        }

        return candles.stream()
            .filter(entry -> entry.timeframe() == timeframe)
            .map(StoredCandle::candle)
            .filter(candle -> candle.pair().equals(pair))
            .filter(candle ->
                !candle.timestamp().isBefore(from) &&
                candle.timestamp().isBefore(to)
            )
            .sorted(Comparator.comparing(FxCandle::timestamp))
            .toList();
    }

    private record StoredCandle(
        FxTimeframe timeframe,
        FxCandle candle
    ) {}
}
