import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
                    .withResolverStyle(
                            java.time.format.ResolverStyle.STRICT);

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        BookingRepository repository = new BookingRepository();
        BookingService service = new BookingService(repository);

        System.out.println("=== БРОНИРОВАНИЕ ПЕРЕГОВОРНЫХ ===");

        while (true) {

            System.out.println("\nДата: " + LocalDate.now());
            System.out.println("1. Забронировать комнату");
            System.out.println("2. Проверить доступность");
            System.out.println("3. Показать бронирования комнаты");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine().trim();

            if (choice.equals("0")) {
                break;
            }

            try {

                switch (choice) {

                    case "1":
                    case "2":

                        System.out.print("Номер комнаты: ");
                        String roomId = scanner.nextLine().trim();

                        System.out.print("Начало (yyyy-MM-dd HH:mm): ");
                        LocalDateTime start = LocalDateTime.parse(
                                scanner.nextLine().trim(), FORMAT);

                        System.out.print("Конец (yyyy-MM-dd HH:mm): ");
                        LocalDateTime end = LocalDateTime.parse(
                                scanner.nextLine().trim(), FORMAT);

                        LocalDateTime clockNow = LocalDateTime.now();

                        if (choice.equals("1")) {

                            Booking booking = service.book(
                                    roomId, start, end, clockNow);

                            System.out.println("Бронирование создано!");
                            System.out.println("ID: " + booking.getId());
                            System.out.println("Длительность: "
                                    + booking.duration().toMinutes()
                                    + " мин.");

                        } else {

                            boolean available = service.isAvailable(
                                    roomId, start, end, clockNow);

                            System.out.println(available
                                    ? "Комната свободна"
                                    : "Комната недоступна");
                        }

                        break;

                    case "3":

                        System.out.print("Номер комнаты: ");
                        String room = scanner.nextLine().trim();

                        var bookings = repository.findByRoom(room);

                        if (bookings.isEmpty()) {
                            System.out.println("Бронирований нет");
                        }

                        for (Booking booking : bookings) {

                            System.out.println(
                                    "\nID: " + booking.getId());

                            System.out.println(
                                    "Начало: "
                                    + booking.getStart().format(FORMAT));

                            System.out.println(
                                    "Конец: "
                                    + booking.getEnd().format(FORMAT));
                        }

                        break;

                    default:
                        System.out.println("Неизвестная команда");
                }

            } catch (DateTimeParseException e) {
                System.out.println("Ошибка: неверный формат даты или времени");

            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }

        scanner.close();
        System.out.println("Программа завершена");
    }
}