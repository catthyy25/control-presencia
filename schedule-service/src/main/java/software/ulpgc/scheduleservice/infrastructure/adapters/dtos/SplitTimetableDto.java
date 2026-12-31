package software.ulpgc.scheduleservice.infrastructure.adapters.dtos;

import java.util.List;

public record SplitTimetableDto(String morningStart, String morningEnd, String afternoonStart, String afternoonEnd, List<String> days) {
}
