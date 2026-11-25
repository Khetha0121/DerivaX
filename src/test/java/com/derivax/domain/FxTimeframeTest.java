
package com.derivax.domain;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class FxTimeframeTest {

    @Test
    void shouldSupportSevenTimeframes() {
        assertEquals(7, FxTimeframe.values().length);
    }

    @Test
    void shouldReturnCorrectMinuteDuration() {
        assertEquals(
            Duration.ofMinutes(15),
            FxTimeframe.M15.duration()
        );
    }

    @Test
    void shouldReturnCorrectHourlyDuration() {
        assertEquals(
            Duration.ofHours(4),
            FxTimeframe.H4.duration()
        );
    }

    @Test
    void shouldReturnCorrectDailyDuration() {
        assertEquals(
            Duration.ofDays(1),
            FxTimeframe.D1.duration()
        );
    }

    @Test
    void shouldParseTimeframeLabel() {
        assertEquals(
            FxTimeframe.H1,
            FxTimeframe.fromLabel("1H")
        );
    }

    @Test
    void shouldRejectUnsupportedTimeframe() {
        assertThrows(
            IllegalArgumentException.class,
            () -> FxTimeframe.fromLabel("2H")
        );
    }
}
