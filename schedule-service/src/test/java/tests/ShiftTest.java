package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.scheduleservice.architecture.model.Shift;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

public class ShiftTest {

    @Test
    @DisplayName("A morning shift ends on the same day")
    void shouldEndOnSameDay() {
        Shift shift = Shift.of("08:00", "15:00");
        assertThat(shift.endsNextDay()).isFalse();
        assertThat(shift.duration()).isEqualTo(Duration.ofHours(7));
    }

    @Test
    @DisplayName("A night shift ends on the next day")
    void shouldEndOnNextDay() {
        Shift shift = Shift.of("22:00", "08:00");
        assertThat(shift.endsNextDay()).isTrue();
        assertThat(shift.duration()).isEqualTo(Duration.ofHours(10));
    }

    @Test
    @DisplayName("Same start and end is a 24-hour shift")
    void shouldLastWholeDay() {
        assertThat(Shift.of("08:00", "08:00").duration()).isEqualTo(Duration.ofHours(24));
    }
}
