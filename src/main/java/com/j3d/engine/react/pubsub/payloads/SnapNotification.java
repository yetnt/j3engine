package com.j3d.engine.react.pubsub.payloads;

import com.j3d.engine.interact.input.mouse.SnapMouseOwner;
import com.j3d.engine.react.pubsub.Notification;
import com.j3d.engine.scene.nodes.geometry.GObject;

/**
 * Represents an event payload specifically for snapping operations, carrying information
 * about the {@link GObject} that is being snapped to.
 * <p>
 *     This stores the {@link GObject} that is being snapped to.
 * </p>
 * @see SnapMouseOwner
 * @see GObject
 * @author Lehlogonolo Poole
 */
public class SnapNotification extends Notification<SnapMouseOwner> {
    private final GObject snap;
    /**
     * Default Constructor for Notification
     *
     * @param e The initiator of the broadcast.
     * @param snap The object to snap to.
     */
    public SnapNotification(SnapMouseOwner e, GObject snap) {
        super(e);
        this.snap = snap;
    }

    /**
     * Retrieves the {@link GObject} that this payload indicates should be snapped to.
     *
     * @return The {@link GObject} target for the snap operation.
     */
    public GObject getSnap() {
        return snap;
    }
}
