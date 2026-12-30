package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.scheduleservice.architecture.model.Shift;
import software.ulpgc.scheduleservice.architecture.model.timetables.ContinuousTimetable;
import software.ulpgc.scheduleservice.architecture.model.timetables.SplitTimetable;
import software.ulpgc.scheduleservice.architecture.ports.TimetableDeserializer;
import software.ulpgc.scheduleservice.infrastructure.adapters.deserialization.JsonContinuousTimetableDeserializer;
import software.ulpgc.scheduleservice.infrastructure.adapters.deserialization.JsonSplitTimetableDeserializer;
import software.ulpgc.scheduleservice.infrastructure.adapters.deserialization.JsonTimetableDeserializer;

import java.time.DayOfWeek;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class JsonTimetableDeserializerTest {
    private static final String OFFICE = """
            {"type": "Continuous", "start": "08:00", "end": "15:00", "days": ["MONDAY"]}
            """;
    private static final String SHOP = """
            {"type": "Split", "morningStart": "09:00", "morningEnd": "13:00",
             "afternoonStart": "17:00", "afternoonEnd": "21:00", "days": ["MONDAY"]}
            """;
    private final TimetableDeserializer deserializer = new JsonTimetableDeserializer(Map.of(
            "Continuous", new JsonContinuousTimetableDeserializer(),
            "Split", new JsonSplitTimetableDeserializer()));

    @Test
    @DisplayName("Reads a continuous timetable when the type is Continuous")
    void shouldReadContinuousTimetable() {
        assertThat(deserializer.deserialize(OFFICE)).isEqualTo(
                new ContinuousTimetable(Shift.of("08:00", "15:00"), Set.of(DayOfWeek.MONDAY)));
    }

    @Test
    @DisplayName("Reads a split timetable when the type is Split")
    void shouldReadSplitTimetable() {
        assertThat(deserializer.deserialize(SHOP)).isEqualTo(new SplitTimetable(
                Shift.of("09:00", "13:00"), Shift.of("17:00", "21:00"), Set.of(DayOfWeek.MONDAY)));
    }
}
