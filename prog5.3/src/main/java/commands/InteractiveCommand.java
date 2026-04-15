package commands;

/**
 * Интерфейс для команд, требующих интерактивного ввода данных.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public interface InteractiveCommand {

    /**
     * Устанавливает флаг выполнения из скрипта.
     *
     * @param fromScript true если команда выполняется из скрипта
     */
    void setFromScript(boolean fromScript);
}