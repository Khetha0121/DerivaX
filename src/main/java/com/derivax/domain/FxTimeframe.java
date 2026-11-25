
package com.derivax.domain;

import java.time.Duration;

public enum FxTimeframe {

    M1("1m", Duration.ofMinutes(1)),
    M5("5m", Duration.ofMinutes(5)),
    M15("15m", Duration.ofMinutes(15)),
    H1("1H", Duration.ofHours(1)),
    H4("4H", Duration.ofHours(4)),
    D1("1D", Duration.ofDays(1)),
    W1("1W", Duration.ofDays(7));

    private final String label;
    private final Duration duration;

    FxTimeframe(String label, Duration duration) {
        this.label = label;
        this.duration = duration;
    }

    public String label() {
        return label;
    }

    public Duration duration() {
        return duration;
    }

    public static FxTimeframe fromLabel(String label) {
        for (FxTimeframe timeframe : values()) {
            if (timeframe.label.equals(label)) {
                return timeframe;
            }
        }

        throw new IllegalArgumentException(
            "Unsupported FX timeframe: " + label
        );
    }
}
