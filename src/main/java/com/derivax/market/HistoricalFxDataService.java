
package com.derivax.market;

import com.derivax.domain.CurrencyPair;
import com.derivax.domain.FxCandle;
import com.derivax.domain.FxTimeframe;

import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

@Service
public class HistoricalFxDataService {

    private final InMemoryHistoricalFxDataProvider provider =
            new InMemoryHistoricalFxDataProvider();

    private final CsvHistoricalFxDataImporter importer =
            new CsvHistoricalFxDataImporter();

    @PostConstruct
    public void loadHistoricalData() throws IOException {

        load(
            "EURUSD_1H_2025-11-23_2026-11-23.csv",
            CurrencyPair.of("EUR", "USD")
        );

        load(
            "GBPUSD_1H_2025-11-23_2026-11-23.csv",
            CurrencyPair.of("GBP", "USD")
        );

        load(
            "AUDUSD_1H_2025-11-23_2026-11-23.csv",
            CurrencyPair.of("AUD", "USD")
        );

        load(
            "GBPJPY_1H_2025-11-23_2026-11-23.csv",
            CurrencyPair.of("GBP", "JPY")
        );
    }

    private void load(
            String filename,
            CurrencyPair pair
    ) throws IOException {

        ClassPathResource resource =
                new ClassPathResource("market-data/" + filename);

        try (Reader reader = new InputStreamReader(
                resource.getInputStream(),
                StandardCharsets.UTF_8)) {

            importer.importInto(
                reader,
                pair,
                FxTimeframe.H1,
                provider
            );

            System.out.println(
                "Loaded historical candles for " + pair.symbol()
            );
        }
    }

    public List<FxCandle> getCandles(
            CurrencyPair pair,
            FxTimeframe timeframe,
            Instant from,
            Instant to
    ) {
        return provider.getCandles(
            pair,
            timeframe,
            from,
            to
        );
    }
}
