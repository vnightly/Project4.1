package org.example.matrix;

/**
 * Класс с оптимизированным (блочным, tiled) умножением матриц.
 *
 * Идея:
 *  - разбиваем матрицы на блоки (тайлы) размера tileSize x tileSize;
 *  - загружаем блоки A и B во временные локальные массивы;
 *  - многократно используем их внутри вложенных циклов;
 *  - тем самым уменьшаем количество обращений к "глобальной" памяти
 *    и лучше используем кэш процессора.
 *
 * Это аналог идеи "разделяемой памяти" (shared memory) на GPU,
 * только здесь всё работает на CPU и в обычной памяти Java.
 */
public class TiledMatrixMultiplier {

    /**
     * Блочное (tiled) умножение матриц A и B.
     *
     * @param A        левая матрица
     * @param B        правая матрица
     * @param tileSize размер тайла (например, 16, 32)
     * @return результат умножения A * B
     */
    public double[][] multiplyTiled(double[][] A, double[][] B, int tileSize) {
        int n = A.length;       // количество строк A
        int m = A[0].length;    // количество столбцов A (и строк B)
        int k = B[0].length;    // количество столбцов B

        double[][] C = new double[n][k];

        // Внешние циклы по блокам строк (ii) и столбцов (jj) результата
        for (int ii = 0; ii < n; ii += tileSize) {
            for (int jj = 0; jj < k; jj += tileSize) {

                // Для каждого блока результата C[ii..ii+tileSize, jj..jj+tileSize]
                // проходим по всем блокам по измерению m (kk)
                for (int kk = 0; kk < m; kk += tileSize) {

                    // Вычисляем реальные размеры блоков (когда матрица не делится ровно)
                    int aBlockRows = Math.min(tileSize, n - ii);
                    int aBlockCols = Math.min(tileSize, m - kk);
                    int bBlockCols = Math.min(tileSize, k - jj);

                    // Локальные временные блоки (аналог "разделяемой памяти")
                    double[][] blockA = new double[aBlockRows][aBlockCols];
                    double[][] blockB = new double[aBlockCols][bBlockCols];

                    // Загружаем подматрицу A в blockA
                    for (int i = 0; i < aBlockRows; i++) {
                        for (int t = 0; t < aBlockCols; t++) {
                            blockA[i][t] = A[ii + i][kk + t];
                        }
                    }

                    // Загружаем подматрицу B в blockB
                    for (int t = 0; t < aBlockCols; t++) {
                        for (int j = 0; j < bBlockCols; j++) {
                            blockB[t][j] = B[kk + t][jj + j];
                        }
                    }

                    // Перемножаем локальные блоки blockA и blockB
                    // и добавляем вклад в соответствующую часть C
                    for (int i = 0; i < aBlockRows; i++) {
                        for (int j = 0; j < bBlockCols; j++) {
                            double sum = 0.0;
                            for (int t = 0; t < aBlockCols; t++) {
                                sum += blockA[i][t] * blockB[t][j];
                            }
                            C[ii + i][jj + j] += sum;
                        }
                    }
                }
            }
        }
        return C;
    }
}
