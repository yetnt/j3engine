package com.j3d.engine.react.pubsub.payloads;

import com.j3d.engine.interact.cmd.CommandParser;
import com.j3d.engine.interact.cmd.Commands;
import com.j3d.engine.interact.cmd.Invoker;
import com.j3d.engine.interact.cmd.args.TaggedArgValue;
import com.j3d.engine.interact.cmd.base.Command;
import com.j3d.engine.interact.cmd.base.StatefulCommand;
import com.j3d.engine.react.pubsub.Notification;
import com.j3d.engine.react.pubsub.NotificationType;

import java.util.ArrayList;

/**
 * Event payload for when any command has been fired.
 * <p>
 *     This notification stores:
 *     <ul>
 *         <li> The {@link Command} instance of the command being fired (the publisher of the notification) </li>
 *         <li> The {@link Invoker} which describes the invocation of the command </li>
 *         <li> The {@code aliasUsed} to invoke the command </li>
 *         <li> The {@code argsCopy[]} to view the arguments that got passed into the command </li>
 *         <li> The {@code taggedArgsCopy} to view the tagged arguments that got passed into the command </li>
 *     </ul>
 * </p>
 * @implSpec
 * <p>
 *     A command being "fired" does not mean the command actually ran to completion. In some cases it may have
 *     exited early due to some configuration not being available or otherwise it is itself a stateful command
 *     and is technically still running. This notification is fired at the very beginning of any command regardless
 *     of whether it may fail or not.
 * </p>
 * <br>
 * <p>
 *     If specifically need to listen for when a {@link StatefulCommand} has completed, listen for
 *     {@link NotificationType#STATEFUL_COMMAND_COMPLETED} using the payload {@link StatefulCommandCompletedNotification}
 *     instead. However it does not have any of these details other than the command who
 * </p>
 * @see Command
 * @see Commands
 * @see NotificationType#COMMAND_FIRED
 * @see Invoker
 * @see CommandParser
 * @author Lehlogonolo Poole
 */
public class CommandFiredNotification extends Notification<Command> {
    private final Invoker invoker;
    private final String aliasUsed;
    private final Object[] argsCopy;
    private final ArrayList<TaggedArgValue<?>> taggedArgsCopy;

    public CommandFiredNotification(Command cmd, Invoker i, String alias, Object[] args, ArrayList<TaggedArgValue<?>> taggedArgs) {
        super(cmd);
        invoker = i;
        aliasUsed = alias;
        argsCopy = args.clone();
        taggedArgsCopy = (ArrayList<TaggedArgValue<?>>) taggedArgs.clone();
    }

    public Command getCommand() {
        return getPublisher();
    }

    public Invoker getInvoker() {
        return invoker;
    }

    public ArrayList<TaggedArgValue<?>> getTaggedArgsCopy() {
        return taggedArgsCopy;
    }

    public Object[] getArgsCopy() {
        return argsCopy;
    }

    public String getAliasUsed() {
        return aliasUsed;
    }
}
