package models;

/**
 * Класс, представляющий координаты продукта.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class Coordinates {

    /** Координата X */
    private double x;

    /** Координата Y */
    private float y;

    /**
     * Конструктор по умолчанию.
     */
    public Coordinates() {}

    /**
     * Конструктор с параметрами.
     *
     * @param x координата X
     * @param y координата Y
     */
    public Coordinates(double x, float y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Конструктор копирования.
     *
     * @param other другие координаты
     */
    public Coordinates(Coordinates other) {
        this.x = other.x;
        this.y = other.y;
    }

    /**
     * Возвращает координату X.
     *
     * @return координата X
     */
    public double getX() {
        return x;
    }

    /**
     * Устанавливает координату X.
     *
     * @param x координата X
     */
    public void setX(double x) {
        this.x = x;
    }

    /**
     * Возвращает координату Y.
     *
     * @return координата Y
     */
    public float getY() {
        return y;
    }

    /**
     * Устанавливает координату Y.
     *
     * @param y координата Y
     */
    public void setY(float y) {
        this.y = y;
    }

    @Override
    public String toString() {
        return String.format("(%.2f, %.2f)", x, y);
    }
}