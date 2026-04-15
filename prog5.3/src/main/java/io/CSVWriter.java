package io;

import models.*;
import collection.ProductCollection;

import java.io.*;
import java.time.format.DateTimeFormatter;

/**
 * Класс для записи коллекции в CSV файл.
 * Использует OutputStreamWriter для записи.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class CSVWriter {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * Сохраняет коллекцию в CSV файл.
     *
     * @param fileName имя файла
     * @param collection коллекция для сохранения
     * @throws IOException при ошибке записи
     */
    public static void saveToFile(String fileName, ProductCollection collection)
            throws IOException {

        File file = new File(fileName);

        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            if (!parentDir.mkdirs()) {
                throw new IOException("Не удалось создать директорию: " + parentDir);
            }
        }

        if (file.exists() && !file.canWrite()) {
            throw new IOException("Нет прав на запись в файл: " + fileName);
        }

        try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(file), "UTF-8");
             BufferedWriter bufferedWriter = new BufferedWriter(writer)) {

            for (Product product : collection.getAll()) {
                String csvLine = convertProductToCSV(product);
                bufferedWriter.write(csvLine);
                bufferedWriter.newLine();
            }

            bufferedWriter.flush();
        }

        System.out.println("Сохранено " + collection.size() + " элементов в файл: " + fileName);
    }

    /**
     * Конвертирует продукт в строку CSV.
     *
     * @param product продукт для конвертации
     * @return строка CSV
     */
    private static String convertProductToCSV(Product product) {
        StringBuilder sb = new StringBuilder();

        sb.append(product.getId()).append(",");

        sb.append(escapeCSV(product.getName())).append(",");

        sb.append(product.getCoordinates().getX()).append(",");
        sb.append(product.getCoordinates().getY()).append(",");

        sb.append(product.getPrice()).append(",");

        sb.append(product.getPartNumber() != null ? escapeCSV(product.getPartNumber()) : "").append(",");

        sb.append(product.getUnitOfMeasure() != null ? product.getUnitOfMeasure().name() : "").append(",");

        Person owner = product.getOwner();
        sb.append(escapeCSV(owner.getName())).append(",");

        sb.append(owner.getBirthday() != null ? owner.getBirthday().format(DATE_FORMATTER) : "").append(",");

        sb.append(owner.getHeight()).append(",");

        sb.append(owner.getWeight() != null ? owner.getWeight() : "").append(",");

        sb.append(owner.getNationality() != null ? owner.getNationality().name() : "");

        return sb.toString();
    }

    /**
     * Экранирует строку для CSV (оборачивает в кавычки, если содержит запятые или кавычки).
     *
     * @param value исходная строка
     * @return экранированная строка
     */
    private static String escapeCSV(String value) {
        if (value == null) {
            return "";
        }

        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            value = value.replace("\"", "\"\"");
            return "\"" + value + "\"";
        }

        return value;
    }
}