package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.userservice.architecture.Operation;
import software.ulpgc.userservice.architecture.operations.CreateEmployeeOperation;
import software.ulpgc.userservice.infrastructure.adapters.serialization.JsonEmployeeSerializer;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class CreateEmployeeOperationTest {
    private static final String USER = "11111111-1111-1111-1111-111111111111";
    private static final String SHOP = "22222222-2222-2222-2222-222222222222";
    private static final String UNKNOWN = "33333333-3333-3333-3333-333333333333";
    private final Map<String, String> saved = new HashMap<>();
    private final Operation operation = new CreateEmployeeOperation(
            new InMemoryEmployeeStore(saved), new InMemoryUserStore(Map.of(USER, "{}"), "other", "other@example.com"),
            new InMemoryOrganizationStore(Map.of(SHOP, "{}")), new JsonEmployeeSerializer());

    @Test
    @DisplayName("Returns 201 and saves the employee with the user and the organization")
    void shouldCreateEmployee() {
        Operation.Output output = create(USER, SHOP, "Seller");
        assertThat(output.status()).isEqualTo(201);
        assertThat(saved).containsOnlyKeys(new String(output.result()));
        assertThat(saved.get(new String(output.result()))).contains(USER, SHOP, "Seller", "000000000");
    }

    @Test
    @DisplayName("Returns 400 and saves nothing if the role is empty")
    void shouldRejectEmptyRole() {
        assertThat(create(USER, SHOP, " ").status()).isEqualTo(400);
        assertThat(saved).isEmpty();
    }

    @Test
    @DisplayName("Returns 404 and saves nothing if the user or the organization does not exist")
    void shouldRejectUnknownUserOrOrganization() {
        assertThat(create(UNKNOWN, SHOP, "Seller").status()).isEqualTo(404);
        assertThat(create(USER, UNKNOWN, "Seller").status()).isEqualTo(404);
        assertThat(saved).isEmpty();
    }

    @Test
    @DisplayName("Returns 409 if the user is already an employee of the organization")
    void shouldRejectRepeatedEmployee() {
        create(USER, SHOP, "Seller");
        assertThat(create(USER, SHOP, "Seller").status()).isEqualTo(409);
        assertThat(saved).hasSize(1);
    }

    private Operation.Output create(String userId, String organizationId, String role) {
        return operation.execute(Map.of("userId", userId, "organizationId", organizationId, "role", role, "phone", "000000000")::get);
    }
}
