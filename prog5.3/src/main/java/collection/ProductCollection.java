package collection;

import models.Product;
import models.Person;
import utils.IdGenerator;

import java.time.ZonedDateTime;
import java.util.*;

/**
 * Класс для управления коллекцией продуктов.
 * Хранит элементы в Stack и обеспечивает основные операции.
 * Поддерживает поиск свободных ID для переиспользования.
 *
 * @author Ёшин Игорь Львович
 * @version 4.0
 */
public class ProductCollection {

    /** Основное хранилище - Stack */
    private Stack<Product> stack;

    /** Дата инициализации коллекции */
    private ZonedDateTime initializationDate;

    /** Генератор ID */
    private IdGenerator idGenerator;

    /**
     * Конструктор коллекции.
     */
    public ProductCollection() {
        this.stack = new Stack<>();
        this.initializationDate = ZonedDateTime.now();
        this.idGenerator = new IdGenerator(null);
    }

    /**
     * Добавляет продукт в коллекцию.
     * ID продукта должен быть установлен перед вызовом этого метода.
     *
     * @param product продукт для добавления
     */
    public void add(Product product) {
        stack.push(product);
        idGenerator.registerId(product.getId());
    }

    /**
     * Возвращает все элементы коллекции.
     *
     * @return список всех элементов
     */
    public List<Product> getAll() {
        return new ArrayList<>(stack);
    }

    /**
     * Возвращает размер коллекции.
     *
     * @return количество элементов
     */
    public int size() {
        return stack.size();
    }

    /**
     * Проверяет, пуста ли коллекция.
     *
     * @return true если пуста
     */
    public boolean isEmpty() {
        return stack.isEmpty();
    }

    /**
     * Очищает коллекцию и освобождает все ID.
     */
    public void clear() {
        List<Long> idsToRelease = new ArrayList<>();
        for (Product p : stack) {
            idsToRelease.add(p.getId());
        }

        idGenerator.releaseIds(idsToRelease);

        stack.clear();
    }

    /**
     * Находит продукт по ID.
     *
     * @param id ID продукта
     * @return продукт или null
     */
    public Product findById(long id) {
        for (Product p : stack) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    /**
     * Удаляет продукт по ID и освобождает его ID для повторного использования.
     *
     * @param id ID продукта
     * @return true если удаление успешно
     */
    public boolean removeById(long id) {
        Stack<Product> temp = new Stack<>();
        boolean found = false;

        while (!stack.isEmpty()) {
            Product p = stack.pop();
            if (p.getId() == id && !found) {
                found = true;
                // Освобождаем ID для повторного использования
                idGenerator.releaseId(id);
                continue;
            }
            temp.push(p);
        }

        while (!temp.isEmpty()) {
            stack.push(temp.pop());
        }

        return found;
    }

    /**
     * Обновляет продукт по ID.
     *
     * @param id ID продукта
     * @param newProduct новый продукт
     * @return true если обновление успешно
     */
    public boolean updateById(long id, Product newProduct) {
        Stack<Product> temp = new Stack<>();
        boolean found = false;

        while (!stack.isEmpty()) {
            Product p = stack.pop();
            if (p.getId() == id && !found) {
                newProduct.setId(id);
                newProduct.setCreationDate(p.getCreationDate());
                temp.push(newProduct);
                found = true;
            } else {
                temp.push(p);
            }
        }

        while (!temp.isEmpty()) {
            stack.push(temp.pop());
        }

        return found;
    }

    /**
     * Добавляет продукт, если он больше максимального.
     * ID генерируется автоматически.
     *
     * @param product продукт для добавления (ID будет сгенерирован)
     * @return true если добавлен
     */
    public boolean addIfMax(Product product) {
        if (stack.isEmpty()) {
            long newId = idGenerator.generateId();
            product.setId(newId);
            add(product);
            return true;
        }

        Product max = getMax();
        if (product.isGreaterThan(max)) {
            long newId = idGenerator.generateId();
            product.setId(newId);
            add(product);
            return true;
        }
        return false;
    }

    /**
     * Удаляет все элементы, превышающие заданный.
     *
     * @param threshold пороговый продукт
     * @return количество удаленных элементов
     */
    public int removeGreater(Product threshold) {
        Stack<Product> temp = new Stack<>();
        int removedCount = 0;
        List<Long> removedIds = new ArrayList<>();

        while (!stack.isEmpty()) {
            Product p = stack.pop();
            if (p.compareTo(threshold) > 0) {
                removedCount++;
                removedIds.add(p.getId());
            } else {
                temp.push(p);
            }
        }

        idGenerator.releaseIds(removedIds);

        while (!temp.isEmpty()) {
            stack.push(temp.pop());
        }

        return removedCount;
    }

    /**
     * Возвращает максимальный элемент коллекции.
     *
     * @return максимальный элемент или null если коллекция пуста
     */
    public Product getMax() {
        if (stack.isEmpty()) {
            return null;
        }
        return Collections.max(stack);
    }

    /**
     * Фильтрует продукты по владельцу.
     *
     * @param owner владелец для фильтрации
     * @return список продуктов с указанным владельцем
     */
    public List<Product> filterByOwner(Person owner) {
        List<Product> result = new ArrayList<>();
        for (Product p : stack) {
            if (p.getOwner() != null && p.getOwner().equals(owner)) {
                result.add(p);
            }
        }
        return result;
    }

    /**
     * Фильтрует продукты, у которых владелец меньше заданного.
     *
     * @param owner пороговый владелец
     * @return список продуктов
     */
    public List<Product> filterLessThanOwner(Person owner) {
        List<Product> result = new ArrayList<>();
        for (Product p : stack) {
            if (p.getOwner() != null && p.getOwner().compareTo(owner) < 0) {
                result.add(p);
            }
        }
        return result;
    }

    /**
     * Фильтрует продукты, у которых partNumber больше заданного.
     *
     * @param partNumber пороговый номер детали
     * @return список продуктов
     */
    public List<Product> filterGreaterThanPartNumber(String partNumber) {
        List<Product> result = new ArrayList<>();
        for (Product p : stack) {
            if (p.getPartNumber() != null &&
                    p.getPartNumber().compareTo(partNumber) > 0) {
                result.add(p);
            }
        }
        return result;
    }

    /**
     * Перемешивает элементы коллекции в случайном порядке.
     */
    public void shuffle() {
        List<Product> list = new ArrayList<>(stack);
        Collections.shuffle(list);
        stack.clear();
        for (Product p : list) {
            stack.push(p);
        }
    }
    /**
     * Возвращает стек с продуктами.
     *
     * @return стек продуктов
     */
    public Stack<Product> getStack() {
        return stack;
    }

    /**
     * Возвращает дату инициализации коллекции.
     *
     * @return дата инициализации
     */
    public ZonedDateTime getInitializationDate() {
        return initializationDate;
    }

    /**
     * Возвращает генератор ID.
     *
     * @return генератор ID
     */
    public IdGenerator getIdGenerator() {
        return idGenerator;
    }
}