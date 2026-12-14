public final class EmailChannel implements NotificationChannel {

    @Override
    public boolean supports(NotificationRequest request) {

        return request != null
                && request.recipient() != null
                && request.recipient().matches(
                        "[^\\s@]+@[^\\s@]+\\.[^\\s@]+");
    }

    @Override
    public NotificationResult send(NotificationRequest request) {

        if (!supports(request)) {
            return new NotificationResult(
                    false, ChannelType.EMAIL,
                    "Некорректный email");
        }

        return new NotificationResult(
                true, ChannelType.EMAIL,
                "Email: " + request.recipient()
                        + " | " + request.message());
    }
}