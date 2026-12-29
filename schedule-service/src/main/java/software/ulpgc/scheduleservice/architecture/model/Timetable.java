package software.ulpgc.scheduleservice.architecture.model;

import java.time.LocalDate;
import java.util.List;

public interface Timetable {
    List<Shift> shiftsOn(LocalDate date);
}
