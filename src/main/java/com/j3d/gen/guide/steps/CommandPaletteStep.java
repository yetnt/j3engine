package com.j3d.gen.guide.steps;

import com.j3d.engine.interact.cmd.CommandsManager;
import com.j3d.engine.interact.cmd.commands.camera.orbit.OrbitCmd;
import com.j3d.engine.react.pubsub.Notification;
import com.j3d.engine.react.pubsub.NotificationType;
import com.j3d.engine.react.pubsub.payloads.StatefulCommandCompletedNotification;
import com.j3d.gen.guide.Anchor;
import com.j3d.gen.guide.GuideInfo;
import com.j3d.gen.guide.GuidePanelAdapter;
import com.j3d.ui.theme.J3DTheme;
import io.github.yetnt.utils.builders.InlineHTML;

import javax.swing.*;

public class CommandPaletteStep extends GuideInfo {
    public CommandPaletteStep() {
        super(
                CommandsManager.commands
        );
    }

    @Override
    public void build(GuidePanelAdapter adapter) {
        guideCounter(adapter);
        genericText(adapter, "(Type \"camera orbit\" in the command palette and hit Enter to continue)");

        addCompAt(
                adapter,
                new JLabel(
                        new InlineHTML(
                                "The command palette (the input field below) is a powerful way to use the engine"
                        )
                                .add(
                                        " other than just it's UI. A command by itself can either be \"stateless\" meaning"
                                )
                                .add(
                                        " it just shows output and nothing more, or \"stateful\", where it requires you to do "
                                ).add(
                                        "something like move your mouse or click your arrow keys. Each command will tell you"
                                ).add(
                                        " when your input is needed."
                                )
                                .addLn(InlineHTML.LINE_BREAK)
                                .add(
                                        "You can start typing letters into the palette to discover commands. once you finish a valid "
                                ).add(
                                        "command name, it will display the next input you should type to successfully enter the command. "
                                )
                                .add(
                                        "Once you have your command, hit ENTER to execute it. "
                                )
                                .addLn(InlineHTML.LINE_BREAK)
                                .add(
                                        "(You can further more, use the up and down arrow "
                                )
                                .add(
                                        "keys to go back to commands you executed before, and if you're in the palette and need to exit you can hit ESC "
                                ).add(
                                        "so you stop typing. You can also use the right arrow key to autocomplete a command name or argument string)"
                                )
//                                .addLn(InlineHTML.LINE_BREAK)
                                .wrapDiv(280)
                                .bold()
                                .font(
                                        J3DTheme.TEXT_PRIMARY.color(),
                                        "4"
                                )
                                .wrapHTML()
                ),
                Anchor.WEST | Anchor.CENTRE
                , Anchor.offsetRight(50), Anchor.offsetUp(10)
        );

        addCompAt(
                adapter,
                new JLabel(
                        new InlineHTML(
                                "The input a command can take usually looks like this (refer to Documentation for more thorough details on Command Arguments) "
                        )
                                .addLn(InlineHTML.LINE_BREAK)
                                .add(new InlineHTML("<vector3>", true).bold())
                                .add(" - A position or direction. This is in the form of (number, number, number). like ")
                                .add(new InlineHTML("(10, 3, -24)").bold().italic())
                                .addLn(InlineHTML.LINE_BREAK)
                                .add(new InlineHTML("<string>", true).bold())
                                .add(" - simply input that is between a pair of double quotes. like ")
                                .add(new InlineHTML("\"my string\"").bold().italic())
                                .addLn(InlineHTML.LINE_BREAK)
                                .add(new InlineHTML("<number>", true).bold())
                                .add(" - simply a number. (if it needs a whole number, it will say integer) like ")
                                .add(new InlineHTML("10").bold().italic())
                                .addLn(InlineHTML.LINE_BREAK)
                                .add(new InlineHTML("<boolean>", true).bold())
                                .add(" - either true or false. like ")
                                .add(new InlineHTML("true").bold().italic())
                                .addLn(InlineHTML.LINE_BREAK)
                                .add(new InlineHTML("<point>/<line>/<tri>/<curve>/<thing>", true).bold())
                                .add(" - an object that is currently selected in the scene. These you need to type out the UUID id of the object. these can be found within the properties panel. an Exmaple would be ")
                                .add(new InlineHTML("a7e58b1c-2d3f-4a5b-6c7d-8e9f0a1b2c3d").bold().italic())
                                .add(" without the quotes, this isn't a string")
                                .addLn(InlineHTML.LINE_BREAK)
                                .addLn("And alot more input")
                                .addLn(InlineHTML.LINE_BREAK)
                                .wrapDiv(280)
//                                .bold()
                                .font(
                                        J3DTheme.TEXT_PRIMARY.color(),
                                        "4"
                                )
                                .wrapHTML()
                ),
                Anchor.EAST | Anchor.CENTRE,
                Anchor.offsetRight(100), Anchor.offsetDown(40)
        );

        System.out.println("d");
    }

    @Override
    public <K> void onNotif(NotificationType notificationType, Notification<K> notification) {
        if (notificationType == NotificationType.STATEFUL_COMMAND_COMPLETED) {
            StatefulCommandCompletedNotification
                    payload =(StatefulCommandCompletedNotification) notification;
            if (payload.getPublisher() instanceof OrbitCmd) {
                close();
            }
        }
    }
}
