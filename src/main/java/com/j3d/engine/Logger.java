package com.j3d.engine;

import com.j3d.StaticConfig;
import com.j3d.StaticRefs;
import com.j3d.errors.J3DError;
import com.j3d.errors.severity.J3DFatal;
import com.j3d.errors.severity.J3DInfo;
import com.j3d.errors.severity.J3DMild;
import com.j3d.errors.severity.J3DWarning;
import io.github.yetnt.utils.builders.AnsiColour;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

/**
 * The Logger class provides a simple logging utility.
 * It supports logging messages to both the console and the {@link com.j3d.ui.engine.floating.DebugPanel#logTextArea}
 * This class includes methods for standard logging, error logging, and clearing the log area.
 * @author Lehlogonolo Poole
 * @see com.j3d.storage.files.engine.EngineFiles#logFile
 * @see com.j3d.ui.engine.floating.DebugPanel#logTextArea
 * @see StaticRefs
 */
public final class Logger {
    // Prefix for standard log messages
    private static final String PREFIX = "[J3D] ";
    // Prefix for error log messages
    private static final String ERROR_PREFIX = "!![J3D-ERR] ";
    // The JTextArea where log messages will be displayed (if provided)
    private JTextArea logArea = null;

    /**
     * Constructs a Logger instance with the specified JTextArea.
     */
    public Logger() {
    }

    public void setLogArea(JTextArea logArea) {
        this.logArea = logArea;
    }

    /**
     * Gets the current timestamp in the format &lt;HH:MM:SS&gt;.
     *
     * @return The current timestamp as a string.
     */
    @NotNull
    private String getTimestamp() {
        return "<" + java.time.LocalTime.now().format(DateTimeFormatter.ISO_LOCAL_TIME) + ">";
    }

    public String appendIfTest(String message) {
        return StaticConfig.test && !(message.contains("[TEST]")) && !(message.contains("[SHUTDOWN]")) ? "\t | " : "";
    }

    /**
     * Logs a standard message. The message is prefixed with {@code [J3D]} and
     * printed to the console. If a JTextArea is provided, the message
     * is also appended to it.
     *
     * @param message The message to log.
     */
    public void println(String message) {
        String logMessage = PREFIX + message + "\n";
        StaticRefs.getEngineFiles().logFile.writeLn(appendIfTest(message) + getTimestamp() + " " + PREFIX + message);
        System.out.print(
                message.contains("[TEST]") && message.contains("Passed: ") ?
                        AnsiColour.print(appendIfTest(message) + logMessage, AnsiColour.FORE.GREEN, AnsiColour.FONT.BOLD)
                        : message.contains("[TEST]") && message.contains("started") ?
                        AnsiColour.print(appendIfTest(message) + logMessage, AnsiColour.FONT.UNDERLINE)
                        : message.contains("[SHUTDOWN]") ?
                        AnsiColour.print(appendIfTest(message) + logMessage, AnsiColour.FONT.BOLD, AnsiColour.BACK.BRIGHT_PURPLE, AnsiColour.FORE.BLACK)
                        : AnsiColour.print(appendIfTest(message) + logMessage, AnsiColour.FORE.BRIGHT_CYAN, AnsiColour.FONT.ITALIC)
        );
        if (logArea != null) {
            logArea.append(appendIfTest(message) + logMessage + getTimestamp() + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        }
    }

    public void uiPrintLn(String message) {
        println("[UI] " + message);
    }

    public void cmdPrintln(String s) {
        println("[CMD] " + s);
    }

    public void stPrintln(String s) {
        println("[START-UP] Quick Access Panel was used to open via: " + s);
    }

    /**
     * Logs an error message. The message is prefixed with {@code [J3D-ERR]} and
     * printed to the error console. If a JTextArea is provided, the message
     * is also appended to it.
     *
     * @param message The error message to log.
     */
    public void error(String message) {
        String errorMessage = ERROR_PREFIX + message + "\n";
        StaticRefs.getEngineFiles().logFile.writeLn(appendIfTest(message) + getTimestamp() + " " + ERROR_PREFIX + message);
        System.err.print(appendIfTest(message) + errorMessage);
        if (logArea != null) {
            logArea.append(appendIfTest(message) + errorMessage + getTimestamp() + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        }
    }

    /**
     * Clears the log area. If a `JTextArea` is provided, its content is cleared.
     */
    public void clear() {
        if (logArea != null) {
            logArea.setText("");
        }
    }

    public void error(@NotNull J3DError err) {
        String message = switch (err) {
            case J3DMild i -> "!![MILD] ";
            case J3DWarning w -> "!![WARN] ";
            case J3DInfo i -> "!!![INFO] ";
            case J3DFatal f -> "!!![FATAL] ";
            default -> ERROR_PREFIX;
        } + "[" + err.errorCode() + "]("+err.getClass().getSimpleName() +") " + err.getMessage() +
                ( err.getCause() != null ?
                        " - (threw " + err.getCause().getClass().getSimpleName() + ") " +
                                err.getCause().getMessage() + " \n" +
                                Arrays.stream((err.getCause().getStackTrace()))
                                        .map(StackTraceElement::toString)
                                        .map(s -> "\t" + s + "\n")
                                        .reduce("", String::concat)
                        : ""
                );
        String errorMessage = message + "\n";
        StaticRefs.getEngineFiles().logFile.writeLn(appendIfTest(message) + "\n" + getTimestamp() + " " + message + "\n");
        System.err.print(appendIfTest(message) + errorMessage);
        if (err instanceof J3DFatal && err.getCause() != null) {
            err.getCause().printStackTrace(System.err);
        }
        if (!(err instanceof J3DMild) && logArea != null) {
            logArea.append(appendIfTest(message) + errorMessage + getTimestamp() + "\n");
        }
    }

    public void testPrintln(String s) {
        println("[TEST] " + s);
    }
}