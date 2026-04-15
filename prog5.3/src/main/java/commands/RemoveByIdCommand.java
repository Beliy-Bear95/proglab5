package commands;

import collection.ProductCollection;
import utils.InputValidator;

/**
 * Команда для удаления элемента по ID.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class RemoveByIdCommand extends Command {

    private final ProductCollection collection;

    /**
     * Конструктор команды remove_by_id.
     *
     * @param collection коллекция продуктов
     */
    public RemoveByIdCommand(ProductCollection collection) {
        super("remove_by_id", "удалить элемент из коллекции по id");
        this.collection = collection;
    }

    @Override
    public CommandResult execute() {
        try {
            if (arguments.length < 2) {
                return new CommandResult(false,
                        "Не указан ID. Использование: remove_by_id id");
            }

            long id = InputValidator.parseLong(arguments[1], "id");

            if (collection.removeById(id)) {
                return new CommandResult(true, "Продукт с ID " + id + " успешно удален");
            } else {
                return new CommandResult(false, "Продукт с ID " + id + " не найден");
            }

        } catch (NumberFormatException e) {
            return new CommandResult(false, e.getMessage());
        }
    }
}