package utils;

import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Генератор уникальных ID с поиском свободных мест.
 * При генерации ID ищет наименьшее свободное значение в диапазоне от MIN_ID до MAX_ID.
 *
 * @author Ёшин Игорь Львович
 * @version 5.0
 */
public class IdGenerator {

    /** Максимальное значение ID (Long.MAX_VALUE) */
    private static final long MAX_ID = Long.MAX_VALUE;

    /** Минимальное значение ID */
    private static final long MIN_ID = 1;

    /** Множество занятых ID */
    private NavigableSet<Long> usedIds;

    /** Блокировка для потокобезопасности */
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    /**
     * Конструктор генератора.
     *
     * @param existingIds коллекция существующих ID (может быть null)
     */
    public IdGenerator(java.util.Collection<Long> existingIds) {
        this.usedIds = new TreeSet<>();

        if (existingIds != null && !existingIds.isEmpty()) {
            for (Long id : existingIds) {
                if (id != null && id >= MIN_ID && id <= MAX_ID) {
                    usedIds.add(id);
                }
            }
        }
    }

    /**
     * Генерирует следующий уникальный ID.
     * Ищет наименьшее свободное значение, начиная с MIN_ID.
     *
     * @return новый уникальный ID
     * @throws IllegalStateException если все ID заняты
     */
    public long generateId() {
        lock.writeLock().lock();
        try {
            long candidate = MIN_ID;

            for (Long used : usedIds) {
                if (candidate < used) {
                    // Нашли свободный ID
                    usedIds.add(candidate);
                    return candidate;
                }
                if (candidate == used) {
                    candidate++;
                }
            }

            if (candidate <= MAX_ID) {
                usedIds.add(candidate);
                return candidate;
            }

            throw new IllegalStateException(
                    "Достигнут лимит ID! Все ID от " + MIN_ID + " до " + MAX_ID + " заняты.\n" +
                            "Невозможно создать новый элемент. Удалите существующие элементы."
            );

        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Альтернативный метод генерации с начальной позиции.
     * Ищет свободный ID, начиная с указанной позиции.
     *
     * @param startFrom начальная позиция поиска
     * @return новый уникальный ID
     * @throws IllegalStateException если все ID заняты
     */
    public long generateIdFrom(long startFrom) {
        lock.writeLock().lock();
        try {
            long candidate = Math.max(MIN_ID, startFrom);

            while (usedIds.contains(candidate) && candidate <= MAX_ID) {
                candidate++;
            }

            if (candidate <= MAX_ID) {
                usedIds.add(candidate);
                return candidate;
            }

            // Если не нашли, ищем с MIN_ID
            return generateId();

        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Регистрирует ID как занятый (при загрузке из файла).
     *
     * @param id ID для регистрации
     */
    public void registerId(long id) {
        if (id < MIN_ID || id > MAX_ID) {
            return;
        }

        lock.writeLock().lock();
        try {
            usedIds.add(id);
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Регистрирует несколько ID как занятые (при загрузке из файла).
     *
     * @param ids коллекция ID для регистрации
     */
    public void registerIds(java.util.Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }

        lock.writeLock().lock();
        try {
            for (Long id : ids) {
                if (id != null && id >= MIN_ID && id <= MAX_ID) {
                    usedIds.add(id);
                }
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Освобождает ID (вызывается при удалении элемента).
     *
     * @param id освобождаемый ID
     */
    public void releaseId(long id) {
        if (id < MIN_ID || id > MAX_ID) {
            return;
        }

        lock.writeLock().lock();
        try {
            usedIds.remove(id);
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Освобождает несколько ID (при очистке коллекции).
     *
     * @param ids коллекция ID для освобождения
     */
    public void releaseIds(java.util.Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }

        lock.writeLock().lock();
        try {
            for (Long id : ids) {
                if (id != null && id >= MIN_ID && id <= MAX_ID) {
                    usedIds.remove(id);
                }
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Проверяет, занят ли ID.
     *
     * @param id проверяемый ID
     * @return true если ID занят
     */
    public boolean isIdUsed(long id) {
        lock.readLock().lock();
        try {
            return usedIds.contains(id);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Проверяет, можно ли сгенерировать ID.
     *
     * @return true если можно сгенерировать ID
     */
    public boolean canGenerate() {
        lock.readLock().lock();
        try {
            if (usedIds.isEmpty()) {
                return true;
            }

            long lastUsed = usedIds.last();
            return lastUsed < MAX_ID || usedIds.size() < (MAX_ID - MIN_ID + 1);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Возвращает количество доступных ID.
     *
     * @return количество доступных ID
     */
    public long availableIds() {
        lock.readLock().lock();
        try {
            long totalPossible = MAX_ID - MIN_ID + 1;
            return totalPossible - usedIds.size();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Возвращает количество занятых ID.
     *
     * @return количество занятых ID
     */
    public int usedIdsCount() {
        lock.readLock().lock();
        try {
            return usedIds.size();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Возвращает наименьший свободный ID.
     *
     * @return наименьший свободный ID или -1 если нет свободных
     */
    public long getSmallestFreeId() {
        lock.readLock().lock();
        try {
            long candidate = MIN_ID;
            for (Long used : usedIds) {
                if (candidate < used) {
                    return candidate;
                }
                if (candidate == used) {
                    candidate++;
                }
            }

            if (candidate <= MAX_ID) {
                return candidate;
            }

            return -1;
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Возвращает наибольший занятый ID.
     *
     * @return наибольший занятый ID или -1 если нет занятых
     */
    public long getLargestUsedId() {
        lock.readLock().lock();
        try {
            return usedIds.isEmpty() ? -1 : usedIds.last();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Возвращает следующий ID (без генерации).
     *
     * @return следующий свободный ID или -1 если нет свободных
     */
    public long getNextId() {
        return getSmallestFreeId();
    }

    /**
     * Возвращает максимально возможный ID.
     *
     * @return максимальный ID
     */
    public static long getMaxId() {
        return MAX_ID;
    }

    /**
     * Возвращает минимальный ID.
     *
     * @return минимальный ID
     */
    public static long getMinId() {
        return MIN_ID;
    }

    /**
     * Получает все занятые ID.
     *
     * @return множество занятых ID
     */
    public NavigableSet<Long> getUsedIds() {
        lock.readLock().lock();
        try {
            return new TreeSet<>(usedIds);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Возвращает информацию о состоянии генератора.
     *
     * @return строка с информацией
     */
    public String getStatus() {
        lock.readLock().lock();
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("=== Состояние генератора ID ===\n");
            sb.append("Занятых ID: ").append(usedIds.size()).append("\n");
            sb.append("Доступно ID: ").append(availableIds()).append("\n");
            sb.append("Наименьший свободный ID: ").append(getSmallestFreeId()).append("\n");
            sb.append("Наибольший занятый ID: ").append(getLargestUsedId()).append("\n");
            sb.append("Минимальный ID: ").append(MIN_ID).append("\n");
            sb.append("Максимальный ID: ").append(MAX_ID).append("\n");

            if (!usedIds.isEmpty()) {
                sb.append("Занятые ID (первые 20): ");
                int count = 0;
                for (Long id : usedIds) {
                    if (count++ >= 20) break;
                    sb.append(id);
                    if (count < 20 && usedIds.size() > count) {
                        sb.append(", ");
                    }
                }
                if (usedIds.size() > 20) {
                    sb.append("... и еще ").append(usedIds.size() - 20);
                }
                sb.append("\n");
            }

            long available = availableIds();
            if (available < 100) {
                sb.append("КРИТИЧНО: Осталось очень мало ID (").append(available).append(")!\n");
            } else if (available < 1000) {
                sb.append("ВНИМАНИЕ: Осталось мало ID (").append(available).append(")\n");
            } else if (available < 100000) {
                sb.append("Осталось ").append(available).append(" ID\n");
            } else {
                sb.append("Достаточно ID для работы\n");
            }

            return sb.toString();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Проверяет, является ли ID валидным.
     *
     * @param id проверяемый ID
     * @return true если ID валидный
     */
    public static boolean isValidId(long id) {
        return id >= MIN_ID && id <= MAX_ID;
    }
}