import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        ChannelFactory factory = new ChannelFactory();

        factory.register(ChannelType.EMAIL, EmailChannel::new);
        factory.register(ChannelType.SMS, SmsChannel::new);
        factory.register(ChannelType.INTERNAL, InternalChannel::new);
        factory.register(ChannelType.PUSH, PushChannel::new);

        NotificationService service =
                new NotificationService(factory);

        try (Scanner scanner = new Scanner(System.in)) {

            System.out.println("=== СИСТЕМА УВЕДОМЛЕНИЙ ===");
            System.out.println("1. Email");
            System.out.println("2. SMS");
            System.out.println("3. Внутреннее уведомление");
            System.out.println("4. Push");

            System.out.print("Выберите канал: ");

            ChannelType type = switch (scanner.nextLine().trim()) {
                case "1" -> ChannelType.EMAIL;
                case "2" -> ChannelType.SMS;
                case "3" -> ChannelType.INTERNAL;
                case "4" -> ChannelType.PUSH;
                default -> throw new IllegalArgumentException(
                        "Неизвестный канал");
            };

            System.out.print("Адресат: ");
            String recipient = scanner.nextLine();

            System.out.print("Сообщение: ");
            String message = scanner.nextLine();

            System.out.print("Резервный логин (Enter — пропустить): ");
            String fallback = scanner.nextLine();

            NotificationRequest request =
                    new NotificationRequest(
                            type, recipient, message, fallback);

            NotificationResult result = service.notify(request);

            System.out.println("\n=== РЕЗУЛЬТАТ ===");

            System.out.println("Статус: "
                    + (result.success() ? "Успешно" : "Ошибка"));

            System.out.println("Канал: " + result.channel());
            System.out.println(result.description());

        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());

        } catch (java.util.NoSuchElementException e) {
            System.out.println("Ошибка: недостаточно данных");
        }
    }
}