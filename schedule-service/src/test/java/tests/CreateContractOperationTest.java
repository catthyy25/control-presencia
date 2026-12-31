package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.scheduleservice.architecture.Operation;
import software.ulpgc.scheduleservice.architecture.domain.ContractValidator;
import software.ulpgc.scheduleservice.architecture.model.Contract;
import software.ulpgc.scheduleservice.architecture.model.Shift;
import software.ulpgc.scheduleservice.architecture.model.Timetable;
import software.ulpgc.scheduleservice.architecture.model.timetables.OnCallTimetable;
import software.ulpgc.scheduleservice.architecture.operations.CreateContractOperation;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class CreateContractOperationTest {
    private static final String EMPLOYEE = "11111111-1111-1111-1111-111111111111";
    private static final String ORGANIZATION = "22222222-2222-2222-2222-222222222222";
    private static final Timetable TIMETABLE =
            new OnCallTimetable(Shift.of("08:00", "08:00"), Set.of(LocalDate.of(2027, 1, 9)));
    private final List<Contract> saved = new ArrayList<>();
    private final Operation operation =
            new CreateContractOperation(saved::add, new InMemoryTimetableStore(Map.of("office", "{}")), data -> TIMETABLE, new ContractValidator());

    @Test
    @DisplayName("Returns 201 and saves the contract")
    void shouldCreateContract() {
        Operation.Output output = operation.execute(inputWith("office"));
        assertThat(output.status()).isEqualTo(201);
        assertThat(saved).hasSize(1);
        assertThat(saved.getFirst().employeeId()).hasToString(EMPLOYEE);
        assertThat(saved.getFirst().timetable()).isEqualTo(TIMETABLE);
        assertThat(saved.getFirst().id()).hasToString(new String(output.result()));
    }

    @Test
    @DisplayName("Returns 404 and saves nothing if the timetable does not exist")
    void shouldRejectUnknownTimetable() {
        assertThat(operation.execute(inputWith("unknown")).status()).isEqualTo(404);
        assertThat(saved).isEmpty();
    }

    @Test
    @DisplayName("Returns 400 and saves nothing if the data is invalid")
    void shouldRejectInvalidData() {
        assertThat(operation.execute(key -> null).status()).isEqualTo(400);
        assertThat(saved).isEmpty();
    }

    private static Operation.Input inputWith(String timetableId) {
        return Map.of(
                "employeeId", EMPLOYEE,
                "organizationId", ORGANIZATION,
                "start", "2027-01-04",
                "end", "2027-06-30",
                "timetableId", timetableId)::get;
    }
}
