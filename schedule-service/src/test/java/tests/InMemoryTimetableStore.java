package tests;

import software.ulpgc.scheduleservice.architecture.model.Timetable;
import software.ulpgc.scheduleservice.architecture.ports.TimetableStore;

import java.util.Map;

public record InMemoryTimetableStore(Map<String, Timetable> timetables) implements TimetableStore {
    @Override
    public void save(String id, Timetable timetable) {
        timetables.put(id, timetable);
    }

    @Override
    public Timetable load(String id) {
        return timetables.get(id);
    }

    @Override
    public boolean exists(String id) {
        return timetables.containsKey(id);
    }
}
