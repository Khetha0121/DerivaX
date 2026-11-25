
package com.derivax.market;

import com.derivax.domain.CurrencyPair;
import com.derivax.domain.FxCandle;
import com.derivax.domain.FxTimeframe;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Imports historical Forex OHLC candles from CSV.
 *
 * Expected CSV format:
 *
 * time,open,high,low,close
 * 2026-11-20 09:00,1.0840,1.0860,1.0835,1.0855
 *
 * Timestamps are interpreted as UTC.
 */
public class CsvHistoricalFxDataImporter {

    private static final DateTimeFormatter TIME_FORMAT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * Parses a CSV file into validated candles.
     *
     * All rows are parsed before the result is returned.
     */
    public List<FxCandle> parse(
            Reader reader,
            CurrencyPair pair
    ) throws IOException {

        Objects.requireNonNull(reader, "Reader cannot be null");
        Objects.requireNonNull(pair, "Pair cannot be null");

        BufferedReader bufferedReader =
            new BufferedReader(reader);

        String header = bufferedReader.readLine();

        if (header == null ||
            !header.strip().equalsIgnoreCase(
                "time,open,high,low,close"
            )) {

            throw new IllegalArgumentException(
                "Invalid CSV header. Expected: time,open,high,low,close"
            );
        }

        List<FxCandle> candles = new ArrayList<>();

        String line;
        int lineNumber = 1;

        while ((line = bufferedReader.readLine()) != null) {
            lineNumber++;

            if (line.isBlank()) {
                continue;
            }

            String[] columns = line.split(",", -1);

            if (columns.length != 5) {
                throw new IllegalArgumentException(
                    "Expected 5 columns at line " + lineNumber
                );
            }

            try {
                LocalDateTime dateTime =
                    LocalDateTime.parse(
                        columns[0].strip(),
                        TIME_FORMAT
                    );

                Instant timestamp =
                    dateTime.toInstant(ZoneOffset.UTC);

                BigDecimal open =
                    new BigDecimal(columns[1].strip());

                BigDecimal high =
                    new BigDecimal(columns[2].strip());

                BigDecimal low =
                    new BigDecimal(columns[3].strip());

                BigDecimal close =
                    new BigDecimal(columns[4].strip());

                FxCandle candle = new FxCandle(
                    pair,
                    timestamp,
                    open,
                    high,
                    low,
                    close
                );

                candles.add(candle);

            } catch (
                DateTimeParseException |
                NumberFormatException exception
            ) {
                throw new IllegalArgumentException(
                    "Invalid CSV data at line " + lineNumber,
                    exception
                );
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException(
                    "Invalid candle at line " + lineNumber,
                    exception
                );
            }
        }

        return List.copyOf(candles);
    }

    /**
     * Parses and imports historical candles.
     *
     * The timeframe is supplied separately because
     * it is not included in the CSV rows.
     */
    public int importInto(
            Reader reader,
            CurrencyPair pair,
            FxTimeframe timeframe,
            InMemoryHistoricalFxDataProvider provider
    ) throws IOException {

        Objects.requireNonNull(
            timeframe, "Timeframe cannot be null"
        );

        Objects.requireNonNull(
            provider, "Provider cannot be null"
        );

        List<FxCandle> candles = parse(reader, pair);

        for (FxCandle candle : candles) {
            provider.addCandle(timeframe, candle);
        }

        return candles.size();
    }
}
