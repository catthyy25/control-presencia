package software.ulpgc.scheduleservice.infrastructure.adapters.dtos;

import java.time.DayOfWeek;
import java.util.Set;

public record ContinuousTimetableDto(String start, String end, Set<DayOfWeek> days) {
}
