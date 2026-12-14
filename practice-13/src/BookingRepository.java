import java.util.ArrayList;
import java.util.List;

public final class BookingRepository {

    private final List<Booking> bookings = new ArrayList<>();

    // сохранение бронирования
    public void save(Booking booking) {
        bookings.add(booking);
    }

    // поиск бронирований конкретной комнаты
    public List<Booking> findByRoom(String roomId) {

        List<Booking> result = new ArrayList<>();

        for (Booking booking : bookings) {

            if (booking.getRoomId().equals(roomId)) {
                result.add(booking);
            }
        }

        return result;
    }
}