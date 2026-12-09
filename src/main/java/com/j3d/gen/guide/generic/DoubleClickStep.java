package com.j3d.gen.guide.generic;

import com.j3d.engine.interact.input.mouse.AlwaysMouseOwner;
import com.j3d.engine.react.pubsub.Notification;
import com.j3d.engine.react.pubsub.NotificationType;
import com.j3d.engine.react.pubsub.payloads.MouseClickNotification;
import com.j3d.gen.guide.GuideInfo;

import java.awt.event.MouseEvent;

public class DoubleClickStep extends GuideInfo {

    public DoubleClickStep() {
        super(AlwaysMouseOwner.getSingleInstance());
    }

    @Override
    public <K> void onNotif(NotificationType notificationType, Notification<K> notification) {
        if (notificationType == NotificationType.MOUSE_CLICKED) {
            MouseClickNotification payload
                    = (MouseClickNotification) notification;
            MouseEvent e = payload.getEvent();
            if (e.getClickCount() != 2) return;

            close();
        }
    }
}
