package software.ulpgc.scheduleservice.infrastructure.adapters.deserialization;

import com.google.gson.Gson;
import software.ulpgc.scheduleservice.architecture.model.Shift;
import software.ulpgc.scheduleservice.architecture.model.Timetable;
import software.ulpgc.scheduleservice.architecture.model.timetables.RotatingTimetable;
import software.ulpgc.scheduleservice.architecture.ports.TimetableDeserializer;
import software.ulpgc.scheduleservice.infrastructure.adapters.dtos.DatedShiftDto;
import software.ulpgc.scheduleservice.infrastructure.adapters.dtos.RotatingTimetableDto;

import java.time.LocalDate;
import java.util.Map;
import java.util.stream.Collectors;

public class JsonRotatingTimetableDeserializer implements TimetableDeserializer {
    @Override
    public Timetable deserialize(String data) {
        return new RotatingTimetable(shiftsOf(new Gson().fromJson(data, RotatingTimetableDto.class)));
    }

    private Map<LocalDate, Shift> shiftsOf(RotatingTimetableDto dto) {
        return dto.shifts().stream().collect(Collectors.toMap(this::dateOf, this::shiftOf));
    }

    private LocalDate dateOf(DatedShiftDto dto) {
        return LocalDate.parse(dto.date());
    }

    private Shift shiftOf(DatedShiftDto dto) {
        return Shift.of(dto.start(), dto.end());
    }
}
