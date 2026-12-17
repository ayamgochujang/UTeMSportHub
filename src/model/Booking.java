package model;

import java.time.LocalDateTime;
public record Booking(int id, int studentId, int slotId, LocalDateTime bookedAt, Status status) {
    public enum Status { CONFIRMED, CANCELLED }
}
