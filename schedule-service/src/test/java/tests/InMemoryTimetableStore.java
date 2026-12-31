package tests;

import software.ulpgc.scheduleservice.architecture.ports.TimetableStore;

import java.util.Map;

public record InMemoryTimetableStore(Map<String, String> timetables) implements TimetableStore {
    @Override
    public void save(String id, String timetable) {
        timetables.put(id, timetable);
    }

    @Override
    public String load(String id) {
        return timetables.get(id);
    }

    @Override
    public boolean exists(String id) {
        return timetables.containsKey(id);
    }
}
