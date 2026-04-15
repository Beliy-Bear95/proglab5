package commands;

/**
 * Команда для выхода из программы.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class ExitCommand extends Command {

    /**
     * Конструктор команды exit.
     */
    public ExitCommand() {
        super("exit", "завершить программу (без сохранения)");
    }

    @Override
    public CommandResult execute() {
        System.out.println("Завершение программы...");
        System.exit(0);
        return new CommandResult(true, "До свидания!");
    }
}