package commands;

import collection.ProductCollection;

/**
 * Команда для очистки коллекции.
 *
 * @author Ёшин Игорь Львович
 * @version 1.0
 */
public class ClearCommand extends Command {

    private final ProductCollection collection;

    /**
     * Конструктор команды clear.
     *
     * @param collection коллекция продуктов
     */
    public ClearCommand(ProductCollection collection) {
        super("clear", "очистить коллекцию");
        this.collection = collection;
    }

    @Override
    public CommandResult execute() {
        int oldSize = collection.size();
        collection.clear();
        return new CommandResult(true, "Коллекция очищена. Удалено элементов: " + oldSize);
    }
}