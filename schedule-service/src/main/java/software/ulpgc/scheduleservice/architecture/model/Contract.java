package software.ulpgc.scheduleservice.architecture.model;

import java.time.LocalDate;
import java.util.UUID;

public record Contract(UUID id, UUID employeeId, UUID organizationId, LocalDate start, LocalDate end, UUID timetableId) {
    public boolean covers(LocalDate date) {
        return !date.isBefore(start) && !date.isAfter(end);
    }
}
