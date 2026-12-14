import java.time.Duration;
import java.time.LocalDateTime;

public final class Booking {

    private final String id;
    private final String roomId;
    private final LocalDateTime start;
    private final LocalDateTime end;

    public Booking(String id, String roomId,
                   LocalDateTime start, LocalDateTime end) {

        this.id = id;
        this.roomId = roomId;
        this.start = start;
        this.end = end;
    }

    public String getId() {
        return id;
    }

    public String getRoomId() {
        return roomId;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public Duration duration() {
        return Duration.between(start, end);
    }
}