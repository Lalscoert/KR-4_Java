public final class InternalChannel implements NotificationChannel {

    @Override
    public boolean supports(NotificationRequest request) {

        return request != null
                && request.recipient() != null
                && request.recipient().matches(
                        "[a-zA-Z0-9_]{3,30}");
    }

    @Override
    public NotificationResult send(NotificationRequest request) {

        if (!supports(request)) {
            return new NotificationResult(
                    false, ChannelType.INTERNAL,
                    "Некорректный логин");
        }

        return new NotificationResult(
                true, ChannelType.INTERNAL,
                "Внутреннее уведомление: "
                        + request.recipient()
                        + " | " + request.message());
    }
}