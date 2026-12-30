package software.ulpgc.scheduleservice.infrastructure.adapters.dtos;

import java.time.DayOfWeek;
import java.util.Set;

public record SplitTimetableDto(String morningStart, String morningEnd, String afternoonStart, String afternoonEnd, Set<DayOfWeek> days) {
}
