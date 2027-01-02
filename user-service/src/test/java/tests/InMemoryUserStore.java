package tests;

import software.ulpgc.userservice.architecture.ports.UserStore;

import java.util.Map;

public record InMemoryUserStore(Map<String, String> users, String takenUsername, String takenEmail) implements UserStore {
    @Override
    public void save(String id, String user) {
        users.put(id, user);
    }

    @Override
    public boolean exists(String id) {
        return users.containsKey(id);
    }

    @Override
    public boolean existsUsername(String username) {
        return username.equals(takenUsername);
    }

    @Override
    public boolean existsEmail(String email) {
        return email.equals(takenEmail);
    }
}
