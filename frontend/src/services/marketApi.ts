
/**
 * Represents one historical Forex candlestick.
 * These fields match the Spring Boot API response.
 */
export interface FxCandle {
  time: number;
  open: number;
  high: number;
  low: number;
  close: number;
}

/**
 * Fetch historical 1-hour candles from Spring Boot.
 */
export async function fetchHistoricalCandles(
  pair: string
): Promise<FxCandle[]> {
  const params = new URLSearchParams({
    pair,
    timeframe: "1H",
    from: "2026-01-01T00:00:00Z",
    to: "2026-02-01T00:00:00Z",
  });

  const response = await fetch(
    `/api/market/candles?${params.toString()}`
  );

  // A failed HTTP request should produce a useful error.
  if (!response.ok) {
    throw new Error(
      `Failed to load ${pair} candles: HTTP ${response.status}`
    );
  }

  const candles: FxCandle[] = await response.json();

  return candles;
}
