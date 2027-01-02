package software.ulpgc.authservice.architecture.operations;

import software.ulpgc.authservice.architecture.Operation;
import software.ulpgc.authservice.architecture.ports.SessionHandler;

public class LoginOperation implements Operation {
    private final SessionHandler sessionHandler;

    public LoginOperation(SessionHandler sessionHandler) {
        this.sessionHandler = sessionHandler;
    }

    @Override
    public Output execute(Input input) {
        if (input.get("username") == null || input.get("password") == null) return response(400, "Required fields are missing");
        return sessionHandler.checkUser(input.get("username"), input.get("password"))
                .map(userId -> response(200, userId))
                .orElseGet(() -> response(401, "Invalid credentials"));
    }

    private Output response(int status, String result) {
        return new Response(status, result.getBytes());
    }
}
