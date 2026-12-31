package software.ulpgc.scheduleservice.architecture.ports;

public interface TimetableStore {
    void save(String id, String timetable);
    String load(String id);
    boolean exists(String id);
}
