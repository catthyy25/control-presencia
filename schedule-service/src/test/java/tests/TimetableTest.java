package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.scheduleservice.architecture.model.Shift;
import software.ulpgc.scheduleservice.architecture.model.Timetable;
import software.ulpgc.scheduleservice.architecture.model.timetables.ContinuousTimetable;
import software.ulpgc.scheduleservice.architecture.model.timetables.OnCallTimetable;
import software.ulpgc.scheduleservice.architecture.model.timetables.SplitTimetable;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class TimetableTest {
    private static final LocalDate MONDAY = LocalDate.of(2027, 1, 4);
    private static final LocalDate SATURDAY = LocalDate.of(2027, 1, 9);
    private static final Set<DayOfWeek> WEEKDAYS = EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY);

    @Test
    @DisplayName("A continuous timetable has one shift on its days")
    void shouldHaveOneShift() {
        Timetable office = new ContinuousTimetable(Shift.of("08:00", "15:00"), WEEKDAYS);
        assertThat(office.shiftsOn(MONDAY)).containsExactly(Shift.of("08:00", "15:00"));
        assertThat(office.shiftsOn(SATURDAY)).isEmpty();
    }

    @Test
    @DisplayName("A split timetable has a morning and an afternoon shift")
    void shouldHaveTwoShifts() {
        Timetable shop = new SplitTimetable(Shift.of("09:00", "13:00"), Shift.of("17:00", "21:00"), WEEKDAYS);
        assertThat(shop.shiftsOn(MONDAY)).containsExactly(Shift.of("09:00", "13:00"), Shift.of("17:00", "21:00"));
        assertThat(shop.shiftsOn(SATURDAY)).isEmpty();
    }

    @Test
    @DisplayName("An on-call timetable has a shift only on its dates")
    void shouldWorkOnAssignedDates() {
        Timetable onCall = new OnCallTimetable(Shift.of("08:00", "08:00"), Set.of(SATURDAY));
        assertThat(onCall.shiftsOn(SATURDAY)).containsExactly(Shift.of("08:00", "08:00"));
        assertThat(onCall.shiftsOn(MONDAY)).isEmpty();
    }
}
