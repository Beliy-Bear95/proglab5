package commands;

import collection.ProductCollection;
import models.Person;
import models.Product;
import utils.InteractiveInputReader;

import java.io.IOException;
import java.util.List;

/**
 * Команда для фильтрации элементов по владельцу.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class FilterByOwnerCommand extends Command implements InteractiveCommand {

    private final ProductCollection collection;
    private final CommandManager commandManager;
    private boolean fromScript = false;

    /**
     * Конструктор команды filter_by_owner.
     *
     * @param collection коллекция продуктов
     * @param commandManager менеджер команд
     */
    public FilterByOwnerCommand(ProductCollection collection, CommandManager commandManager) {
        super("filter_by_owner", "вывести элементы, значение поля owner которых равно заданному");
        this.collection = collection;
        this.commandManager = commandManager;
    }

    @Override
    public void setFromScript(boolean fromScript) {
        this.fromScript = fromScript;
    }

    @Override
    public CommandResult execute() {
        try {
            if (!fromScript) {
                System.out.println("Введите данные владельца для фильтрации:");
            }

            InteractiveInputReader reader = commandManager.getInputReader();
            Person owner = reader.readPersonForFilter();

            List<Product> filtered = collection.filterByOwner(owner);

            if (filtered.isEmpty()) {
                return new CommandResult(true,
                        "Нет элементов с владельцем: " + owner.getName());
            }

            StringBuilder sb = new StringBuilder();
            sb.append("\n=== Элементы с владельцем '").append(owner.getName()).append("' ===\n");
            for (int i = 0; i < filtered.size(); i++) {
                sb.append("\n[").append(i + 1).append("]\n");
                sb.append(filtered.get(i).toString()).append("\n");
            }
            sb.append("\nНайдено элементов: ").append(filtered.size());

            return new CommandResult(true, sb.toString());

        } catch (IOException e) {
            return new CommandResult(false, "Ошибка ввода: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            return new CommandResult(false, "Ошибка валидации: " + e.getMessage());
        }
    }
}