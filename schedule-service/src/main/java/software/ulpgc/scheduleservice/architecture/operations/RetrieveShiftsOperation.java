package software.ulpgc.scheduleservice.architecture.operations;

import software.ulpgc.scheduleservice.architecture.Operation;
import software.ulpgc.scheduleservice.architecture.model.Shift;
import software.ulpgc.scheduleservice.architecture.ports.TimetableStore;

import java.time.LocalDate;
import java.util.stream.Collectors;

public class RetrieveShiftsOperation implements Operation {
    private final TimetableStore store;

    public RetrieveShiftsOperation(TimetableStore store) {
        this.store = store;
    }

    @Override
    public Output execute(Input input) {
        if (!store.exists(input.get("id"))) return new Response(404, "Timetable not found".getBytes());
        if (!isDate(input.get("date"))) return new Response(400, "Invalid date".getBytes());
        return new Response(200, shiftsIn(input).getBytes());
    }

    private String shiftsIn(Input input) {
        return store.load(input.get("id")).shiftsOn(LocalDate.parse(input.get("date"))).stream()
                .map(this::textOf)
                .collect(Collectors.joining("\n"));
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
