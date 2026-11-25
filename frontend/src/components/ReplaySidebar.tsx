
import { useMemo } from "react";
import type { FxCandle } from "../services/marketApi";

interface ReplaySidebarProps {
  pair: string;
  candles: FxCandle[];
  totalCandles: number;
  speed: number;
  isPlaying: boolean;
}

function ReplaySidebar({
  pair,
  candles,
  totalCandles,
  speed,
  isPlaying,
}: ReplaySidebarProps) {

  const precision = pair.endsWith("JPY") ? 3 : 5;

  const latestCandle = candles.at(-1);

  const progress =
    totalCandles > 0
      ? (candles.length / totalCandles) * 100
      : 0;

  // Calculate statistics using revealed candles only.
  const statistics = useMemo(() => {
    if (candles.length === 0) return null;

    let highest = -Infinity;
    let lowest = Infinity;
    let totalClose = 0;

    for (const candle of candles) {
      highest = Math.max(highest, candle.high);
      lowest = Math.min(lowest, candle.low);
      totalClose += candle.close;
    }

    const firstOpen = candles[0].open;
    const latestClose = candles[candles.length - 1].close;

    const change = latestClose - firstOpen;

    const changePercent =
      firstOpen !== 0
        ? (change / firstOpen) * 100
        : 0;

    return {
      highest,
      lowest,
      range: highest - lowest,
      averageClose: totalClose / candles.length,
      change,
      changePercent,
    };
  }, [candles]);

  // Format prices according to the selected currency pair.
  function formatPrice(value: number | undefined): string {
    return value === undefined
      ? "—"
      : value.toFixed(precision);
  }

  function formatSigned(value: number, digits: number): string {
    return `${value > 0 ? "+" : ""}${value.toFixed(digits)}`;
  }

  function formatTime(timestamp: number): string {
    return new Date(timestamp * 1000).toLocaleString("en-GB", {
      timeZone: "UTC",
      day: "2-digit",
      month: "short",
      year: "numeric",
      hour: "2-digit",
      minute: "2-digit",
      hour12: false,
    }) + " UTC";
  }

  const status =
    totalCandles === 0
      ? "Waiting"
      : candles.length >= totalCandles
        ? "Complete"
        : isPlaying
          ? "Playing"
          : "Paused";

  const changeColor =
    (statistics?.change ?? 0) >= 0
      ? "#22c55e"
      : "#ef4444";

  return (
    <aside className="replay-sidebar">

      {/* Replay information */}
      <section className="sidebar-card">

        <div className="sidebar-heading">
          <h3>Replay Details</h3>
          <span className="sidebar-status">
            {status}
          </span>
        </div>

        <div className="sidebar-stat">
          <span>Currency Pair</span>
          <strong>
            {pair.slice(0, 3)}/{pair.slice(3)}
          </strong>
        </div>

        <div className="sidebar-stat">
          <span>Timeframe</span>
          <strong>1H</strong>
        </div>

        <div className="sidebar-stat">
          <span>Current Candle</span>
          <strong>
            {candles.length} / {totalCandles}
          </strong>
        </div>

        <div className="sidebar-stat">
          <span>Playback Speed</span>
          <strong>{speed}×</strong>
        </div>

        <div className="sidebar-stat">
          <span>Progress</span>
          <strong>{progress.toFixed(1)}%</strong>
        </div>

        <div className="sidebar-time">
          <span>SIMULATION TIME</span>

          <strong>
            {latestCandle
              ? formatTime(latestCandle.time)
              : "—"}
          </strong>
        </div>

      </section>

      {/* Visible historical market statistics */}
      <section className="sidebar-card">

        <div className="sidebar-heading">
          <h3>Market Statistics</h3>
        </div>

        <div className="sidebar-stat">
          <span>Highest Price</span>
          <strong>
            {formatPrice(statistics?.highest)}
          </strong>
        </div>

        <div className="sidebar-stat">
          <span>Lowest Price</span>
          <strong>
            {formatPrice(statistics?.lowest)}
          </strong>
        </div>

        <div className="sidebar-stat">
          <span>Price Range</span>
          <strong>
            {formatPrice(statistics?.range)}
          </strong>
        </div>

        <div className="sidebar-stat">
          <span>Average Close</span>
          <strong>
            {formatPrice(statistics?.averageClose)}
          </strong>
        </div>

        <div className="sidebar-stat">
          <span>Latest Close</span>
          <strong>
            {formatPrice(latestCandle?.close)}
          </strong>
        </div>

        <div className="sidebar-change">
          <span>PRICE CHANGE</span>

          <strong style={{ color: changeColor }}>
            {statistics
              ? `${formatSigned(statistics.changePercent, 2)}%`
              : "—"}
          </strong>

          <small style={{ color: changeColor }}>
            {statistics
              ? formatSigned(statistics.change, precision)
              : "—"}
          </small>
        </div>

        <p className="sidebar-note">
          Calculated from revealed historical candles only.
        </p>

      </section>

    </aside>
  );
}

export default ReplaySidebar;
