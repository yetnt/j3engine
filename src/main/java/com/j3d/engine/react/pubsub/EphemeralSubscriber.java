package com.j3d.engine.react.pubsub;

import java.util.ArrayList;

/**
 * A special type of {@link Subscriber} as per {@link Publisher#genericPublish(ArrayList, NotificationType, Notification)},
 * any implementation of this class is removed right after it has received a single notification.
 * @see Subscriber
 * @see Publisher
 * @see Publisher#genericPublish(ArrayList, NotificationType, Notification)
 */
public interface EphemeralSubscriber extends Subscriber {
}
