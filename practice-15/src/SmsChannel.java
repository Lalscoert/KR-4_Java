public final class SmsChannel implements NotificationChannel {

    @Override
    public boolean supports(NotificationRequest request) {

        return request != null
                && request.recipient() != null
                && request.recipient().matches(
                        "\\+[1-9][0-9]{10,14}");
    }

    @Override
    public NotificationResult send(NotificationRequest request) {

        if (!supports(request)) {
            return new NotificationResult(
                    false, ChannelType.SMS,
                    "Некорректный номер телефона");
        }

        return new NotificationResult(
                true, ChannelType.SMS,
                "SMS: " + request.recipient()
                        + " | " + request.message());
    }
}