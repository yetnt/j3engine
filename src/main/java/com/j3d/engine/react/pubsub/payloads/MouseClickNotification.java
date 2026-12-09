package com.j3d.engine.react.pubsub.payloads;

import com.j3d.engine.interact.input.mouse.AlwaysMouseOwner;
import com.j3d.engine.react.pubsub.Notification;
import com.j3d.engine.react.pubsub.NotificationType;

import java.awt.event.MouseEvent;

/**
 * Event payload for when a mouse click occurs.
 * <p>
 *     This stores the {@link MouseEvent} that occurred.
 * </p>
 * @see NotificationType#MOUSE_CLICKED
 * @see AlwaysMouseOwner
 * @author Lehlogonolo Poole
 */
public class MouseClickNotification extends Notification<AlwaysMouseOwner> {
    private final MouseEvent event;

    public MouseClickNotification(AlwaysMouseOwner owner, MouseEvent event) {
        super(owner);
        this.event = event;
    }

    public MouseEvent getEvent() {
        return event;
    }

}
