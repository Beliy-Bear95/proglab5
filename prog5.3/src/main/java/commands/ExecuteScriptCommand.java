package commands;

import utils.InteractiveInputReader;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;

/**
 * Команда для выполнения скрипта из файла.
 * Поддерживает вложенные скрипты с защитой от рекурсии.
 * При выполнении скрипта данные для команд читаются из файла, без интерактивных приглашений.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class ExecuteScriptCommand extends Command {

    private final CommandManager commandManager;
    private static final Set<String> executingScripts = new HashSet<>();
    private static final int MAX_DEPTH = 20;

    /**
     * Конструктор команды execute_script.
     *
     * @param commandManager менеджер команд
     */
    public ExecuteScriptCommand(CommandManager commandManager) {
        super("execute_script", "считать и исполнить скрипт из указанного файла");
        this.commandManager = commandManager;
    }

    @Override
    public CommandResult execute() {
        try {
            if (arguments.length < 2) {
                return new CommandResult(false,
                        "Не указано имя файла. Использование: execute_script file_name");
            }

            StringBuilder fileNameBuilder = new StringBuilder();
            for (int i = 1; i < arguments.length; i++) {
                if (i > 1) fileNameBuilder.append(" ");
                fileNameBuilder.append(arguments[i]);
            }
            String fileName = fileNameBuilder.toString();

            File scriptFile = new File(fileName);
            String absolutePath;
            try {
                absolutePath = scriptFile.getCanonicalPath();
            } catch (IOException e) {
                absolutePath = scriptFile.getAbsolutePath();
            }

            if (executingScripts.contains(absolutePath)) {
                return new CommandResult(false,
                        "Обнаружена рекурсия! Скрипт '" + fileName + "' уже выполняется.\n" +
                                "Стек вызовов: " + String.join(" -> ", executingScripts));
            }

            if (executingScripts.size() >= MAX_DEPTH) {
                return new CommandResult(false,
                        "Превышена максимальная глубина вложенности скриптов (" + MAX_DEPTH + ")");
            }

            Path path = Paths.get(fileName);
            if (!Files.exists(path)) {
                return new CommandResult(false,
                        "Файл не найден: " + fileName + "\n" +
                                "Искали в: " + scriptFile.getAbsolutePath());
            }

            if (!Files.isReadable(path)) {
                return new CommandResult(false,
                        "Нет прав на чтение файла: " + fileName);
            }

            if (Files.isDirectory(path)) {
                return new CommandResult(false,
                        "Указанный путь является директорией: " + fileName);
            }

            executingScripts.add(absolutePath);

            int commandCount = executeScriptFile(fileName);

            executingScripts.remove(absolutePath);

            return new CommandResult(true,
                    String.format("Скрипт '%s' выполнен. Выполнено команд: %d", fileName, commandCount));

        } catch (Exception e) {
            return new CommandResult(false, "Ошибка выполнения скрипта: " + e.getMessage());
        }
    }

    /**
     * Выполняет скрипт из файла.
     * Создает специальный ридер для чтения данных из того же файла.
     *
     * @param fileName имя файла
     * @return количество выполненных команд
     * @throws IOException при ошибке чтения
     */
    private int executeScriptFile(String fileName) throws IOException {
        int commandCount = 0;
        int lineNumber = 0;

        System.out.println("\n ВЫПОЛНЕНИЕ СКРИПТА: " + fileName + " ");

        try (BufferedReader scriptReader = new BufferedReader(
                new InputStreamReader(new FileInputStream(fileName), "UTF-8"))) {

            String line;
            while ((line = scriptReader.readLine()) != null) {
                lineNumber++;
                line = line.trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split("\\s+", 2);
                String commandName = parts[0].toLowerCase();
                String commandArgs = parts.length > 1 ? parts[1] : "";

                System.out.println("  [" + lineNumber + "] " + line);

                if (requiresDataInput(commandName)) {
                    ScriptDataReader dataReader = new ScriptDataReader(scriptReader, lineNumber);

                    InteractiveInputReader oldReader = commandManager.getInputReader();

                    commandManager.setInputReader(new InteractiveInputReader(dataReader, false));

                    try {
                        CommandResult result = commandManager.executeCommand(line, true);

                        if (result.isSuccess()) {
                            System.out.println("  ✓ " + result.getMessage());
                            commandCount++;
                        } else {
                            System.out.println("  ✗ ОШИБКА: " + result.getMessage());
                            System.out.println("  ▶ Выполнение скрипта прервано на строке " + lineNumber);
                            break;
                        }
                    } finally {
                        commandManager.setInputReader(oldReader);
                    }
                } else {
                    CommandResult result = commandManager.executeCommand(line, true);

                    if (result.isSuccess()) {
                        System.out.println(" yeah " + result.getMessage());
                        commandCount++;
                    } else {
                        System.out.println("  ОШИБКА: " + result.getMessage());
                        System.out.println("  Выполнение скрипта прервано на строке " + lineNumber);
                        break;
                    }
                }
            }
        }

        System.out.println(" КОНЕЦ СКРИПТА: " + fileName +
                " (выполнено команд: " + commandCount + ")\n");

        return commandCount;
    }

    /**
     * Проверяет, требует ли команда ввода данных.
     *
     * @param commandName имя команды
     * @return true если команда требует ввода данных
     */
    private boolean requiresDataInput(String commandName) {
        return commandName.equals("add") ||
                commandName.equals("update") ||
                commandName.equals("add_if_max") ||
                commandName.equals("remove_greater") ||
                commandName.equals("filter_by_owner") ||
                commandName.equals("filter_less_than_owner");
    }

    /**
     * Внутренний класс для чтения данных из скрипта.
     * Читает следующие строки из того же BufferedReader.
     */
    private static class ScriptDataReader extends BufferedReader {

        private final BufferedReader source;
        private int currentLine;

        public ScriptDataReader(BufferedReader source, int startLine) {
            super(source);
            this.source = source;
            this.currentLine = startLine;
        }

        @Override
        public String readLine() throws IOException {
            String line = source.readLine();
            if (line != null) {
                currentLine++;
                line = line.trim();
                while (line != null && (line.isEmpty() || line.startsWith("#"))) {
                    line = source.readLine();
                    if (line != null) {
                        currentLine++;
                        line = line.trim();
                    }
                }
                if (line != null) {
                    System.out.println("    [данные " + currentLine + "] " + line);
                }
            }
            return line;
        }
    }
}