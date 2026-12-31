package software.ulpgc.scheduleservice.infrastructure.adapters.deserialization;

import com.google.gson.Gson;
import software.ulpgc.scheduleservice.architecture.model.Shift;
import software.ulpgc.scheduleservice.architecture.model.Timetable;
import software.ulpgc.scheduleservice.architecture.model.timetables.SplitTimetable;
import software.ulpgc.scheduleservice.architecture.ports.TimetableDeserializer;
import software.ulpgc.scheduleservice.infrastructure.adapters.dtos.SplitTimetableDto;

import java.time.DayOfWeek;
import java.util.Set;
import java.util.stream.Collectors;

public class JsonSplitTimetableDeserializer implements TimetableDeserializer {
    @Override
    public Timetable deserialize(String data) {
        return timetableFrom(new Gson().fromJson(data, SplitTimetableDto.class));
    }

    private Timetable timetableFrom(SplitTimetableDto dto) {
        return new SplitTimetable(morningOf(dto), afternoonOf(dto), daysOf(dto));
    }

    private Shift morningOf(SplitTimetableDto dto) {
        return Shift.of(dto.morningStart(), dto.morningEnd());
    }

    private Shift afternoonOf(SplitTimetableDto dto) {
        return Shift.of(dto.afternoonStart(), dto.afternoonEnd());
    }

    private Set<DayOfWeek> daysOf(SplitTimetableDto dto) {
        return dto.days().stream().map(DayOfWeek::valueOf).collect(Collectors.toSet());
    }
}
