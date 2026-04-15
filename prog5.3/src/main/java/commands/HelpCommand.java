package commands;

import java.util.Map;

/**
 * Команда для вывода справки по всем командам.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class HelpCommand extends Command {

    private final CommandManager commandManager;

    /**
     * Конструктор команды help.
     *
     * @param commandManager менеджер команд
     */
    public HelpCommand(CommandManager commandManager) {
        super("help", "вывести справку по доступным командам");
        this.commandManager = commandManager;
    }

    @Override
    public CommandResult execute() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n=== Доступные команды ===\n\n");

        Map<String, Command> commands = commandManager.getCommands();
        for (Command cmd : commands.values()) {
            sb.append(String.format("  %-25s - %s\n", cmd.getName(), cmd.getDescription()));
        }

        sb.append("\n=== Формат ввода ===\n");
        sb.append("  add, update, add_if_max, remove_greater - требуют пошагового ввода данных\n");
        sb.append("  Для полей с выбором из enum выводится список доступных значений\n");
        sb.append("  Пустая строка = null (если null разрешен)\n");

        return new CommandResult(true, sb.toString());
    }
}