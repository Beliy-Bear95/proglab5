package commands;

import collection.ProductCollection;
import java.time.format.DateTimeFormatter;

/**
 * Команда для вывода информации о коллекции.
 *
 * @author Ёшин Игорь Львович
 * @version 2.0
 */
public class InfoCommand extends Command {

    private final ProductCollection collection;
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss z");

    /**
     * Конструктор команды info.
     *
     * @param collection коллекция продуктов
     */
    public InfoCommand(ProductCollection collection) {
        super("info", "вывести информацию о коллекции");
        this.collection = collection;
    }

    @Override
    public CommandResult execute() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n=== Информация о коллекции ===\n");
        sb.append("Тип коллекции: ").append(collection.getStack().getClass().getName()).append("\n");
        sb.append("Дата инициализации: ").append(
                collection.getInitializationDate().format(FORMATTER)).append("\n");
        sb.append("Количество элементов: ").append(collection.size()).append("\n");

        return new CommandResult(true, sb.toString());
    }
}