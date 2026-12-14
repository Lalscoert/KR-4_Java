public final class PushChannel implements NotificationChannel {

    @Override
    public boolean supports(NotificationRequest request) {

        return request != null
                && request.recipient() != null
                && request.recipient().matches(
                        "[a-zA-Z0-9_-]{10,100}");
    }

    @Override
    public NotificationResult send(NotificationRequest request) {

        if (!supports(request)) {
            return new NotificationResult(
                    false, ChannelType.PUSH,
                    "Некорректный токен устройства");
        }

        return new NotificationResult(
                true, ChannelType.PUSH,
                "Push: " + request.recipient()
                        + " | " + request.message());
    }
}