package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.scheduleservice.architecture.Operation;
import software.ulpgc.scheduleservice.architecture.operations.CreateTimetableOperation;
import software.ulpgc.scheduleservice.infrastructure.adapters.deserialization.JsonContinuousTimetableDeserializer;
import software.ulpgc.scheduleservice.infrastructure.adapters.deserialization.JsonSplitTimetableDeserializer;
import software.ulpgc.scheduleservice.infrastructure.adapters.deserialization.JsonTimetableDeserializer;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class InvalidDaysTest {
    private final Operation operation = new CreateTimetableOperation(
            new InMemoryTimetableStore(new HashMap<>()),
            new JsonTimetableDeserializer(Map.of(
                    "Continuous", new JsonContinuousTimetableDeserializer(),
                    "Split", new JsonSplitTimetableDeserializer())));

    @Test
    @DisplayName("Returns 400 when a continuous timetable has no days")
    void shouldRejectMissingDays() {
        assertThat(statusOf("""
                {"type": "Continuous", "start": "08:00", "end": "15:00"}
                """)).isEqualTo(400);
    }

    @Test
    @DisplayName("Returns 400 when a split timetable has a day that does not exist")
    void shouldRejectUnknownDay() {
        assertThat(statusOf("""
                {"type": "Split", "morningStart": "09:00", "morningEnd": "13:00",
                 "afternoonStart": "17:00", "afternoonEnd": "21:00", "days": ["MONDAI"]}
                """)).isEqualTo(400);
    }

    private int statusOf(String timetable) {
        return operation.execute(key -> timetable).status();
    }
}
