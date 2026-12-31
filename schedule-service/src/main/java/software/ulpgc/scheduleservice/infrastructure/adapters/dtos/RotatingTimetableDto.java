package software.ulpgc.scheduleservice.infrastructure.adapters.dtos;

import java.util.List;

public record RotatingTimetableDto(List<DatedShiftDto> shifts) {
}
