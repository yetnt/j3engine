package com.j3d.engine.react.pubsub.payloads;

import com.j3d.engine.react.pubsub.Notification;
import com.j3d.gen.grid.ReactivePoint;

public class ReactivePointInvalidatedNotification extends Notification<ReactivePoint> {
    public ReactivePointInvalidatedNotification(ReactivePoint e) {
        super(e);
    }
}
