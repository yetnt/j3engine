package com.j3d.engine.react.pubsub;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

/**
 * Publisher is a class that allows for other classes to attach subscribers and publish notifications
 * to them at any time.
 * Any class that can extend {@link Publisher} should,
 * otherwise they can implement {@link PublisherInterface} if they cannot extend Publisher.
 * @author Lehlgonolo Poole
 * @see Notification
 * @see NotificationType
 * @see PublisherInterface
 * @see PubAndSub
 * @see PubAndSubInterface
 */
public abstract class Publisher implements PublisherInterface {
    /**
     * All registered Subscribers
     */
    protected ArrayList<Subscriber> registered = new ArrayList<>();

    /**
     * Creates a new Publisher with no registered subscribers.
     */
    public Publisher() {
    }

    /**
     * Attaches a subscriber to the publisher
     * @param subscriber The subscriber to attach
     */
    public void subscribe(@NotNull Subscriber subscriber) {
        genericSubscribe(registered, subscriber);
    }


    /**
     * Detaches a subscriber from the publisher
     * @param subscriber The subscriber to detach.
     */
    public void unsubscribe(@NotNull Subscriber subscriber) {
        genericUnsubscribe(registered, subscriber);
    }


    /**
     * Detaches all subscribers from the publisher.
     */
    public void unsubscribeAll() {
        genericUnsubscribeAll(registered);
    }


    /**
     * Publishes a notification to all registered subscribers.
     * @param notificationType The notification type.
     * @param properties Properties to pass onto the subscriber.
     * @param <K> The object held by the {@link Notification}.
     */
    @Contract(pure=true)
    public <K> void publish(@NotNull NotificationType notificationType, @NotNull Notification<K> properties) {
        genericPublish(registered, notificationType, properties);
    }


    /**
     * Attaches a subscriber to the publisher. Useful for implementors of {@link PublisherInterface}.
     * @param events The list of current subscribers
     * @param event  The subscriber to attach
     */
    public static void genericSubscribe(@NotNull ArrayList<Subscriber> events, @NotNull Subscriber event) {
        events.add(event);
    }

    /**
     * Detaches a subscriber from the publisher. Useful for implementors of {@link PublisherInterface}.
     * @param events The list of current subscribers
     * @param event  The subscriber to detach
     */
    public static void genericUnsubscribe(@NotNull ArrayList<Subscriber> events, @NotNull Subscriber event) {
        events.remove(event);
    }

    /**
     * Detaches all subscribers from the publisher. Useful for implementors of {@link PublisherInterface}.
     * @param events The list of current subscribers
     */
    public static void genericUnsubscribeAll(@NotNull ArrayList<Subscriber> events) {
        events.clear();
    }

    /**
     * Broadcasts an event to all registered subscribers. Useful for implementors of {@link PublisherInterface}.
     * @param events The list of current subscribers
     * @param notificationType The event type.
     * @param properties Properties to pass onto the subscriber.
     * @param <K> The object held by the {@link Notification}.
     */
    public static <K> void genericPublish(@NotNull ArrayList<Subscriber> events, @NotNull NotificationType notificationType, @NotNull Notification<K> properties) {
//        StaticRefs.getLog().println(
//                "[EVENTEMITTER] " + properties.publisher.getClass().getSimpleName() + " : " + notificationType.toString() + " to " + events.size() + " subscribers"
//        ); Infinite event listening bye-bye
        ArrayList<EphemeralSubscriber> ephemeralSubscribers = new ArrayList<>();
        new ArrayList<>(events).forEach(sub -> {
            sub.onNotif(notificationType, properties);
            if (sub instanceof EphemeralSubscriber er)
                ephemeralSubscribers.add(er);
        });
        ephemeralSubscribers.forEach(events::remove);
        ephemeralSubscribers.clear();
    }

    @Override
    public boolean isSubscribed(@NotNull Subscriber e) {
        return registered.contains(e);
    }
}
