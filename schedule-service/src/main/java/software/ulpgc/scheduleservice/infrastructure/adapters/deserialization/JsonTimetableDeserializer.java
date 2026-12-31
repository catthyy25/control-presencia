package software.ulpgc.scheduleservice.infrastructure.adapters.deserialization;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import software.ulpgc.scheduleservice.architecture.model.Timetable;
import software.ulpgc.scheduleservice.architecture.ports.TimetableDeserializer;

import java.util.Map;

public class JsonTimetableDeserializer implements TimetableDeserializer {
    private final Map<String, TimetableDeserializer> deserializers;

    public JsonTimetableDeserializer(Map<String, TimetableDeserializer> deserializers) {
        this.deserializers = deserializers;
    }

    @Override
    public Timetable deserialize(String data) {
        try {
            return deserializers.get(typeOf(data)).deserialize(data);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Invalid timetable", e);
        }
    }

    private String typeOf(String data) {
        return new Gson().fromJson(data, JsonObject.class).get("type").getAsString();
    }
}
