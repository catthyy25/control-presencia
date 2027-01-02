package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.userservice.architecture.Operation;
import software.ulpgc.userservice.architecture.domain.UserValidator;
import software.ulpgc.userservice.architecture.model.User;
import software.ulpgc.userservice.architecture.operations.CreateUserOperation;
import software.ulpgc.userservice.infrastructure.adapters.security.Sha256PasswordHasher;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class CreateUserOperationTest {
    private static final Map<String, String> DATA = Map.of(
            "name", "Test User", "email", "user@example.com", "username", "test_user", "password", "fake-password");
    private final Map<String, String> saved = new HashMap<>();

    @Test
    @DisplayName("Returns 201 and saves the user with the returned id")
    void shouldCreateUser() {
        Operation.Output output = create("other", "other@example.com", DATA);
        assertThat(output.status()).isEqualTo(201);
        assertThat(saved).containsOnlyKeys(new String(output.result()));
        assertThat(saved.get(new String(output.result()))).contains("Test User", "user@example.com", "test_user");
    }

    @Test
    @DisplayName("The password is saved hashed")
    void shouldHashPassword() {
        create("other", "other@example.com", DATA);
        assertThat(saved.values()).singleElement().asString()
                .contains(new Sha256PasswordHasher().hash("fake-password"))
                .doesNotContain("fake-password");
    }

    @Test
    @DisplayName("Returns 409 and saves nothing if the username is taken")
    void shouldRejectTakenUsername() {
        Operation.Output output = create("test_user", "other@example.com", DATA);
        assertThat(output.status()).isEqualTo(409);
        assertThat(output.result()).asString().isEqualTo("Username already exists");
        assertThat(saved).isEmpty();
    }

    @Test
    @DisplayName("Returns 409 and saves nothing if the email is taken")
    void shouldRejectTakenEmail() {
        Operation.Output output = create("other", "user@example.com", DATA);
        assertThat(output.status()).isEqualTo(409);
        assertThat(output.result()).asString().isEqualTo("Email already exists");
        assertThat(saved).isEmpty();
    }

    @Test
    @DisplayName("Returns 400 and saves nothing if the data is invalid")
    void shouldRejectInvalidData() {
        assertThat(create("other", "other@example.com", Map.of()).status()).isEqualTo(400);
        assertThat(saved).isEmpty();
    }

    private Operation.Output create(String takenUsername, String takenEmail, Map<String, String> data) {
        return new CreateUserOperation(new InMemoryUserStore(saved, takenUsername, takenEmail),
                User::toString, new Sha256PasswordHasher(), new UserValidator()).execute(data::get);
    }
}
