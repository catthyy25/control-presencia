package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.scheduleservice.architecture.model.Shift;
import software.ulpgc.scheduleservice.architecture.model.timetables.ContinuousTimetable;
import software.ulpgc.scheduleservice.architecture.ports.TimetableDeserializer;
import software.ulpgc.scheduleservice.infrastructure.adapters.deserialization.JsonContinuousTimetableDeserializer;

import java.time.DayOfWeek;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class JsonContinuousTimetableDeserializerTest {
    private static final String OFFICE = """
            {"start": "08:00", "end": "15:00", "days": ["MONDAY", "TUESDAY"]}
            """;
    private final TimetableDeserializer deserializer = new JsonContinuousTimetableDeserializer();

    @Test
    @DisplayName("Reads a continuous timetable from JSON")
    void shouldReadContinuousTimetable() {
        assertThat(deserializer.deserialize(OFFICE)).isEqualTo(new ContinuousTimetable(
                Shift.of("08:00", "15:00"), Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY)));
    }
}
