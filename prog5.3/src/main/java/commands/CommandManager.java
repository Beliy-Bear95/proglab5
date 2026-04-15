package commands;

import collection.ProductCollection;
import utils.InteractiveInputReader;
import java.util.HashMap;
import java.util.Map;

/**
 * Менеджер команд. Отвечает за регистрацию и выполнение команд.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class CommandManager {

    private final Map<String, Command> commands;
    private final ProductCollection collection;
    private final String dataFileName;
    private InteractiveInputReader inputReader;

    /**
     * Конструктор менеджера команд.
     *
     * @param collection коллекция продуктов
     * @param dataFileName имя файла с данными
     */
    public CommandManager(ProductCollection collection, String dataFileName) {
        this.commands = new HashMap<>();
        this.collection = collection;
        this.dataFileName = dataFileName;
        registerCommands();
    }

    /**
     * Регистрирует все команды.
     */
    private void registerCommands() {
        register(new HelpCommand(this));
        register(new InfoCommand(collection));
        register(new ShowCommand(collection));
        register(new AddCommand(collection, this));
        register(new UpdateCommand(collection, this));
        register(new RemoveByIdCommand(collection));
        register(new ClearCommand(collection));
        register(new SaveCommand(collection, dataFileName));
        register(new ExecuteScriptCommand(this));
        register(new ExitCommand());
        register(new AddIfMaxCommand(collection, this));
        register(new ShuffleCommand(collection));
        register(new RemoveGreaterCommand(collection, this));
        register(new FilterByOwnerCommand(collection, this));
        register(new FilterLessThanOwnerCommand(collection, this));
        register(new FilterGreaterThanPartNumberCommand(collection));
    }

    /**
     * Регистрирует одну команду.
     *
     * @param command команда для регистрации
     */
    public void register(Command command) {
        commands.put(command.getName(), command);
    }

    /**
     * Устанавливает ридер для интерактивного ввода.
     *
     * @param inputReader ридер
     */
    public void setInputReader(InteractiveInputReader inputReader) {
        this.inputReader = inputReader;
    }

    /**
     * Возвращает текущий ридер.
     *
     * @return ридер
     */
    public InteractiveInputReader getInputReader() {
        return inputReader;
    }

    /**
     * Выполняет команду из строки.
     *
     * @param commandLine строка с командой
     * @param fromScript флаг, выполняется ли команда из скрипта
     * @return результат выполнения
     */
    public CommandResult executeCommand(String commandLine, boolean fromScript) {
        if (commandLine == null || commandLine.trim().isEmpty()) {
            return new CommandResult(false, "Пустая команда");
        }

        String[] parts = commandLine.trim().split("\\s+");
        String commandName = parts[0].toLowerCase();
        String[] args = parts;

        Command command = commands.get(commandName);
        if (command == null) {
            return new CommandResult(false, "Неизвестная команда: " + commandName);
        }

        command.setArguments(args);

        if (command instanceof InteractiveCommand) {
            ((InteractiveCommand) command).setFromScript(fromScript);
        }

        try {
            return command.execute();
        } catch (Exception e) {
            return new CommandResult(false, "Ошибка выполнения: " + e.getMessage());
        }
    }

    /**
     * Возвращает карту всех команд.
     *
     * @return карта команд
     */
    public Map<String, Command> getCommands() {
        return commands;
    }
}