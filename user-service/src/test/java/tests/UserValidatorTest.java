package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.userservice.architecture.domain.UserValidator;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class UserValidatorTest {
    private static final Map<String, String> VALID = Map.of(
            "name", "Test User", "email", "user@example.com", "username", "test_user", "password", "fake-password");
    private final UserValidator validator = new UserValidator();

    @Test
    @DisplayName("Valid data has no error")
    void shouldAcceptValidData() {
        assertThat(validator.errorIn(VALID::get)).isEmpty();
    }

    @Test
    @DisplayName("Empty or missing name and password are rejected")
    void shouldRejectMissingFields() {
        assertThat(errorWith("name", " ")).contains("Required fields are missing");
        assertThat(errorWith("password", null)).contains("Required fields are missing");
    }

    @Test
    @DisplayName("A username has 3 to 20 letters, digits or underscores")
    void shouldRejectInvalidUsername() {
        assertThat(errorWith("username", "ab")).contains("Invalid username");
        assertThat(errorWith("username", "test user")).contains("Invalid username");
        assertThat(errorWith("username", null)).contains("Invalid username");
    }

    @Test
    @DisplayName("An email needs an at sign and a domain")
    void shouldRejectInvalidEmail() {
        assertThat(errorWith("email", "user.example.com")).contains("Invalid email");
        assertThat(errorWith("email", "user@example")).contains("Invalid email");
    }

    private Optional<String> errorWith(String key, String value) {
        Map<String, String> data = new HashMap<>(VALID);
        data.put(key, value);
        return validator.errorIn(data::get);
    }
}
