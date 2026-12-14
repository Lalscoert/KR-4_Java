public final class NotificationService {

    private static final int FALLBACK_MAX_LENGTH = 20;

    private final ChannelFactory factory;

    public NotificationService(ChannelFactory factory) {

        if (factory == null) {
            throw new IllegalArgumentException(
                    "Фабрика обязательна");
        }

        this.factory = factory;
    }

    public NotificationResult notify(
            NotificationRequest request) {

        // проверка общих данных запроса
        if (request == null
                || request.type() == null
                || request.message() == null
                || request.message().isBlank()) {

            return new NotificationResult(
                    false, null,
                    "Некорректный запрос");
        }

        NotificationChannel channel;

        try {
            channel = factory.get(request.type());

        } catch (IllegalArgumentException e) {
            return new NotificationResult(
                    false, request.type(), e.getMessage());
        }

        // отправка через основной канал
        if (channel.supports(request)) {
            return channel.send(request);
        }

        // использование резервного канала
        if (request.type() != ChannelType.INTERNAL
                && request.message().length()
                        <= FALLBACK_MAX_LENGTH
                && request.fallbackRecipient() != null
                && !request.fallbackRecipient().isBlank()) {

            NotificationRequest fallback =
                    new NotificationRequest(
                            ChannelType.INTERNAL,
                            request.fallbackRecipient(),
                            request.message(),
                            null);

            try {
                NotificationChannel reserve =
                        factory.get(ChannelType.INTERNAL);

                if (reserve.supports(fallback)) {
                    return reserve.send(fallback);
                }

            } catch (IllegalArgumentException e) {
                return new NotificationResult(
                        false, ChannelType.INTERNAL,
                        e.getMessage());
            }
        }

        return new NotificationResult(
                false, request.type(),
                "Некорректный адресат");
    }
}