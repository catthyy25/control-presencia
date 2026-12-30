package software.ulpgc.scheduleservice.architecture.ports;

import software.ulpgc.scheduleservice.architecture.model.Timetable;

public interface TimetableStore {
    Timetable load(String id);
    boolean exists(String id);
}
