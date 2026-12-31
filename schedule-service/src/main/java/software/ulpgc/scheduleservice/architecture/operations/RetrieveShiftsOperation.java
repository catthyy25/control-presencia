package software.ulpgc.scheduleservice.architecture.operations;

import software.ulpgc.scheduleservice.architecture.Operation;
import software.ulpgc.scheduleservice.architecture.model.Shift;
import software.ulpgc.scheduleservice.architecture.model.Timetable;
import software.ulpgc.scheduleservice.architecture.ports.TimetableDeserializer;
import software.ulpgc.scheduleservice.architecture.ports.TimetableStore;

import java.time.LocalDate;
import java.util.stream.Collectors;

public class RetrieveShiftsOperation implements Operation {
    private final TimetableStore store;
    private final TimetableDeserializer deserializer;

    public RetrieveShiftsOperation(TimetableStore store, TimetableDeserializer deserializer) {
        this.store = store;
        this.deserializer = deserializer;
    }

    @Override
    public Output execute(Input input) {
        if (!store.exists(input.get("id"))) return new Response(404, "Timetable not found".getBytes());
        if (!isDate(input.get("date"))) return new Response(400, "Invalid date".getBytes());
        return new Response(200, shiftsIn(input).getBytes());
    }

    private String shiftsIn(Input input) {
        return timetableIn(input).shiftsOn(LocalDate.parse(input.get("date"))).stream()
                .map(this::textOf)
                .collect(Collectors.joining("\n"));
    }

    private Timetable timetableIn(Input input) {
        return deserializer.deserialize(store.load(input.get("id")));
    }

    private String textOf(Shift shift) {
        return shift.start() + "-" + shift.end();
    }

    private boolean isDate(String value) {
        try {
            LocalDate.parse(value);
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }
}
