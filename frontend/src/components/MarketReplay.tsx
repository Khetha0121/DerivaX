
interface MarketReplayProps {
  currentIndex: number;
  totalCandles: number;
  isPlaying: boolean;
  speed: number;

  onPlayPause: () => void;
  onNext: () => void;
  onReset: () => void;
  onSpeedChange: (speed: number) => void;
}

function MarketReplay({
  currentIndex,
  totalCandles,
  isPlaying,
  speed,
  onPlayPause,
  onNext,
  onReset,
  onSpeedChange,
}: MarketReplayProps) {

  // Calculate the number of revealed candles.
  const revealedCount = Math.min(
    currentIndex + 1,
    totalCandles
  );

  const progress =
    totalCandles > 0
      ? (revealedCount / totalCandles) * 100
      : 0;

  const atEnd = revealedCount >= totalCandles;

  return (
    <section className="replay-panel">

      <div className="replay-heading">
        <h3>Market Replay</h3>

        <span>
          {atEnd
            ? "Replay Complete"
            : isPlaying
              ? "Playing"
              : "Paused"}
        </span>
      </div>

      <div className="replay-controls">

        <button
          onClick={onReset}
          disabled={totalCandles === 0}
        >
          ↺ Reset
        </button>

        <button
          className="replay-play-button"
          onClick={onPlayPause}
          disabled={totalCandles === 0 || atEnd}
        >
          {isPlaying ? "⏸ Pause" : "▶ Play"}
        </button>

        <button
          onClick={onNext}
          disabled={totalCandles === 0 || atEnd}
        >
          ⏭ Next
        </button>

        <select
          aria-label="Replay speed"
          value={speed}
          onChange={(event) =>
            onSpeedChange(Number(event.target.value))
          }
        >
          <option value={0.5}>0.5×</option>
          <option value={1}>1×</option>
          <option value={2}>2×</option>
          <option value={5}>5×</option>
        </select>

      </div>

      <div className="replay-progress">

        <div className="replay-progress-label">
          <span>
            Candle {revealedCount} / {totalCandles}
          </span>

          <span>{progress.toFixed(1)}%</span>
        </div>

        <progress
          aria-label="Replay progress"
          value={revealedCount}
          max={Math.max(totalCandles, 1)}
        />

      </div>
    </section>
  );
}

export default MarketReplay;
