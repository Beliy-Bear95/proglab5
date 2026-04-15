package models;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Класс, представляющий продукт в системе.
 * Реализует интерфейс Comparable для сортировки по умолчанию.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class Product implements Comparable<Product> {

    /** Уникальный идентификатор продукта. Должен быть > 0. Генерируется автоматически. */
    private long id;

    /** Название продукта. Не может быть null или пустым. */
    private String name;

    /** Координаты продукта. Не может быть null. */
    private Coordinates coordinates;

    /** Дата создания. Генерируется автоматически. */
    private ZonedDateTime creationDate;

    /** Цена продукта. Не может быть null, должна быть > 0. */
    private Long price;

    /** Номер детали. Может быть null, но не может быть пустым если задан. */
    private String partNumber;

    /** Единица измерения. Может быть null. */
    private UnitOfMeasure unitOfMeasure;

    /** Владелец продукта. Не может быть null. */
    private Person owner;

    /**
     * Конструктор для создания продукта.
     * Поля id и creationDate генерируются автоматически.
     */
    public Product() {
        this.creationDate = ZonedDateTime.now();
    }

    /**
     * Конструктор копирования.
     *
     * @param other другой продукт для копирования
     */
    public Product(Product other) {
        this.id = other.id;
        this.name = other.name;
        this.coordinates = other.coordinates != null ? new Coordinates(other.coordinates) : null;
        this.creationDate = other.creationDate;
        this.price = other.price;
        this.partNumber = other.partNumber;
        this.unitOfMeasure = other.unitOfMeasure;
        this.owner = other.owner != null ? new Person(other.owner) : null;
    }

    // Getters and Setters

    /**
     * Возвращает ID продукта.
     *
     * @return ID продукта
     */
    public long getId() {
        return id;
    }

    /**
     * Устанавливает ID продукта.
     *
     * @param id ID продукта (должен быть > 0)
     */
    public void setId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID должен быть больше 0");
        }
        this.id = id;
    }

    /**
     * Возвращает название продукта.
     *
     * @return название продукта
     */
    public String getName() {
        return name;
    }

    /**
     * Устанавливает название продукта.
     *
     * @param name название продукта (не может быть null или пустым)
     * @throws IllegalArgumentException если name null или пустая строка
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название продукта не может быть null или пустым");
        }
        this.name = name;
    }

    /**
     * Возвращает координаты продукта.
     *
     * @return координаты продукта
     */
    public Coordinates getCoordinates() {
        return coordinates;
    }

    /**
     * Устанавливает координаты продукта.
     *
     * @param coordinates координаты продукта (не могут быть null)
     * @throws IllegalArgumentException если coordinates null
     */
    public void setCoordinates(Coordinates coordinates) {
        if (coordinates == null) {
            throw new IllegalArgumentException("Координаты не могут быть null");
        }
        this.coordinates = coordinates;
    }

    /**
     * Возвращает дату создания продукта.
     *
     * @return дата создания
     */
    public ZonedDateTime getCreationDate() {
        return creationDate;
    }

    /**
     * Устанавливает дату создания продукта.
     *
     * @param creationDate дата создания (не может быть null)
     */
    public void setCreationDate(ZonedDateTime creationDate) {
        if (creationDate == null) {
            throw new IllegalArgumentException("Дата создания не может быть null");
        }
        this.creationDate = creationDate;
    }

    /**
     * Возвращает цену продукта.
     *
     * @return цена продукта
     */
    public Long getPrice() {
        return price;
    }

    /**
     * Устанавливает цену продукта.
     *
     * @param price цена продукта (не может быть null, должна быть > 0)
     * @throws IllegalArgumentException если price null или <= 0
     */
    public void setPrice(Long price) {
        if (price == null) {
            throw new IllegalArgumentException("Цена не может быть null");
        }
        if (price <= 0) {
            throw new IllegalArgumentException("Цена должна быть больше 0");
        }
        this.price = price;
    }

    /**
     * Возвращает номер детали.
     *
     * @return номер детали (может быть null)
     */
    public String getPartNumber() {
        return partNumber;
    }

    /**
     * Устанавливает номер детали.
     *
     * @param partNumber номер детали (если не null, то не может быть пустым)
     * @throws IllegalArgumentException если partNumber не null и пустая строка
     */
    public void setPartNumber(String partNumber) {
        if (partNumber != null && partNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Номер детали не может быть пустой строкой");
        }
        this.partNumber = partNumber;
    }

    /**
     * Возвращает единицу измерения.
     *
     * @return единица измерения (может быть null)
     */
    public UnitOfMeasure getUnitOfMeasure() {
        return unitOfMeasure;
    }

    /**
     * Устанавливает единицу измерения.
     *
     * @param unitOfMeasure единица измерения (может быть null)
     */
    public void setUnitOfMeasure(UnitOfMeasure unitOfMeasure) {
        this.unitOfMeasure = unitOfMeasure;
    }

    /**
     * Возвращает владельца продукта.
     *
     * @return владелец продукта
     */
    public Person getOwner() {
        return owner;
    }

    /**
     * Устанавливает владельца продукта.
     *
     * @param owner владелец продукта (не может быть null)
     * @throws IllegalArgumentException если owner null
     */
    public void setOwner(Person owner) {
        if (owner == null) {
            throw new IllegalArgumentException("Владелец не может быть null");
        }
        this.owner = owner;
    }

    /**
     * Сравнивает два продукта для сортировки.
     * Сравнение производится по цене, затем по названию, затем по ID.
     *
     * @param other другой продукт для сравнения
     * @return отрицательное число, если текущий меньше, положительное - если больше
     */
    @Override
    public int compareTo(Product other) {
        int priceCompare = this.price.compareTo(other.price);
        if (priceCompare != 0) {
            return priceCompare;
        }
        int nameCompare = this.name.compareTo(other.name);
        if (nameCompare != 0) {
            return nameCompare;
        }
        return Long.compare(this.id, other.id);
    }

    /**
     * Возвращает строковое представление продукта.
     *
     * @return строковое представление продукта
     */
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");
        return String.format(
                "Product {\n" +
                        "  id: %d\n" +
                        "  name: '%s'\n" +
                        "  coordinates: %s\n" +
                        "  creationDate: %s\n" +
                        "  price: %d\n" +
                        "  partNumber: %s\n" +
                        "  unitOfMeasure: %s\n" +
                        "  owner: %s\n" +
                        "}",
                id, name, coordinates, creationDate.format(formatter),
                price, partNumber != null ? partNumber : "null",
                unitOfMeasure != null ? unitOfMeasure.name() : "null",
                owner != null ? owner.toString() : "null"
        );
    }

    /**
     * Сравнивает продукты по цене (для команды add_if_max).
     *
     * @param other другой продукт
     * @return true, если текущий продукт больше другого
     */
    public boolean isGreaterThan(Product other) {
        return this.price > other.price;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return id == product.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}