
package com.derivax.api;

import com.derivax.domain.CurrencyPair;
import com.derivax.domain.FxTimeframe;
import com.derivax.market.HistoricalFxDataService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

/**
 * REST controller responsible for exposing historical Forex
 * candlestick data through the DerivaX API.
 *
 * The frontend will use this controller to request OHLC
 * (Open, High, Low, Close) market data for Forex charts.
 *
 * Base endpoint:
 * /api/market
 */
@RestController
@RequestMapping("/api/market")
public class HistoricalFxCandleController {

    /**
     * Service responsible for retrieving historical Forex
     * candles from our in-memory data provider.
     */
    private final HistoricalFxDataService service;

    /**
     * Constructor injection.
     *
     * Spring Boot automatically provides an instance of
     * HistoricalFxDataService when creating this controller.
     *
     * @param service the historical Forex data service
     */
    public HistoricalFxCandleController(
            HistoricalFxDataService service
    ) {
        this.service = service;
    }

    /**
     * Returns historical Forex candlesticks for a requested
     * currency pair, timeframe, and date range.
     *
     * Example request:
     * GET /api/market/candles?pair=EURUSD&timeframe=1H
     *     &from=2026-01-01T00:00:00Z
     *     &to=2026-02-01T00:00:00Z
     *
     * The date range includes 'from' but excludes 'to'.
     *
     * @param pair currency pair, e.g. EURUSD or EUR/USD
     * @param timeframe requested candle timeframe
     * @param from starting timestamp in ISO 8601 format
     * @param to ending timestamp in ISO 8601 format
     * @return a list of candles formatted for the chart
     */
    @GetMapping("/candles")
    public List<CandleResponse> getCandles(
            @RequestParam String pair,
            @RequestParam String timeframe,
            @RequestParam String from,
            @RequestParam String to
    ) {
        try {

            // STEP 1:
            // Normalize the currency pair entered by the user.
            //
            // Examples:
            // "eurusd"  -> "EURUSD"
            // "EUR/USD" -> "EURUSD"
            // " eurusd " -> "EURUSD"

            String normalizedPair = pair
                .replace("/", "")
                .trim()
                .toUpperCase(Locale.ROOT);


            // STEP 2:
            // Validate the currency pair format.
            //
            // A Forex currency pair contains six letters:
            // three for the base currency and three for
            // the quote currency.

            if (!normalizedPair.matches("[A-Z]{6}")) {
                throw new IllegalArgumentException(
                    "Pair must contain six letters, e.g. EURUSD"
                );
            }


            // STEP 3:
            // Split the pair into its two currencies.
            //
            // EURUSD becomes:
            // Base currency  = EUR
            // Quote currency = USD

            CurrencyPair currencyPair = CurrencyPair.of(
                normalizedPair.substring(0, 3),
                normalizedPair.substring(3, 6)
            );


            // STEP 4:
            // Convert the timeframe string into our
            // FxTimeframe enum.
            //
            // Example:
            // "1H" -> FxTimeframe.H1

            FxTimeframe fxTimeframe =
                FxTimeframe.fromLabel(timeframe);


            // STEP 5:
            // Restrict requests to the 1-hour timeframe.
            //
            // Our current CSV datasets contain 1H candles.
            // Additional timeframes will be supported later.

            if (fxTimeframe != FxTimeframe.H1) {
                throw new IllegalArgumentException(
                    "Only 1H historical candles are currently available"
                );
            }


            // STEP 6:
            // Convert the date strings into Instant objects.
            //
            // Instant represents a precise point in time.
            // The 'Z' suffix indicates UTC.
            //
            // Example:
            // 2026-01-01T00:00:00Z

            Instant start = Instant.parse(from);
            Instant end = Instant.parse(to);


            // STEP 7:
            // Validate the date range.
            //
            // The starting date must be earlier than
            // the ending date.

            if (!start.isBefore(end)) {
                throw new IllegalArgumentException(
                    "'from' must be earlier than 'to'"
                );
            }


            // STEP 8:
            // Request historical candles from our service.
            //
            // The service retrieves matching candles from
            // the historical Forex data provider.

            return service.getCandles(
                    currencyPair,
                    fxTimeframe,
                    start,
                    end
                )

                // Convert the list into a Stream so that
                // we can transform each FxCandle.

                .stream()

                // STEP 9:
                // Convert each FxCandle into CandleResponse.
                //
                // Lightweight Charts expects timestamps
                // expressed as Unix seconds.
                //
                // BigDecimal preserves decimal precision
                // for Forex prices.

                .map(candle -> new CandleResponse(
                    candle.timestamp().getEpochSecond(),
                    candle.open(),
                    candle.high(),
                    candle.low(),
                    candle.close()
                ))

                // STEP 10:
                // Collect the converted candles into a list.
                //
                // Spring Boot automatically serializes this
                // list into JSON for the HTTP response.

                .toList();


        } catch (IllegalArgumentException exception) {

            // If validation fails, throw a custom exception.
            //
            // Spring Boot maps this exception to HTTP 400
            // (Bad Request), rather than returning HTTP 500.

            throw new InvalidCandleRequestException(
                exception.getMessage()
            );
        }
    }


    /**
     * Data Transfer Object (DTO) representing one candle
     * returned to the frontend.
     *
     * Example JSON:
     *
     * {
     *   "time": 1767603600,
     *   "open": 1.0840,
     *   "high": 1.0860,
     *   "low": 1.0835,
     *   "close": 1.0855
     * }
     *
     * Java records automatically generate constructors,
     * accessors, equals(), hashCode(), and toString().
     */
    public record CandleResponse(
        long time,
        BigDecimal open,
        BigDecimal high,
        BigDecimal low,
        BigDecimal close
    ) {}


    /**
     * Custom exception used for invalid candle requests.
     *
     * @ResponseStatus tells Spring Boot to return
     * HTTP 400 (Bad Request) when this exception occurs.
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public static class InvalidCandleRequestException
            extends RuntimeException {

        /**
         * Creates an exception containing the reason
         * why the request was rejected.
         *
         * @param message explanation of the invalid request
         */
        public InvalidCandleRequestException(String message) {
            super(message);
        }
    }
}
