package software.ulpgc.scheduleservice.architecture.ports;

import software.ulpgc.scheduleservice.architecture.model.Timetable;

public interface TimetableDeserializer {
    Timetable deserialize(String data);
}
