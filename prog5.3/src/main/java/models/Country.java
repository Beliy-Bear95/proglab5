package models;

/**
 * Перечисление стран.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public enum Country {
    /** Великобритания */
    UNITED_KINGDOM,
    /** Германия */
    GERMANY,
    /** Южная Корея */
    SOUTH_KOREA;

    /**
     * Возвращает список всех значений для вывода пользователю.
     *
     * @return строка со всеми значениями
     */
    public static String getAvailableValues() {
        StringBuilder sb = new StringBuilder();
        for (Country country : values()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(country.name());
        }
        return sb.toString();
    }
}