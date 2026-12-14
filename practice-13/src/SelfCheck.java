import java.time.Duration;
import java.time.LocalDateTime;

public class SelfCheck {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        BookingRepository repository = new BookingRepository();
        BookingService service = new BookingService(repository);

        LocalDateTime now =
                LocalDateTime.of(2030, 1, 1, 8, 0);

        LocalDateTime start = now.plusHours(2);
        LocalDateTime end = start.plusHours(1);

        // создание бронирования
        Booking booking = service.book("101", start, end, now);

        check("Бронирование создано",
                booking != null);

        check("Сохранение в репозитории",
                repository.findByRoom("101").size() == 1);

        check("Длительность 60 минут",
                booking.duration().toMinutes() == 60);

        // проверка пересечений
        check("Полное совпадение интервалов",
                !service.isAvailable("101", start, end, now));

        check("Частичное пересечение",
                !service.isAvailable("101",
                        start.plusMinutes(30),
                        end.plusMinutes(30), now));

        check("Интервал внутри бронирования",
                !service.isAvailable("101",
                        start.plusMinutes(10),
                        start.plusMinutes(40), now));

        check("Интервал охватывает бронирование",
                !service.isAvailable("101",
                        start.minusMinutes(30),
                        end.plusMinutes(30), now));

        // проверка индивидуального буфера
        check("Соприкосновение интервалов",
                !service.isAvailable("101",
                        end, end.plusHours(1), now));

        check("Буфер 19 минут",
                !service.isAvailable("101",
                        end.plusMinutes(19),
                        end.plusHours(1), now));

        check("Буфер ровно 20 минут",
                service.isAvailable("101",
                        end.plusMinutes(20),
                        end.plusHours(1), now));

        check("Буфер 21 минута",
                service.isAvailable("101",
                        end.plusMinutes(21),
                        end.plusHours(1), now));

        check("Буфер 20 минут перед бронированием",
                service.isAvailable("101",
                        start.minusHours(1),
                        start.minusMinutes(20), now));

        check("Буфер 19 минут перед бронированием",
                !service.isAvailable("101",
                        start.minusHours(1),
                        start.minusMinutes(19), now));

        // разные комнаты
        check("Одинаковое время в другой комнате",
                service.isAvailable("102", start, end, now));

        // граничные значения длительности
        check("Минимальная длительность 15 минут",
                service.isAvailable("102",
                        start, start.plusMinutes(15), now));

        check("Максимальная длительность 8 часов",
                service.isAvailable("102",
                        start, start.plusHours(8), now));

        expectError("Длительность 14 минут",
                () -> service.book("102",
                        start, start.plusMinutes(14), now));

        expectError("Длительность 8 часов 1 минута",
                () -> service.book("102",
                        start, start.plusHours(8).plusMinutes(1), now));

        expectError("Одинаковое начало и конец",
                () -> service.book("102", start, start, now));

        expectError("Конец раньше начала",
                () -> service.book("102",
                        start, start.minusHours(1), now));

        // проверка входных данных
        expectError("Бронирование в прошлом",
                () -> service.book("102",
                        now.minusHours(1), now, now));

        check("Начало равно текущему времени",
                service.isAvailable("102",
                        now, now.plusHours(1), now));

        expectError("Пустой номер комнаты",
                () -> service.book("", start, end, now));

        expectError("Отсутствует время начала",
                () -> service.book("102", null, end, now));

        expectError("Создание конфликтующей брони",
                () -> service.book("101", start, end, now));

        check("Проверки не изменили репозиторий",
                repository.findByRoom("101").size() == 1
                && repository.findByRoom("102").isEmpty());

        // переход через полночь
        LocalDateTime nightStart =
                LocalDateTime.of(2030, 1, 1, 23, 30);

        LocalDateTime nightEnd =
                LocalDateTime.of(2030, 1, 2, 0, 30);

        Booking nightBooking = service.book(
                "103", nightStart, nightEnd, now);

        check("Бронирование через полночь",
                nightBooking.duration().toMinutes() == 60);

        check("Конфликт после полуночи",
                !service.isAvailable("103",
                        nightEnd.minusMinutes(15),
                        nightEnd.plusMinutes(30), now));

        // базовое правило без индивидуального буфера
        BookingService noBufferService =
                new BookingService(repository, Duration.ZERO);

        check("Соприкосновение без буфера допустимо",
                noBufferService.isAvailable("101",
                        end, end.plusHours(1), now));

        System.out.println("\n========================");
        System.out.println("Успешных проверок: " + passed);
        System.out.println("Ошибок: " + failed);

        if (failed > 0) {
            System.exit(1);
        }
    }

    // проверка результата
    private static void check(String name, boolean condition) {

        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    // проверка ожидаемого исключения
    private static void expectError(String name, Runnable action) {

        try {
            action.run();
            check(name, false);

        } catch (IllegalArgumentException | IllegalStateException e) {
            check(name, true);
        }
    }
}