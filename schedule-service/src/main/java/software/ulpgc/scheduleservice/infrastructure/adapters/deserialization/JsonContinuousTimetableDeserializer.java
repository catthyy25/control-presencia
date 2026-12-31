package software.ulpgc.scheduleservice.infrastructure.adapters.deserialization;

import com.google.gson.Gson;
import software.ulpgc.scheduleservice.architecture.model.Shift;
import software.ulpgc.scheduleservice.architecture.model.Timetable;
import software.ulpgc.scheduleservice.architecture.model.timetables.ContinuousTimetable;
import software.ulpgc.scheduleservice.architecture.ports.TimetableDeserializer;
import software.ulpgc.scheduleservice.infrastructure.adapters.dtos.ContinuousTimetableDto;

import java.time.DayOfWeek;
import java.util.Set;
import java.util.stream.Collectors;

public class JsonContinuousTimetableDeserializer implements TimetableDeserializer {
    @Override
    public Timetable deserialize(String data) {
        return timetableFrom(new Gson().fromJson(data, ContinuousTimetableDto.class));
    }

    private Timetable timetableFrom(ContinuousTimetableDto dto) {
        return new ContinuousTimetable(Shift.of(dto.start(), dto.end()), daysOf(dto));
    }

    private Set<DayOfWeek> daysOf(ContinuousTimetableDto dto) {
        return dto.days().stream().map(DayOfWeek::valueOf).collect(Collectors.toSet());
    }
}
