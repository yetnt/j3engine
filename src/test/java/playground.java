import com.j3d.engine.interact.cmd.CommandsManager;

public class playground {
    public static void main(String[] args) {
        CommandsManager.commands.getCommands().forEach(
                cmd -> {
                    System.out.println(cmd.getClass().getSimpleName());
                    System.out.println("Aliuases: " + cmd.aliases);
                    System.out.println("Args: " + cmd.args);
                    System.out.println("Usages:" );
                    cmd.getUsages().forEach(u -> System.out.println("\t (alias) " + u));
                    System.out.println();
                }
        );
        // transform command has the id cmd/transform.j3.md
    }
}
