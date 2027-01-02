package software.ulpgc.userservice.architecture.ports;

import software.ulpgc.userservice.architecture.model.User;

public interface UserSerializer {
    String serialize(User user);
}
