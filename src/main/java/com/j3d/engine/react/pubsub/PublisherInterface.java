package com.j3d.engine.react.pubsub;

/**
 * PublisherInterface is an interface that allows for other classes to attach
 * events that they can broadcast to at any time. This is available for classes that cannot extend {@link Publisher}
 * `but still want to have event broadcasting capabilities.
 */
public interface PublisherInterface {
    /**
     * Registers an notification subscriber into the list of listeners.
     * @param event The subscriber to attach
     */
    void subscribe(Subscriber event);
    /**
     * Deregisters an notification subscriber.
     * @param event The subscriber to detach.
     */
    void unsubscribe(Subscriber event);
    /**
     * Deregisters all event listeners.
     */
    void unsubscribeAll();
    /**
     * Calls all events with the given event type and broadcast properties
     * @param notificationType The event type.
     * @param properties Properties to pass onto the subscriber.
     */
    <K> void publish(NotificationType notificationType, Notification<K> properties);

    /**
     * Checks if the given notification subscriber is attached to this notification publisher.
     * @param e The notification subscriber to check.
     * @return True if the notification subscriber is attached, false otherwise.
     */
    boolean isSubscribed(Subscriber e);
}
