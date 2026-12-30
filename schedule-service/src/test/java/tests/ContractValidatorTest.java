package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.scheduleservice.architecture.domain.ContractValidator;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class ContractValidatorTest {
    private static final Map<String, String> VALID = Map.of(
            "employeeId", "11111111-1111-1111-1111-111111111111",
            "organizationId", "22222222-2222-2222-2222-222222222222",
            "start", "2027-01-04",
            "end", "2027-06-30",
            "timetableId", "office");
    private final ContractValidator validator = new ContractValidator();

    @Test
    @DisplayName("Valid data has no error")
    void shouldAcceptValidData() {
        assertThat(validator.errorIn(VALID::get)).isEmpty();
    }

    @Test
    @DisplayName("Empty or missing fields are rejected")
    void shouldRejectMissingFields() {
        assertThat(validator.errorIn(with("start", " ")::get)).contains("Required fields are missing");
        assertThat(validator.errorIn(key -> null)).contains("Required fields are missing");
    }

    @Test
    @DisplayName("A malformed id is rejected")
    void shouldRejectInvalidId() {
        assertThat(validator.errorIn(with("employeeId", "ana")::get)).contains("Invalid id");
        assertThat(validator.errorIn(with("organizationId", "shop")::get)).contains("Invalid id");
    }

    @Test
    @DisplayName("A date that does not exist is rejected")
    void shouldRejectInvalidDate() {
        assertThat(validator.errorIn(with("start", "04/01/2027")::get)).contains("Invalid date");
        assertThat(validator.errorIn(with("end", "2027-02-30")::get)).contains("Invalid date");
    }

    @Test
    @DisplayName("The end date cannot be before the start date")
    void shouldRejectEndBeforeStart() {
        assertThat(validator.errorIn(with("end", "2027-01-03")::get)).contains("End date is before start date");
        assertThat(validator.errorIn(with("end", "2027-01-04")::get)).isEmpty();
    }

    private static Map<String, String> with(String key, String value) {
        Map<String, String> data = new HashMap<>(VALID);
        data.put(key, value);
        return data;
    }
}
