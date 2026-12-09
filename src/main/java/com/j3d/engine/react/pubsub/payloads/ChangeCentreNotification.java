package com.j3d.engine.react.pubsub.payloads;

import com.j3d.engine.interact.cmd.commands.transform.mouse.TransformMouseOwner;
import com.j3d.engine.math.ScreenPoint;
import com.j3d.engine.react.pubsub.Notification;
import com.j3d.engine.react.pubsub.NotificationType;

/**
 * Event payload for when the centre of a transformation changes.
 * <p>
 *     This stores the {@link ScreenPoint} of where the user clicked to change the centre to.
 * </p>
 * @see NotificationType#TRANSFORM_CHANGE_CENTRE
 * @see TransformMouseOwner
 * @see ScreenPoint
 * @author Lehlogonolo Poole
 */
public class ChangeCentreNotification extends Notification<TransformMouseOwner> {
    private ScreenPoint mousePos;

    public ChangeCentreNotification(TransformMouseOwner e, ScreenPoint position) {
        super(e);
        this.mousePos = position;
    }

    public ScreenPoint getMousePos() {
        return mousePos;
    }
}
