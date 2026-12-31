package software.ulpgc.scheduleservice.infrastructure.adapters.dtos;

import java.util.List;

public record ContinuousTimetableDto(String start, String end, List<String> days) {
}
