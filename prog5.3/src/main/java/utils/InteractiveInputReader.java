package utils;

import models.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Класс для интерактивного ввода данных.
 * Поддерживает как консольный ввод, так и чтение из скриптов.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class InteractiveInputReader {

    private BufferedReader reader;
    private boolean interactive;

    /**
     * Конструктор для интерактивного ввода из консоли.
     *
     * @param reader BufferedReader для чтения
     */
    public InteractiveInputReader(BufferedReader reader) {
        this.reader = reader;
        this.interactive = true;
    }

    /**
     * Конструктор для неинтерактивного ввода (из скрипта).
     *
     * @param reader BufferedReader для чтения
     * @param interactive флаг интерактивности
     */
    public InteractiveInputReader(BufferedReader reader, boolean interactive) {
        this.reader = reader;
        this.interactive = interactive;
    }

    /**
     * Читает строку с выводом приглашения (если интерактивный режим).
     *
     * @param prompt приглашение для ввода
     * @return введенная строка
     * @throws IOException при ошибке чтения
     */
    public String readLine(String prompt) throws IOException {
        if (interactive && prompt != null) {
            System.out.print(prompt);
        }
        return reader.readLine();
    }

    /**
     * Создает объект Product из ввода.
     *
     * @param idGenerator генератор ID
     * @param isNew флаг, является ли продукт новым
     * @return созданный продукт
     * @throws IOException при ошибке чтения
     */
    public Product readProduct(IdGenerator idGenerator, boolean isNew) throws IOException {
        Product product = new Product();

        if (isNew) {
            product.setId(idGenerator.generateId());
        }

        String name = readLine(interactive ? "Введите название продукта: " : null);
        product.setName(InputValidator.validateNonEmptyString(name, "название"));

        product.setCoordinates(readCoordinates());

        String priceStr = readLine(interactive ? "Введите цену (целое число > 0): " : null);
        product.setPrice(InputValidator.parsePositiveLong(priceStr, "цена", false));

        String partNumber = readLine(interactive ? "Введите номер детали (пустая строка = null): " : null);
        if (partNumber != null && !partNumber.trim().isEmpty()) {
            product.setPartNumber(partNumber.trim());
        }

        String uomStr = readLine(interactive ?
                "Введите единицу измерения (" + UnitOfMeasure.getAvailableValues() + ", пустая строка = null): " :
                null);
        product.setUnitOfMeasure(InputValidator.parseEnum(uomStr,
                UnitOfMeasure.class, "единица измерения", true));

        product.setOwner(readPerson());

        return product;
    }

    /**
     * Создает объект Coordinates из ввода.
     *
     * @return созданные координаты
     * @throws IOException при ошибке чтения
     */
    public Coordinates readCoordinates() throws IOException {
        Coordinates coordinates = new Coordinates();

        String xStr = readLine(interactive ? "Введите координату X (double): " : null);
        coordinates.setX(InputValidator.parseDouble(xStr, "координата X"));

        String yStr = readLine(interactive ? "Введите координату Y (float): " : null);
        coordinates.setY(InputValidator.parseFloat(yStr, "координата Y"));

        return coordinates;
    }

    /**
     * Создает объект Person из ввода.
     *
     * @return созданного владельца
     * @throws IOException при ошибке чтения
     */
    public Person readPerson() throws IOException {
        Person person = new Person();

        String name = readLine(interactive ? "Введите имя владельца: " : null);
        person.setName(InputValidator.validateNonEmptyString(name, "имя владельца"));

        String birthdayStr = readLine(interactive ? "Введите дату рождения (yyyy-MM-dd): " : null);
        person.setBirthday(InputValidator.parseDate(birthdayStr, "дата рождения"));

        String heightStr = readLine(interactive ? "Введите рост (целое число > 0): " : null);
        person.setHeight(InputValidator.parsePositiveLong(heightStr, "рост", false));

        String weightStr = readLine(interactive ? "Введите вес (целое число > 0, пустая строка = null): " : null);
        person.setWeight(InputValidator.parsePositiveLong(weightStr, "вес", true));

        String nationalityStr = readLine(interactive ?
                "Введите национальность (" + Country.getAvailableValues() + ", пустая строка = null): " :
                null);
        person.setNationality(InputValidator.parseEnum(nationalityStr,
                Country.class, "национальность", true));

        return person;
    }

    /**
     * Создает объект Person из ввода для фильтрации (только имя).
     *
     * @return созданного владельца (только с именем)
     * @throws IOException при ошибке чтения
     */
    public Person readPersonForFilter() throws IOException {
        Person person = new Person();
        String name = readLine(interactive ? "Введите имя владельца: " : null);
        person.setName(InputValidator.validateNonEmptyString(name, "имя владельца"));
        return person;
    }
}