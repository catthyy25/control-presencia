package software.ulpgc.scheduleservice.architecture.model.timetables;

import software.ulpgc.scheduleservice.architecture.model.Shift;
import software.ulpgc.scheduleservice.architecture.model.Timetable;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record RotatingTimetable(Map<LocalDate, Shift> shifts) implements Timetable {

    @Override
    public List<Shift> shiftsOn(LocalDate date) {
        return shifts.containsKey(date) ? List.of(shifts.get(date)) : List.of();
    }
}
