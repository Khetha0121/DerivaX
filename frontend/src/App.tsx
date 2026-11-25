
import { useEffect, useMemo, useState } from "react";

import {
  fetchHistoricalCandles,
  type FxCandle,
} from "./services/marketApi";

import CandlestickChart from "./components/CandlestickChart";
import MarketReplay from "./components/MarketReplay";
import ReplaySidebar from "./components/ReplaySidebar";

import "./App.css";

// Supported currency markets.
const currencyPairs = [
  {
    value: "EURUSD",
    label: "EUR/USD",
    name: "Euro / US Dollar",
  },
  {
    value: "GBPUSD",
    label: "GBP/USD",
    name: "British Pound / US Dollar",
  },
  {
    value: "AUDUSD",
    label: "AUD/USD",
    name: "Australian Dollar / US Dollar",
  },
  {
    value: "GBPJPY",
    label: "GBP/JPY",
    name: "British Pound / Japanese Yen",
  },
];

// Future platform modules.
const navigation = [
  { label: "Dashboard", available: true },
  { label: "Market Replay", available: true },
  { label: "Strategies", available: false },
  { label: "Backtesting", available: false },
  { label: "Analytics", available: false },
];

function App() {
  // Market state.
  const [selectedPair, setSelectedPair] = useState("EURUSD");
  const [candles, setCandles] = useState<FxCandle[]>([]);

  // Navigation state.
  const [activePage, setActivePage] = useState("Market Replay");

  // API state.
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [requestVersion, setRequestVersion] = useState(0);

  // Replay state.
  const [currentIndex, setCurrentIndex] = useState(0);
  const [isPlaying, setIsPlaying] = useState(false);
  const [speed, setSpeed] = useState(1);

  const market = currencyPairs.find(
    (pair) => pair.value === selectedPair
  )!;

  const precision = selectedPair.endsWith("JPY") ? 3 : 5;

  // Load historical market data.
  useEffect(() => {
    let cancelled = false;

    async function loadCandles() {
      try {
        const data = await fetchHistoricalCandles(selectedPair);

        if (!cancelled) {
          setCandles(
            [...data].sort((a, b) => a.time - b.time)
          );
        }
      } catch (err) {
        if (!cancelled) {
          setError(
            err instanceof Error
              ? err.message
              : "Unable to retrieve historical market data."
          );
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    }

    void loadCandles();

    return () => {
      cancelled = true;
    };
  }, [selectedPair, requestVersion]);

  // Determine the current replay state.
  const atEnd =
    candles.length === 0 ||
    currentIndex >= candles.length - 1;

  const replayRunning =
    isPlaying && !atEnd && !loading;

  // Advance historical replay automatically.
  useEffect(() => {
    if (!replayRunning) return;

    const timer = window.setInterval(() => {
      setCurrentIndex((previous) =>
        Math.min(previous + 1, candles.length - 1)
      );
    }, 1000 / speed);

    return () => {
      window.clearInterval(timer);
    };
  }, [replayRunning, speed, candles.length]);

  // Only reveal candles reached by the replay.
  const visibleCandles = useMemo(
    () => candles.slice(0, currentIndex + 1),
    [candles, currentIndex]
  );

  const latestCandle = visibleCandles.at(-1);

  const progress =
    candles.length > 0
      ? (visibleCandles.length / candles.length) * 100
      : 0;

  const priceChange =
    latestCandle && visibleCandles.length > 0
      ? latestCandle.close - visibleCandles[0].open
      : 0;

  const changePercent =
    visibleCandles.length > 0 &&
    visibleCandles[0].open !== 0
      ? (priceChange / visibleCandles[0].open) * 100
      : 0;

  // Reset all market data before a new request.
  function resetMarketState() {
    setIsPlaying(false);
    setCurrentIndex(0);
    setCandles([]);
    setLoading(true);
    setError(null);
  }

  function handlePairChange(pair: string) {
    if (pair === selectedPair) return;

    resetMarketState();
    setSelectedPair(pair);
  }

  function handleRetry() {
    resetMarketState();
    setRequestVersion((previous) => previous + 1);
  }

  function handlePlayPause() {
    if (atEnd || loading) return;

    setIsPlaying((previous) => !previous);
  }

  function handleNext() {
    if (atEnd || loading) return;

    setIsPlaying(false);

    setCurrentIndex((previous) =>
      Math.min(previous + 1, candles.length - 1)
    );
  }

  function handleReset() {
    setIsPlaying(false);
    setCurrentIndex(0);
  }

  function handleNavigation(page: string) {
    setActivePage(page);
    setIsPlaying(false);
  }

  const connectionStatus = loading
    ? "Connecting"
    : error
      ? "Unavailable"
      : "Connected";

  return (
    <div className="app">

      {/* Application navigation */}
      <header className="topbar">

        <div className="brand-container">
          <div className="brand-logo">DX</div>

          <div>
            <div className="brand">
              Deriva<span>X</span>
            </div>

            <div className="brand-caption">
              Quantitative Research
            </div>
          </div>
        </div>

        <nav className="navigation" aria-label="Main navigation">
          {navigation.map((item) => (
            <button
              key={item.label}
              className={[
                "nav-item",
                activePage === item.label ? "active" : "",
              ].join(" ")}
              disabled={!item.available}
              title={
                item.available
                  ? item.label
                  : "Upcoming module"
              }
              aria-current={
                activePage === item.label
                  ? "page"
                  : undefined
              }
              onClick={() => handleNavigation(item.label)}
            >
              {item.label}

              {!item.available && (
                <span className="nav-upcoming">Soon</span>
              )}
            </button>
          ))}
        </nav>

        <div className="connection-status">
          <span
            className={[
              "connection-dot",
              loading
                ? "connecting"
                : error
                  ? "offline"
                  : "online",
            ].join(" ")}
          />

          {connectionStatus}
        </div>

      </header>

      <main className="dashboard">

        {/* Workspace heading */}
        <section className="dashboard-heading">

          <div>
            <p className="eyebrow">
              RESEARCH WORKSPACE
            </p>

            <h1>
              {activePage === "Dashboard"
                ? "Market Overview"
                : "Historical Market Replay"}
            </h1>

            <p className="subtitle">
              {activePage === "Dashboard"
                ? "Explore historical currency markets and research modules."
                : "Explore historical market behavior and price dynamics."}
            </p>
          </div>

          <div className="workspace-tag">
            <span className="purple-dot" />
            Historical Data
          </div>

        </section>

        {/* Market overview cards */}
        <section className="overview-grid">

          <article className="overview-card">
            <p className="eyebrow">SELECTED MARKET</p>
            <h2>{market.label}</h2>
            <p>{market.name}</p>
          </article>

          <article className="overview-card">
            <p className="eyebrow">LATEST CLOSE</p>

            <h2>
              {latestCandle?.close.toFixed(precision) ?? "N/A"}
            </h2>

            <p>Latest revealed price</p>
          </article>

          <article className="overview-card">
            <p className="eyebrow">PRICE CHANGE</p>

            <h2
              className={
                priceChange >= 0
                  ? "positive"
                  : "negative"
              }
            >
              {latestCandle
                ? `${changePercent > 0 ? "+" : ""}${changePercent.toFixed(2)}%`
                : "N/A"}
            </h2>

            <p>Since first revealed open</p>
          </article>

          <article className="overview-card">
            <p className="eyebrow">REPLAY PROGRESS</p>

            <h2>{progress.toFixed(1)}%</h2>

            <p>
              {visibleCandles.length} / {candles.length} candles
            </p>
          </article>

        </section>

        {activePage === "Market Replay" ? (
          <>
            {/* Historical market workspace */}
            <section className="market-card">

              <div className="market-toolbar">

                <div className="market-selector">
                  <label htmlFor="currency-pair">
                    Currency Pair
                  </label>

                  <select
                    id="currency-pair"
                    value={selectedPair}
                    onChange={(event) =>
                      handlePairChange(event.target.value)
                    }
                  >
                    {currencyPairs.map((pair) => (
                      <option
                        key={pair.value}
                        value={pair.value}
                      >
                        {pair.label}
                      </option>
                    ))}
                  </select>
                </div>

                <div className="timeframe">
                  <span>TIMEFRAME</span>
                  <strong>1H</strong>
                </div>

                <div className="toolbar-spacer" />

                <div className="market-status">
                  <span className="purple-dot" />
                  Historical Replay
                </div>

              </div>

              <div className="market-workspace">

                <section className="chart-container">

                  <div className="chart-heading">
                    <div>
                      <h3>{market.label} Price Chart</h3>
                      <span>{market.name}</span>
                    </div>

                    <span className="chart-type">
                      OHLC
                    </span>
                  </div>

                  {loading ? (
                    <div className="chart-placeholder">
                      <div className="loading-spinner" />

                      <h3>Loading market data</h3>

                      <p>
                        Retrieving {market.label} historical candles.
                      </p>
                    </div>

                  ) : error ? (
                    <div className="chart-placeholder">
                      <div className="error-symbol">!</div>

                      <h3>Market data unavailable</h3>
                      <p>{error}</p>

                      <button
                        className="primary-button"
                        onClick={handleRetry}
                      >
                        Retry Connection
                      </button>
                    </div>

                  ) : candles.length === 0 ? (
                    <div className="chart-placeholder">
                      <h3>No historical data found</h3>

                      <p>
                        Select another currency pair or retry.
                      </p>

                      <button
                        className="primary-button"
                        onClick={handleRetry}
                      >
                        Reload Data
                      </button>
                    </div>

                  ) : (
                    <>
                      <CandlestickChart
                        key={selectedPair}
                        candles={visibleCandles}
                        pair={selectedPair}
                      />

                      <MarketReplay
                        currentIndex={currentIndex}
                        totalCandles={candles.length}
                        isPlaying={replayRunning}
                        speed={speed}
                        onPlayPause={handlePlayPause}
                        onNext={handleNext}
                        onReset={handleReset}
                        onSpeedChange={setSpeed}
                      />

                      <div className="chart-footer">
                        <span>
                          Historical OHLC Data
                        </span>

                        <span>
                          Latest close:{" "}
                          <strong>
                            {latestCandle?.close.toFixed(precision)}
                          </strong>
                        </span>

                        <span>UTC</span>
                      </div>
                    </>
                  )}

                </section>

                <ReplaySidebar
                  pair={selectedPair}
                  candles={visibleCandles}
                  totalCandles={candles.length}
                  speed={speed}
                  isPlaying={replayRunning}
                />

              </div>

            </section>

            {/* Reserved area for future research results */}
            <section className="results-panel">

              <div className="results-heading">
                <div>
                  <h3>Research Results</h3>

                  <p>
                    Historical simulation and strategy results
                  </p>
                </div>

                <span className="upcoming-label">
                  Upcoming
                </span>
              </div>

              <div className="results-table-wrapper">

                <table className="results-table">
                  <thead>
                    <tr>
                      <th>Reference</th>
                      <th>Instrument</th>
                      <th>Model</th>
                      <th>Timestamp</th>
                      <th>Result</th>
                      <th>Status</th>
                    </tr>
                  </thead>

                  <tbody>
                    <tr>
                      <td colSpan={6}>
                        <div className="empty-results">
                          <div className="empty-icon">▤</div>

                          <h4>No research results yet</h4>

                          <p>
                            Results will become available when the
                            simulation engine is integrated.
                          </p>
                        </div>
                      </td>
                    </tr>
                  </tbody>
                </table>

              </div>

            </section>
          </>
        ) : (
          /* Dashboard overview */
          <section className="module-grid">

            <article className="module-card">
              <div className="module-icon">01</div>
              <h3>Historical Market Replay</h3>

              <p>
                Interactive historical candlesticks, playback
                controls and market statistics.
              </p>

              <button
                className="primary-button"
                onClick={() =>
                  handleNavigation("Market Replay")
                }
              >
                Open Workspace
              </button>
            </article>

            {[
              {
                number: "02",
                title: "Simulation Engine",
                description:
                  "Historical execution modeling and portfolio state.",
              },
              {
                number: "03",
                title: "Derivatives Pricing",
                description:
                  "Mathematical pricing models and option analytics.",
              },
              {
                number: "04",
                title: "Strategy Backtesting",
                description:
                  "Historical evaluation of quantitative strategies.",
              },
              {
                number: "05",
                title: "Risk Analytics",
                description:
                  "Statistical risk and performance measurements.",
              },
            ].map((module) => (
              <article
                className="module-card"
                key={module.number}
              >
                <div className="module-icon">
                  {module.number}
                </div>

                <h3>{module.title}</h3>

                <p>{module.description}</p>

                <span className="upcoming-label">
                  Upcoming
                </span>
              </article>
            ))}

          </section>
        )}

      </main>

      {/* Application footer */}
      <footer className="footer">

        <span>
          DerivaX © 2026
        </span>

        <span>
          Quantitative Research Platform
        </span>

        <span>
          v0.4.0
        </span>

      </footer>

    </div>
  );
}

export default App;
