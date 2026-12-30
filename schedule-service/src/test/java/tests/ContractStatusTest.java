package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.scheduleservice.architecture.model.Contract;
import software.ulpgc.scheduleservice.architecture.model.ContractState;
import software.ulpgc.scheduleservice.architecture.model.ContractStatus;
import software.ulpgc.scheduleservice.architecture.model.Shift;
import software.ulpgc.scheduleservice.architecture.model.timetables.OnCallTimetable;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class ContractStatusTest {
    private static final LocalDate DATE = LocalDate.of(2027, 1, 4);
    private final Contract contract = new Contract(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
            DATE, DATE.plusMonths(6), new OnCallTimetable(Shift.of("08:00", "08:00"), Set.of(DATE)));

    @Test
    @DisplayName("An active contract is active")
    void shouldBeActive() {
        assertThat(new ContractStatus(contract, DATE, ContractState.Active).isActive()).isTrue();
    }

    @Test
    @DisplayName("A suspended or finished contract is not active")
    void shouldNotBeActive() {
        assertThat(new ContractStatus(contract, DATE, ContractState.Suspended).isActive()).isFalse();
        assertThat(new ContractStatus(contract, DATE, ContractState.Finished).isActive()).isFalse();
    }
}
