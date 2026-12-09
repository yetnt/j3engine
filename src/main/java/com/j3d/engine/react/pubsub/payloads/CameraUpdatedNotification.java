package com.j3d.engine.react.pubsub.payloads;

import com.j3d.StaticRefs;
import com.j3d.engine.math.matrix.Vector3;
import com.j3d.engine.math.rot.Rotation;
import com.j3d.engine.react.pubsub.Notification;
import com.j3d.engine.scene.Camera;

public class CameraUpdatedNotification extends Notification<Camera> {

    private Vector3 position;
    private Rotation rotation;

    public CameraUpdatedNotification(Vector3 pos, Rotation rot) {
        super(StaticRefs.getCamera());
        this.position = pos;
        this.rotation = rot;
    }

    public Rotation getRotation() {
        return rotation;
    }

    public Vector3 getPosition() {
        return position;
    }
}
