package commands;

import collection.ProductCollection;
import models.Product;
import utils.InteractiveInputReader;

import java.io.IOException;

/**
 * Команда для удаления всех элементов, превышающих заданный.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class RemoveGreaterCommand extends Command implements InteractiveCommand {

    private final ProductCollection collection;
    private final CommandManager commandManager;
    private boolean fromScript = false;

    /**
     * Конструктор команды remove_greater.
     *
     * @param collection коллекция продуктов
     * @param commandManager менеджер команд
     */
    public RemoveGreaterCommand(ProductCollection collection, CommandManager commandManager) {
        super("remove_greater", "удалить из коллекции все элементы, превышающие заданный");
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
                System.out.println("Введите пороговый элемент:");
            }

            InteractiveInputReader reader = commandManager.getInputReader();
            Product threshold = reader.readProduct(collection.getIdGenerator(), true);

            int removedCount = collection.removeGreater(threshold);

            if (removedCount > 0) {
                return new CommandResult(true,
                        "Удалено элементов: " + removedCount);
            } else {
                return new CommandResult(true,
                        "Нет элементов, превышающих заданный");
            }

        } catch (IOException e) {
            return new CommandResult(false, "Ошибка ввода: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            return new CommandResult(false, "Ошибка валидации: " + e.getMessage());
        }
    }
}