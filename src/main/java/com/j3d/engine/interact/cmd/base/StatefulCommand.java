package com.j3d.engine.interact.cmd.base;

import com.j3d.StaticRefs;
import com.j3d.engine.interact.cmd.CommandsManager;
import com.j3d.engine.interact.input.keyboard.J3Key;
import com.j3d.engine.interact.selection.SelectionManager;
import com.j3d.ui.SafeJLabel;
import com.j3d.ui.theme.J3DTheme;
import io.github.yetnt.utils.builders.InlineHTML;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.UUID;

/**
 * A command that can be in one of two states: running or not running.
 * When a stateful command is running, it takes over the input stream and waits for a specific event to occur.
 * This event can be either the 'Enter' key being pressed, which confirms the command and executes its 'onEnter' method,
 * or the 'Escape' key being pressed, which cancels the command and executes its 'onEsc' method.
 * @implSpec While {@code CommandParser#run()} does the handling of stateful commands
 * as in registering which stateful command is running and disallowing other commands to run,
 * subcommands which are defined as stateful by design don't parse through that method. Therefore
 * in order to stay consistent with only 1 single stateful command running, the command itself within its
 * {@link Command#run(com.j3d.engine.interact.cmd.Invoker, SafeJLabel, String, Object[], java.util.ArrayList)} is required to call {@link CommandsManager#setAsCurrent(SemiStatefulCommand)}
 * so it sets itself. if this is not done {@link StatefulCommand#run(StatefulCommand, String, Object, SafeJLabel)} will exit early.
 * @param <T> The type of object that the command operates on.
 * @author Lehlogonolo Poole
 * @see CommandsManager#setAsCurrent(SemiStatefulCommand)
 * @see KeyedStatefulCommand
 */
public interface StatefulCommand<T> extends SemiStatefulCommand {
    /**
     * Called when the command is first started.
     * @param object The object that the command operates on.
     * @param label The SafeJLabel instance.
     */
    void onStart(T object, SafeJLabel label);

    /**
     * Called when the 'Enter' key is pressed.
     *
     * @param object The object that the command operates on.
     * @param label  The SafeJLabel instance.
     */
    default void onEnter(T object, SafeJLabel label) {
        fire(true);
    }

    /**
     * Called when the 'Escape' key is pressed.
     *
     * @param object The object that the command operates on.
     * @param label  The SafeJLabel instance.
     */
    default void onEsc(T object, SafeJLabel label) {
        fire(false);
    }

    default void run(StatefulCommand<?> t, String name, T object, SafeJLabel label) {
        run(t, name, object, label, null);
    }

    /**
     * Runs the stateful command.
     * @param t The stateful command that is running.
     * @param name The name of the command.
     * @param object The object that the command should operates on.
     */
    default void run(StatefulCommand<?> t, String name, T object, SafeJLabel label, String s) {
        if (!CommandsManager.isCurrentStatefulRunning(t)) return;

        // if theres a selection, clear it.
        SelectionManager.selectionMouseOwner.clearSelectionSquare();

        label.setLower(
                InlineHTML.htmlOf(
                        new InlineHTML(
                                "hit ENTER to confirm command, otherwise escape using ESC"
                                + (s == null ? "" : " | " + s)
                        )
                                .bold().italic().font(J3DTheme.TEXT_PRIMARY.color())
                ), -1
        );

        StaticRefs.throwIfNull(StaticRefs.getMainFrame()).requestFocusInWindow(); // get out of the command window focus. very important
        StaticRefs.throwIfNull(StaticRefs.getCommandParser()).disable(); // disable the command pallete input field.

        onStart(object, label); // Fire the starting stuff
        UUID esckey = java.util.UUID.randomUUID();

        // keystroke for when they hit enter
        J3Key enter = new J3Key(name + "n", true)
                .setKeyStroke(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0, false))
                .setAction(
                        new AbstractAction() {
                            @Override
                            public void actionPerformed(ActionEvent e) {
                                StaticRefs.throwIfNull(StaticRefs.getGlobalKeybinds()).removeJ3Key(esckey);
                                onEnter(object, label);
                                StaticRefs.throwIfNull(StaticRefs.getMainFrame()).repaint();
                                StaticRefs.throwIfNull(StaticRefs.getCommandParser()).enable();
                                CommandsManager.clearCurrent();
                                StaticRefs.throwIfNull(StaticRefs.getHoverLabel()).clear();
                            }
                        });
        StaticRefs.throwIfNull(StaticRefs.getGlobalKeybinds()).registerJ3Key(enter);

        // keystroke for when they bail with escape
        // Escape is already binded to something so it cant be a oneshot in practice
        // but we can replace it and immediately set it back to normal!
        J3Key key = new J3Key(
                        name + "e", true
                ).setKeyStroke(
                        KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0, false)
                ).setAction(
                        new AbstractAction() {
                            @Override
                            public void actionPerformed(ActionEvent e) {
//                                if (!CommandsManager.isCurrentStatefulRunning(t)) return;
                                StaticRefs.throwIfNull(StaticRefs.getGlobalKeybinds()).removeJ3Key(enter.getId());
                                onEsc(object, label);
                                StaticRefs.throwIfNull(StaticRefs.getMainFrame()).repaint();
                                StaticRefs.throwIfNull(StaticRefs.getCommandParser()).enable();
                                CommandsManager.clearCurrent();
                                StaticRefs.throwIfNull(StaticRefs.getHoverLabel()).clear();
                            }
                        }
                ).setId(esckey);
        StaticRefs.throwIfNull(StaticRefs.getGlobalKeybinds()).registerJ3Key(key);
    }
}