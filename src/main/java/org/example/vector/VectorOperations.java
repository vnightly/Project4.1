package org.example.vector;

import java.util.Random;
import java.util.stream.IntStream;

/**
 * Класс с операциями над одномерными структурами (векторами).
 * Здесь реализованы:
 *  - генерация случайного вектора;
 *  - последовательное сложение;
 *  - параллельное сложение;
 *  - последовательное поэлементное умножение;
 *  - параллельное поэлементное умножение.
 */
public class VectorOperations {

    // Random для генерации чисел (передаётся извне, чтобы контролировать seed)
    private final Random random;

    /**
     * Конструктор принимает внешний Random, чтобы можно было
     * задать seed один раз в Main.
     */
    public VectorOperations(Random random) {
        this.random = random;
    }

    /**
     * Генерация случайного вектора длиной n.
     */
    public double[] generateRandomVector(int n) {
        double[] v = new double[n];
        for (int i = 0; i < n; i++) {
            v[i] = random.nextDouble();
        }
        return v;
    }

    /**
     * Последовательное сложение двух векторов одинаковой длины.
     */
    public double[] addSequential(double[] a, double[] b) {
        double[] c = new double[a.length];
        for (int i = 0; i < a.length; i++) {
            c[i] = a[i] + b[i];
        }
        return c;
    }

    /**
     * Параллельное сложение двух векторов:
     *  каждый индекс обрабатывается в отдельной задаче в parallel stream.
     */
    public double[] addParallel(double[] a, double[] b) {
        double[] c = new double[a.length];
        IntStream.range(0, a.length).parallel().forEach(i -> {
            c[i] = a[i] + b[i];
        });
        return c;
    }

    /**
     * Последовательное поэлементное умножение векторов.
     */
    public double[] multiplySequential(double[] a, double[] b) {
        double[] c = new double[a.length];
        for (int i = 0; i < a.length; i++) {
            c[i] = a[i] * b[i];
        }
        return c;
    }

    /**
     * Параллельное поэлементное умножение векторов.
     */
    public double[] multiplyParallel(double[] a, double[] b) {
        double[] c = new double[a.length];
        IntStream.range(0, a.length).parallel().forEach(i -> {
            c[i] = a[i] * b[i];
        });
        return c;
    }
}
