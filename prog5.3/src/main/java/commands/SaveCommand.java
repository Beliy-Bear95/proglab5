package commands;

import collection.ProductCollection;
import io.CSVWriter;

import java.io.IOException;

/**
 * Команда для сохранения коллекции в файл.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class SaveCommand extends Command {

    private final ProductCollection collection;
    private final String fileName;

    /**
     * Конструктор команды save.
     *
     * @param collection коллекция продуктов
     * @param fileName имя файла для сохранения
     */
    public SaveCommand(ProductCollection collection, String fileName) {
        super("save", "сохранить коллекцию в файл");
        this.collection = collection;
        this.fileName = fileName;
    }

    @Override
    public CommandResult execute() {
        try {
            CSVWriter.saveToFile(fileName, collection);
            return new CommandResult(true, "Коллекция сохранена");
        } catch (IOException e) {
            return new CommandResult(false, "Ошибка сохранения: " + e.getMessage());
        }
    }
}