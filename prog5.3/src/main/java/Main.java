import collection.ProductCollection;
import commands.CommandManager;
import commands.CommandResult;
import io.CSVReader;
import utils.InteractiveInputReader;

import java.io.*;

/**
 * Главный класс приложения.
 * Запускает программу управления коллекцией продуктов.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class Main {

    private static final String ENV_VAR_NAME = "PRODUCTS_FILE";

    /**
     * Точка входа в программу.
     *
     * @param args аргументы командной строки (не используются)
     */
    public static void main(String[] args) {
        Main app = new Main();
        app.run();
    }

    /**
     * Запускает приложение.
     */
    private void run() {

        String fileName = getFileNameFromEnv();
        if (fileName == null) {
            return;
        }
        ProductCollection collection = new ProductCollection();

        try {
            CSVReader.loadFromFile(fileName, collection);
        } catch (IOException e) {
            System.err.println("ОШИБКА при загрузке файла: " + e.getMessage());
            System.err.println("Программа будет работать с пустой коллекцией");
        }

        CommandManager commandManager = new CommandManager(collection, fileName);

        runInteractiveMode(commandManager);
    }

    /**
     * Получает имя файла из переменной окружения.
     *
     * @return имя файла или null при ошибке
     */
    private String getFileNameFromEnv() {
        String fileName = System.getenv(ENV_VAR_NAME);

        if (fileName == null || fileName.trim().isEmpty()) {
            System.err.println("\nОШИБКА: Переменная окружения " + ENV_VAR_NAME + " не задана");
            System.err.println("\nУстановите переменную окружения перед запуском программы:");
            System.err.println("  Linux/Mac: export " + ENV_VAR_NAME + "=/путь/к/файлу.csv");
            System.err.println("  Windows (CMD): set " + ENV_VAR_NAME + "=C:\\путь\\к\\файлу.csv");
            System.err.println("  Windows (PowerShell): $env:" + ENV_VAR_NAME + " = \"C:\\путь\\к\\файлу.csv\"");
            return null;
        }

        System.out.println("\n Используется файл данных: " + fileName);
        return fileName.trim();
    }

    /**
     * Запускает интерактивный режим работы с командной строкой.
     *
     * @param commandManager менеджер команд
     */
    private void runInteractiveMode(CommandManager commandManager) {
        System.out.println("\nВведите 'help' для списка доступных команд\n");

        BufferedReader consoleReader = new BufferedReader(new InputStreamReader(System.in));
        InteractiveInputReader inputReader = new InteractiveInputReader(consoleReader);
        commandManager.setInputReader(inputReader);

        while (true) {
            System.out.print("> ");
            try {
                String input = consoleReader.readLine();
                if (input == null) {
                    break;
                }

                input = input.trim();
                if (input.isEmpty()) {
                    continue;
                }

                CommandResult result = commandManager.executeCommand(input, false);

                if (result.getMessage() != null && !result.getMessage().isEmpty()) {
                    if (result.isSuccess()) {
                        System.out.println(result.getMessage());
                    } else {
                        System.err.println(result.getMessage());
                    }
                }

            } catch (IOException e) {
                System.err.println("Ошибка ввода: " + e.getMessage());
            }
        }
    }
}