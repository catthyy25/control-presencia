package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.scheduleservice.architecture.Operation;
import software.ulpgc.scheduleservice.architecture.model.Shift;
import software.ulpgc.scheduleservice.architecture.model.Timetable;
import software.ulpgc.scheduleservice.architecture.model.timetables.ContinuousTimetable;
import software.ulpgc.scheduleservice.architecture.operations.CreateTimetableOperation;
import software.ulpgc.scheduleservice.architecture.ports.TimetableStore;

import java.time.DayOfWeek;
import java.util.HashMap;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class CreateTimetableOperationTest {
    private static final Timetable OFFICE =
            new ContinuousTimetable(Shift.of("08:00", "15:00"), Set.of(DayOfWeek.MONDAY));
    private final TimetableStore store = new InMemoryTimetableStore(new HashMap<>());
    private final Operation operation = new CreateTimetableOperation(store, data -> OFFICE);

    @Test
    @DisplayName("Returns 201 and saves the timetable with the returned id")
    void shouldCreateTimetable() {
        Operation.Output output = operation.execute(key -> "office");
        assertThat(output.status()).isEqualTo(201);
        assertThat(store.load(new String(output.result()))).isEqualTo("office");
    }
}
