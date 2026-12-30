package software.ulpgc.scheduleservice.architecture;

public interface Operation {
    Output execute(Input input);

    interface Input {
        String get(String key);
    }

    interface Output {
        int status();
        byte[] result();
    }
}
