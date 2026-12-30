package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.scheduleservice.architecture.model.Shift;
import software.ulpgc.scheduleservice.architecture.model.Timetable;
import software.ulpgc.scheduleservice.architecture.model.timetables.RotatingTimetable;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class RotatingTimetableTest {
    private static final LocalDate MONDAY = LocalDate.of(2027, 1, 4);
    private static final Shift MORNING = Shift.of("07:00", "15:00");
    private static final Shift AFTERNOON = Shift.of("15:00", "23:00");
    private static final Shift NIGHT = Shift.of("23:00", "07:00");
    private final Timetable rotating = new RotatingTimetable(Map.of(
            MONDAY, MORNING,
            MONDAY.plusWeeks(1), AFTERNOON,
            MONDAY.plusWeeks(2), NIGHT));

    @Test
    @DisplayName("Each date has its own shift")
    void shouldHaveShiftOfEachDate() {
        assertThat(rotating.shiftsOn(MONDAY)).containsExactly(MORNING);
        assertThat(rotating.shiftsOn(MONDAY.plusWeeks(1))).containsExactly(AFTERNOON);
        assertThat(rotating.shiftsOn(MONDAY.plusWeeks(2))).containsExactly(NIGHT);
    }

    @Test
    @DisplayName("A date without a shift is a day off")
    void shouldHaveNoShifts() {
        assertThat(rotating.shiftsOn(MONDAY.plusDays(5))).isEmpty();
    }
}
