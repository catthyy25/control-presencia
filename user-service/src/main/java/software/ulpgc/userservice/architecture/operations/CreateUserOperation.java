package software.ulpgc.userservice.architecture.operations;

import software.ulpgc.userservice.architecture.Operation;
import software.ulpgc.userservice.architecture.domain.UserValidator;
import software.ulpgc.userservice.architecture.model.User;
import software.ulpgc.userservice.architecture.ports.PasswordHasher;
import software.ulpgc.userservice.architecture.ports.UserSerializer;
import software.ulpgc.userservice.architecture.ports.UserStore;

import java.util.Optional;
import java.util.UUID;

public class CreateUserOperation implements Operation {
    private final UserStore store;
    private final UserSerializer serializer;
    private final PasswordHasher hasher;
    private final UserValidator validator;

    public CreateUserOperation(UserStore store, UserSerializer serializer, PasswordHasher hasher, UserValidator validator) {
        this.store = store;
        this.serializer = serializer;
        this.hasher = hasher;
        this.validator = validator;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> error = validator.errorIn(input);
        return error.isPresent() ? new Response(400, error.get().getBytes()) : createFrom(input);
    }

    private Output createFrom(Input input) {
        if (store.existsUsername(input.get("username"))) return new Response(409, "Username already exists".getBytes());
        if (store.existsEmail(input.get("email"))) return new Response(409, "Email already exists".getBytes());
        return save(userFrom(input));
    }

    private Output save(User user) {
        store.save(user.id().toString(), serializer.serialize(user));
        return new Response(201, user.id().toString().getBytes());
    }

    private User userFrom(Input input) {
        return new User(UUID.randomUUID(), input.get("name"), input.get("email"),
                input.get("username"), hasher.hash(input.get("password")));
    }
}
