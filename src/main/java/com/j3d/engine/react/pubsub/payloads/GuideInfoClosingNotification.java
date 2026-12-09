package com.j3d.engine.react.pubsub.payloads;

import com.j3d.engine.react.pubsub.Notification;
import com.j3d.engine.react.pubsub.NotificationType;
import com.j3d.gen.guide.GuideFlow;
import com.j3d.gen.guide.GuideInfo;

import java.util.UUID;

/**
 * Event payload for when a {@link GuideInfo} receives the event it was listening to, and hence needs to request
 * a close of itself from the {@link GuideFlow}. This event is fired by {@link GuideFlow} receives this event
 * and decides whether {@link GuideFlow} can close.
 * <p>
 *     This stores nothing more than the UUID of the GuideInfo that is closing.
 * </p>
 * @see com.j3d.gen.guide
 * @see GuideInfo
 * @see GuideFlow
 * @see NotificationType#GUIDE_CLOSING
 * @author Lehlogonolo Poole
 */
public class GuideInfoClosingNotification extends Notification<GuideInfo> {

    private final UUID uuid;

    public GuideInfoClosingNotification(GuideInfo e) {
        super(e);
        this.uuid = e.getId();
    }

    public UUID getId() {
        return uuid;
    }
}
