package com.j3d.engine.interact.cmd.commands.transform;

import com.j3d.engine.interact.cmd.Invoker;
import com.j3d.engine.interact.cmd.args.ArgSet;
import com.j3d.engine.interact.cmd.args.TaggedArgValue;
import com.j3d.engine.interact.cmd.args.TypedArg;
import com.j3d.engine.interact.cmd.base.KeyedStatefulCommand;
import com.j3d.engine.interact.cmd.base.StatefulCommand;
import com.j3d.engine.interact.cmd.commands.transform.handles.HandleType;
import com.j3d.engine.interact.cmd.commands.transform.mouse.TransformMouseOwner;
import com.j3d.engine.interact.cmd.commands.transform.mouse.TranslateMouseOwner;
import com.j3d.engine.math.matrix.Vector3;
import com.j3d.engine.react.pubsub.Notification;
import com.j3d.engine.react.pubsub.NotificationType;
import com.j3d.engine.react.pubsub.payloads.SnapNotification;
import com.j3d.engine.scene.nodes.geometry.GObject;
import com.j3d.ui.SafeJLabel;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

/**
 * A sub-command of {@link TransformCmd} who uses the handles made by {@link AbstractTransform}
 * and the key-setters provided by {@link AbstractTransform} from {@link KeyedStatefulCommand}
 * to translate a selection of points or triangles.
 * <p>
 *     As like any other implementor of {@link AbstractTransform}, {@code translate} provides the following
 *     functions based on the given input:
 *     <ul>
 *         <li>{@code (No Handle Selected) + UP/DOWN KEY} : {@code +/-Z} </li>
 *         <li>{@code (No Handle Selected) + LEFT/RIGHT KEY} : {@code +/-X}</li>
 *         <li>{@code X Handle + UP/DOWN KEY} : {@code +/-X}</li>
 *         <li>{@code Y Handle + UP/DOWN KEY} : {@code +/-Y}</li>
 *         <li>{@code Z Handle + UP/DOWN KEY} : {@code +/-Z}</li>
 *     </ul>
 * </p>
 * <p>
 *     Aliases: {@code t}, {@code trans}, {@code move}, {@code mv}, {@code m}
 * </p>
 * <p>
 *     The mouse owner for translate ({@link TranslateMouseOwner}) provides no extra drawing or logic other than handle clicking
 *     which is inherited from {@link TransformMouseOwner}
 * </p>
 * <p>
 *     Typical Usage:
 *     <pre>{@code
 *     transform t      - Translate selection in face mode
 *     transform move f - Translate selection in face mode
 *     transform mv t   - Translate selection in face mode
 *     t t v            - Translate selection in point mode
 *     t mv p           - Translate seleciton in point mode
 *     trans trans      - Translate selection in face mode
 *     }</pre>
 * </p>
 * See {@link AbstractTransform} for more information onthe distinction between point mode and face mode.
 * @see TransformCmd
 * @see AbstractTransform
 * @see KeyedStatefulCommand
 * @see StatefulCommand
 * @see TranslateMouseOwner
 * @see ArgSet
 * @see HandleType
 * @author Lehlogonolo Poole
 */
public class TranslateSelection extends AbstractTransform {

    public static TranslateMouseOwner translateMouseOwner = new TranslateMouseOwner();
    private double mult = 1;

    TranslateSelection() {
        super(
                "translate", "Translates the selection",
                "translateCmd", translateMouseOwner,
                new double[]{1, 5, 20, 0.1});
        this.aliases("t", "trans","move","mv", "m").args(
                argSet,
                new TypedArg("multiplier", "Multiplies the step sizes by the given multiplier", true, Double.class)
        ).parseUsages();

        // this arrow is only functional when no handle is selected
        setLeftKey(
                () -> null,
                (o) -> translateMouseOwner.selectedHandle != null,
                (o) -> references.forEach(
                        gpoint -> {
                            gpoint.setPivot(
                                    gpoint.getPivot().sub(new Vector3(getCurrentStepSize(), 0, 0))
                            );
                            pointReferenceConstraintChecker.updateCopy(references);
                        }
                ));


        // this arrow is only functional when no handle is selected
        setRightKey(
                () -> null,
                (o) -> translateMouseOwner.selectedHandle != null,
                (o) -> references.forEach(
                        gpoint -> {
                            gpoint.setPivot(
                                    gpoint.getPivot().add(new Vector3(getCurrentStepSize(), 0, 0))
                            );
                            pointReferenceConstraintChecker.updateCopy(references);
                        }
                ));

        setUpKey(
                () -> null,
                (o) -> false,
                (o) -> references.forEach(
                        gpoint -> {
                            if (translateMouseOwner.selectedHandle == null) {
                                gpoint.setPivot(
                                        gpoint.getPivot().add(new Vector3(0, 0, getCurrentStepSize()))
                                );
                                return;
                            }

                            gpoint.setPivot(
                                    gpoint.getPivot().add(
                                            switch (translateMouseOwner.selectedHandle.handleType()) {
                                                case HandleType.X -> new Vector3(getCurrentStepSize(), 0, 0);
                                                case HandleType.Y -> new Vector3(0, getCurrentStepSize(), 0);
                                                case HandleType.Z -> new Vector3(0, 0, getCurrentStepSize());
                                            }
                                    )
                            );
                            pointReferenceConstraintChecker.updateCopy(references);
                        }
                )
        );

        setDownKey(
                () -> null,
                (o) -> false,
                (o) -> references.forEach(
                        gpoint -> {
                            if (translateMouseOwner.selectedHandle == null) {
                                gpoint.setPivot(
                                        gpoint.getPivot().sub(new Vector3(0, 0, getCurrentStepSize()))
                                );
                                return;
                            }

                            gpoint.setPivot(
                                    gpoint.getPivot().sub(
                                            switch (translateMouseOwner.selectedHandle.handleType()) {
                                                case HandleType.X -> new Vector3(getCurrentStepSize(), 0, 0);
                                                case HandleType.Y -> new Vector3(0, getCurrentStepSize(), 0);
                                                case HandleType.Z -> new Vector3(0, 0, getCurrentStepSize());
                                            }
                                    )
                            );
                            pointReferenceConstraintChecker.updateCopy(references);
                        }
                )
        );
    }

    @Override
    public <K> void onNotif(NotificationType notificationType, Notification<K> notification) {
        super.onNotif(notificationType, notification);
        if (notificationType == NotificationType.SNAP_TO_OBJ && notification instanceof SnapNotification sp) {
            if (translateMouseOwner.isNotOwner()) return;

            GObject snap = sp.getSnap();
            Vector3 pos = snap.getPivot();

            Vector3 delta = pos.sub(center);

            references.forEach(gpoint -> gpoint.setPivot(gpoint.getPivot().add(delta)));

        }
    }

    @Override
    public double getCurrentStepSize() {
        return super.getCurrentStepSize() * mult;
    }

    @Override
    public void run(@NotNull Invoker invoker, SafeJLabel logLabel, String aliasUsed, @NotNull Object[] args, @NotNull ArrayList<TaggedArgValue<?>> taggedArgs) {
        mult = 1;
        if (args.length > 1)
            switch (args[1]) {
                case Integer integer -> mult = (double) integer;
                case Double d -> mult = d;
                default -> mult = 1;
            }
        super.run(invoker, logLabel, aliasUsed, args, taggedArgs);
    }
}
