public record NotificationRequest(
        ChannelType type,
        String recipient,
        String message,
        String fallbackRecipient) {
}