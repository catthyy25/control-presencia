package software.ulpgc.userservice.architecture.ports;

public interface UserStore {
    void save(String id, String user);
    boolean existsUsername(String username);
    boolean existsEmail(String email);
}
