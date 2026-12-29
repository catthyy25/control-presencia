package software.ulpgc.scheduleservice.architecture.model.timetables;

import software.ulpgc.scheduleservice.architecture.model.Shift;
import software.ulpgc.scheduleservice.architecture.model.Timetable;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public record OnCallTimetable(Shift shift, Set<LocalDate> dates) implements Timetable {

    @Override
    public List<Shift> shiftsOn(LocalDate date) {
        return dates.contains(date) ? List.of(shift) : List.of();
    }
}
