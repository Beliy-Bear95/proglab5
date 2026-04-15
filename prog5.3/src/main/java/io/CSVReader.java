package io;

import models.*;
import collection.ProductCollection;
import utils.IdGenerator;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Класс для чтения коллекции из CSV файла.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class CSVReader {

    /**
     * Загружает коллекцию из CSV файла.
     */
    public static void loadFromFile(String fileName, ProductCollection collection)
            throws IOException {

        File file = new File(fileName);

        if (!file.exists()) {
            System.out.println("Файл не существует. Будет создана пустая коллекция.");
            return;
        }

        if (!file.canRead()) {
            throw new IOException("Нет прав на чтение файла: " + fileName);
        }

        int lineNumber = 0;
        int loadedCount = 0;
        List<Product> loadedProducts = new ArrayList<>();

        try (InputStreamReader reader = new InputStreamReader(new FileInputStream(file), "UTF-8");
             BufferedReader bufferedReader = new BufferedReader(reader)) {

            String line;
            while ((line = bufferedReader.readLine()) != null) {
                lineNumber++;
                line = line.trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                try {
                    Product product = parseProductFromCSV(line);
                    if (product != null) {
                        loadedProducts.add(product);
                        loadedCount++;
                    }
                } catch (Exception e) {
                    System.err.println("Ошибка в строке " + lineNumber + ": " + e.getMessage());
                }
            }
        }

        List<Long> ids = new ArrayList<>();
        for (Product p : loadedProducts) {
            ids.add(p.getId());
        }
        collection.getIdGenerator().registerIds(ids);

        for (Product p : loadedProducts) {
            collection.add(p);
        }

        System.out.println("Загружено " + loadedCount + " элементов.");
        System.out.println(collection.getIdGenerator().getStatus());
    }

    /**
     * Парсит продукт из строки CSV.
     */
    private static Product parseProductFromCSV(String line) {
        String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);

        if (parts.length < 12) {
            throw new IllegalArgumentException("Недостаточно полей. Ожидается 12, получено: " + parts.length);
        }

        Product product = new Product();

        long id = Long.parseLong(parts[0].trim());
        if (!IdGenerator.isValidId(id)) {
            throw new IllegalArgumentException("ID должен быть между " +
                    IdGenerator.getMinId() + " и " + IdGenerator.getMaxId());
        }
        product.setId(id);

        String name = unescapeCSV(parts[1].trim());
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Имя не может быть пустым");
        }
        product.setName(name);

        Coordinates coordinates = new Coordinates();
        coordinates.setX(Double.parseDouble(parts[2].trim()));
        coordinates.setY(Float.parseFloat(parts[3].trim()));
        product.setCoordinates(coordinates);

        Long price = Long.parseLong(parts[4].trim());
        if (price <= 0) {
            throw new IllegalArgumentException("Цена должна быть > 0");
        }
        product.setPrice(price);

        String partNumber = unescapeCSV(parts[5].trim());
        if (!partNumber.isEmpty()) {
            product.setPartNumber(partNumber);
        }

        String uomStr = parts[6].trim();
        if (!uomStr.isEmpty()) {
            try {
                product.setUnitOfMeasure(UnitOfMeasure.valueOf(uomStr));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Некорректная единица измерения: " + uomStr);
            }
        }

        Person owner = new Person();

        String ownerName = unescapeCSV(parts[7].trim());
        if (ownerName.isEmpty()) {
            throw new IllegalArgumentException("Имя владельца не может быть пустым");
        }
        owner.setName(ownerName);

        String birthdayStr = parts[8].trim();
        if (!birthdayStr.isEmpty()) {
            try {
                owner.setBirthday(LocalDate.parse(birthdayStr));
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Некорректный формат даты: " + birthdayStr);
            }
        }

        long height = Long.parseLong(parts[9].trim());
        if (height <= 0) {
            throw new IllegalArgumentException("Рост должен быть > 0");
        }
        owner.setHeight(height);

        String weightStr = parts[10].trim();
        if (!weightStr.isEmpty()) {
            long weight = Long.parseLong(weightStr);
            if (weight <= 0) {
                throw new IllegalArgumentException("Вес должен быть > 0");
            }
            owner.setWeight(weight);
        }

        String nationalityStr = parts[11].trim();
        if (!nationalityStr.isEmpty()) {
            try {
                owner.setNationality(Country.valueOf(nationalityStr));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Некорректная национальность: " + nationalityStr);
            }
        }

        product.setOwner(owner);

        return product;
    }

    /**
     * Убирает кавычки из CSV значения.
     */
    private static String unescapeCSV(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        if (value.startsWith("\"") && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1);
            value = value.replace("\"\"", "\"");
        }

        return value;
    }
}