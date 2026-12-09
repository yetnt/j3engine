package com.j3d.ui.settings.panels;

import com.j3d.engine.react.pubsub.Notification;
import com.j3d.engine.react.pubsub.NotificationType;
import com.j3d.gen.settings.Setting;

import javax.swing.*;

/**
 * Abstract base class for UI panels that represent and allow modification of a specific {@link Setting}.
 * This class provides a common structure for panels that display and interact with a setting,
 * ensuring that the panel is linked to its corresponding setting object.
 *
 * @param <T> The type of {@link Setting} that this panel represents. It must extend {@link Setting}
 *            and its value type must be {@code R}.
 * @param <R> The type of the value held by the {@link Setting} ({@code T}).
 * @author Lehlogonolo Poole
 */
public abstract sealed class AbstractPanel<T extends Setting<R>, R> extends JPanel implements SettingPanel
permits BooleanValueSPanel, ButtonGroupSPanel, EnterValueSPanel, NumberValueSPanel, PopoutSPanel {

    /**
     * The {@link Setting} object that this panel represents and interacts with.
     */
    protected final T setting;

    public AbstractPanel(T setting) {
        super();
        this.setting = setting;
        setting.subscribe(this);
    }

    @Override
    public <K> void onNotif(NotificationType notificationType, Notification<K> notification) {

    }

    @Override
    public void calculate() {

    }
}
