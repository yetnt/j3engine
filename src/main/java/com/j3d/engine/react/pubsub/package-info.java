/**
 * Holds all subclasses and interfaces related to the pub/sub system
 * <p>
 *     Note: This used be called events. some docs might be stale and refer to events.
 * </p>
 * <h1>Notifications</h1>
 * <p>
 *     The engine, in most cases instead of trying to finder a specific class instance and method to
 *     call, makes use of "notifications" which allow any parts of the engine to notify any other
 *     part at any time of execution.
 *     <p>
 *         This is NOT related to whatever the fuck {@link Object#notify()} is about.
 *     </p>
 * </p>
 * <p>
 *     Any class which extends {@link Publisher} inherits publishing
 *     capabilities to any class which it subscribes to it. (implements {@link Subscriber})
 *     Classes which cannot directly extends Publisher can instead implement {@link PublisherInterface}
 *     and hence use the generic static utilities provided by {@link Publisher}
 *     such as to still publish notifications
 * </p>
 * <p>
 *     A notification is published with a {@link Notification} object to all attached subscribers.
 *     This class can also be the superclass of concrete implementations, and it's up to the subscriber to
 *     decipher the notification payload. However, there is also a {@link NotificationType} enum
 *     where all notification types can be categorised by a single enum before performing type casting.
 * </p>
 * <h2>Classes and interfaces</h2>
 * <ul>
 *     <li>
 *         A {@link Publisher} is a class that allows other classes
 *         to register as subscribers and receive notifications.
 *         <p>
 *             The {@link PublisherInterface} is an interface that
 *             allows classes that cannot extend {@link Publisher} to
 *             still publish notifications using its static utility methods.
 *         </p>
 *     </li>
 *     <li>
 *         A {@link Subscriber} is an interface which defines any class
 *         as one that can subscribe to notifications and handle said notifs via {@link Subscriber#onNotif(NotificationType, Notification)}
 *         <p>
 *             An {@link EphemeralSubscriber} is a special type of {@link Subscriber}
 *             which is removed after it has received its notification.
 *         </p>
 *         <p>
 *              An {@link IdempotentSubscriber} is a special type of
 *              {@link Subscriber} that guarantees that processing the same
 *              notification multiple times will produce the same result as processing it once. This is useful for
 *              notifications that might be re-triggered or re-published, ensuring consistent state.
 *         </p>
 *     </li>
 *     <li>
 *         A {@link Notification} carries data related about said notification.
 *         It can be extended to provide specific notification data.
 *     </li>
 *     <li>
 *         A {@link NotificationType} categorises different types
 *         of notifications, allowing subscribers to filter and handle specific notifs.
 *     </li>
 *     <li>
 *         A {@link PubAndSub} is a class which other classes can extend which itself
 *         extends {@link Publisher} and implements {@link Subscriber} for both capabilities
 *     </li>
 *     <li>
 *         {@link PubAndSubInterface} is the previous, but interface version for classes
 *         which cant extend {@link PubAndSub} directly
 *     </li>
 *     <li>
 *         {@link CapableSubscriber} is a specialisation of an {@link Subscriber} which is capable
 *         of returning a value via {@link CapableSubscriber#capableOnNotif(NotificationType, Notification)}
 *         and only be invoked by {@link CapablePublisher#capablePublish(NotificationType, Notification)}
 *     </li>
 *     <li>
 *         {@link CapablePublisher} is a specialisation of an {@link Publisher} which simply adds
 *         {@link CapablePublisher#capablePublish(NotificationType, Notification)} which if the return type
 *         that the implementor registers it to listen for is returned by any {@link CapableSubscriber},
 *         it returns it. (It can also normally subscribe to other notifications if no capable subscriber is present)
 *     </li>
 * </ul>
 * @author Lehlogonolo Poole
 */
package com.j3d.engine.react.pubsub;