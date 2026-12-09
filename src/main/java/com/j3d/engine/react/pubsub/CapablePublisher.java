package com.j3d.engine.react.pubsub;

import io.github.yetnt.utils.tuple.Pair;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;

/**
 * What makes this different from your generic {@link Publisher} is that, this has support
 * for {@link CapableSubscriber}, which returns a value. And further returns said value via {@link #capablePublish(NotificationType, Notification)}
 * @implSpec calling {@link #publish(NotificationType, Notification)} for an implementor of this isn't sufficient as
 * the actual capabilities are within {@link #capablePublish(NotificationType, Notification)}
 * @param <T> The type {@link #capablePublish(NotificationType, Notification)} will return and the one that is expected. in the sense
 *           that if the type returned by {@link CapableSubscriber} is the one matched by this, then the method immediately returns.
 * @author Lehlogonolo Poole
 * @see CapableSubscriber
 * @see Publisher
 */
public class CapablePublisher<T> extends Publisher {

    private final Class<T> typeToken;

    /**
     * Instantiates a new CapablePublisher bound to a specific runtime type.
     * @param typeToken The class literal representing type T.
     */
    public CapablePublisher(@NotNull Class<T> typeToken) {
        this.typeToken = typeToken;
    }

    /**
     * Broadcasts a notification to all registered subscribers
     * @implSpec This method returns early if {@link CapableSubscriber} is registered and returns the correct
     * type. otherwise it functions identically to {@link Publisher#genericPublish(ArrayList, NotificationType, Notification)}
     * @param notificationType The notification type
     * @param properties Properties to pass onto the subscriber.
     * @param <K> The object held by the {@link Notification}.
     * @return A pair containing the original subscriber and the return value by that subscriber or null.
     */
    @Nullable
    @Contract(pure=true)
    public <K> Pair<CapableSubscriber<T>, T> capablePublish(@NotNull NotificationType notificationType, @NotNull Notification<K> properties) {
        ArrayList<EphemeralSubscriber> reactors = new ArrayList<>();

        for (Subscriber event : new ArrayList<>(registered)) {
            if (event instanceof CapableSubscriber<?> capableEventListener) {
                Object result = capableEventListener.capableOnNotif(notificationType, properties);
                if (typeToken.isInstance(result))
                    return new Pair<>((CapableSubscriber<T>) capableEventListener, typeToken.cast(result));
            }
            event.onNotif(notificationType, properties);
            if (event instanceof EphemeralSubscriber er) reactors.add(er);
        }
        reactors.forEach(registered::remove);
        reactors.clear();
        return null;
    }
}

