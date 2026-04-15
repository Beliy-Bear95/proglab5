package commands;

import collection.ProductCollection;
import models.Product;
import java.util.List;

/**
 * Команда для вывода всех элементов коллекции.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class ShowCommand extends Command {

    private final ProductCollection collection;

    /**
     * Конструктор команды show.
     *
     * @param collection коллекция продуктов
     */
    public ShowCommand(ProductCollection collection) {
        super("show", "вывести все элементы коллекции");
        this.collection = collection;
    }

    @Override
    public CommandResult execute() {
        if (collection.isEmpty()) {
            return new CommandResult(true, "Коллекция пуста");
        }

        StringBuilder sb = new StringBuilder();
        sb.append("\n=== Элементы коллекции ===\n");

        List<Product> products = collection.getAll();
        for (int i = 0; i < products.size(); i++) {
            sb.append("\n[").append(i + 1).append("]\n");
            sb.append(products.get(i).toString()).append("\n");
        }

        sb.append("\nВсего элементов: ").append(collection.size());

        return new CommandResult(true, sb.toString());
    }
}