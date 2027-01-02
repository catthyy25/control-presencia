package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.userservice.architecture.Operation;
import software.ulpgc.userservice.architecture.operations.CreateOrganizationOperation;
import software.ulpgc.userservice.infrastructure.adapters.serialization.JsonOrganizationSerializer;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class CreateOrganizationOperationTest {
    private static final String OWNER = "11111111-1111-1111-1111-111111111111";
    private static final String UNKNOWN = "22222222-2222-2222-2222-222222222222";
    private final Map<String, String> saved = new HashMap<>();
    private final Operation operation = new CreateOrganizationOperation(
            new InMemoryOrganizationStore(saved), new InMemoryUserStore(Map.of(OWNER, "{}"), "other", "other@example.com"), new JsonOrganizationSerializer());

    @Test
    @DisplayName("Returns 201 and saves the organization with its owner")
    void shouldCreateOrganization() {
        Operation.Output output = create("Shop", OWNER);
        assertThat(output.status()).isEqualTo(201);
        assertThat(saved).containsOnlyKeys(new String(output.result()));
        assertThat(saved.get(new String(output.result()))).contains("Shop", OWNER);
    }

    @Test
    @DisplayName("Returns 400 and saves nothing if the name is empty")
    void shouldRejectEmptyName() {
        assertThat(create(" ", OWNER).status()).isEqualTo(400);
        assertThat(saved).isEmpty();
    }

    @Test
    @DisplayName("Returns 404 and saves nothing if the owner does not exist")
    void shouldRejectUnknownOwner() {
        assertThat(create("Shop", UNKNOWN).status()).isEqualTo(404);
        assertThat(saved).isEmpty();
    }

    private Operation.Output create(String name, String ownerId) {
        return operation.execute(Map.of("name", name, "ownerId", ownerId)::get);
    }
}
