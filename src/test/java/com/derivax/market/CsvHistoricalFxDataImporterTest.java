
package com.derivax.market;

import com.derivax.domain.CurrencyPair;
import com.derivax.domain.FxCandle;
import com.derivax.domain.FxTimeframe;

import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvHistoricalFxDataImporterTest {

    private static final CurrencyPair EUR_USD =
        CurrencyPair.of("EUR", "USD");

    private final CsvHistoricalFxDataImporter importer =
        new CsvHistoricalFxDataImporter();

    @Test
    void shouldParseHistoricalCandles() throws Exception {

        String csv = """
            time,open,high,low,close
            2026-11-20 09:00,1.0840,1.0860,1.0835,1.0855
            2026-11-20 10:00,1.0855,1.0870,1.0845,1.0862
            """;

        List<FxCandle> candles = importer.parse(
            new StringReader(csv),
            EUR_USD
        );

        assertEquals(2, candles.size());

        assertEquals(
            Instant.parse("2026-11-20T09:00:00Z"),
            candles.get(0).timestamp()
        );

        assertEquals(
            0,
            candles.get(0).close().compareTo(
                new java.math.BigDecimal("1.0855")
            )
        );
    }

    @Test
    void shouldImportCandlesIntoProvider() throws Exception {

        String csv = """
            time,open,high,low,close
            2026-11-20 09:00,1.0840,1.0860,1.0835,1.0855
            2026-11-20 10:00,1.0855,1.0870,1.0845,1.0862
            """;

        InMemoryHistoricalFxDataProvider provider =
            new InMemoryHistoricalFxDataProvider();

        int imported = importer.importInto(
            new StringReader(csv),
            EUR_USD,
            FxTimeframe.H1,
            provider
        );

        List<FxCandle> result = provider.getCandles(
            EUR_USD,
            FxTimeframe.H1,
            Instant.parse("2026-11-20T00:00:00Z"),
            Instant.parse("2026-11-21T00:00:00Z")
        );

        assertEquals(2, imported);
        assertEquals(2, result.size());
    }

    @Test
    void shouldRejectInvalidHeader() {

        String csv = """
            date,open,high,low,close
            2026-11-20 09:00,1.0840,1.0860,1.0835,1.0855
            """;

        assertThrows(
            IllegalArgumentException.class,
            () -> importer.parse(
                new StringReader(csv),
                EUR_USD
            )
        );
    }

    @Test
    void shouldRejectInvalidOhlcValues() {

        String csv = """
            time,open,high,low,close
            2026-11-20 09:00,1.0840,1.0800,1.0835,1.0855
            """;

        assertThrows(
            IllegalArgumentException.class,
            () -> importer.parse(
                new StringReader(csv),
                EUR_USD
            )
        );
    }

    @Test
    void shouldRejectMalformedPrice() {

        String csv = """
            time,open,high,low,close
            2026-11-20 09:00,INVALID,1.0860,1.0835,1.0855
            """;

        assertThrows(
            IllegalArgumentException.class,
            () -> importer.parse(
                new StringReader(csv),
                EUR_USD
            )
        );
    }

    @Test
    void shouldNotPartiallyImportInvalidFile() {

        String csv = """
            time,open,high,low,close
            2026-11-20 09:00,1.0840,1.0860,1.0835,1.0855
            2026-11-20 10:00,INVALID,1.0870,1.0845,1.0862
            """;

        InMemoryHistoricalFxDataProvider provider =
            new InMemoryHistoricalFxDataProvider();

        assertThrows(
            IllegalArgumentException.class,
            () -> importer.importInto(
                new StringReader(csv),
                EUR_USD,
                FxTimeframe.H1,
                provider
            )
        );

        assertTrue(
            provider.getCandles(
                EUR_USD,
                FxTimeframe.H1,
                Instant.parse("2026-11-20T00:00:00Z"),
                Instant.parse("2026-11-21T00:00:00Z")
            ).isEmpty()
        );
    }
}
