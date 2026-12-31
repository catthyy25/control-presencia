package software.ulpgc.scheduleservice.infrastructure.adapters.dtos;

import java.util.List;

public record OnCallTimetableDto(String start, String end, List<String> dates) {
}
