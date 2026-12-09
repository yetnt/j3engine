package com.j3d.engine.react.pubsub;

import com.j3d.engine.interact.cmd.base.Command;
import com.j3d.engine.interact.cmd.base.StatefulCommand;
import com.j3d.engine.interact.cmd.commands.transform.mouse.TransformMouseOwner;
import com.j3d.engine.interact.input.mouse.AlwaysMouseOwner;
import com.j3d.engine.interact.input.mouse.SnapMouseOwner;
import com.j3d.engine.interact.selection.SelectionMouseOwner;
import com.j3d.engine.react.pubsub.payloads.*;
import com.j3d.engine.scene.Camera;
import com.j3d.engine.scene.nodes.geometry.GPoint;
import com.j3d.errors.J3DError;
import com.j3d.gen.guide.GuideInfo;
import com.j3d.gen.settings.Setting;

/**
 * NotificationType is an enum that describes the possible Notifications that a Subscriber can listen for.
 * @see Notification
 * @see Subscriber
 * @see Publisher
 * @author Lehlgonolo Poole
 */
public enum NotificationType {
    /**
     * The object was selected. Broadcast by {@link SelectionMouseOwner} with a payload class of
     * {@link SelectionNotification}
     */
    X_SELECTED,
    /**
     * A Setting was updated via code specifically and needs to be broadcast to the UI
     * so that it can react and change accordingly. Broadcast by any {@link Setting}
     * with a payload class of {@link SettingUpdatedNotificaiton}
     */
    SETTING_CODE_UPDATED,
    /**
     * A Setting was updated. Broadcast by any {@link Setting} with no speciifc payload class.
     */
    SUPDATED,
    /**
     * A mouse owner has snapping enabled and the user double-right clicked to snap to some object.
     * Broadcast by {@link SnapMouseOwner} with a payload class of {@link SnapNotification}
     */
    SNAP_TO_OBJ,
    /**
     * The pivot of the transform command(s) has changed. Fired by {@link TransformMouseOwner}
     * with a payload class of {@link ChangeCentreNotification}
     */
    TRANSFORM_CHANGE_CENTRE,
    /**
     * Self-explanatory. Fired by a {@link GPoint} with a payload class of {@link GPointMovedNotification}
     */
    GPOINT_RECALC_PIVOT,
    /**
     * A command was fired. This notification doesn't guarantee the command ran successfully. Broadcast
     * by {@link Command} with a payload class of {@link CommandFiredNotification}
     */
    COMMAND_FIRED,
    /**
     * Specifically na extender of {@link StatefulCommand} has released its statefulness either by
     * the user confirming the action or cancelling. Broadcast by {@link StatefulCommand}
     * with a payload class of {@link StatefulCommandCompletedNotification}
     */
    STATEFUL_COMMAND_COMPLETED,
    /**
     * A guide step is closing. Broadcast by {@link GuideInfo} with a payload class of
     * {@link GuideInfoClosingNotification}
     */
    GUIDE_CLOSING,
    /**
     * For anything that's too lazy to use mouse owners and rather just use events to listen
     * for mouse clicks. Broadcast by {@link AlwaysMouseOwner} with a
     * payload class of {@link MouseClickNotification}
     */
    MOUSE_CLICKED,
    /**
     * Specifically for {@link com.j3d.ui.engine.floating.grid2d} and its subsequent {@link com.j3d.gen.grid.GridManager}
     * for invalidating reactive points. with the payload of {@link ReactivePointInvalidatedNotification}
     */
    REACTIVE_POINT_INVALIDATED,
    /**
     * The camera moved. Broadcast by {@link Camera} with a payload class of {@link CameraUpdatedNotification}
     */
    CAMERA_MOVED,
    /**
     * For cases where some sub system, uses {@link com.j3d.errors.ErrorHandler#emitThenThrow(J3DError)}
     * instead of {@link com.j3d.errors.ErrorHandler#handleThenThrow(J3DError)} which allows any other
     * subsystem to intercept it via the whole {@link CapableSubscriber} and {@link CapablePublisher}.
     * With a payload class of {@link EmittedErrorNotification}
     */
    EMITTED_ERROR
}
