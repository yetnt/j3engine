package com.j3d.engine.react.pubsub;

/**
 * Subscriber is an interface which just allows Objects to listen for incoming notifications at any time.
 * <p>
 *     An Subscriber is an object that can be attached to an {@link Publisher} and will be called whenever the publisher publishes a notification.
 * </p>
 */
public interface Subscriber {
    /**
     * onNotif is called by {@link Publisher} via {@link Publisher#publish(NotificationType, Notification)}. Allowing the
     * publisher to call any other object that implements this.
     * @param <K> The type of the publisher of this notification
     * @param notificationType The type of notification
     * @param notification The given notification payload
     * @implNote This method is to be overridden by implementors.
     */
    <K> void onNotif(NotificationType notificationType, Notification<K> notification);
}
