package com.j3d.engine.interact.cmd.commands.clipboard;

import com.j3d.StaticRefs;
import com.j3d.engine.interact.cmd.CommandsManager;
import com.j3d.engine.interact.cmd.Invoker;
import com.j3d.engine.interact.cmd.args.Subcommand;
import com.j3d.engine.interact.cmd.args.TaggedArgValue;
import com.j3d.engine.interact.cmd.args.TypedArg;
import com.j3d.engine.math.matrix.Vector3;
import com.j3d.engine.react.actions.VoidAction;
import com.j3d.engine.scene.copy.CopyProperties;
import com.j3d.engine.scene.copy.InvalidCopyException;
import com.j3d.engine.scene.nodes.Thing;
import com.j3d.engine.scene.nodes.geometry.*;
import com.j3d.ui.SafeJLabel;
import io.github.yetnt.utils.collection.buckets.Buckets;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class PasteCmd extends Subcommand {
    public PasteCmd() {
        super(
                "paste",
                "Pastes a selection"
        );
        this.aliases("pt", "p").args(
                new TypedArg(
                        "severConnections", "Whether connections should be severed", true,
                        Boolean.class)
        ).addNoArgUsage().parseUsages();
    }

    @Override
    public void run(@NotNull Invoker invoker, SafeJLabel logLabel, String aliasUsed, @NotNull Object[] args, @NotNull ArrayList<TaggedArgValue<?>> taggedArgs) {
        super.run(invoker, logLabel, aliasUsed, args, taggedArgs);
        ArrayList<GObject> copied = StaticRefs.throwIfNull(StaticRefs.getSceneManager()).getClipboard();
        if (copied.isEmpty()) {
            logLabel.setText("Nothing to paste");
            return;
        }

        // get the arg

        boolean softDependencies = true;
        if (args.length > 0 && args[0] instanceof Boolean b) {
            softDependencies = b;
        }

        // set the stuff
        CopyProperties copyProperties = CopyProperties
                .builder(copied)
                .softDependencies(softDependencies)
                .build();

        // split
        ArrayList<ArrayList<GObject>> buckets =
                // tris depend on lines & points
                // lines, curves, polylines and polygons depend on points.
                Buckets.of(copied, GPoint.class, GLine.class, GTri.class, GCurve.class, GPolyline.class, GPolygon.class);

        try {
            for (ArrayList<GObject> bucket : buckets) {
                for (GObject obj : bucket) {
                    obj.copy(copyProperties);
                }
            }
        } catch (InvalidCopyException e) {
            // clean.
            copyProperties.getCopiesAsObjects().forEach(GObject::deleteSelf);
            logLabel.setText("Stopped paste due to invalid copy");
            return;
        }

        // gather all copied shiz
        ArrayList<GObject> copies = copyProperties.getCopiesAsObjects();

        // do smth idk, offset on the x?
        Vector3 offset = Vector3.acrossX(10);

        Thing thing = new Thing(
                StaticRefs.throwIfNull(StaticRefs.getSceneManager()).usableLayer(),
                "copied" + copies.size()
                );

        Thing.moveObjects(copies, thing);

        VoidAction v = thing.translate(offset);

        v.run();
        // dont commit to history so only the user's movement gets commited.
//        SceneManager.history.add(v);

        StaticRefs.throwIfNull(StaticRefs.getHoverLabel()).setText("Paste complete");

        // and now deselect everything.
        StaticRefs.throwIfNull(StaticRefs.getSceneManager()).deselectAll();

        // select the thing
        StaticRefs.throwIfNull(StaticRefs.getSceneManager()).select(thing);

        // and now run translate!
        StaticRefs.throwIfNull(StaticRefs.getCommandParser()).run(
                CommandsManager.commands.transform,
                new ArrayList<>(List.of("translate","p")),
                new ArrayList<>(List.of(
                        new TaggedArgValue<>("copied").setName("string").setType(String.class)
                )),
                this
        );
    }
}
