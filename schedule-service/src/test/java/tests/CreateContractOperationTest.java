package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.scheduleservice.architecture.Operation;
import software.ulpgc.scheduleservice.architecture.domain.ContractValidator;
import software.ulpgc.scheduleservice.architecture.operations.CreateContractOperation;
import software.ulpgc.scheduleservice.infrastructure.adapters.serialization.JsonContractSerializer;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class CreateContractOperationTest {
    private static final String EMPLOYEE = "11111111-1111-1111-1111-111111111111";
    private static final String ORGANIZATION = "22222222-2222-2222-2222-222222222222";
    private static final String TIMETABLE = "33333333-3333-3333-3333-333333333333";
    private static final String UNKNOWN = "44444444-4444-4444-4444-444444444444";
    private final Map<String, String> saved = new HashMap<>();
    private final Operation operation = new CreateContractOperation(
            saved::put, new InMemoryTimetableStore(Map.of(TIMETABLE, "{}")), new JsonContractSerializer(), new ContractValidator());

    @Test
    @DisplayName("Returns 201 and saves the contract with the returned id")
    void shouldCreateContract() {
        Operation.Output output = operation.execute(inputWith(TIMETABLE));
        assertThat(output.status()).isEqualTo(201);
        assertThat(saved).containsOnlyKeys(new String(output.result()));
        assertThat(saved.get(new String(output.result()))).contains(EMPLOYEE, ORGANIZATION, TIMETABLE, "2027-01-04", "2027-06-30");
    }

    @Test
    @DisplayName("Returns 404 and saves nothing if the timetable does not exist")
    void shouldRejectUnknownTimetable() {
        assertThat(operation.execute(inputWith(UNKNOWN)).status()).isEqualTo(404);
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
