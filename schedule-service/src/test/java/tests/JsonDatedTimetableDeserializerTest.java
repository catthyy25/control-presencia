package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.scheduleservice.architecture.model.Shift;
import software.ulpgc.scheduleservice.architecture.model.timetables.OnCallTimetable;
import software.ulpgc.scheduleservice.architecture.model.timetables.RotatingTimetable;
import software.ulpgc.scheduleservice.architecture.ports.TimetableDeserializer;
import software.ulpgc.scheduleservice.infrastructure.adapters.deserialization.JsonOnCallTimetableDeserializer;
import software.ulpgc.scheduleservice.infrastructure.adapters.deserialization.JsonRotatingTimetableDeserializer;
import software.ulpgc.scheduleservice.infrastructure.adapters.deserialization.JsonTimetableDeserializer;

import java.time.LocalDate;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class JsonDatedTimetableDeserializerTest {
    private static final LocalDate MONDAY = LocalDate.of(2027, 1, 4);
    private static final LocalDate TUESDAY = LocalDate.of(2027, 1, 5);
    private static final String ON_CALL = """
            {"type": "OnCall", "start": "20:00", "end": "08:00", "dates": ["2027-01-04", "2027-01-05"]}
            """;
    private static final String ROTATING = """
            {"type": "Rotating", "shifts": [
                {"date": "2027-01-04", "start": "07:00", "end": "15:00"},
                {"date": "2027-01-05", "start": "15:00", "end": "23:00"}]}
            """;
    private final TimetableDeserializer deserializer = new JsonTimetableDeserializer(Map.of(
            "OnCall", new JsonOnCallTimetableDeserializer(),
            "Rotating", new JsonRotatingTimetableDeserializer()));

    @Test
    @DisplayName("Reads an on-call timetable with its dates")
    void shouldReadOnCallTimetable() {
        assertThat(deserializer.deserialize(ON_CALL)).isEqualTo(
                new OnCallTimetable(Shift.of("20:00", "08:00"), Set.of(MONDAY, TUESDAY)));
    }

    @Test
    @DisplayName("Reads a rotating timetable with one shift per date")
    void shouldReadRotatingTimetable() {
        assertThat(deserializer.deserialize(ROTATING)).isEqualTo(new RotatingTimetable(Map.of(
                MONDAY, Shift.of("07:00", "15:00"), TUESDAY, Shift.of("15:00", "23:00"))));
    }
}
