package software.ulpgc.scheduleservice.infrastructure.adapters.deserialization;

import com.google.gson.Gson;
import software.ulpgc.scheduleservice.architecture.model.Shift;
import software.ulpgc.scheduleservice.architecture.model.Timetable;
import software.ulpgc.scheduleservice.architecture.model.timetables.OnCallTimetable;
import software.ulpgc.scheduleservice.architecture.ports.TimetableDeserializer;
import software.ulpgc.scheduleservice.infrastructure.adapters.dtos.OnCallTimetableDto;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

public class JsonOnCallTimetableDeserializer implements TimetableDeserializer {
    @Override
    public Timetable deserialize(String data) {
        return timetableFrom(new Gson().fromJson(data, OnCallTimetableDto.class));
    }

    private Timetable timetableFrom(OnCallTimetableDto dto) {
        return new OnCallTimetable(Shift.of(dto.start(), dto.end()), datesOf(dto));
    }

    private Set<LocalDate> datesOf(OnCallTimetableDto dto) {
        return dto.dates().stream().map(LocalDate::parse).collect(Collectors.toSet());
    }
}
