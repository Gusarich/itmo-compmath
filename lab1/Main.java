import java.io.*;
import java.math.*;
import java.util.*;

public class Main {
    private static final int MAX_N = 20;
    private static final long DEFAULT_MAX_ITER = 100_000;
    private static final BigDecimal DEFAULT_EPS = new BigDecimal("0.001");
    private static final BigDecimal DEFAULT_RANGE = BigDecimal.TEN;
    private static final int PRINT_PRECISION = 20;
    private static final MathContext MC = new MathContext(50);

    public static void main(String[] args) {
        try (Scanner console = new Scanner(System.in)) {
            readInputAndSolve(console);
        } catch (NoSuchElementException e) {
            System.out.println("Неожиданный конец ввода");
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private static void readInputAndSolve(Scanner console) {
        System.out.println("ЛР1. Вариант 10: метод Гаусса-Зейделя");
        System.out.println("Источник ввода: 1 - клавиатура, 2 - файл, 3 - случайная матрица");
        int mode = retryOnError(() -> {
            int m = readInt(console);
            if (m < 1 || m > 3) throw new IllegalArgumentException("Неизвестный режим: " + m);
            return m;
        });
        if (mode == 1) readFromConsole(console);
        else if (mode == 2) readFromFile(console);
        else readRandom(console);
    }

    private static void readFromConsole(Scanner console) {
        System.out.println("Введите n, 1 <= n <= 20");
        int n = retryOnError(() -> {
            int v = readInt(console);
            if (v < 1 || v > MAX_N) throw new IllegalArgumentException("n должен быть в диапазоне 1.." + MAX_N);
            return v;
        });

        System.out.println("Введите матрицу A построчно, по n чисел в строке");
        BigDecimal[][] A = readMatrix(console, n);

        System.out.println("Введите вектор b, n чисел в одной строке");
        BigDecimal[] b = readVector(console, n);

        System.out.println("Введите точность eps (по умолчанию " + DEFAULT_EPS.toPlainString() + ")");
        BigDecimal eps = readPositiveBDOrDefault(console, "eps", DEFAULT_EPS);
        System.out.println("Введите максимальное число итераций M (по умолчанию " + DEFAULT_MAX_ITER + ")");
        long maxIter = readPositiveLongOrDefault(console, "M", DEFAULT_MAX_ITER);
        solveAndPrint(A, b, eps, maxIter);
    }

    private static void readRandom(Scanner console) {
        System.out.println("Введите n, 1 <= n <= 20");
        int n = retryOnError(() -> {
            int v = readInt(console);
            if (v < 1 || v > MAX_N) throw new IllegalArgumentException("n должен быть в диапазоне 1.." + MAX_N);
            return v;
        });

        System.out.println("Введите точность eps (по умолчанию " + DEFAULT_EPS.toPlainString() + ")");
        BigDecimal eps = readPositiveBDOrDefault(console, "eps", DEFAULT_EPS);

        System.out.println("Введите максимальное число итераций M (по умолчанию " + DEFAULT_MAX_ITER + ")");
        long maxIter = readPositiveLongOrDefault(console, "M", DEFAULT_MAX_ITER);

        System.out.println("Введите максимальный модуль случайных элементов (по умолчанию " + DEFAULT_RANGE.toPlainString() + ")");
        BigDecimal range = readPositiveBDOrDefault(console, "Максимальный модуль", DEFAULT_RANGE);

        Random rnd = new Random();
        BigDecimal[][] A = new BigDecimal[n][n];
        BigDecimal[] b = new BigDecimal[n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                A[i][j] = BigDecimal.valueOf(rnd.nextDouble() * 2.0 - 1.0).multiply(range, MC);
            }
            b[i] = BigDecimal.valueOf(rnd.nextDouble() * 2.0 - 1.0).multiply(range, MC);
        }

        System.out.println("Сгенерированная расширенная матрица [A|b]:");
        for (int i = 0; i < n; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < n; j++) {
                if (j > 0) sb.append("  ");
                sb.append(formatBD(A[i][j]));
            }
            sb.append("  | ");
            sb.append(formatBD(b[i]));
            System.out.println(sb);
        }

        solveAndPrint(A, b, eps, maxIter);
    }

    private static void readFromFile(Scanner console) {
        System.out.println("Введите путь к файлу");
        System.out.println("Формат файла:");
        System.out.println("n");
        System.out.println("a_11 ... a_1n b_1");
        System.out.println("...");
        System.out.println("a_n1 ... a_nn b_n");
        System.out.println("eps");
        System.out.println("M");

        while (true) {
            String path = readLine(console);
            try (Scanner fin = new Scanner(new File(path))) {
                if (!fin.hasNext()) throw new IllegalArgumentException("Файл пуст");
                int n = (int) parseLongToken(fin.next());
                if (n < 1 || n > MAX_N) throw new IllegalArgumentException("n должен быть в диапазоне 1.." + MAX_N);

                BigDecimal[][] A = new BigDecimal[n][n];
                BigDecimal[] b = new BigDecimal[n];
                for (int i = 0; i < n; i++) {
                    for (int j = 0; j < n; j++) {
                        if (!fin.hasNext()) throw new IllegalArgumentException("Неожиданный конец файла при чтении матрицы A");
                        A[i][j] = parseBDToken(fin.next());
                    }
                    if (!fin.hasNext()) throw new IllegalArgumentException("Неожиданный конец файла при чтении вектора b");
                    b[i] = parseBDToken(fin.next());
                }

                if (!fin.hasNext()) throw new IllegalArgumentException("В файле нет eps");
                BigDecimal eps = parseBDToken(fin.next());
                if (eps.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("eps должен быть больше 0");

                if (!fin.hasNext()) throw new IllegalArgumentException("В файле нет M");
                long maxIter = parseLongToken(fin.next());
                if (maxIter <= 0) throw new IllegalArgumentException("M должен быть больше 0");

                if (fin.hasNext()) throw new IllegalArgumentException("В файле лишние данные после M");

                solveAndPrint(A, b, eps, maxIter);
                return;
            } catch (FileNotFoundException e) {
                System.out.println("Ошибка: файл не найден: " + path);
            }
        }
    }

    private static BigDecimal[][] readMatrix(Scanner sc, int n) {
        BigDecimal[][] A = new BigDecimal[n][n];
        for (int i = 0; i < n; i++) {
            final int rowIdx = i;
            A[i] = retryOnError(() -> {
                System.out.print("  строка " + (rowIdx + 1) + ": ");
                String[] tokens = readTokens(sc);
                if (tokens.length != n) {
                    throw new IllegalArgumentException(
                            "Строка " + (rowIdx + 1) + ": ожидалось " + n + " чисел, получено " + tokens.length);
                }
                BigDecimal[] row = new BigDecimal[n];
                for (int j = 0; j < n; j++) {
                    row[j] = parseBDToken(tokens[j]);
                }
                return row;
            });
        }
        return A;
    }

    private static BigDecimal[] readVector(Scanner sc, int n) {
        return retryOnError(() -> {
            String[] tokens = readTokens(sc);
            if (tokens.length != n) {
                throw new IllegalArgumentException("Ожидалось " + n + " чисел, получено " + tokens.length);
            }
            BigDecimal[] b = new BigDecimal[n];
            for (int i = 0; i < n; i++) {
                b[i] = parseBDToken(tokens[i]);
            }
            return b;
        });
    }

    private static String readLine(Scanner sc) {
        System.out.print("> ");
        if (!sc.hasNextLine()) throw new NoSuchElementException();
        return sc.nextLine().trim();
    }

    private static String[] readTokens(Scanner sc) {
        String line = readLine(sc);
        if (line.isEmpty()) throw new IllegalArgumentException("Пустая строка при вводе данных");
        return line.split("\\s+");
    }

    private static int readInt(Scanner sc) {
        return (int) parseLongToken(readLine(sc));
    }

    private static long readPositiveLongOrDefault(Scanner sc, String name, long defaultVal) {
        while (true) {
            try {
                String line = readLine(sc);
                if (line.isEmpty()) return defaultVal;
                long v = parseLongToken(line);
                if (v <= 0) throw new IllegalArgumentException(name + " должен быть больше 0");
                return v;
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static BigDecimal readPositiveBDOrDefault(Scanner sc, String name, BigDecimal defaultVal) {
        while (true) {
            try {
                String line = readLine(sc);
                if (line.isEmpty()) return defaultVal;
                BigDecimal v = parseBDToken(line);
                if (v.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException(name + " должен быть больше 0");
                return v;
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    @FunctionalInterface
    private interface InputSupplier<T> {
        T get();
    }

    private static <T> T retryOnError(InputSupplier<T> supplier) {
        while (true) {
            try {
                return supplier.get();
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static long parseLongToken(String token) {
        try {
            return Long.parseLong(token);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректное целое число: " + token);
        }
    }

    private static BigDecimal parseBDToken(String token) {
        String normalized = token.replace(',', '.');
        try {
            return new BigDecimal(normalized);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректное число: " + token);
        }
    }

    private static void solveAndPrint(BigDecimal[][] A0, BigDecimal[] b0, BigDecimal eps, long maxIter) {
        int n = A0.length;

        DominanceTransform.Result dom = DominanceTransform.makeDiagonallyDominant(A0, b0);
        if (dom == null) {
            System.out.println("Невозможно получить диагональное преобладание перестановкой строк");
            return;
        }
        BigDecimal[][] A = dom.A;
        BigDecimal[] b = dom.b;

        boolean permutedRows = !isIdentityPerm(dom.rowPerm);

        if (!permutedRows) {
            System.out.println("Матрица уже имеет диагональное преобладание");
        } else {
            System.out.println("Диагональное преобладание достигнуто перестановками:");
            System.out.println("Перестановка строк:");
            for (int i = 0; i < n; i++) {
                System.out.println("  eq'" + (i + 1) + " = eq" + (dom.rowPerm[i] + 1));
            }
        }

        BigDecimal cNorm = normC(A);
        System.out.println("Норма матрицы C: ||C|| = " + formatBD(cNorm));
        if (cNorm.compareTo(BigDecimal.ONE) >= 0) {
            System.out.println("Предупреждение: ||C|| >= 1, условие сходимости из лекции (||C|| < 1) не выполняется");
        }

        GaussSeidelSolver.Result res = GaussSeidelSolver.solve(A, b, eps, maxIter);
        if (!res.converged) {
            System.out.println("Решение не достигло заданной точности за ограничение по итерациям");
        }

        System.out.println("Вектор неизвестных:");
        printVector("x", res.x);
        System.out.println("Количество итераций: " + res.iterations);
        System.out.println("Вектор погрешностей |x_i(k) - x_i(k-1)|:");
        printVector("d", res.errors);
    }

private static String formatBD(BigDecimal v) {
        return v.setScale(PRINT_PRECISION, RoundingMode.HALF_UP).toPlainString();
    }

    private static void printVector(String prefix, BigDecimal[] v) {
        for (int i = 0; i < v.length; i++) {
            System.out.println(prefix + (i + 1) + " = " + formatBD(v[i]));
        }
    }

    private static BigDecimal normC(BigDecimal[][] A) {
        int n = A.length;
        BigDecimal max = BigDecimal.ZERO;
        for (int i = 0; i < n; i++) {
            BigDecimal diag = A[i][i].abs();
            BigDecimal sum = BigDecimal.ZERO;
            for (int j = 0; j < n; j++) {
                if (j != i) sum = sum.add(A[i][j].abs());
            }
            BigDecimal rowNorm = sum.divide(diag, MC);
            if (rowNorm.compareTo(max) > 0) max = rowNorm;
        }
        return max;
    }

    private static boolean isIdentityPerm(int[] perm) {
        for (int i = 0; i < perm.length; i++) {
            if (perm[i] != i) return false;
        }
        return true;
    }

    private static class DominanceTransform {
        static class Result {
            final BigDecimal[][] A;
            final BigDecimal[] b;
            final int[] rowPerm;

            Result(BigDecimal[][] A, BigDecimal[] b, int[] rowPerm) {
                this.A = A;
                this.b = b;
                this.rowPerm = rowPerm;
            }
        }

        private static BigDecimal[][] permuteRows(BigDecimal[][] A, int[] rowPerm) {
            int n = A.length;
            BigDecimal[][] out = new BigDecimal[n][n];
            for (int i = 0; i < n; i++) System.arraycopy(A[rowPerm[i]], 0, out[i], 0, n);
            return out;
        }

        private static BigDecimal[] permuteVector(BigDecimal[] v, int[] perm) {
            int n = v.length;
            BigDecimal[] out = new BigDecimal[n];
            for (int i = 0; i < n; i++) out[i] = v[perm[i]];
            return out;
        }

        static Result makeDiagonallyDominant(BigDecimal[][] A, BigDecimal[] b) {
            int[] rowPerm = findDominantRowPermutation(A);
            if (rowPerm == null) return null;

            BigDecimal[][] A1 = permuteRows(A, rowPerm);
            BigDecimal[] b1 = permuteVector(b, rowPerm);
            return new Result(A1, b1, rowPerm);
        }

        private static int[] findDominantRowPermutation(BigDecimal[][] A) {
            int n = A.length;
            boolean[][] canPlace = new boolean[n][n];
            for (int row = 0; row < n; row++) {
                BigDecimal sum = BigDecimal.ZERO;
                for (int col = 0; col < n; col++) sum = sum.add(A[row][col].abs());
                for (int col = 0; col < n; col++) {
                    BigDecimal diagAbs = A[row][col].abs();
                    BigDecimal otherSum = sum.subtract(diagAbs);
                    canPlace[row][col] = (diagAbs.signum() != 0) && (diagAbs.compareTo(otherSum) >= 0);
                }
            }
            int[] rowPerm = new int[n];
            boolean[] used = new boolean[n];
            return assignRows(0, rowPerm, used, canPlace, n) ? rowPerm : null;
        }

        private static boolean assignRows(int pos, int[] rowPerm, boolean[] used, boolean[][] canPlace, int n) {
            if (pos == n) return true;
            for (int row = 0; row < n; row++) {
                if (!used[row] && canPlace[row][pos]) {
                    rowPerm[pos] = row;
                    used[row] = true;
                    if (assignRows(pos + 1, rowPerm, used, canPlace, n)) return true;
                    used[row] = false;
                }
            }
            return false;
        }
    }

    private static class GaussSeidelSolver {
        static class Result {
            final BigDecimal[] x;
            final BigDecimal[] errors;
            final long iterations;
            final boolean converged;

            Result(BigDecimal[] x, BigDecimal[] errors, long iterations, boolean converged) {
                this.x = x;
                this.errors = errors;
                this.iterations = iterations;
                this.converged = converged;
            }
        }

        static Result solve(BigDecimal[][] A, BigDecimal[] b, BigDecimal eps, long maxIter) {
            int n = A.length;
            BigDecimal[] x = new BigDecimal[n];
            BigDecimal[] prev = new BigDecimal[n];
            BigDecimal[] diff = new BigDecimal[n];
            for (int i = 0; i < n; i++) {
                x[i] = b[i].divide(A[i][i], MC);
            }

            long iterations = 0;
            boolean converged = false;
            while (iterations < maxIter) {
                iterations++;
                System.arraycopy(x, 0, prev, 0, n);

                for (int i = 0; i < n; i++) {
                    BigDecimal sum1 = BigDecimal.ZERO;
                    for (int j = 0; j < i; j++) sum1 = sum1.add(A[i][j].multiply(x[j]));
                    BigDecimal sum2 = BigDecimal.ZERO;
                    for (int j = i + 1; j < n; j++) sum2 = sum2.add(A[i][j].multiply(prev[j]));
                    x[i] = b[i].subtract(sum1).subtract(sum2).divide(A[i][i], MC);
                }

                BigDecimal maxDiff = BigDecimal.ZERO;
                for (int i = 0; i < n; i++) {
                    diff[i] = x[i].subtract(prev[i]).abs();
                    if (diff[i].compareTo(maxDiff) > 0) maxDiff = diff[i];
                }
                if (maxDiff.compareTo(eps) < 0) {
                    converged = true;
                    break;
                }
            }
            return new Result(x, diff, iterations, converged);
        }
    }
}
