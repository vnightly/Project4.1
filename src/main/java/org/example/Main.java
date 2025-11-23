package org.example;

import org.example.util.Stopwatch;
import org.example.vector.VectorOperations;
import org.example.matrix.MatrixOperations;
import org.example.matrix.TiledMatrixMultiplier;

import java.util.Random;

/**
 * Главный класс приложения.
 * Отсюда мы:
 *  - генерируем данные;
 *  - вызываем операции над векторами и матрицами;
 *  - измеряем время и печатаем результаты.
 *
 * Это консольное приложение (без GUI), но структура ООП:
 *  - отдельные классы для векторов и матриц;
 *  - отдельный класс для блочного умножения;
 *  - отдельный утилитный класс для замера времени.
 */
public class Main {

    // Размеры векторов для тестов
    private static final int[] VECTOR_SIZES = {1_000_000, 3_000_000, 6_000_000, 1000_000_000};

    // Размеры квадратных матриц для тестов
    private static final int[] MATRIX_SIZES = {200, 400, 600};

    // Размер тайла для блочного умножения
    private static final int TILE_SIZE = 32;

    // Один Random для всего приложения, чтобы были воспроизводимые результаты
    private static final Random RANDOM = new Random(42);

    public static void main(String[] args) {
        System.out.println("Max Heap: " +
                (Runtime.getRuntime().maxMemory() / 1024 / 1024) + " MB");
        System.out.println("Практическая работа №4 (Java, OOP-структура)");
        System.out.println("Операции с векторами и матрицами, параллелизм и блочное умножение\n");

        // Создаём объекты с операциями
        VectorOperations vectorOps = new VectorOperations(RANDOM);
        MatrixOperations matrixOps = new MatrixOperations(RANDOM);
        TiledMatrixMultiplier tiledMultiplier = new TiledMatrixMultiplier();

        runVectorPart(vectorOps);
        System.out.println("\n=============================================\n");
        runMatrixPart(matrixOps, tiledMultiplier);
    }

    /**
     * Часть 1: работа с векторами.
     */
    private static void runVectorPart(VectorOperations vectorOps) {
        System.out.println("Часть 1. Вектора (1D)\n");

        for (int n : VECTOR_SIZES) {
            System.out.println("Размер вектора: " + n);

            double[] a = vectorOps.generateRandomVector(n);
            double[] b = vectorOps.generateRandomVector(n);

            // Сложение
            long addSeq = Stopwatch.measureMillis(() -> vectorOps.addSequential(a, b));
            long addPar = Stopwatch.measureMillis(() -> vectorOps.addParallel(a, b));

            System.out.println("  Сложение:      seq = " + addSeq + " мс, par = " + addPar + " мс");

            // Поэлементное умножение
            long mulSeq = Stopwatch.measureMillis(() -> vectorOps.multiplySequential(a, b));
            long mulPar = Stopwatch.measureMillis(() -> vectorOps.multiplyParallel(a, b));

            System.out.println("  Умножение:     seq = " + mulSeq + " мс, par = " + mulPar + " мс");
            System.out.println();
        }
    }

    /**
     * Часть 2 и 3: работа с матрицами.
     */
    private static void runMatrixPart(MatrixOperations matrixOps, TiledMatrixMultiplier tiledMultiplier) {
        System.out.println("Часть 2 и 3. Матрицы (2D)\n");

        for (int n : MATRIX_SIZES) {
            System.out.println("Размер матриц: " + n + " x " + n);

            double[][] A = matrixOps.generateRandomMatrix(n, n);
            double[][] B = matrixOps.generateRandomMatrix(n, n);

            // --- Копирование ---
            long copySeq = Stopwatch.measureMillis(() -> matrixOps.copySequential(A));
            long copyPar = Stopwatch.measureMillis(() -> matrixOps.copyParallel(A));
            System.out.println("  Копирование:     seq = " + copySeq + " мс, par = " + copyPar + " мс");

            // --- Транспонирование ---
            long trSeq = Stopwatch.measureMillis(() -> matrixOps.transposeSequential(A));
            long trPar = Stopwatch.measureMillis(() -> matrixOps.transposeParallel(A));
            System.out.println("  Транспонирование: seq = " + trSeq + " мс, par = " + trPar + " мс");

            // --- Умножение 1: по элементам ---
            long m1Seq = Stopwatch.measureMillis(() -> matrixOps.multiplyNaive(A, B));
            long m1Par = Stopwatch.measureMillis(() -> matrixOps.multiplyElementParallel(A, B));
            System.out.println("  Умножение 1 (по элементам): seq = " + m1Seq + " мс, par = " + m1Par + " мс");

            // --- Умножение 2: по строкам ---
            long m2Seq = Stopwatch.measureMillis(() -> matrixOps.multiplyRowBasedSequential(A, B));
            long m2Par = Stopwatch.measureMillis(() -> matrixOps.multiplyRowBasedParallel(A, B));
            System.out.println("  Умножение 2 (по строкам):   seq = " + m2Seq + " мс, par = " + m2Par + " мс");

            // --- Умножение 3: блочное (tiled) ---
            long m3 = Stopwatch.measureMillis(() -> tiledMultiplier.multiplyTiled(A, B, TILE_SIZE));
            System.out.println("  Умножение 3 (tiled):        time = " + m3 + " мс\n");
        }
    }
}
