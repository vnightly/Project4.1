package org.example.matrix;

import java.util.Random;
import java.util.stream.IntStream;

/**
 * Класс с базовыми операциями над матрицами:
 *  - генерация;
 *  - копирование (seq + parallel);
 *  - транспонирование (seq + parallel);
 *  - умножение (наивное, по элементам, по строкам).
 *
 * Здесь нет блочного (tiled) умножения — оно вынесено в отдельный класс
 * TiledMatrixMultiplier, чтобы была понятная логическая структура.
 */
public class MatrixOperations {

    private final Random random;

    public MatrixOperations(Random random) {
        this.random = random;
    }

    /**
     * Генерация матрицы размером rows x cols со случайными числами.
     */
    public double[][] generateRandomMatrix(int rows, int cols) {
        double[][] m = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                m[i][j] = random.nextDouble();
            }
        }
        return m;
    }

    /**
     * Последовательное копирование матрицы.
     */
    public double[][] copySequential(double[][] src) {
        int rows = src.length;
        int cols = src[0].length;
        double[][] dst = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                dst[i][j] = src[i][j];
            }
        }
        return dst;
    }

    /**
     * Параллельное копирование матрицы:
     *  каждая строка копируется в отдельной задаче.
     */
    public double[][] copyParallel(double[][] src) {
        int rows = src.length;
        int cols = src[0].length;
        double[][] dst = new double[rows][cols];
        IntStream.range(0, rows).parallel().forEach(i -> {
            for (int j = 0; j < cols; j++) {
                dst[i][j] = src[i][j];
            }
        });
        return dst;
    }

    /**
     * Последовательное транспонирование матрицы.
     */
    public double[][] transposeSequential(double[][] src) {
        int rows = src.length;
        int cols = src[0].length;
        double[][] dst = new double[cols][rows];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                dst[j][i] = src[i][j];
            }
        }
        return dst;
    }

    /**
     * Параллельное транспонирование матрицы.
     */
    public double[][] transposeParallel(double[][] src) {
        int rows = src.length;
        int cols = src[0].length;
        double[][] dst = new double[cols][rows];
        IntStream.range(0, rows).parallel().forEach(i -> {
            for (int j = 0; j < cols; j++) {
                dst[j][i] = src[i][j];
            }
        });
        return dst;
    }

    /**
     * Наивное умножение матриц (последовательно, три вложенных цикла).
     */
    public double[][] multiplyNaive(double[][] A, double[][] B) {
        int n = A.length;
        int m = A[0].length;
        int k = B[0].length;
        double[][] C = new double[n][k];

        for (int i = 0; i < n; i++) {
            for (int t = 0; t < m; t++) {
                double aVal = A[i][t];
                for (int j = 0; j < k; j++) {
                    C[i][j] += aVal * B[t][j];
                }
            }
        }
        return C;
    }

    /**
     * Параллельное умножение "по элементам":
     *  каждый поток считает один элемент C[i][j].
     */
    public double[][] multiplyElementParallel(double[][] A, double[][] B) {
        int n = A.length;
        int m = A[0].length;
        int k = B[0].length;
        double[][] C = new double[n][k];

        int total = n * k;
        IntStream.range(0, total).parallel().forEach(index -> {
            int i = index / k;
            int j = index % k;
            double sum = 0.0;
            for (int t = 0; t < m; t++) {
                sum += A[i][t] * B[t][j];
            }
            C[i][j] = sum;
        });
        return C;
    }

    /**
     * Умножение "по строкам" (последовательная версия):
     *  концентрируемся на том, что считаем строку за строкой.
     */
    public double[][] multiplyRowBasedSequential(double[][] A, double[][] B) {
        int n = A.length;
        int m = A[0].length;
        int k = B[0].length;
        double[][] C = new double[n][k];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < k; j++) {
                double sum = 0.0;
                for (int t = 0; t < m; t++) {
                    sum += A[i][t] * B[t][j];
                }
                C[i][j] = sum;
            }
        }
        return C;
    }

    /**
     * Параллельная версия "по строкам":
     *  каждая строка результата считается отдельной задачей.
     */
    public double[][] multiplyRowBasedParallel(double[][] A, double[][] B) {
        int n = A.length;
        int m = A[0].length;
        int k = B[0].length;
        double[][] C = new double[n][k];

        IntStream.range(0, n).parallel().forEach(i -> {
            for (int j = 0; j < k; j++) {
                double sum = 0.0;
                for (int t = 0; t < m; t++) {
                    sum += A[i][t] * B[t][j];
                }
                C[i][j] = sum;
            }
        });
        return C;
    }
}
