package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.scheduleservice.architecture.model.Contract;
import software.ulpgc.scheduleservice.architecture.model.Shift;
import software.ulpgc.scheduleservice.architecture.model.Timetable;
import software.ulpgc.scheduleservice.architecture.model.timetables.OnCallTimetable;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class ContractTest {
    private static final LocalDate START = LocalDate.of(2027, 1, 4);
    private static final LocalDate END = LocalDate.of(2027, 6, 30);
    private static final Timetable TIMETABLE = new OnCallTimetable(Shift.of("08:00", "08:00"), Set.of(START));
    private final Contract contract = new Contract(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), START, END, TIMETABLE);

    @Test
    @DisplayName("A contract covers its period, including the first and last days")
    void shouldCoverItsPeriod() {
        assertThat(contract.covers(START)).isTrue();
        assertThat(contract.covers(START.plusMonths(1))).isTrue();
        assertThat(contract.covers(END)).isTrue();
    }

    @Test
    @DisplayName("A contract does not cover dates outside its period")
    void shouldNotCoverOtherDates() {
        assertThat(contract.covers(START.minusDays(1))).isFalse();
        assertThat(contract.covers(END.plusDays(1))).isFalse();
    }
}
