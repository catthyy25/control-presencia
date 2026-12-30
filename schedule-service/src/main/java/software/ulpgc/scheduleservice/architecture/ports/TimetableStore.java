package software.ulpgc.scheduleservice.architecture.ports;

import software.ulpgc.scheduleservice.architecture.model.Timetable;

public interface TimetableStore {
    void save(String id, Timetable timetable);
    Timetable load(String id);
    boolean exists(String id);
}
