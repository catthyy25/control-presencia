package software.ulpgc.scheduleservice.architecture.model;

import java.time.Duration;
import java.time.LocalTime;

public record Shift(LocalTime start, LocalTime end) {

    public static Shift of(String start, String end) {
        return new Shift(LocalTime.parse(start), LocalTime.parse(end));
    }

    public Duration duration() {
        return endsNextDay() ? sameDayDuration().plusDays(1) : sameDayDuration();
    }

    public boolean endsNextDay() {
        return !end.isAfter(start);
    }

    private Duration sameDayDuration() {
        return Duration.between(start, end);
    }
}
