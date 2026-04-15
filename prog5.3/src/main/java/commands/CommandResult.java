package commands;

/**
 * Класс для представления результата выполнения команды.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class CommandResult {

    private final boolean success;
    private final String message;

    /**
     * Конструктор результата.
     *
     * @param success успех выполнения
     * @param message сообщение результата
     */
    public CommandResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    /**
     * Возвращает успех выполнения.
     *
     * @return true если успешно
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Возвращает сообщение результата.
     *
     * @return сообщение
     */
    public String getMessage() {
        return message;
    }
}