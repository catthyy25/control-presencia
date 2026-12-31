package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.scheduleservice.architecture.Operation;
import software.ulpgc.scheduleservice.architecture.operations.CreateTimetableOperation;
import software.ulpgc.scheduleservice.infrastructure.adapters.deserialization.JsonRotatingTimetableDeserializer;
import software.ulpgc.scheduleservice.infrastructure.adapters.deserialization.JsonTimetableDeserializer;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class InvalidTimetableTest {
    private final Operation operation = new CreateTimetableOperation(
            new InMemoryTimetableStore(new HashMap<>()),
            new JsonTimetableDeserializer(Map.of("Rotating", new JsonRotatingTimetableDeserializer())));

    @Test
    @DisplayName("Returns 400 when the JSON is malformed")
    void shouldRejectMalformedJson() {
        assertThat(statusOf("{\"type\": ")).isEqualTo(400);
    }

    @Test
    @DisplayName("Returns 400 when the type does not exist")
    void shouldRejectUnknownType() {
        assertThat(statusOf("{\"type\": \"Holidays\"}")).isEqualTo(400);
    }

    @Test
    @DisplayName("Returns 400 when a rotating timetable repeats a date")
    void shouldRejectRepeatedDate() {
        assertThat(statusOf("""
                {"type": "Rotating", "shifts": [
                    {"date": "2027-01-04", "start": "07:00", "end": "15:00"},
                    {"date": "2027-01-04", "start": "15:00", "end": "23:00"}]}
                """)).isEqualTo(400);
    }

    private int statusOf(String timetable) {
        return operation.execute(key -> timetable).status();
    }
}
