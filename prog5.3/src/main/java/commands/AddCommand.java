package commands;

import collection.ProductCollection;
import models.Product;
import utils.IdGenerator;
import utils.InteractiveInputReader;

import java.io.IOException;

/**
 * Команда для добавления нового элемента в коллекцию.
 * ID генерируется автоматически путем поиска свободного места.
 *
 * @author Ёшин Игорь Львович
 * @version 2.0
 */
public class AddCommand extends Command implements InteractiveCommand {

    private final ProductCollection collection;
    private final CommandManager commandManager;
    private boolean fromScript = false;

    public AddCommand(ProductCollection collection, CommandManager commandManager) {
        super("add", "добавить новый элемент в коллекцию");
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
            if (!collection.getIdGenerator().canGenerate()) {
                return new CommandResult(false,
                        "Невозможно добавить элемент: все ID от " +
                                IdGenerator.getMinId() + " до " + IdGenerator.getMaxId() + " заняты");
            }

            if (!fromScript) {
                long nextId = collection.getIdGenerator().getNextId();
                System.out.println("Следующий свободный ID: " + nextId);
                System.out.println("Доступно ID: " + collection.getIdGenerator().availableIds());
                System.out.println("Введите данные для нового продукта:");
            }

            InteractiveInputReader reader = commandManager.getInputReader();

            long newId = collection.getIdGenerator().generateId();

            Product product = reader.readProduct(collection.getIdGenerator(), false);
            product.setId(newId);

            collection.add(product);
            return new CommandResult(true,
                    String.format("Продукт успешно добавлен. ID: %d (осталось свободных ID: %d)",
                            newId, collection.getIdGenerator().availableIds()));

        } catch (IllegalStateException e) {
            return new CommandResult(false, e.getMessage());
        } catch (IOException e) {
            return new CommandResult(false, "Ошибка ввода: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            return new CommandResult(false, "Ошибка валидации: " + e.getMessage());
        }
    }
}