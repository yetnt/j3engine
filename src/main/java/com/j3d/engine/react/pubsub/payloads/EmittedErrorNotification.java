package com.j3d.engine.react.pubsub.payloads;

import com.j3d.engine.react.pubsub.Notification;
import com.j3d.errors.ErrorHandler;
import com.j3d.errors.J3DError;

public class EmittedErrorNotification extends Notification<ErrorHandler> {
    private final J3DError error;

    public EmittedErrorNotification(ErrorHandler errorHandler, J3DError error) {
        super(errorHandler);
        this.error = error;
    }

    public J3DError getError() {
        return error;
    }
}
