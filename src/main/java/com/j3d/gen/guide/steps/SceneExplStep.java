package com.j3d.gen.guide.steps;

import com.j3d.engine.interact.input.mouse.AlwaysMouseOwner;
import com.j3d.engine.react.pubsub.Notification;
import com.j3d.engine.react.pubsub.NotificationType;
import com.j3d.engine.react.pubsub.payloads.MouseClickNotification;
import com.j3d.gen.guide.Anchor;
import com.j3d.gen.guide.GuideInfo;
import com.j3d.gen.guide.GuidePanelAdapter;
import com.j3d.ui.theme.J3DTheme;
import io.github.yetnt.utils.builders.InlineHTML;

import javax.swing.*;
import java.awt.event.MouseEvent;

public class SceneExplStep extends GuideInfo {

    public SceneExplStep() {
        super(
                AlwaysMouseOwner.getSingleInstance()
        );
    }

    @Override
    public void build(GuidePanelAdapter adapter) {
        guideCounter(adapter);

        genericText(adapter, "(Double click to continue)");

        addCompAt(
                adapter,
                new JLabel(
                        new InlineHTML(
                                "What you're viewing in front of you is the scene, "
                                + "where all your 3D objects will be rendered.")
                                .addLn(InlineHTML.LINE_BREAK)
                                .addLn(
                                        "You can use the W, A, S, D keys to move your camera around. "
                                        + "and additionally Q and E for up and down."
                                )
                                .addLn(InlineHTML.LINE_BREAK)
                                .addLn(
                                        "If the movement is too slow you can change it in your settings "
                                        + " (by going to File > Settings or using the keybind ALT+S)"
                                )
                                .wrapDiv(300)
                                .font(
                                        J3DTheme.TEXT_PRIMARY.color(),
                                        "5"
                                )
                                .wrapHTML()
                ),
                Anchor.CENTRE | Anchor.WEST,
                Anchor.offsetRight(50), 0
        );

        // right side of screen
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
