package com.j3d.engine.interact.input.keyboard;

import com.j3d.StaticConfig;
import com.j3d.StaticRefs;
import com.j3d.engine.interact.selection.SelectionUI;
import com.j3d.engine.interact.selection.SelectionUtils;
import com.j3d.ui.engine.EngineFrame;
import io.github.yetnt.utils.tuple.Pair;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * A class that manages the key bindings for the application. It allows for easy addition and removal
 * of key bindings, and handles the actions associated with each key binding.
 * @implSpec This does not include accelerators defined by {@link EngineFrame}.
 * Those are keybinds which cannot be changed and are listed within {@link KeyBindings#prohibited}
 * @author Lehlogonolo Poole
 * @see EngineFrame
 * @see J3Key
 * @see InputMap
 * @see ActionMap
 */
public class KeyBindings {

    private final InputMap inputMap;
    private final ActionMap actionMap;

    /**
     * List of registered keys.
     */
    private final ArrayList<J3Key> keys = new ArrayList<>();

    public static ArrayList<KeyStroke> globalKeyStrokes = new ArrayList<>();

    /**
     * A list of prohibited key bindings that should not be added to the input and action maps. This is used to prevent
     * common key bindings that would interfere with the application's functionality from being added by the user.
     * <p>
     *     These are defined by {@link EngineFrame#jMenuBar1} using accelerators.
     * </p>
     */
    private ArrayList<KeyStroke> prohibited = new ArrayList<>();

     /**
     * Flattens a {@link MenuElement} into a stream of {@link JMenuItem}s.
     * @param m The menu element to flatten.
     * @return A stream of JMenuItems.
     */
    public static Stream<JMenuItem> flatten(MenuElement m) {
        return switch (m) {
            case JMenu jm -> Arrays.stream(jm.getSubElements())
                    .flatMap(KeyBindings::flatten);
            case JPopupMenu popup -> Arrays.stream(popup.getSubElements())
                    .flatMap(KeyBindings::flatten);
            case JMenuItem item -> Stream.of(item);
            case null, default -> Stream.empty();
        };
    }

    public KeyBindings(@NotNull EngineFrame e) {
        this(e.getDrawPanel().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW), e.getDrawPanel().getActionMap());

        StringBuilder sb = new StringBuilder();
        prohibited = Arrays
                .stream(
                        e.getJMenuBar().getSubElements()
                ).flatMap(KeyBindings::flatten)
                .map(JMenuItem::getAccelerator)
                .filter(Objects::nonNull)
                .peek((s) -> sb.append("\t").append(s).append("\n"))
                .collect(Collectors.toCollection(ArrayList::new));
        globalKeyStrokes.addAll(prohibited);
        // remove last \n
        sb.deleteCharAt(sb.length() - 1);
        StaticRefs.getLog().println("prohibited keys: \n" + sb);

        GlobalKeybinds.SELECT_SUBTRACT_DOWN.getKey().linkTo(
                GlobalKeybinds.SELECT_SUBTRACT_UP.getKey(),
                0
        );

        GlobalKeybinds.SELECT_UNION_DOWN.getKey().linkTo(
                GlobalKeybinds.SELECT_UNION_UP.getKey(),
                KeyEvent.SHIFT_DOWN_MASK
        );

        for (GlobalKeybinds key : GlobalKeybinds.values()) {
            globalKeyStrokes.add(key.getKey().getKeyStroke());
            if (key.hasAddDownMask())
                rJ3Key(
                        new J3Key(
                                key.getKey().getName() + "onRelease",
                                KeyStroke.getKeyStroke(
                                        key.getKey().getKeyStroke().getKeyCode(),
                                        key.getKey().getKeyStroke().getModifiers(),
                                        true
                                ),
                                new AbstractAction() {
                                    @Override
                                    public void actionPerformed(ActionEvent e) {
                                        if (commandPaletteFocusOwner() || !StaticConfig.movementControls) return;
                                        StaticRefs.getCamera().event();
                                    }
                                }
                        )
                );

            rJ3Key(
                    key.getKey()
            );
        }
    }

    public static ArrayList<KeyStroke> getGlobalKeyStrokes() {
        return globalKeyStrokes;
    }

    /** Initialises the key bindings for the application.
     * @param im the input map to use for key bindings
     * @param am the action map to use for key bindings
     */
    public KeyBindings(InputMap im, ActionMap am) {
        inputMap = im;
        actionMap = am;
    }


    /**
     * Registers a J3Key. unsafely.
     * @implSpec This bypasses all the hecks and guard rails. Specifically for when they've already been
     * checked or if we're in {@link #KeyBindings(InputMap, ActionMap)}
     * where we're implementing the default trusted keys.
     * @param key the J3Key to register
     */
    private void rJ3Key(J3Key key) {
        keys.add(key);
        inputMap.put(key.getKeyStroke(), key.getId());
        actionMap.put(
                key.getId(),
                new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        if (key.isOneShot()) removeJ3Key(key.getId());
                        key.call(e);
                    }
                });
    }

    /**
     * Registers a J3Key
     * @param key the J3Key to register
     */
    public void registerJ3Key(J3Key key) {
        if (keys.contains(key)) {
            StaticRefs.getLog().error("Attempted to add duplicate J3Key: " + key.getName());
            return;
        }
        if (prohibited.contains(key.getKeyStroke())) {
            StaticRefs.getLog().error("Attempted to add prohibited key binding: " + key.getKeyStroke());
            return;
        }
        if (keys.stream().anyMatch(k -> k.getKeyStroke().equals(key.getKeyStroke()))) {
            StaticRefs.getLog().error("Attempted to add duplicate key binding: " + key.getKeyStroke() + " matches with " + (
                    keys.stream().filter(k -> k.getKeyStroke().equals(key.getKeyStroke()))
                            .map(J3Key::getName)
                            .collect(Collectors.joining(", "))
                    ));
            return;
        }
        if (keys.stream().anyMatch(k -> k.getName().equals(key.getName()))) {
            StaticRefs.getLog().error("Attempted to add duplicate key name: " + key.getName());
            return;
        }
        rJ3Key(key);
    }

    private void updateLinks(@NotNull J3Key leader, KeyStroke newKeyStroke) {
        if (leader.getLink() == null) return;
        Pair<J3Key, Integer> child = leader.getLink();
        inputMap.remove(child.getFirst().getKeyStroke());
        //noinspection MagicConstant
        child.getFirst().setKeyStroke(
                KeyStroke.getKeyStroke(
                        newKeyStroke.getKeyCode(),
                        child.getSecond() | newKeyStroke.getModifiers(),
                        child.getFirst().getKeyStroke().isOnKeyRelease()
                )
        );
        inputMap.put(child.getFirst().getKeyStroke(), child.getFirst().getId());
        updateLinks(child.getFirst(), newKeyStroke);
    }

    /**
     * Inspects whether the leader of a chain of keystroke's updated modifier
     * will clash or cause a clash with any 1 child keystroke.
     * <p>
     *     Preamble : {@link KeyEvent} are bit masks, meaning combinations are just the bitwise OR
     *     and two combinations such as {@code SHIFT | SHIFT} become {@code SHIFT}
     * </p>
     *      <p>
     *          In essence a conflict is made when the bitwise OR of the leader's modifiers with
     *          any child modifier is equal to the leader modifier.
     *          <pre>{@code
     *          (leaderMod | childMod) == leaderMod
     *          }</pre>
     *      </p>
     * <p>
     *     Say we have the following test cases, where the first keystroke is the leader and the rest are childrten.
     *     <pre>{@code
     *      1. (I) -> (SHIFT + I) -> (CTRL + I)
     *      2. (P) -> (ALT + P) -> (SHIFT + P)
     *      3. K -> (CTRL + K) -> (ALT + K)
     *      }</pre>
     *      And we'd like to rebind the leader of each link to {@code ALT + O}, {@code SHIFT + S} and {@code CTRL + ALT + J}
     *      respectively. (We Only care about the SHIFT, CTRL, ALT, ALT_GRADE and META modifiers, so the letters themselves
     *      will be ignored and replaced with a question mark to represent the letter)
     *      <p>
     *          In link 1 it becomes
     *          <pre>{@code
     *          (ALT + ?) -> (SHIFT + ALT + ?) -> (CTRL + ALT + ?)
     *          }</pre>
     *          No child's modifier conflicts with the leader key's modifier. This is a valid change.
     *      </p>
     *      <p>
     *          In link 2
     *          <pre>{@code
     *          (SHIFT + ?) -> (ALT + SHIFT + ?) -> (SHIFT + SHIFT + ?)
     *          // The 2 shifts simplify to a singular shift via bitwise OR
     *          (SHIFT + ?) -> (ALT + SHIFT + ?) -> (SHIFT + ?)
     *          }</pre>
     *          Here due to the simplification, the leader conflicts with the last child. This is an invalid
     *          case.
     *      </p>
     *      <p>
     *          In link 3
     *          <pre>{@code
     *          (CTRL + ALT + ?) -> (CTRL + CTRl + ALT + ?) -> (ALT + CTRL + ALT + ?)
     *          // Again the duplicate shifts OR together
     *          (CTRL + ALT + ?) -> (CTRL + ALT + ?) -> (CTRL + ALT + ?)
     *          }</pre>
     *          This link, obviously also produces conflicts, accept both children conflict with the parent node.
     *      </p>
     * </p>
     * And this method, simply checks for these.
     * @implNote Multiple children can reference
     * the same keystroke however the leader of the keychain must be unique from it's children.
     * And its important to know that if the {@link KeyStroke#isOnKeyRelease()} is different for both keys
     * they are classified as 2 different keys and do not trigger this method.
     * @param leader The leader in question.
     * @return Whether any child modifier of this key clash with said key or not.
     * @see KeyStroke
     * @see KeyEvent
     * @see J3Key
     */
    public static boolean childModifiersClash(@NotNull J3Key leader) {
        if (leader.getLink() == null) return false;
        int leaderModifier = leader.getKeyStroke().getModifiers();

        J3Key child = leader.getLink().getFirst();
        while (child != null) {
            if (
                    ((child.getKeyStroke().getModifiers() | leaderModifier) == leaderModifier)
                    && child.getKeyStroke().isOnKeyRelease() == leader.getKeyStroke().isOnKeyRelease()
            ) return true;
            child = child.getLink() == null ? null : child.getLink().getFirst();
        }
        return false;
    }

    /**
     * Updates the keystroke of a J3Key. If an existing J3Key with the same keystroke is found,
     * it swaps the 2 keys.
     * @param old The old keystroke of this key.
     * @param key The key in question
     * @return An {@link UpdatedJ3Key} object that indicates the result of the update.
     */
    public UpdatedJ3Key rebindJ3KeyKeystroke(KeyStroke old, @NotNull J3Key key) {
        if (prohibited.contains(key.getKeyStroke())) {
            StaticRefs.getLog().error("Attempted to add prohibited key binding: " + key.getKeyStroke());
            key.setKeyStroke(old);
            return new UpdatedJ3Key();
        }
        if (childModifiersClash(key)) {
            StaticRefs.getLog().error("Attempted to update a leader key with a new modifier that would cause a collision with a child key.");
            key.setKeyStroke(old);
            return new UpdatedJ3Key();
        }
        inputMap.remove(old);
        J3Key other = null;
        // since there is only ever a single key which can be matched, this while executes once.
        while (keys.stream().filter(k -> !k.getId().equals(key.getId())).anyMatch(k -> k.getKeyStroke().equals(key.getKeyStroke()))) {
            // swap, so set that J3Key to act on this old keystroke and same for the input map.
            J3Key dupeKey = keys.stream().filter(k -> k.getKeyStroke().equals(key.getKeyStroke())).findFirst().orElse(null);
            if (dupeKey == null) break;
            inputMap.remove(dupeKey.getKeyStroke());
            dupeKey.setKeyStroke(old);
            inputMap.put(old, dupeKey.getId());
            other = dupeKey;
            updateLinks(dupeKey, old);
        }
        inputMap.put(key.getKeyStroke(), key.getId());
        updateLinks(key, key.getKeyStroke());
        return new UpdatedJ3Key().success().swappedWith(other);
    }

    /**
     * Removes a J3Key
     * @param id the id of the J3Key to remove
     * @return the J3Key that was removed
     */
    public J3Key removeJ3Key(UUID id) {
        J3Key key = keys.stream().filter(k -> k.getId().equals(id)).findFirst().orElse(null);
        if (key == null) return null;
        keys.remove(key);
        inputMap.remove(key.getKeyStroke());
        actionMap.remove(key.getId());
        return key;
    }

    /**
     * Removes a J3Key
     * @param id the id of the J3Key to remove
     */
    public void removeJ3KeyConsumer(UUID id) {
        J3Key key = keys.stream().filter(k -> k.getId().equals(id)).findFirst().orElse(null);
        if (key == null) return;
        keys.remove(key);
        inputMap.remove(key.getKeyStroke());
        actionMap.remove(key.getId());
    }

    /** Returns the action map containing the actions bound to keys.
     * @return the action map
     */
    public ActionMap getActionMap() {
        return actionMap;
    }

    /** Returns the input map containing the key bindings.
     * @return the input map
     */
    public InputMap getInputMap() {
        return inputMap;
    }

    public static AbstractAction clearInferredSelectionType = new AbstractAction() {
        @Override
        public void actionPerformed(ActionEvent e) {
            SelectionUI.inferredSelection = SelectionUtils.InferredSelectionType.NONE;
        }
    };

    public static boolean commandPaletteFocusOwner() {
        return StaticRefs.throwIfNull(StaticRefs.getMainFrame()).getCommandPalette()
                .inputField.isFocusOwner() && !StaticRefs.throwIfNull(StaticRefs.getMainPanel()).isFocusOwner();
    }

    /**
     * UpdatedJ3Key is a return object of {@link KeyBindings#rebindJ3KeyKeystroke(KeyStroke, J3Key)}
     * which represents the result of the update.
     * @author Lehlogonolo Poole
     * @see KeyBindings#rebindJ3KeyKeystroke(KeyStroke, J3Key)
     * @see J3Key
     */
    public static class UpdatedJ3Key {
        /**
         * Whether this key was swapped with an existing key of the same keystroke.
         */
        public boolean swapped = false;
        /**
         * If {@link UpdatedJ3Key#swapped} is true, this holds the J3Key of the other key.
         * Otherwise null.
         */
        public J3Key otherKey = null;
        /**
         * Whether the keystroke was successfully changed.
         */
        public boolean keyChangeSuccess = false;

        /**
         * Default constructor for {@link UpdatedJ3Key}.
         */
        public UpdatedJ3Key() {
        }

        /**
         * Marks the key as successfully changed.
         * @return The UpdatedJ3Key object for chaining.
         * @implSpec This is not for object readers to use only instantiators.
         */
        public UpdatedJ3Key success() {
            this.keyChangeSuccess = true;
            return this;
        }

        /**
         * Marks the key as swapped with another key
         * @param key the other key
         * @return The UpdatedJ3Key object for chaining.
         * @implSpec This is not for object readers to use only instantiators.
         */
        public UpdatedJ3Key swappedWith(J3Key key) {
            if (key == null) return this;
            this.swapped = true;
            this.otherKey = key;
            return this;
        }
    }

}
