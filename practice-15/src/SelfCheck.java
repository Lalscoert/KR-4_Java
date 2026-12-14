public class SelfCheck {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        ChannelFactory factory = new ChannelFactory();

        factory.register(ChannelType.EMAIL, EmailChannel::new);
        factory.register(ChannelType.SMS, SmsChannel::new);
        factory.register(ChannelType.INTERNAL, InternalChannel::new);
        factory.register(ChannelType.PUSH, PushChannel::new);

        NotificationService service =
                new NotificationService(factory);

        // корректные адресаты
        check("valid email", service, ChannelType.EMAIL,
                "user@mail.ru", "Привет", null,
                true, ChannelType.EMAIL);

        check("valid sms", service, ChannelType.SMS,
                "+79991234567", "Привет", null,
                true, ChannelType.SMS);

        check("valid internal", service, ChannelType.INTERNAL,
                "student_11", "Привет", null,
                true, ChannelType.INTERNAL);

        check("valid push", service, ChannelType.PUSH,
                "device_token123", "Привет", null,
                true, ChannelType.PUSH);

        // некорректные адресаты
        check("invalid email", service, ChannelType.EMAIL,
                "bad_email", "Привет", null,
                false, ChannelType.EMAIL);

        check("invalid sms", service, ChannelType.SMS,
                "123", "Привет", null,
                false, ChannelType.SMS);

        check("invalid internal", service, ChannelType.INTERNAL,
                "a!", "Привет", null,
                false, ChannelType.INTERNAL);

        check("invalid push", service, ChannelType.PUSH,
                "123", "Привет", null,
                false, ChannelType.PUSH);

        // проверка общих данных
        check("empty message", service, ChannelType.EMAIL,
                "user@mail.ru", "", null,
                false, null);

        check("blank message", service, ChannelType.EMAIL,
                "user@mail.ru", "   ", null,
                false, null);

        check("null message", service, ChannelType.EMAIL,
                "user@mail.ru", null, null,
                false, null);

        check("null type", service, null,
                "user@mail.ru", "Привет", null,
                false, null);

        verify("null request",
                !service.notify(null).success());

        // проверки резервного канала
        check("fallback email", service, ChannelType.EMAIL,
                "bad", "Привет", "student_11",
                true, ChannelType.INTERNAL);

        check("fallback sms", service, ChannelType.SMS,
                "123", "Привет", "student_11",
                true, ChannelType.INTERNAL);

        check("fallback push", service, ChannelType.PUSH,
                "123", "Привет", "student_11",
                true, ChannelType.INTERNAL);

        check("fallback 19 characters", service,
                ChannelType.EMAIL, "bad",
                "a".repeat(19), "student_11",
                true, ChannelType.INTERNAL);

        check("fallback 20 characters", service,
                ChannelType.EMAIL, "bad",
                "a".repeat(20), "student_11",
                true, ChannelType.INTERNAL);

        check("fallback 21 characters", service,
                ChannelType.EMAIL, "bad",
                "a".repeat(21), "student_11",
                false, ChannelType.EMAIL);

        check("invalid fallback recipient", service,
                ChannelType.EMAIL, "bad",
                "Привет", "!",
                false, ChannelType.EMAIL);

        check("primary channel priority", service,
                ChannelType.EMAIL, "user@mail.ru",
                "Привет", "student_11",
                true, ChannelType.EMAIL);

        check("internal without fallback", service,
                ChannelType.INTERNAL, "!",
                "Привет", "student_11",
                false, ChannelType.INTERNAL);

        // проверка незарегистрированного канала
        NotificationService emptyService =
                new NotificationService(new ChannelFactory());

        check("unregistered channel", emptyService,
                ChannelType.EMAIL, "user@mail.ru",
                "Привет", null,
                false, ChannelType.EMAIL);

        // проверка внедрения зависимости
        verify("factory creates email",
                factory.get(ChannelType.EMAIL) != null);

        verify("factory creates push",
                factory.get(ChannelType.PUSH) != null);

        // проверка граничных значений логина
        check("internal length 2", service,
                ChannelType.INTERNAL, "ab",
                "Привет", null, false, ChannelType.INTERNAL);

        check("internal length 3", service,
                ChannelType.INTERNAL, "abc",
                "Привет", null, true, ChannelType.INTERNAL);

        check("internal length 30", service,
                ChannelType.INTERNAL, "a".repeat(30),
                "Привет", null, true, ChannelType.INTERNAL);

        check("internal length 31", service,
                ChannelType.INTERNAL, "a".repeat(31),
                "Привет", null, false, ChannelType.INTERNAL);

        // проверка повторной регистрации
        try {
            factory.register(ChannelType.EMAIL, EmailChannel::new);
            verify("duplicate registration", false);
        } catch (IllegalArgumentException e) {
            verify("duplicate registration", true);
        }

        // результаты тестирования
        System.out.println("\n=== РЕЗУЛЬТАТЫ ===");
        System.out.println("Успешно: " + passed);
        System.out.println("Ошибок: " + failed);
        System.out.println("Всего: " + (passed + failed));

        if (failed > 0) {
            throw new AssertionError("Есть ошибки");
        }
    }

    private static void check(
            String name,
            NotificationService service,
            ChannelType type,
            String recipient,
            String message,
            String fallback,
            boolean expectedSuccess,
            ChannelType expectedChannel) {

        NotificationResult result = service.notify(
                new NotificationRequest(
                        type, recipient, message, fallback));

        verify(name,
                result.success() == expectedSuccess
                        && result.channel() == expectedChannel);
    }

    private static void verify(String name, boolean condition) {

        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }
}