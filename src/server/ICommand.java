package server;

public interface ICommand {
    void execute();
    default void undo() {}
}
