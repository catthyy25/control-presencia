package software.ulpgc.userservice.architecture.ports;

public interface PasswordHasher {
    String hash(String password);
}
