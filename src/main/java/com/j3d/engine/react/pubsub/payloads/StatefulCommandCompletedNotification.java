package com.j3d.engine.react.pubsub.payloads;

import com.j3d.engine.interact.cmd.base.SemiStatefulCommand;
import com.j3d.engine.interact.cmd.base.StatefulCommand;
import com.j3d.engine.react.pubsub.Notification;
import com.j3d.engine.react.pubsub.NotificationType;

/**
 * Event payload for when a {@link StatefulCommand} has completed its execution.
 * <p>
 *     This stores the {@link StatefulCommand} that completed and the {@link CompletionType}
 *     indicating how it completed (e.g., by user pressing Enter or by being cancelled).
 * </p>
 * @see NotificationType#STATEFUL_COMMAND_COMPLETED
 * @see StatefulCommand
 * @see CompletionType
 * @author Lehlogonolo Poole
 */
public class StatefulCommandCompletedNotification extends Notification<SemiStatefulCommand> {

    private final CompletionType completionType;

    public StatefulCommandCompletedNotification(SemiStatefulCommand e, boolean userHitEnter) {
        super(e);
        completionType = userHitEnter ? CompletionType.ENTER : CompletionType.CANCEL;
    }

    public CompletionType getCompletionType() {
        return completionType;
    }

    /**
     * Represents the manner in which a {@link StatefulCommand} completed its execution. however if the given
     * only implements as high as {@link SemiStatefulCommand} it will always be {@link #ENTER}
     */
    public enum CompletionType {
        /**
         * Indicates the command completed because the user pressed Enter,
         * signifying a successful or intended completion.
         */
        ENTER,
        /**
         * Indicates the command was cancelled, either by the user or programmatically,
         * before reaching a successful completion state.
         */
        CANCEL
    }
}
