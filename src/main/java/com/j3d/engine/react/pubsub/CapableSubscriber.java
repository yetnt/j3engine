package com.j3d.engine.react.pubsub;

/**
 * A specialisation of an {@link Subscriber} that is capable of returning a value
 * when handling an publication.
 * <p>
 *     Unlike a generic {@link Subscriber} whose {@link Subscriber#onNotif(NotificationType, Notification)}
 *     method has a {@code void} return type, a {@code CapableSubscriber} computes and returns
 *     a result of type {@code T} via {@link #capableOnNotif(NotificationType, Notification)}.
 * </p>
 * <p>
 *     This return value is specifically listened for and consumed by a {@link CapablePublisher}
 *     using {@link CapablePublisher#capablePublish(NotificationType, Notification)}. If the returned value
 *     matches the runtime type expected by the publisher's {@code typeToken}, the broadcast returns early
 *     with both this subscriber and the returned result.
 * </p>
 *
 * @param <T> The type of value returned by {@link #capableOnNotif(NotificationType, Notification)} and expected
 *            by the consuming {@link CapablePublisher}.
 * @author Lehlogonolo Poole
 * @see CapablePublisher
 * @see CapablePublisher#capablePublish(NotificationType, Notification)
 * @see Subscriber
 * @see NotificationType
 * @see Notification
 */
public interface CapableSubscriber<T> extends Subscriber {

    /**
     * Handles an incoming notification and computes a return value of type {@code T}.
     * <p>
     *     Invoked by {@link CapablePublisher#capablePublish(NotificationType, Notification)}. If the returned
     *     object is an instance of the publisher's bound type, the publisher terminates its broadcast early
     *     and returns this result.
     * </p>
     *
     * @param <K> The type of the object held by the {@link Notification}.
     * @param notificationType The type of notification being broadcast.
     * @param notification The payload containing properties and data for the notification.
     * @return A value of type {@code T} produced in response to the event, or {@code null} if no meaningful
     *         value could be generated.
     * @implNote This method is meant to be overridden by implementors to provide event-handling
     *           logic with query-response capabilities.
     */
    <K> T capableOnNotif(NotificationType notificationType, Notification<K> notification);
}
