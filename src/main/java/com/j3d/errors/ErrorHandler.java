package com.j3d.errors;

import com.j3d.StaticRefs;
import com.j3d.engine.react.events.CapableEventEmitter;
import com.j3d.engine.react.events.CapableEventListener;
import com.j3d.engine.react.events.EventPayload;
import com.j3d.engine.react.events.EventType;
import com.j3d.engine.react.events.payloads.EmittedErrorEventPayload;
import com.j3d.errors.severity.*;
import com.j3d.ui.engine.J3Splash;
import io.github.yetnt.utils.tuple.Pair;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.util.ArrayList;

/**
 *  Centralized error handling mechanism for J3Engine.
 * <p>
 *     This class provides methods to handle various types of {@link J3DError}s,
 *     categorising them by their severity (mild, warning, fatal) and performing
 *     appropriate actions such as logging, displaying user messages, or
 *     terminating the application. It also supports temporarily ignoring
 *     specific error types.
 * </p>
 * @see J3DError
 * @see J3ErrSeverity
 * @author Lehlogonolo Poole
 */
public final class ErrorHandler extends CapableEventEmitter<Boolean> {

    public ErrorHandler() {
        super(Boolean.class);
    }

    private final ArrayList<Class<?>> ignored = new ArrayList<>();

    /**
     * Registers a specific {@link J3DError} class to be ignored by the error handler.
     * When an error of the registered class type is encountered by the {@link #handle(J3DError)} method,
     * it will be consumed (removed from the ignore list) and no further action will be taken.
     * This effectively makes the next occurrence of that specific error type to be silently handled.
     * @implSpec A maximum of 10 error classes can be registered for ignoring at any given time.
     * Attempting to register more will result in a {@link RuntimeException}.
     *
     * @param <T> The type of {@link J3DError} to ignore.
     * @param err The {@code Class} object of the {@link J3DError} to be ignored.
     * @throws RuntimeException if more than 10 error classes are attempted to be ignored.
     */
    public <T extends J3DError> void ignore(Class<T> err) {
        if (ignored.size() >= 10) {
            throw new RuntimeException(
                    "Too many exceptions are being ignored... rethink strategy."
            );
        }
        ignored.add(err);
        StaticRefs.getLog().println(
                "[IGNORE-ERR(registered)] The next "
                + err.getSimpleName() +
                " Error has been registered to be ignored."
        );
    }

    /**
     * Handles a given {@link J3DError}, processing it based on its type and severity.
     * <p>
     * If the error is registered to be ignored, that is handled
     * <p>
     * Otherwise, the error is processed based on its specific type:
     * <ul>
     *     <li>{@link J3DMild}: The error is printed to the application's log.</li>
     *     <li>{@link J3DWarning}: The error is printed to the application's log, and a warning message
     *         dialogue is displayed to the user.</li>
     *     <li>{@link J3DFatal}: The error is printed to the application's log, and a fatal error message
     *         dialogue is displayed to the user. If the fatal error's {@code terminate()} method returns true,
     *         an additional message is shown, and the application is terminated via {@code System.exit(1)}.</li>
     *     <li>Any other {@link J3DError} type (that is also an instance of {@link J3ErrSeverity}):
     *         The error is simply printed to the application's log.</li>
     * </ul>
     *
     * @param err The {@link J3DError} instance to be handled.
     */
    public boolean handle(@NotNull J3DError err) {
//        String msg = logHead+ err.getMessage() + " - " +  ( err.cause != null ? err.cause.getMessage() : "");

        if (ignored.contains(err.getClass())) {
            ignored.remove(err.getClass());
            StaticRefs.getLog().println(
                    "[IGNORE-ERR(consumed)] " + err.getClass().getSimpleName()
                    + " has been consumed."
            );
            return true;
        }
        switch (err) {
            case J3DMild j3m -> {
                // mild errors only get printed to the log as the user need not know of this.
                StaticRefs.getLog().error(err);
            }
            case J3DWarning _ -> {
                // Warnings get printed to the log, user debug log and also a little box to the user.
                StaticRefs.getLog().error(err);
                JOptionPane.showMessageDialog(StaticRefs.throwIfNull(StaticRefs.getMainFrame()), err.getMessage(), "Warning", JOptionPane.WARNING_MESSAGE);
            }
            case J3DInfo _ -> {
                // Warnings get printed to the log, user debug log and also a little box to the user.
                StaticRefs.getLog().error(err);
                JOptionPane.showMessageDialog(StaticRefs.throwIfNull(StaticRefs.getMainFrame()), err.getMessage(), "Info", JOptionPane.INFORMATION_MESSAGE);
            }
            case J3DFatal j3f -> {
                // Fatal errors are unrecoverable.
                if (J3Splash.isPlaying())
                    J3Splash.stop();
                StaticRefs.getLog().error(err);

                JOptionPane.showMessageDialog(StaticRefs.getMainFrame(), err.getMessage(), "Fatal Error " + err.errorCode(), JOptionPane.ERROR_MESSAGE);
                if (j3f.terminate()) {
                    JOptionPane.showMessageDialog(StaticRefs.getMainFrame(),
                            "Due to the nature of the previous error, the app cannot continue in this state and will shut down.",
                            "Fatal Error " + err.errorCode(), JOptionPane.ERROR_MESSAGE);
                    System.exit(1);
//                    throw err;
                }
            }
            default ->  {
                StaticRefs.getLog().error(err);
                StaticRefs.getLog().error(
                        "An error was found and handled (" + err.getClass() + ") but it did not implement"
                        + " any of the severity interfaces (J3DMild, J3DWarning, J3DFatal)."
                );
            }
        }

        return false;
    }

    /**
     * Handles a given {@link J3DError} using the {@link #handle(J3DError)} method
     * and then re-throws it.
     *
     * @implNote This might seem a bit counterintuitive, however it's useful in the case where
     * we still need to tell the user that an error happened but say for resolving a warning
     * that occurred something up the call stack needs to catch said error hence it needs to be
     * thrown. Obviously this won't apply to {@link J3DFatal} errors which will call
     * {@link System#exit(int)}
     * @implSpec Only use if its confirmed something up the stack will definitely catch this error.
     *
     * @param err The {@link J3DError} instance to be handled and thrown.
     * @throws J3DError The same {@link J3DError} instance that was passed in,
     *                   after it has been processed by the {@link #handle(J3DError)} method.
     */
    public void handleThenThrow(J3DError err) throws J3DError {
        if (!handle(err))
            throw err;
    }

    /**
     * Broadcasts an {@link EventType#EMITTED_ERROR} event to registered listeners before re-throwing the error.
     * <p>
     * Unlike {@link #handleThenThrow(J3DError)},  this method uses
     * {@link CapableEventEmitter} to query registered {@link CapableEventListener} instances via
     * {@link #capableBroadcast(EventType, EventPayload)}.
     * </p>
     * <p>
     * This allows listeners to intercept the error and return a {@link Boolean} response indicating whether
     * standard handling should be suppressed or executed:
     * <ul>
     *     <li>If no {@link CapableEventListener} is present to intercept the event, it falls back to {@link #handleThenThrow(J3DError)}.</li>
     *     <li>If a listener intercepts the event, its boolean result dictates subsequent handling before throwing.</li>
     * </ul>
     * If the listener return a boolean {@code true} result, the error is considered handled and is never thrown
     * </p>
     *
     * @param err The {@link J3DError} instance to be emitted and thrown.
     * @throws J3DError The error passed in, thrown after event emission and handling.
     * @see CapableEventEmitter
     * @see CapableEventListener
     * @see EmittedErrorEventPayload
     * @see #handleThenThrow(J3DError)
     * @implSpec For {@link CapableEventListener}, the error is only considered "handled" if the listener returns
     * a boolean {@code true} value.
     * @implNote To allow shit that might want to intercept an error that it doesn't have control over but it may cause
     */
    public void emitThenThrow(J3DError err) throws J3DError {
        Pair<CapableEventListener<Boolean>, Boolean> t = capableBroadcast(EventType.EMITTED_ERROR, new EmittedErrorEventPayload(this, err));
        if (t == null) {
            handleThenThrow(err);
            return;
        }
        if (t.getSecond() instanceof Boolean b) {
            if (!b) {
                handleThenThrow(err);
            } else return;
        }
        handleThenThrow(err);

    }
}
