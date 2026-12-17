package model;

import java.time.*;
public record TimeSlot(int id, int facilityId, LocalDate date, LocalTime start, LocalTime end, boolean active) {
    public long durationMinutes() { return Duration.between(start, end).toMinutes(); }
    public LocalDateTime startsAt() { return date.atTime(start); }
    public LocalDateTime endsAt() { return date.atTime(end); }
}
