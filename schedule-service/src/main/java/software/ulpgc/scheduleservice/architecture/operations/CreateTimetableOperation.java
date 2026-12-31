package software.ulpgc.scheduleservice.architecture.operations;

import software.ulpgc.scheduleservice.architecture.Operation;
import software.ulpgc.scheduleservice.architecture.ports.TimetableDeserializer;
import software.ulpgc.scheduleservice.architecture.ports.TimetableStore;

import java.util.UUID;

public class CreateTimetableOperation implements Operation {
    private final TimetableStore store;
    private final TimetableDeserializer deserializer;

    public CreateTimetableOperation(TimetableStore store, TimetableDeserializer deserializer) {
        this.store = store;
        this.deserializer = deserializer;
    }

    @Override
    public Output execute(Input input) {
        try {
            return create(UUID.randomUUID().toString(), validTimetableIn(input));
        } catch (IllegalArgumentException e) {
            return new Response(400, e.getMessage().getBytes());
        }
    }

    private Output create(String id, String timetable) {
        store.save(id, timetable);
        return new Response(201, id.getBytes());
    }

    private String validTimetableIn(Input input) {
        deserializer.deserialize(input.get("timetable"));
        return input.get("timetable");
    }
}
