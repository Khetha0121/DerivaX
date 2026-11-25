
package com.derivax.api;

import com.derivax.domain.CurrencyPair;
import com.derivax.domain.FxCandle;
import com.derivax.domain.FxTimeframe;
import com.derivax.market.HistoricalFxDataService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the HistoricalFxCandleController.
 *
 * Mockito replaces the real data service with a mock,
 * allowing us to test controller logic independently.
 */
class HistoricalFxCandleControllerTest {

    private HistoricalFxDataService service;
    private HistoricalFxCandleController controller;

    /**
     * Runs before each test to create a fresh controller
     * and mocked service.
     */
    @BeforeEach
    void setUp() {
        service = mock(HistoricalFxDataService.class);
        controller = new HistoricalFxCandleController(service);
    }

    /**
     * Verifies that a valid request returns candle data
     * with the correct timestamp and closing price.
     */
    @Test
    void shouldReturnCandlesForValidRequest() {

        CurrencyPair pair = CurrencyPair.of("EUR", "USD");

        FxCandle candle = new FxCandle(
            pair,
            Instant.parse("2026-01-05T09:00:00Z"),
            new BigDecimal("1.0840"),
            new BigDecimal("1.0860"),
            new BigDecimal("1.0835"),
            new BigDecimal("1.0855")
        );

        // Tell the mock service what to return.
        when(service.getCandles(
            eq(pair),
            eq(FxTimeframe.H1),
            any(Instant.class),
            any(Instant.class)
        )).thenReturn(List.of(candle));

        // Call the controller method.
        var response = controller.getCandles(
            "EURUSD",
            "1H",
            "2026-01-01T00:00:00Z",
            "2026-02-01T00:00:00Z"
        );

        // Verify the returned candle.
        assertEquals(1, response.size());

        assertEquals(
            candle.timestamp().getEpochSecond(),
            response.get(0).time()
        );

        assertEquals(
            0,
            new BigDecimal("1.0855").compareTo(
                response.get(0).close()
            )
        );
    }

    /**
     * Verifies that an invalid currency pair is rejected.
     */
    @Test
    void shouldRejectInvalidCurrencyPair() {

        assertThrows(
            HistoricalFxCandleController
                .InvalidCandleRequestException.class,
            () -> controller.getCandles(
                "INVALID",
                "1H",
                "2026-01-01T00:00:00Z",
                "2026-02-01T00:00:00Z"
            )
        );
    }

    /**
     * Verifies that unsupported timeframes are rejected.
     */
    @Test
    void shouldRejectUnsupportedTimeframe() {

        assertThrows(
            HistoricalFxCandleController
                .InvalidCandleRequestException.class,
            () -> controller.getCandles(
                "EURUSD",
                "1m",
                "2026-01-01T00:00:00Z",
                "2026-02-01T00:00:00Z"
            )
        );
    }

    /**
     * Verifies that the start date must be earlier
     * than the end date.
     */
    @Test
    void shouldRejectInvalidDateRange() {

        assertThrows(
            HistoricalFxCandleController
                .InvalidCandleRequestException.class,
            () -> controller.getCandles(
                "EURUSD",
                "1H",
                "2026-02-01T00:00:00Z",
                "2026-01-01T00:00:00Z"
            )
        );
    }

    /**
     * Verifies that an empty result is handled correctly.
     */
    @Test
    void shouldReturnEmptyListWhenNoCandlesExist() {

        when(service.getCandles(
            any(CurrencyPair.class),
            eq(FxTimeframe.H1),
            any(Instant.class),
            any(Instant.class)
        )).thenReturn(List.of());

        var response = controller.getCandles(
            "GBPUSD",
            "1H",
            "2026-01-01T00:00:00Z",
            "2026-02-01T00:00:00Z"
        );

        assertTrue(response.isEmpty());
    }
}
