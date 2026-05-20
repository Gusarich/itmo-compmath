package solver;

import app.Lab4Config;

public final class LinearAlgebra {
    public static double[] solve(double[][] matrix, double[] vector) {
        int n = vector.length;
        if (matrix.length != n) {
            throw new IllegalArgumentException("Размерность матрицы нормальных уравнений не совпадает с правой частью.");
        }

        double[][] a = new double[n][n + 1];
        for (int row = 0; row < n; row++) {
            if (matrix[row].length != n) {
                throw new IllegalArgumentException("Матрица нормальных уравнений должна быть квадратной.");
            }
            System.arraycopy(matrix[row], 0, a[row], 0, n);
            a[row][n] = vector[row];
        }

        for (int col = 0; col < n - 1; col++) {
            int pivot = col;
            for (int row = col + 1; row < n; row++) {
                if (Math.abs(a[row][col]) > Math.abs(a[pivot][col])) {
                    pivot = row;
                }
            }
            if (Math.abs(a[pivot][col]) < Lab4Config.ZERO_EPS) {
                throw new IllegalArgumentException(
                        "Система нормальных уравнений вырождена. Проверьте, что значения x не создают зависимую таблицу.");
            }
            if (pivot != col) {
                double[] temp = a[pivot];
                a[pivot] = a[col];
                a[col] = temp;
            }

            for (int row = col + 1; row < n; row++) {
                double factor = a[row][col] / a[col][col];
                for (int j = col; j <= n; j++) {
                    a[row][j] -= factor * a[col][j];
                }
            }
        }
        if (Math.abs(a[n - 1][n - 1]) < Lab4Config.ZERO_EPS) {
            throw new IllegalArgumentException(
                    "Система нормальных уравнений вырождена. Проверьте, что значения x не создают зависимую таблицу.");
        }

        double[] solution = new double[n];
        for (int row = n - 1; row >= 0; row--) {
            double sum = a[row][n];
            for (int col = row + 1; col < n; col++) {
                sum -= a[row][col] * solution[col];
            }
            solution[row] = sum / a[row][row];
        }
        return solution;
    }

    private LinearAlgebra() {
    }
}
