package commands;

import collection.ProductCollection;
import models.Product;
import utils.InputValidator;

import java.util.List;

/**
 * Команда для фильтрации элементов, у которых partNumber больше заданного.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class FilterGreaterThanPartNumberCommand extends Command {

    private final ProductCollection collection;

    /**
     * Конструктор команды filter_greater_than_part_number.
     *
     * @param collection коллекция продуктов
     */
    public FilterGreaterThanPartNumberCommand(ProductCollection collection) {
        super("filter_greater_than_part_number",
                "вывести элементы, значение поля partNumber которых больше заданного");
        this.collection = collection;
    }

    @Override
    public CommandResult execute() {
        try {
            if (arguments.length < 2) {
                return new CommandResult(false,
                        "Не указан partNumber. Использование: filter_greater_than_part_number partNumber");
            }

            StringBuilder partNumberBuilder = new StringBuilder();
            for (int i = 1; i < arguments.length; i++) {
                if (i > 1) partNumberBuilder.append(" ");
                partNumberBuilder.append(arguments[i]);
            }
            String partNumber = partNumberBuilder.toString();

            if (partNumber.isEmpty()) {
                return new CommandResult(false, "partNumber не может быть пустым");
            }

            List<Product> filtered = collection.filterGreaterThanPartNumber(partNumber);

            if (filtered.isEmpty()) {
                return new CommandResult(true,
                        "Нет элементов с partNumber больше: " + partNumber);
            }

            StringBuilder sb = new StringBuilder();
            sb.append("\n=== Элементы с partNumber больше '").append(partNumber).append("' ===\n");
            for (int i = 0; i < filtered.size(); i++) {
                sb.append("\n[").append(i + 1).append("]\n");
                sb.append(filtered.get(i).toString()).append("\n");
            }
            sb.append("\nНайдено элементов: ").append(filtered.size());

            return new CommandResult(true, sb.toString());

        } catch (Exception e) {
            return new CommandResult(false, "Ошибка: " + e.getMessage());
        }
    }
}