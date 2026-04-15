package commands;

import collection.ProductCollection;
import models.Product;
import utils.InputValidator;
import utils.InteractiveInputReader;

import java.io.IOException;

/**
 * Команда для обновления элемента по ID.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class UpdateCommand extends Command implements InteractiveCommand {

    private final ProductCollection collection;
    private final CommandManager commandManager;
    private boolean fromScript = false;

    /**
     * Конструктор команды update.
     *
     * @param collection коллекция продуктов
     * @param commandManager менеджер команд
     */
    public UpdateCommand(ProductCollection collection, CommandManager commandManager) {
        super("update", "обновить значение элемента коллекции по id");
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
            if (arguments.length < 2) {
                return new CommandResult(false,
                        "Не указан ID. Использование: update id");
            }

            long id = InputValidator.parseLong(arguments[1], "id");

            Product existing = collection.findById(id);
            if (existing == null) {
                return new CommandResult(false, "Продукт с ID " + id + " не найден");
            }

            InteractiveInputReader reader = commandManager.getInputReader();

            if (!fromScript) {
                System.out.println("Текущий продукт:\n" + existing);
                System.out.println("Введите новые данные (оставьте поле пустым, чтобы сохранить старое значение):");
            }

            Product newProduct = readProductWithDefaults(reader, existing);

            if (collection.updateById(id, newProduct)) {
                return new CommandResult(true, "Продукт с ID " + id + " успешно обновлен");
            } else {
                return new CommandResult(false, "Не удалось обновить продукт");
            }

        } catch (IOException e) {
            return new CommandResult(false, "Ошибка ввода: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            return new CommandResult(false, "Ошибка валидации: " + e.getMessage());
        }
    }

    /**
     * Читает продукт с возможностью оставить старые значения.
     */
    private Product readProductWithDefaults(InteractiveInputReader reader, Product existing)
            throws IOException {

        Product product = new Product();
        product.setId(existing.getId());
        product.setCreationDate(existing.getCreationDate());

        String name;
        if (fromScript) {
            name = reader.readLine(null);
        } else {
            name = reader.readLine("Введите название (текущее: " + existing.getName() + "): ");
        }
        if (name != null && !name.trim().isEmpty()) {
            product.setName(name);
        } else {
            product.setName(existing.getName());
        }

        if (fromScript) {
            product.setCoordinates(readCoordinatesFromScript(reader, existing.getCoordinates()));
        } else {
            System.out.println("Введите координаты (текущие: " + existing.getCoordinates() + "):");
            product.setCoordinates(readCoordinatesWithDefaults(reader, existing.getCoordinates()));
        }

        String priceStr;
        if (fromScript) {
            priceStr = reader.readLine(null);
        } else {
            priceStr = reader.readLine("Введите цену (текущая: " + existing.getPrice() + "): ");
        }
        if (priceStr != null && !priceStr.trim().isEmpty()) {
            product.setPrice(InputValidator.parsePositiveLong(priceStr, "цена", false));
        } else {
            product.setPrice(existing.getPrice());
        }

        String partNumber;
        if (fromScript) {
            partNumber = reader.readLine(null);
        } else {
            partNumber = reader.readLine("Введите номер детали (текущий: " +
                    (existing.getPartNumber() != null ? existing.getPartNumber() : "null") + "): ");
        }
        if (partNumber != null && !partNumber.trim().isEmpty()) {
            product.setPartNumber(partNumber);
        } else if (partNumber != null && partNumber.trim().isEmpty()) {
            product.setPartNumber(null);
        } else {
            product.setPartNumber(existing.getPartNumber());
        }

        String uomStr;
        if (fromScript) {
            uomStr = reader.readLine(null);
        } else {
            uomStr = reader.readLine("Введите единицу измерения (" +
                    "текущая: " + (existing.getUnitOfMeasure() != null ?
                    existing.getUnitOfMeasure().name() : "null") + "): ");
        }
        if (uomStr != null && !uomStr.trim().isEmpty()) {
            product.setUnitOfMeasure(InputValidator.parseEnum(uomStr,
                    models.UnitOfMeasure.class, "единица измерения", true));
        } else if (uomStr != null && uomStr.trim().isEmpty()) {
            product.setUnitOfMeasure(null);
        } else {
            product.setUnitOfMeasure(existing.getUnitOfMeasure());
        }

        if (fromScript) {
            product.setOwner(readPersonFromScript(reader, existing.getOwner()));
        } else {
            System.out.println("Введите данные владельца (текущий: " + existing.getOwner().getName() + "):");
            product.setOwner(readPersonWithDefaults(reader, existing.getOwner()));
        }

        return product;
    }

    private models.Coordinates readCoordinatesWithDefaults(
            InteractiveInputReader reader, models.Coordinates existing) throws IOException {

        models.Coordinates coords = new models.Coordinates();

        System.out.print("X (текущая: " + existing.getX() + "): ");
        String xStr = reader.readLine(null);
        if (xStr != null && !xStr.trim().isEmpty()) {
            coords.setX(InputValidator.parseDouble(xStr, "координата X"));
        } else {
            coords.setX(existing.getX());
        }

        System.out.print("Y (текущая: " + existing.getY() + "): ");
        String yStr = reader.readLine(null);
        if (yStr != null && !yStr.trim().isEmpty()) {
            coords.setY(InputValidator.parseFloat(yStr, "координата Y"));
        } else {
            coords.setY(existing.getY());
        }

        return coords;
    }

    private models.Coordinates readCoordinatesFromScript(
            InteractiveInputReader reader, models.Coordinates existing) throws IOException {

        models.Coordinates coords = new models.Coordinates();

        String xStr = reader.readLine(null);
        if (xStr != null && !xStr.trim().isEmpty()) {
            coords.setX(InputValidator.parseDouble(xStr, "координата X"));
        } else {
            coords.setX(existing.getX());
        }

        String yStr = reader.readLine(null);
        if (yStr != null && !yStr.trim().isEmpty()) {
            coords.setY(InputValidator.parseFloat(yStr, "координата Y"));
        } else {
            coords.setY(existing.getY());
        }

        return coords;
    }

    private models.Person readPersonWithDefaults(
            InteractiveInputReader reader, models.Person existing) throws IOException {

        models.Person person = new models.Person();

        System.out.print("Имя (текущее: " + existing.getName() + "): ");
        String name = reader.readLine(null);
        if (name != null && !name.trim().isEmpty()) {
            person.setName(name);
        } else {
            person.setName(existing.getName());
        }

        System.out.print("Дата рождения (текущая: " + existing.getBirthday() + "): ");
        String birthdayStr = reader.readLine(null);
        if (birthdayStr != null && !birthdayStr.trim().isEmpty()) {
            person.setBirthday(InputValidator.parseDate(birthdayStr, "дата рождения"));
        } else {
            person.setBirthday(existing.getBirthday());
        }

        System.out.print("Рост (текущий: " + existing.getHeight() + "): ");
        String heightStr = reader.readLine(null);
        if (heightStr != null && !heightStr.trim().isEmpty()) {
            person.setHeight(InputValidator.parsePositiveLong(heightStr, "рост", false));
        } else {
            person.setHeight(existing.getHeight());
        }

        System.out.print("Вес (текущий: " +
                (existing.getWeight() != null ? existing.getWeight() : "null") + "): ");
        String weightStr = reader.readLine(null);
        if (weightStr != null && !weightStr.trim().isEmpty()) {
            person.setWeight(InputValidator.parsePositiveLong(weightStr, "вес", true));
        } else if (weightStr != null && weightStr.trim().isEmpty()) {
            person.setWeight(null);
        } else {
            person.setWeight(existing.getWeight());
        }

        System.out.print("Национальность (текущая: " +
                (existing.getNationality() != null ? existing.getNationality().name() : "null") + "): ");
        String nationalityStr = reader.readLine(null);
        if (nationalityStr != null && !nationalityStr.trim().isEmpty()) {
            person.setNationality(InputValidator.parseEnum(nationalityStr,
                    models.Country.class, "национальность", true));
        } else if (nationalityStr != null && nationalityStr.trim().isEmpty()) {
            person.setNationality(null);
        } else {
            person.setNationality(existing.getNationality());
        }

        return person;
    }

    private models.Person readPersonFromScript(
            InteractiveInputReader reader, models.Person existing) throws IOException {

        models.Person person = new models.Person();

        String name = reader.readLine(null);
        if (name != null && !name.trim().isEmpty()) {
            person.setName(name);
        } else {
            person.setName(existing.getName());
        }

        String birthdayStr = reader.readLine(null);
        if (birthdayStr != null && !birthdayStr.trim().isEmpty()) {
            person.setBirthday(InputValidator.parseDate(birthdayStr, "дата рождения"));
        } else {
            person.setBirthday(existing.getBirthday());
        }

        String heightStr = reader.readLine(null);
        if (heightStr != null && !heightStr.trim().isEmpty()) {
            person.setHeight(InputValidator.parsePositiveLong(heightStr, "рост", false));
        } else {
            person.setHeight(existing.getHeight());
        }

        String weightStr = reader.readLine(null);
        if (weightStr != null && !weightStr.trim().isEmpty()) {
            person.setWeight(InputValidator.parsePositiveLong(weightStr, "вес", true));
        } else {
            person.setWeight(existing.getWeight());
        }

        String nationalityStr = reader.readLine(null);
        if (nationalityStr != null && !nationalityStr.trim().isEmpty()) {
            person.setNationality(InputValidator.parseEnum(nationalityStr,
                    models.Country.class, "национальность", true));
        } else {
            person.setNationality(existing.getNationality());
        }

        return person;
    }
}