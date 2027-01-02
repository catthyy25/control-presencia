package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.authservice.architecture.Operation;
import software.ulpgc.authservice.architecture.operations.LoginOperation;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class LoginOperationTest {
    private static final String USER_ID = "11111111-1111-1111-1111-111111111111";
    private final Operation operation = new LoginOperation((username, password) ->
            Optional.of(USER_ID).filter(id -> username.equals("ana_shop") && password.equals("test-password")));

    @Test
    @DisplayName("Returns 200 and the user id if the credentials are valid")
    void shouldLogin() {
        assertThat(login("ana_shop", "test-password").status()).isEqualTo(200);
        assertThat(login("ana_shop", "test-password").result()).isEqualTo(USER_ID.getBytes());
    }

    @Test
    @DisplayName("Returns 401 if the password is wrong")
    void shouldRejectWrongPassword() {
        assertThat(login("ana_shop", "wrong-password").status()).isEqualTo(401);
    }

    @Test
    @DisplayName("Returns the same error for an unknown user and a wrong password")
    void shouldRejectUnknownUser() {
        assertThat(login("unknown", "test-password").status()).isEqualTo(401);
        assertThat(login("unknown", "test-password").result()).isEqualTo(login("ana_shop", "wrong-password").result());
    }

    @Test
    @DisplayName("Returns 400 if the username or the password is missing")
    void shouldRejectMissingFields() {
        assertThat(login(null, "test-password").status()).isEqualTo(400);
        assertThat(login("ana_shop", null).status()).isEqualTo(400);
    }

    private Operation.Output login(String username, String password) {
        Map<String, String> body = new HashMap<>();
        body.put("username", username);
        body.put("password", password);
        return operation.execute(body::get);
    }
}
