package software.ulpgc.scheduleservice.architecture.domain;

import software.ulpgc.scheduleservice.architecture.Operation;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

public class ContractValidator {
    public Optional<String> errorIn(Operation.Input input) {
        if (hasMissingFields(input)) return Optional.of("Required fields are missing");
        if (!isId(input.get("employeeId")) || !isId(input.get("organizationId"))) return Optional.of("Invalid id");
        if (!isDate(input.get("start")) || !isDate(input.get("end"))) return Optional.of("Invalid date");
        if (endsBeforeStart(input)) return Optional.of("End date is before start date");
        return Optional.empty();
    }

    private boolean hasMissingFields(Operation.Input input) {
        return Stream.of("employeeId", "organizationId", "start", "end", "timetableId")
                .map(input::get)
                .anyMatch(value -> value == null || value.isBlank());
    }

    private boolean isId(String value) {
        try {
            UUID.fromString(value);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private boolean isDate(String value) {
        try {
            LocalDate.parse(value);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private boolean endsBeforeStart(Operation.Input input) {
        return LocalDate.parse(input.get("end")).isBefore(LocalDate.parse(input.get("start")));
    }
}
