package software.ulpgc.userservice.infrastructure.adapters.serialization;

import com.google.gson.Gson;
import software.ulpgc.userservice.architecture.model.User;
import software.ulpgc.userservice.architecture.ports.UserSerializer;

public class JsonUserSerializer implements UserSerializer {
    @Override
    public String serialize(User user) {
        return new Gson().toJson(user);
    }
}
