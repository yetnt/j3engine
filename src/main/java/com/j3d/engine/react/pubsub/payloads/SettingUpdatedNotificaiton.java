package com.j3d.engine.react.pubsub.payloads;

import com.j3d.engine.react.pubsub.Notification;
import com.j3d.engine.react.pubsub.NotificationType;
import com.j3d.gen.settings.Setting;

/**
 * Event payload for when a {@link Setting} is updated via code.
 * <p>
 *     This stores the {@code oldValue} and {@code newValue} of the setting.
 * </p>
 * @see NotificationType#SETTING_CODE_UPDATED
 * @see com.j3d.gen.settings
 * @see Setting
 * @author Lehlogonolo Poole
 * @param <T> The specific type that the {@link Setting} object contains.
 */
public class SettingUpdatedNotificaiton<T> extends Notification<Setting<T>> {
    private final T newValue;
    private final T oldValue;

    public SettingUpdatedNotificaiton(Setting<T> e, T old, T newValue) {
        super(e);
        this.newValue = newValue;
        this.oldValue = old;
    }

    public T getOldValue() {
        return oldValue;
    }

    public T getNewValue() {
        return newValue;
    }
}
