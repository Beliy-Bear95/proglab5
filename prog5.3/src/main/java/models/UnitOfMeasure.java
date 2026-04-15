package models;

/**
 * Перечисление единиц измерения продуктов.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public enum UnitOfMeasure {
    /** Килограммы */
    KILOGRAMS,
    /** Сантиметры */
    CENTIMETERS,
    /** Штуки */
    PCS,
    /** Граммы */
    GRAMS,
    /** Миллиграммы */
    MILLIGRAMS;

    /**
     * Возвращает список всех значений для вывода пользователю.
     *
     * @return строка со всеми значениями
     */
    public static String getAvailableValues() {
        StringBuilder sb = new StringBuilder();
        for (UnitOfMeasure uom : values()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(uom.name());
        }
        return sb.toString();
    }
}