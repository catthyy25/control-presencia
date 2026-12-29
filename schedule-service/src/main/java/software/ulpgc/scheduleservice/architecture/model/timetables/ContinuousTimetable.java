package software.ulpgc.scheduleservice.architecture.model.timetables;

import software.ulpgc.scheduleservice.architecture.model.Shift;
import software.ulpgc.scheduleservice.architecture.model.Timetable;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public record ContinuousTimetable(Shift shift, Set<DayOfWeek> days) implements Timetable {

    @Override
    public List<Shift> shiftsOn(LocalDate date) {
        return days.contains(date.getDayOfWeek()) ? List.of(shift) : List.of();
    }
}
