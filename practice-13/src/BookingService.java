import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

public final class BookingService {

    private static final Duration MIN_DURATION =
            Duration.ofMinutes(15);

    private static final Duration MAX_DURATION =
            Duration.ofHours(8);

    private static final Duration DEFAULT_BUFFER =
            Duration.ofMinutes(20);

    private final BookingRepository repository;
    private final Duration buffer;

    public BookingService(BookingRepository repository) {
        this(repository, DEFAULT_BUFFER);
    }

    public BookingService(BookingRepository repository,
                          Duration buffer) {

        if (repository == null || buffer == null
                || buffer.isNegative()) {

            throw new IllegalArgumentException(
                    "Некорректные параметры сервиса");
        }

        this.repository = repository;
        this.buffer = buffer;
    }

    // проверка входных данных
    private void validate(String roomId,
                          LocalDateTime start,
                          LocalDateTime end,
                          LocalDateTime clockNow) {

        if (roomId == null || roomId.isBlank()) {
            throw new IllegalArgumentException(
                    "Не указана комната");
        }

        if (start == null || end == null || clockNow == null) {
            throw new IllegalArgumentException(
                    "Время обязательно");
        }

        if (!end.isAfter(start)) {
            throw new IllegalArgumentException(
                    "Окончание должно быть позже начала");
        }

        if (start.isBefore(clockNow)) {
            throw new IllegalArgumentException(
                    "Нельзя бронировать время в прошлом");
        }

        Duration duration = Duration.between(start, end);

        if (duration.compareTo(MIN_DURATION) < 0
                || duration.compareTo(MAX_DURATION) > 0) {

            throw new IllegalArgumentException(
                    "Длительность должна быть от 15 минут до 8 часов");
        }
    }

    // проверка пересечения интервалов
    private boolean overlaps(Booking booking,
                             LocalDateTime start,
                             LocalDateTime end) {

        return start.isBefore(booking.getEnd())
                && booking.getStart().isBefore(end);
    }

    // проверка пересечения с учетом буфера
    private boolean conflicts(Booking booking,
                              LocalDateTime start,
                              LocalDateTime end) {

        if (overlaps(booking, start, end)) {
            return true;
        }

        Duration gap;

        if (!end.isAfter(booking.getStart())) {
            gap = Duration.between(end, booking.getStart());
        } else {
            gap = Duration.between(booking.getEnd(), start);
        }

        return gap.compareTo(buffer) < 0;
    }

    // поиск конфликтующего бронирования
    private Booking findConflict(String roomId,
                                 LocalDateTime start,
                                 LocalDateTime end) {

        for (Booking booking : repository.findByRoom(roomId)) {

            if (conflicts(booking, start, end)) {
                return booking;
            }
        }

        return null;
    }

    // проверка доступности без изменения репозитория
    public boolean isAvailable(String roomId,
                               LocalDateTime start,
                               LocalDateTime end,
                               LocalDateTime clockNow) {

        validate(roomId, start, end, clockNow);

        return findConflict(roomId.trim(), start, end) == null;
    }

    // создание бронирования
    public Booking book(String roomId,
                        LocalDateTime start,
                        LocalDateTime end,
                        LocalDateTime clockNow) {

        validate(roomId, start, end, clockNow);

        Booking conflict = findConflict(
                roomId.trim(), start, end);

        if (conflict != null) {
            throw new IllegalStateException(
                    "Конфликт с бронированием " + conflict.getId());
        }

        Booking booking = new Booking(
                UUID.randomUUID().toString(),
                roomId.trim(),
                start,
                end
        );

        repository.save(booking);

        return booking;
    }
}