package server;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Composite implementation of {@link ICommand} that groups multiple commands
 * and executes them sequentially as a single command.
 */
public class CompositeCommand implements ICommand {
    private final List<ICommand> commands = new ArrayList<>();

    public void addCommand(ICommand command) {
        if (command != null) {
            commands.add(command);
        }
    }

    public void removeCommand(ICommand command) {
        commands.remove(command);
    }

    public List<ICommand> getCommands() {
        return Collections.unmodifiableList(commands);
    }

    @Override
    public void execute() {
        for (ICommand command : commands) {
            command.execute();
        }
    }

    @Override
    public void undo() {
        for (int i = commands.size() - 1; i >= 0; i--) {
            commands.get(i).undo();
        }
    }
}
