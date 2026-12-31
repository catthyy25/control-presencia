package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.scheduleservice.architecture.Operation;
import software.ulpgc.scheduleservice.architecture.model.Shift;
import software.ulpgc.scheduleservice.architecture.model.Timetable;
import software.ulpgc.scheduleservice.architecture.model.timetables.SplitTimetable;
import software.ulpgc.scheduleservice.architecture.operations.RetrieveShiftsOperation;

import java.time.DayOfWeek;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class RetrieveShiftsOperationTest {
    private static final Timetable SHOP = new SplitTimetable(
            Shift.of("09:00", "13:00"), Shift.of("17:00", "21:00"), Set.of(DayOfWeek.MONDAY));
    private final Operation operation = new RetrieveShiftsOperation(
            new InMemoryTimetableStore(Map.of("shop", "{}")), data -> SHOP);

    @Test
    @DisplayName("Returns 200 and the shifts of a working day")
    void shouldRetrieveShifts() {
        Operation.Output output = retrieve("shop", "2027-01-04");
        assertThat(output.status()).isEqualTo(200);
        assertThat(new String(output.result())).isEqualTo("09:00-13:00\n17:00-21:00");
    }

    @Test
    @DisplayName("Returns 200 and no shifts on a day off")
    void shouldRetrieveNoShiftsOnDayOff() {
        Operation.Output output = retrieve("shop", "2027-01-05");
        assertThat(output.status()).isEqualTo(200);
        assertThat(output.result()).isEmpty();
    }

    @Test
    @DisplayName("Returns 404 when the timetable does not exist")
    void shouldRejectUnknownTimetable() {
        assertThat(retrieve("unknown", "2027-01-04").status()).isEqualTo(404);
    }

    @Test
    @DisplayName("Returns 400 when the date is invalid or missing")
    void shouldRejectInvalidDate() {
        assertThat(retrieve("shop", "04/01/2027").status()).isEqualTo(400);
        assertThat(retrieve("shop", null).status()).isEqualTo(400);
    }

    private Operation.Output retrieve(String id, String date) {
        return operation.execute(key -> key.equals("id") ? id : date);
    }
}
