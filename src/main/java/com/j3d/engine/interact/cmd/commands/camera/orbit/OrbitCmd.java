package com.j3d.engine.interact.cmd.commands.camera.orbit;

import com.j3d.StaticConfig;
import com.j3d.StaticRefs;
import com.j3d.engine.interact.cmd.CommandsManager;
import com.j3d.engine.interact.cmd.Invoker;
import com.j3d.engine.interact.cmd.args.Subcommand;
import com.j3d.engine.interact.cmd.args.TaggedArgValue;
import com.j3d.engine.interact.cmd.base.Command;
import com.j3d.engine.interact.cmd.base.StatefulCommand;
import com.j3d.engine.math.matrix.Vector3;
import com.j3d.engine.math.rot.Rotation;
import com.j3d.engine.scene.nodes.layer.Layer;
import com.j3d.gen.settings.Settings;
import com.j3d.ui.SafeJLabel;
import com.j3d.ui.engine.EngineFrame;
import com.j3d.ui.theme.J3DTheme;
import com.j3d.ui.theme.cursors.CursorManager;
import com.j3d.ui.theme.cursors.CursorNames;
import io.github.yetnt.utils.builders.InlineHTML;
import io.github.yetnt.utils.tuple.Pair;
import org.jetbrains.annotations.NotNull;

import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.UUID;

/**
 * A no-args stateful command which orbits the camera around (itself) using {@link OrbitMouseOwner} to enable dragging
 * capabilities.
 * <p>
 *     As a {@link StatefulCommand}, {@code orbit} registers {@link KeyEvent#VK_ENTER} to finalise the rotation change
 *     and {@link KeyEvent#VK_ESCAPE} to abort the rotation change.
 * </p>
 * <p>
 *     Aliases: {@code orbit}, {@code rot}, {@code o}
 * </p>
 * @see OrbitMouseOwner
 * @see StatefulCommand
 * @see CommandsManager
 * @see Command
 * @author Lehlogonolo Poole
 */
public class OrbitCmd extends Subcommand implements StatefulCommand<Pair<Vector3, Rotation>> {
    /**
     * The mouse owner for {@link OrbitCmd} to function
     */
    public static OrbitMouseOwner orbitMouseOwner = new OrbitMouseOwner();
    /**
     * The UUID which the orbit command uses to identify stuff registered by it. i.e. events or keybinds
     */
    public UUID orbitCmdUUID = UUID.randomUUID();

    public OrbitCmd() {
        super("orbit", "Orbits the camera around itself");
        this.aliases("o", "rot", "rotate", "r").parseUsages().addNoArgUsage();
    }

    @Override
    public void run(@NotNull Invoker invoker, SafeJLabel logLabel, String aliasUsed, @NotNull Object[] args, @NotNull ArrayList<TaggedArgValue<?>> taggedArgs) {
        super.run(invoker, logLabel, aliasUsed, args, taggedArgs);
        CommandsManager.setAsCurrent(this);

        run(this, "orbitCmd",
                new Pair<>(
                        StaticRefs.getCamera().getPosition().copy(),
                        StaticRefs.getCamera().getRotation().copy()
                ), logLabel, "hit CAPS LOCK to rotate around world");
    }

    @Override
    public void onStart(Pair<Vector3, Rotation> object, SafeJLabel label) {
        orbitMouseOwner.requestOwnership();
        orbitMouseOwner.sendMouseToCentre();
        CursorManager.set(CursorNames.HAND_GRAB);
        StaticRefs.throwIfNull(StaticRefs.getMainPanel()).repaint();
        StaticRefs.throwIfNull(StaticRefs.getSceneManager()).scheduleOverlap(orbitCmdUUID, c -> label.setTextWithSeconds(
                "Use the mouse to orbit the camera around. | "+SafeJLabel.EMPH+": "
                        + SafeJLabel.EMPH + SafeJLabel.EMPH + " | " + SafeJLabel.EMPH,
                -1,
                "Sensitivity",
                new InlineHTML(Settings.cameraProperties.orbitSensitivity.getValue().toString())
                        .font(J3DTheme.TEXT_SECONDARY.color().brighter(), "8"),
                " units per mouse drag",
                StaticConfig.lock
                        ? new InlineHTML("[C]")
                            .italic().bold()
                             .font(J3DTheme.TEXT_SECONDARY.color().brighter(), "5")
                        : ""
        ));
        StaticRefs.throwIfNull(StaticRefs.getSceneManager()).layers.stream()
                .flatMap(Layer::usableLayersStream)
                .forEach(t -> t.getIdentity().add(orbitCmdUUID, (t2, d) -> {
                    StaticRefs.getCamera().lookAt(t2.getCentroid());
                }));
    }

    public void cleanup(SafeJLabel label) {
        EngineFrame.setMouseOwner(null);
        CursorManager.setDefault();
        StaticRefs.throwIfNull(StaticRefs.getSceneManager()).removeOverlap(orbitCmdUUID);
        label.clear();
        CommandsManager.clearCurrent();
        StaticRefs.throwIfNull(StaticRefs.getSceneManager()).layers.stream()
                .flatMap(Layer::usableLayersStream)
                .forEach(t -> t.getIdentity().remove(orbitCmdUUID));
    }

    @Override
    public void onEnter(Pair<Vector3, Rotation> object, SafeJLabel label) {
        StatefulCommand.super.onEnter(object, label);
        cleanup(label);
        StaticRefs.getLog().println(
                "Camera was rotated from: pos-" + object.getFirst().toCommandPaletteString() + " rot-" + object.getSecond().toLogString() + " to " + StaticRefs.getCamera().getRotation().toLogString()
        );

        StaticRefs.getCamera().setPosition(StaticRefs.getCamera().getPosition());
        StaticRefs.getCamera().setRotation(StaticRefs.getCamera().getRotation());
        // done
    }

    @Override
    public  void onEsc(Pair<Vector3, Rotation> object, SafeJLabel label) {
        StatefulCommand.super.onEsc(object, label);
        StaticRefs.getCamera().setPositionNoEvent(object.getFirst());
        StaticRefs.getCamera().setRotationNoEvent(object.getSecond());
        cleanup(label);
    }

}
