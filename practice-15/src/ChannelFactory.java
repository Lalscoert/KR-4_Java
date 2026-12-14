import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

public final class ChannelFactory {

    private final Map<ChannelType, Supplier<NotificationChannel>>
            channels = new EnumMap<>(ChannelType.class);

    public void register(
            ChannelType type,
            Supplier<NotificationChannel> creator) {

        if (type == null || creator == null) {
            throw new IllegalArgumentException(
                    "Некорректный канал");
        }

        if (channels.putIfAbsent(type, creator) != null) {
            throw new IllegalArgumentException(
                    "Канал уже зарегистрирован");
        }
    }

    public NotificationChannel get(ChannelType type) {

        var creator = channels.get(type);

        if (creator == null) {
            throw new IllegalArgumentException(
                    "Неизвестный канал");
        }

        return creator.get();
    }
}