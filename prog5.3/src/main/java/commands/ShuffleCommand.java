package commands;

import collection.ProductCollection;

/**
 * Команда для перемешивания элементов коллекции.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class ShuffleCommand extends Command {

    private final ProductCollection collection;

    /**
     * Конструктор команды shuffle.
     *
     * @param collection коллекция продуктов
     */
    public ShuffleCommand(ProductCollection collection) {
        super("shuffle", "перемешать элементы коллекции в случайном порядке");
        this.collection = collection;
    }

    @Override
    public CommandResult execute() {
        if (collection.isEmpty()) {
            return new CommandResult(false, "Коллекция пуста, нечего перемешивать");
        }

        collection.shuffle();
        return new CommandResult(true, "Элементы коллекции перемешаны");
    }
}