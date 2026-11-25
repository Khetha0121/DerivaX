
import { useEffect, useRef, useState } from "react";

import {
  createChart,
  CandlestickSeries,
  ColorType,
  type IChartApi,
  type ISeriesApi,
  type UTCTimestamp,
  type MouseEventParams,
  type CandlestickData,
} from "lightweight-charts";

import type { FxCandle } from "../services/marketApi";

/**
 * Properties received from the parent dashboard.
 */
interface CandlestickChartProps {
  candles: FxCandle[];
  pair: string;
}

/**
 * Convert a backend candle into Lightweight Charts format.
 */
function convertCandle(
  candle: FxCandle
): CandlestickData<UTCTimestamp> {
  return {
    time: candle.time as UTCTimestamp,
    open: candle.open,
    high: candle.high,
    low: candle.low,
    close: candle.close,
  };
}

/**
 * Format historical timestamps in UTC.
 */
function formatTime(timestamp: number): string {
  return new Date(timestamp * 1000).toLocaleString("en-GB", {
    timeZone: "UTC",
    year: "numeric",
    month: "short",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
    hour12: false,
  });
}

function CandlestickChart({
  candles,
  pair,
}: CandlestickChartProps) {

  // Chart and series references.
  const containerRef = useRef<HTMLDivElement>(null);
  const chartRef = useRef<IChartApi | null>(null);
  const seriesRef = useRef<ISeriesApi<"Candlestick"> | null>(
    null
  );

  // Track the previously rendered candles.
  const previousCandlesRef = useRef<FxCandle[]>([]);

  // Candle selected by the crosshair.
  const [activeCandle, setActiveCandle] =
    useState<FxCandle | null>(null);

  // Japanese yen pairs typically use three decimal places.
  const precision = pair.endsWith("JPY") ? 3 : 5;
  const minMove = Math.pow(10, -precision);

  // Only display candles that are currently revealed.
  const displayedCandle =
    candles.find(
      (candle) => candle.time === activeCandle?.time
    ) ?? candles.at(-1);

  /**
   * Initialize the chart.
   *
   * This effect only runs when the component mounts
   * or the required price precision changes.
   */
  useEffect(() => {
    const container = containerRef.current;

    if (!container) return;

    const chart = createChart(container, {
      width: container.clientWidth,
      height: 420,

      layout: {
        background: {
          type: ColorType.Solid,
          color: "#0b1220",
        },
        textColor: "#94a3b8",
      },

      grid: {
        vertLines: { color: "#1e293b" },
        horzLines: { color: "#1e293b" },
      },

      rightPriceScale: {
        borderColor: "#334155",
      },

      timeScale: {
        borderColor: "#334155",
        timeVisible: true,
        secondsVisible: false,
        rightOffset: 5,
        barSpacing: 8,
        shiftVisibleRangeOnNewBar: true,
      },

      crosshair: {
        vertLine: {
          color: "#64748b",
          labelBackgroundColor: "#334155",
        },
        horzLine: {
          color: "#64748b",
          labelBackgroundColor: "#334155",
        },
      },
    });

    // Create the candlestick series.
    const series = chart.addSeries(CandlestickSeries, {
      upColor: "#22c55e",
      downColor: "#ef4444",

      borderUpColor: "#22c55e",
      borderDownColor: "#ef4444",

      wickUpColor: "#22c55e",
      wickDownColor: "#ef4444",

      priceFormat: {
        type: "price",
        precision,
        minMove,
      },
    });

    chartRef.current = chart;
    seriesRef.current = series;
    previousCandlesRef.current = [];

    /**
     * Update the OHLC panel when the crosshair moves.
     */
    function handleCrosshairMove(param: MouseEventParams) {
      const candle = param.seriesData.get(series);

      if (
        typeof param.time !== "number" ||
        !param.point ||
        !candle ||
        !("open" in candle)
      ) {
        setActiveCandle(null);
        return;
      }

      setActiveCandle({
        time: param.time,
        open: candle.open,
        high: candle.high,
        low: candle.low,
        close: candle.close,
      });
    }

    chart.subscribeCrosshairMove(handleCrosshairMove);

    // Resize the existing chart instead of recreating it.
    const resizeObserver = new ResizeObserver(() => {
      chart.applyOptions({
        width: container.clientWidth,
      });
    });

    resizeObserver.observe(container);

    // Release resources when the component unmounts.
    return () => {
      resizeObserver.disconnect();

      chart.unsubscribeCrosshairMove(handleCrosshairMove);

      chart.remove();

      chartRef.current = null;
      seriesRef.current = null;
      previousCandlesRef.current = [];
    };
  }, [precision, minMove]);

  /**
   * Incremental chart updates.
   *
   * Append new candles during normal playback.
   * Replace the dataset only when necessary.
   */
  useEffect(() => {
    const chart = chartRef.current;
    const series = seriesRef.current;

    if (!chart || !series) return;

    const previousCandles = previousCandlesRef.current;

    // Determine whether the previous dataset is an
    // unchanged prefix of the new dataset.
    const canAppend =
      previousCandles.length > 0 &&
      candles.length >= previousCandles.length &&
      previousCandles.every(
        (candle, index) => candle === candles[index]
      );

    if (canAppend) {
      // Append only newly revealed candles.
      for (
        let index = previousCandles.length;
        index < candles.length;
        index++
      ) {
        series.update(convertCandle(candles[index]));
      }
    } else {
      // Initial load, reset, or dataset replacement.
      series.setData(candles.map(convertCandle));

      if (candles.length > 0) {
        // Keep space available for upcoming candles.
        chart.timeScale().setVisibleLogicalRange({
          from: Math.max(-5, candles.length - 75),
          to: candles.length + 5,
        });
      }
    }

    // Remember the dataset currently rendered.
    previousCandlesRef.current = candles;

  }, [candles, precision, minMove]);

  // Determine the displayed candle's direction.
  const candleColor =
    displayedCandle &&
    displayedCandle.close >= displayedCandle.open
      ? "#22c55e"
      : "#ef4444";

  return (
    <div className="candlestick-chart-wrapper">

      {/* Interactive OHLC information panel */}
      <div className="ohlc-panel">

        <div className="ohlc-values">

          <div className="ohlc-item">
            <span>OPEN</span>
            <strong>
              {displayedCandle?.open.toFixed(precision) ?? "—"}
            </strong>
          </div>

          <div className="ohlc-item">
            <span>HIGH</span>
            <strong>
              {displayedCandle?.high.toFixed(precision) ?? "—"}
            </strong>
          </div>

          <div className="ohlc-item">
            <span>LOW</span>
            <strong>
              {displayedCandle?.low.toFixed(precision) ?? "—"}
            </strong>
          </div>

          <div className="ohlc-item">
            <span>CLOSE</span>
            <strong style={{ color: candleColor }}>
              {displayedCandle?.close.toFixed(precision) ?? "—"}
            </strong>
          </div>

        </div>

        <div className="ohlc-time">
          {displayedCandle
            ? `${formatTime(displayedCandle.time)} UTC`
            : "No candle selected"}
        </div>

      </div>

      {/* Chart rendering container */}
      <div
        ref={containerRef}
        className="candlestick-chart"
      />

    </div>
  );
}

export default CandlestickChart;
