package com.j3d.engine.interact.input.mouse;

import com.j3d.StaticRefs;
import com.j3d.engine.react.pubsub.NotificationType;
import com.j3d.engine.react.pubsub.payloads.MouseClickNotification;
import com.j3d.ui.engine.EngineFrame;

import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public final class AlwaysMouseOwner extends MouseOwner {

    public static final AlwaysMouseOwner instance = new AlwaysMouseOwner();

    private AlwaysMouseOwner() {
        super(MOwner.ALWAYS, 2);
    }

    public static final ArrayList<MOwner> ignore = new ArrayList<>(
            List.of(
                    // this mouse owner does not fire if these ones own mouse input
                    MOwner.TRANSLATE_HANDLE, MOwner.ORBIT, MOwner.ROTATE_HANDLE, MOwner.SCALE_HANDLE
            )
    );

    public static AlwaysMouseOwner getSingleInstance() {
        return instance;
    }

    @Override
    public void mousePressed(MouseEvent e) {
        publish(NotificationType.MOUSE_CLICKED, new MouseClickNotification(this, e));
        if (ignore.contains(EngineFrame.getMouseOwner()))
            return;
        super.mousePressed(e);
        // only show if this was a right click.
        if (e.getButton() == MouseEvent.BUTTON3 && e.isPopupTrigger())
            StaticRefs.throwIfNull(StaticRefs.getMainFrame()).showContextMenu(e.getX(), e.getY());
    }
}
