
package com.derivax.market;

import com.derivax.domain.CurrencyPair;
import com.derivax.domain.FxCandle;
import com.derivax.domain.FxTimeframe;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryHistoricalFxDataProviderTest {

    private static final CurrencyPair EUR_USD =
        CurrencyPair.of("EUR", "USD");

    private FxCandle candle(String time, String close) {
        return new FxCandle(
            EUR_USD,
            Instant.parse(time),
            new BigDecimal("1.0800"),
            new BigDecimal("1.0900"),
            new BigDecimal("1.0700"),
            new BigDecimal(close)
        );
    }

    @Test
    void shouldReturnCandlesInChronologicalOrder() {

        InMemoryHistoricalFxDataProvider provider =
            new InMemoryHistoricalFxDataProvider();

        provider.addCandle(
            FxTimeframe.H1,
            candle("2026-11-20T11:00:00Z", "1.0850")
        );

        provider.addCandle(
            FxTimeframe.H1,
            candle("2026-11-20T10:00:00Z", "1.0830")
        );

        List<FxCandle> result = provider.getCandles(
            EUR_USD,
            FxTimeframe.H1,
            Instant.parse("2026-11-20T09:00:00Z"),
            Instant.parse("2026-11-20T12:00:00Z")
        );

        assertEquals(2, result.size());

        assertEquals(
            Instant.parse("2026-11-20T10:00:00Z"),
            result.get(0).timestamp()
        );
    }

    @Test
    void shouldFilterByTimeframe() {

        InMemoryHistoricalFxDataProvider provider =
            new InMemoryHistoricalFxDataProvider();

        provider.addCandle(
            FxTimeframe.H1,
            candle("2026-11-20T10:00:00Z", "1.0830")
        );

        provider.addCandle(
            FxTimeframe.M15,
            candle("2026-11-20T10:15:00Z", "1.0840")
        );

        List<FxCandle> result = provider.getCandles(
            EUR_USD,
            FxTimeframe.H1,
            Instant.parse("2026-11-20T09:00:00Z"),
            Instant.parse("2026-11-20T12:00:00Z")
        );

        assertEquals(1, result.size());
    }

    @Test
    void shouldRejectInvalidDateRange() {

        InMemoryHistoricalFxDataProvider provider =
            new InMemoryHistoricalFxDataProvider();

        Instant time =
            Instant.parse("2026-11-20T10:00:00Z");

        assertThrows(
            IllegalArgumentException.class,
            () -> provider.getCandles(
                EUR_USD,
                FxTimeframe.H1,
                time,
                time
            )
        );
    }

    @Test
    void shouldReturnEmptyListWhenNoCandlesExist() {

        InMemoryHistoricalFxDataProvider provider =
            new InMemoryHistoricalFxDataProvider();

        List<FxCandle> result = provider.getCandles(
            EUR_USD,
            FxTimeframe.H1,
            Instant.parse("2026-11-20T09:00:00Z"),
            Instant.parse("2026-11-20T12:00:00Z")
        );

        assertTrue(result.isEmpty());
    }
}
