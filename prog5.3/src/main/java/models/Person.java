package models;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Класс, представляющий владельца продукта.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class Person {

    /** Имя владельца. Не может быть null или пустым. */
    private String name;

    /** Дата рождения. Не может быть null. */
    private LocalDate birthday;

    /** Рост. Должен быть больше 0. */
    private long height;

    /** Вес. Может быть null, но если задан, должен быть > 0. */
    private Long weight;

    /** Национальность. Может быть null. */
    private Country nationality;

    /**
     * Конструктор по умолчанию.
     */
    public Person() {}

    /**
     * Конструктор копирования.
     *
     * @param other другой владелец
     */
    public Person(Person other) {
        this.name = other.name;
        this.birthday = other.birthday;
        this.height = other.height;
        this.weight = other.weight;
        this.nationality = other.nationality;
    }

    // Getters and Setters

    /**
     * Возвращает имя владельца.
     *
     * @return имя владельца
     */
    public String getName() {
        return name;
    }

    /**
     * Устанавливает имя владельца.
     *
     * @param name имя владельца (не может быть null или пустым)
     * @throws IllegalArgumentException если name null или пустая строка
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Имя владельца не может быть null или пустым");
        }
        this.name = name;
    }

    /**
     * Возвращает дату рождения.
     *
     * @return дата рождения
     */
    public LocalDate getBirthday() {
        return birthday;
    }

    /**
     * Устанавливает дату рождения.
     *
     * @param birthday дата рождения (не может быть null)
     * @throws IllegalArgumentException если birthday null
     */
    public void setBirthday(LocalDate birthday) {
        if (birthday == null) {
            throw new IllegalArgumentException("Дата рождения не может быть null");
        }
        this.birthday = birthday;
    }

    /**
     * Возвращает рост.
     *
     * @return рост
     */
    public long getHeight() {
        return height;
    }

    /**
     * Устанавливает рост.
     *
     * @param height рост (должен быть > 0)
     * @throws IllegalArgumentException если height <= 0
     */
    public void setHeight(long height) {
        if (height <= 0) {
            throw new IllegalArgumentException("Рост должен быть больше 0");
        }
        this.height = height;
    }

    /**
     * Возвращает вес.
     *
     * @return вес (может быть null)
     */
    public Long getWeight() {
        return weight;
    }

    /**
     * Устанавливает вес.
     *
     * @param weight вес (если не null, должен быть > 0)
     * @throws IllegalArgumentException если weight не null и <= 0
     */
    public void setWeight(Long weight) {
        if (weight != null && weight <= 0) {
            throw new IllegalArgumentException("Вес должен быть больше 0");
        }
        this.weight = weight;
    }

    /**
     * Возвращает национальность.
     *
     * @return национальность (может быть null)
     */
    public Country getNationality() {
        return nationality;
    }

    /**
     * Устанавливает национальность.
     *
     * @param nationality национальность (может быть null)
     */
    public void setNationality(Country nationality) {
        this.nationality = nationality;
    }

    @Override
    public String toString() {
        return String.format(
                "Person{name='%s', birthday=%s, height=%d, weight=%s, nationality=%s}",
                name, birthday, height, weight != null ? weight : "null",
                nationality != null ? nationality.name() : "null"
        );
    }

    /**
     * Сравнивает двух владельцев по имени (для фильтрации).
     *
     * @param other другой владелец
     * @return отрицательное, 0 или положительное число
     */
    public int compareTo(Person other) {
        return this.name.compareTo(other.name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Person person = (Person) o;
        return Objects.equals(name, person.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}