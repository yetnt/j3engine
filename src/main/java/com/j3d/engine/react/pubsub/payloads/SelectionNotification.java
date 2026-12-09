package com.j3d.engine.react.pubsub.payloads;

import com.j3d.engine.interact.selection.SelectionManager;
import com.j3d.engine.interact.selection.SelectionMouseOwner;
import com.j3d.engine.interact.selection.SelectionUtils;
import com.j3d.engine.math.ScreenPoint;
import com.j3d.engine.react.pubsub.Notification;
import com.j3d.engine.react.pubsub.NotificationType;
import com.j3d.engine.scene.nodes.geometry.GObject;
import io.github.yetnt.utils.tuple.SamePair;

import java.util.HashSet;

/**
 *  Event payload for when objects are selected.
 * <p>
 *     This stores the {@link HashSet} of {@link GObject}s that have been selected.
 * </p>
 * @see NotificationType#X_SELECTED
 * @see SelectionMouseOwner
 * @see SelectionManager
 * @see GObject
 * @author Lehlogonolo Poole
 */
public class SelectionNotification extends Notification<SelectionMouseOwner> {

    private final HashSet<GObject> selectedSet;
    private final SamePair<ScreenPoint> screenPoints;
    private final SelectionUtils.InferredSelectionType inferredSelectionType;

    /**
     * Default Constructor for Notification
     *
     * @param e The initiator of the broadcast.
     */
    public SelectionNotification(SelectionMouseOwner e, HashSet<GObject> selected, ScreenPoint[] screenPnts, SelectionUtils.InferredSelectionType inferredSelection) {
        super(e);
        selectedSet = new HashSet<>(selected);
        screenPoints = new SamePair<>(screenPnts[0], screenPnts[1]);
        inferredSelectionType = inferredSelection;
    }

    public HashSet<GObject> getSelectedSet() {
        return selectedSet;
    }

    public SamePair<ScreenPoint> getScreenPoints() {
        return screenPoints;
    }

    public SelectionUtils.InferredSelectionType getInferredSelectionType() {
        return inferredSelectionType;
    }
}
