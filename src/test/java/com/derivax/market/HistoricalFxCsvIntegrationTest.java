
package com.derivax.market;

import com.derivax.domain.CurrencyPair;
import com.derivax.domain.FxCandle;
import com.derivax.domain.FxTimeframe;

import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HistoricalFxCsvIntegrationTest {

    private final CsvHistoricalFxDataImporter importer =
        new CsvHistoricalFxDataImporter();

    @Test
    void shouldImportAllFourHourlyDatasets() throws Exception {

        InMemoryHistoricalFxDataProvider provider =
            new InMemoryHistoricalFxDataProvider();

        assertDataset(
            provider,
            "EURUSD_1H_2025-11-23_2026-11-23.csv",
            CurrencyPair.of("EUR", "USD"),
            4374
        );

        assertDataset(
            provider,
            "GBPUSD_1H_2025-11-23_2026-11-23.csv",
            CurrencyPair.of("GBP", "USD"),
            4372
        );

        assertDataset(
            provider,
            "AUDUSD_1H_2025-11-23_2026-11-23.csv",
            CurrencyPair.of("AUD", "USD"),
            4371
        );

        assertDataset(
            provider,
            "GBPJPY_1H_2025-11-23_2026-11-23.csv",
            CurrencyPair.of("GBP", "JPY"),
            4369
        );
    }

    private void assertDataset(
            InMemoryHistoricalFxDataProvider provider,
            String filename,
            CurrencyPair pair,
            int expectedCount
    ) throws Exception {

        String resourcePath = "/market-data/" + filename;

        InputStream stream = getClass()
            .getResourceAsStream(resourcePath);

        assertNotNull(
            stream,
            "Missing dataset: " + resourcePath
        );

        int imported;

        try (Reader reader = new InputStreamReader(
                stream, StandardCharsets.UTF_8)) {

            imported = importer.importInto(
                reader,
                pair,
                FxTimeframe.H1,
                provider
            );
        }

        assertEquals(expectedCount, imported);

        List<FxCandle> candles = provider.getCandles(
            pair,
            FxTimeframe.H1,
            Instant.parse("2025-11-23T00:00:00Z"),
            Instant.parse("2026-11-24T00:00:00Z")
        );

        assertEquals(expectedCount, candles.size());

        for (int i = 1; i < candles.size(); i++) {
            assertTrue(
                candles.get(i).timestamp().isAfter(
                    candles.get(i - 1).timestamp()
                )
            );
        }
    }
}
