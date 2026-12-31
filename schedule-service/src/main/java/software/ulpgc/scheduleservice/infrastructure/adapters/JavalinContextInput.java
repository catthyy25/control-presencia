package software.ulpgc.scheduleservice.infrastructure.adapters;

import io.javalin.http.Context;
import software.ulpgc.scheduleservice.architecture.Operation;

public class JavalinContextInput implements Operation.Input {
    private final Context context;

    public JavalinContextInput(Context context) {
        this.context = context;
    }

    @Override
    public String get(String key) {
        return context.pathParamMap().containsKey(key) ? context.pathParam(key) : context.queryParam(key);
    }
}
