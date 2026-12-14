public record NotificationResult(
        boolean success,
        ChannelType channel,
        String description) {
}