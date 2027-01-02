package software.ulpgc.authservice.architecture.ports;

import java.util.Optional;

public interface SessionHandler {
    Optional<String> checkUser(String username, String password);
}
