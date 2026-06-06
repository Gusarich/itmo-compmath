package solver;

import model.AnalysisResult;
import model.DifferenceTable;
import model.InterpolationDataset;
import model.InterpolationMethod;
import model.InterpolationResult;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

public final class Interpolation {
    public static AnalysisResult analyze(InterpolationDataset dataset, double targetX) {
        if (!Double.isFinite(targetX)) {
            throw new IllegalArgumentException("Аргумент интерполяции должен быть конечным числом.");
        }

        DifferenceTable table = buildDifferenceTable(dataset);
        List<InterpolationResult> results = new ArrayList<>();

        results.add(lagrange(dataset, targetX));
        results.add(newtonDivided(dataset, targetX, InterpolationMethod.NEWTON_DIVIDED_FORWARD, false));
        results.add(newtonDivided(dataset, targetX, InterpolationMethod.NEWTON_DIVIDED_BACKWARD, true));

        if (dataset.uniformGrid) {
            results.add(newtonFiniteForward(dataset, table, targetX));
            results.add(newtonFiniteBackward(dataset, table, targetX));
            results.add(gauss(dataset, table, targetX, InterpolationMethod.GAUSS_FORWARD, true));
            results.add(gauss(dataset, table, targetX, InterpolationMethod.GAUSS_BACKWARD, false));
            results.add(stirling(dataset, table, targetX));
            results.add(bessel(dataset, table, targetX));
        } else {
            results.add(InterpolationResult.invalid(
                    InterpolationMethod.NEWTON_FINITE_FORWARD,
                    "Метод требует равноотстоящие узлы."));
            results.add(InterpolationResult.invalid(
                    InterpolationMethod.NEWTON_FINITE_BACKWARD,
                    "Метод требует равноотстоящие узлы."));
            results.add(InterpolationResult.invalid(
                    InterpolationMethod.GAUSS_FORWARD,
                    "Метод требует равноотстоящие узлы."));
            results.add(InterpolationResult.invalid(
                    InterpolationMethod.GAUSS_BACKWARD,
                    "Метод требует равноотстоящие узлы."));
            results.add(InterpolationResult.invalid(
                    InterpolationMethod.STIRLING,
                    "Метод требует равноотстоящие узлы."));
            results.add(InterpolationResult.invalid(
                    InterpolationMethod.BESSEL,
                    "Метод требует равноотстоящие узлы."));
        }

        return new AnalysisResult(dataset, targetX, table, results);
    }

    public static DifferenceTable buildDifferenceTable(InterpolationDataset dataset) {
        int n = dataset.size();
        double[][] finite = new double[n][n];
        double[][] divided = new double[n][n];
        for (int i = 0; i < n; i++) {
            finite[0][i] = dataset.y[i];
            divided[0][i] = dataset.y[i];
        }

        for (int order = 1; order < n; order++) {
            for (int i = 0; i < n - order; i++) {
                finite[order][i] = finite[order - 1][i + 1] - finite[order - 1][i];
                divided[order][i] = (divided[order - 1][i + 1] - divided[order - 1][i])
                        / (dataset.x[i + order] - dataset.x[i]);
            }
        }
        return new DifferenceTable(finite, divided);
    }

    public static double evaluateLagrange(double[] x, double[] y, double value) {
        double result = 0.0;
        for (int i = 0; i < x.length; i++) {
            double basis = 1.0;
            for (int j = 0; j < x.length; j++) {
                if (i == j) {
                    continue;
                }
                basis *= (value - x[j]) / (x[i] - x[j]);
            }
            result += y[i] * basis;
        }
        return result;
    }

    public static double[] newtonCoefficients(double[] x, double[] y) {
        double[] coefficients = y.clone();
        for (int order = 1; order < x.length; order++) {
            for (int i = x.length - 1; i >= order; i--) {
                coefficients[i] = (coefficients[i] - coefficients[i - 1])
                        / (x[i] - x[i - order]);
            }
        }
        return coefficients;
    }

    public static double evaluateNewton(double[] xOrder, double[] coefficients, double value) {
        double result = coefficients[coefficients.length - 1];
        for (int i = coefficients.length - 2; i >= 0; i--) {
            result = result * (value - xOrder[i]) + coefficients[i];
        }
        return result;
    }

    private static InterpolationResult lagrange(InterpolationDataset dataset, double targetX) {
        DoubleUnaryOperator evaluator = value -> evaluateLagrange(dataset.x, dataset.y, value);
        return InterpolationResult.valid(
                InterpolationMethod.LAGRANGE,
                evaluator.applyAsDouble(targetX),
                "Использованы все узлы таблицы.",
                "Полином Лагранжа строится как сумма y_i L_i(x).",
                evaluator);
    }

    private static InterpolationResult newtonDivided(
            InterpolationDataset dataset,
            double targetX,
            InterpolationMethod method,
            boolean backward) {
        double[] orderedX = orderArray(dataset.x, backward);
        double[] orderedY = orderArray(dataset.y, backward);
        double[] coefficients = newtonCoefficients(orderedX, orderedY);
        DoubleUnaryOperator evaluator = value -> evaluateNewton(orderedX, coefficients, value);
        String side = backward ? "правого" : "левого";
        return InterpolationResult.valid(
                method,
                evaluator.applyAsDouble(targetX),
                "Форма Ньютона от " + side + " края таблицы.",
                "Использована таблица разделенных разностей; порядок узлов: "
                        + formatOrder(orderedX) + ".",
                evaluator);
    }

    private static InterpolationResult newtonFiniteForward(
            InterpolationDataset dataset,
            DifferenceTable table,
            double targetX) {
        DoubleUnaryOperator evaluator = value -> {
            double t = (value - dataset.x[0]) / dataset.step;
            double result = table.finite[0][0];
            double multiplier = 1.0;
            for (int order = 1; order < dataset.size(); order++) {
                multiplier *= (t - (order - 1)) / order;
                result += multiplier * table.finite[order][0];
            }
            return result;
        };
        double t = (targetX - dataset.x[0]) / dataset.step;
        return InterpolationResult.valid(
                InterpolationMethod.NEWTON_FINITE_FORWARD,
                evaluator.applyAsDouble(targetX),
                "t = " + format(t) + "; формула от начала таблицы.",
                "Первая формула Ньютона применена к конечным разностям Δ^k y_0.",
                evaluator);
    }

    private static InterpolationResult newtonFiniteBackward(
            InterpolationDataset dataset,
            DifferenceTable table,
            double targetX) {
        int n = dataset.size();
        DoubleUnaryOperator evaluator = value -> {
            double t = (value - dataset.x[n - 1]) / dataset.step;
            double result = table.finite[0][n - 1];
            double multiplier = 1.0;
            for (int order = 1; order < n; order++) {
                multiplier *= (t + (order - 1)) / order;
                result += multiplier * table.finite[order][n - 1 - order];
            }
            return result;
        };
        double t = (targetX - dataset.x[n - 1]) / dataset.step;
        return InterpolationResult.valid(
                InterpolationMethod.NEWTON_FINITE_BACKWARD,
                evaluator.applyAsDouble(targetX),
                "t = " + format(t) + "; формула от конца таблицы.",
                "Вторая формула Ньютона применена к конечным разностям у правого края.",
                evaluator);
    }

    private static InterpolationResult gauss(
            InterpolationDataset dataset,
            DifferenceTable table,
            double targetX,
            InterpolationMethod method,
            boolean forward) {
        int center = forward ? (dataset.size() - 1) / 2 : dataset.size() / 2;
        if (!canUseGauss(dataset.size(), center, forward)) {
            return InterpolationResult.invalid(
                    method,
                    "Недостаточно узлов вокруг центра для формулы Гаусса.");
        }

        double t = (targetX - dataset.x[center]) / dataset.step;
        String formula = forward ? "первая" : "вторая";
        String recommendation = (forward && t >= -1.0e-12) || (!forward && t <= 1.0e-12)
                ? "условие направления формулы выполнено"
                : "значение находится вне основной зоны этой формулы";
        DoubleUnaryOperator evaluator = value -> evaluateGauss(dataset, table, value, center, forward);
        return InterpolationResult.valid(
                method,
                evaluator.applyAsDouble(targetX),
                "Центр x_" + center + " = " + format(dataset.x[center]) + ", t = "
                        + format(t) + "; " + recommendation + ".",
                "Использована " + formula + " формула Гаусса через центральные конечные разности.",
                evaluator);
    }

    private static InterpolationResult stirling(
            InterpolationDataset dataset,
            DifferenceTable table,
            double targetX) {
        if (dataset.size() % 2 == 0) {
            return InterpolationResult.invalid(
                    InterpolationMethod.STIRLING,
                    "Метод Стирлинга по лекции строится по нечетному числу узлов.");
        }
        int center = dataset.size() / 2;
        if (!canUseStirling(dataset.size(), center)) {
            return InterpolationResult.invalid(
                    InterpolationMethod.STIRLING,
                    "Недостаточно узлов вокруг центра для формулы Стирлинга.");
        }

        DoubleUnaryOperator evaluator = value -> evaluateStirling(dataset, table, value, center);
        double t = (targetX - dataset.x[center]) / dataset.step;
        String recommendation = Math.abs(t) <= 0.25 + 1.0e-12
                ? "условие |t| <= 0.25 выполнено"
                : "значение вне рекомендуемой зоны |t| <= 0.25";
        return InterpolationResult.valid(
                InterpolationMethod.STIRLING,
                evaluator.applyAsDouble(targetX),
                "Центр x_" + center + " = " + format(dataset.x[center]) + ", t = "
                        + format(t) + "; " + recommendation + ".",
                "Формула Стирлинга применена напрямую через центральные конечные разности.",
                evaluator);
    }

    private static InterpolationResult bessel(
            InterpolationDataset dataset,
            DifferenceTable table,
            double targetX) {
        if (dataset.size() < 4) {
            return InterpolationResult.invalid(
                    InterpolationMethod.BESSEL,
                    "Метод Бесселя требует не менее четырех равноотстоящих узлов.");
        }
        if (dataset.size() % 2 != 0) {
            return InterpolationResult.invalid(
                    InterpolationMethod.BESSEL,
                    "Метод Бесселя по лекции строится по четному числу узлов.");
        }
        int left = dataset.size() / 2 - 1;
        if (!canUseBessel(dataset.size(), left)) {
            return InterpolationResult.invalid(
                    InterpolationMethod.BESSEL,
                    "Недостаточно узлов вокруг центральной пары для формулы Бесселя.");
        }

        DoubleUnaryOperator evaluator = value -> evaluateBessel(dataset, table, value, left);
        double t = (targetX - dataset.x[left]) / dataset.step;
        String recommendation = (t >= 0.25 - 1.0e-12 && t <= 0.75 + 1.0e-12)
                ? "условие 0.25 <= t <= 0.75 выполнено"
                : "значение вне рекомендуемой зоны 0.25 <= t <= 0.75";
        return InterpolationResult.valid(
                InterpolationMethod.BESSEL,
                evaluator.applyAsDouble(targetX),
                "Центральная пара [" + format(dataset.x[left]) + "; "
                        + format(dataset.x[left + 1]) + "], t = " + format(t)
                        + "; " + recommendation + ".",
                "Формула Бесселя применена напрямую через центральные конечные разности.",
                evaluator);
    }

    private static double[] orderArray(double[] source, boolean reverse) {
        double[] ordered = new double[source.length];
        for (int i = 0; i < source.length; i++) {
            ordered[i] = reverse ? source[source.length - 1 - i] : source[i];
        }
        return ordered;
    }

    private static double evaluateGauss(
            InterpolationDataset dataset,
            DifferenceTable table,
            double value,
            int center,
            boolean forward) {
        double t = (value - dataset.x[center]) / dataset.step;
        double result = table.finite[0][center];
        for (int order = 1; order < dataset.size(); order++) {
            int differenceIndex = gaussDifferenceIndex(order, center, forward);
            result += gaussMultiplier(order, t, forward)
                    * table.finite[order][differenceIndex] / factorial(order);
        }
        return result;
    }

    private static int gaussDifferenceIndex(int order, int center, boolean forward) {
        if (forward) {
            return center - order / 2;
        }
        return center - (order + 1) / 2;
    }

    private static double gaussMultiplier(int order, double t, boolean forward) {
        int half = order / 2;
        double multiplier = 1.0;
        int from = forward ? -half : -(order - 1) / 2;
        int to = forward ? (order - 1) / 2 : half;
        for (int shift = from; shift <= to; shift++) {
            multiplier *= t + shift;
        }
        return multiplier;
    }

    private static boolean canUseGauss(int size, int center, boolean forward) {
        for (int order = 1; order < size; order++) {
            if (!hasDifference(size, order, gaussDifferenceIndex(order, center, forward))) {
                return false;
            }
        }
        return true;
    }

    private static double evaluateStirling(
            InterpolationDataset dataset,
            DifferenceTable table,
            double value,
            int center) {
        double t = (value - dataset.x[center]) / dataset.step;
        double result = table.finite[0][center];
        for (int order = 1; order < dataset.size(); order++) {
            result += stirlingMultiplier(order, t)
                    * stirlingDifference(table, order, center) / factorial(order);
        }
        return result;
    }

    private static double stirlingMultiplier(int order, double t) {
        if (order % 2 == 0) {
            int half = order / 2;
            double multiplier = t * t;
            for (int shift = 1; shift < half; shift++) {
                multiplier *= t * t - shift * shift;
            }
            return multiplier;
        }

        int half = (order + 1) / 2;
        double multiplier = t;
        for (int shift = 1; shift < half; shift++) {
            multiplier *= t * t - shift * shift;
        }
        return multiplier;
    }

    private static double stirlingDifference(DifferenceTable table, int order, int center) {
        if (order % 2 == 0) {
            return table.finite[order][center - order / 2];
        }

        int half = (order + 1) / 2;
        return 0.5 * (table.finite[order][center - half]
                + table.finite[order][center - half + 1]);
    }

    private static boolean canUseStirling(int size, int center) {
        for (int order = 1; order < size; order++) {
            if (order % 2 == 0) {
                if (!hasDifference(size, order, center - order / 2)) {
                    return false;
                }
            } else {
                int half = (order + 1) / 2;
                if (!hasDifference(size, order, center - half)
                        || !hasDifference(size, order, center - half + 1)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static double evaluateBessel(
            InterpolationDataset dataset,
            DifferenceTable table,
            double value,
            int left) {
        double t = (value - dataset.x[left]) / dataset.step;
        double result = 0.5 * (table.finite[0][left] + table.finite[0][left + 1])
                + (t - 0.5) * table.finite[1][left];
        for (int order = 2; order < dataset.size(); order++) {
            result += besselMultiplier(order, t)
                    * besselDifference(table, order, left) / factorial(order);
        }
        return result;
    }

    private static double besselMultiplier(int order, double t) {
        double multiplier = t * (t - 1.0);
        int pairs = order / 2 - 1;
        for (int shift = 1; shift <= pairs; shift++) {
            multiplier *= (t + shift) * (t - 1.0 - shift);
        }
        if (order % 2 != 0) {
            multiplier *= t - 0.5;
        }
        return multiplier;
    }

    private static double besselDifference(DifferenceTable table, int order, int left) {
        if (order % 2 == 0) {
            int half = order / 2;
            return 0.5 * (table.finite[order][left - half]
                    + table.finite[order][left - half + 1]);
        }

        int half = (order - 1) / 2;
        return table.finite[order][left - half];
    }

    private static boolean canUseBessel(int size, int left) {
        if (!hasDifference(size, 1, left)) {
            return false;
        }
        for (int order = 2; order < size; order++) {
            if (order % 2 == 0) {
                int half = order / 2;
                if (!hasDifference(size, order, left - half)
                        || !hasDifference(size, order, left - half + 1)) {
                    return false;
                }
            } else {
                int half = (order - 1) / 2;
                if (!hasDifference(size, order, left - half)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean hasDifference(int size, int order, int index) {
        return order >= 0 && order < size && index >= 0 && index + order < size;
    }

    private static double factorial(int value) {
        double result = 1.0;
        for (int i = 2; i <= value; i++) {
            result *= i;
        }
        return result;
    }

    private static String formatOrder(double[] x) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < x.length; i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(format(x[i]));
        }
        return builder.toString();
    }

    private static String format(double value) {
        if (!Double.isFinite(value)) {
            return "н/д";
        }
        return String.format(java.util.Locale.US, "%.6f", value)
                .replaceAll("0+$", "")
                .replaceAll("\\.$", "");
    }

    private Interpolation() {
    }
}
