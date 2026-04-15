package commands;

/**
 * Абстрактный класс для всех команд.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public abstract class Command {

    /** Имя команды */
    protected final String name;

    /** Описание команды */
    protected final String description;

    /** Аргументы команды */
    protected String[] arguments;

    /**
     * Конструктор команды.
     *
     * @param name имя команды
     * @param description описание команды
     */
    public Command(String name, String description) {
        this.name = name;
        this.description = description;
    }

    /**
     * Возвращает имя команды.
     *
     * @return имя команды
     */
    public String getName() {
        return name;
    }

    /**
     * Возвращает описание команды.
     *
     * @return описание команды
     */
    public String getDescription() {
        return description;
    }

    /**
     * Устанавливает аргументы команды.
     *
     * @param arguments аргументы команды
     */
    public void setArguments(String[] arguments) {
        this.arguments = arguments;
    }

    /**
     * Выполняет команду.
     *
     * @return результат выполнения
     */
    public abstract CommandResult execute();
}