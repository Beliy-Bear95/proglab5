package commands;

import collection.ProductCollection;
import models.Product;
import utils.InteractiveInputReader;

import java.io.IOException;

/**
 * Команда для добавления элемента, если он больше максимального.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class AddIfMaxCommand extends Command implements InteractiveCommand {

    private final ProductCollection collection;
    private final CommandManager commandManager;
    private boolean fromScript = false;

    /**
     * Конструктор команды add_if_max.
     *
     * @param collection коллекция продуктов
     * @param commandManager менеджер команд
     */
    public AddIfMaxCommand(ProductCollection collection, CommandManager commandManager) {
        super("add_if_max", "добавить элемент, если он больше максимального");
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
            Product max = collection.getMax();

            if (!fromScript) {
                if (max != null) {
                    System.out.println("Текущий максимальный элемент:");
                    System.out.println(max);
                    System.out.println("Введите новый элемент (должен быть больше):");
                } else {
                    System.out.println("Коллекция пуста. Будет добавлен первый элемент:");
                }
            }

            InteractiveInputReader reader = commandManager.getInputReader();
            Product product = reader.readProduct(collection.getIdGenerator(), true);

            if (collection.addIfMax(product)) {
                return new CommandResult(true,
                        "Элемент добавлен. ID: " + product.getId() +
                                (max != null ? " (больше максимального)" : " (первый элемент)"));
            } else {
                return new CommandResult(false,
                        "Элемент не добавлен: не превышает максимальный элемент");
            }

        } catch (IOException e) {
            return new CommandResult(false, "Ошибка ввода: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            return new CommandResult(false, "Ошибка валидации: " + e.getMessage());
        }
    }
}