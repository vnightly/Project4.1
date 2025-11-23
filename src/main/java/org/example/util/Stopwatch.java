package org.example.util;

/**
 * Утилитный класс для замера времени выполнения кода.
 * Используем простой интерфейс Runnable:
 *  - передаём лямбда-выражение с кодом;
 *  - measureMillis возвращает, сколько миллисекунд это заняло.
 */
public class Stopwatch {

    /**
     * Замеряет время выполнения задачи в миллисекундах.
     */
    public static long measureMillis(Runnable task) {
        long start = System.currentTimeMillis();
        task.run();
        long end = System.currentTimeMillis();
        return end - start;
    }
}
