package com.j3d.engine.interact.cmd.commands.macro;

import com.j3d.StaticRefs;
import com.j3d.engine.interact.cmd.Invoker;
import com.j3d.engine.interact.cmd.args.Subcommand;
import com.j3d.engine.interact.cmd.args.TaggedArgValue;
import com.j3d.engine.interact.cmd.args.TypedArg;
import com.j3d.engine.interact.macros.MacroRecorder;
import com.j3d.ui.SafeJLabel;
import io.github.yetnt.utils.builders.InlineHTML;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.util.ArrayList;

public class RecordCmd extends Subcommand {
    public RecordCmd() {
        super("record", "Record a new macro");
        this.aliases("new").args(
                new TypedArg(
                        "macroName", "The macro name",
                        false, String.class
                )
        ).parseUsages();
    }

    @Override
    public void run(@NotNull Invoker invoker, SafeJLabel logLabel, String aliasUsed, @NotNull Object[] args, @NotNull ArrayList<TaggedArgValue<?>> taggedArgs) {
        super.run(invoker, logLabel, aliasUsed, args, taggedArgs);
        if (args.length < 1) {
            logLabel.setText("Not enough arguments given. Usage: "
                    + aliasUsed + " "
                    + getUsages().stream().findAny().orElse(""));
            return;
        }

        String name = (String) args[0];

        MacroRecorder mr = StaticRefs.getMacroUtils().getMacroRecorder();

        if (mr.isRecording()) {
            logLabel.setText("A macro is already being recorded! (This will be ignored)");
            return;
        }

        if (StaticRefs.getMacroUtils().getMacros().containsKey(name)) {
            int opt = JOptionPane.showConfirmDialog(
                    StaticRefs.throwIfNull(StaticRefs.getMainFrame()),
                    "A macro with the name \"" + name + "\" already exists. "
                            + "Do you want to override it?"
            );
            if (opt == JOptionPane.NO_OPTION) {
                logLabel.setText("Macro didn't start. (Name already exists)");
                return;
            }
        }

        logLabel.setText(
                "Recording macro " + SafeJLabel.EMPH + ". Use " + SafeJLabel.EMPH + " to stop recording.",
                new InlineHTML(name).bold().italic(),
                new InlineHTML("macro end").bold().italic().font("4")
                );

        mr.record(name);
    }
}
