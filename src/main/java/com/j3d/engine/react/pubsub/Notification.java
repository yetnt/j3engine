package com.j3d.engine.react.pubsub;

import org.jetbrains.annotations.NotNull;

/**
 * Notification is an abstract class which is used to represent the properties that the
 * notification has.
 * @param <T> The type of the publisher, used for ease of access to the publisher's properties and methods.
 */
public abstract class Notification<T> {

    protected final T publisher;

    /**
     * Default Constructor for Notification
     *
     * @param publisher The initiator of the notification.
     */
    public Notification(@NotNull T publisher) {
        this.publisher = publisher;
    }

    /**
     * The event initiator
     */
    public T getPublisher() {
        return publisher;
    }
}
