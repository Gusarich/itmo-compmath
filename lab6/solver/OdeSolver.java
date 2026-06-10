package solver;

import app.Lab6Config;
import io.InputUtils;
import model.AnalysisResult;
import model.MethodResult;
import model.OdeFunction;
import model.OdeInput;
import model.OdeMethod;

import java.util.ArrayList;
import java.util.List;

public final class OdeSolver {
    public static AnalysisResult analyze(OdeInput input) {
        double[] x = input.grid();
        double[] exact = exactValues(input, x);
        List<MethodResult> results = new ArrayList<>();

        results.add(euler(input, x, exact));
        results.add(improvedEuler(input, x, exact));
        results.add(rungeKutta4(input, x, exact));
        results.add(adams(input, x, exact));
        results.add(milne(input, x, exact));

        return new AnalysisResult(input, x, exact, results);
    }

    public static double[] solveEuler(OdeInput input) {
        return integrateEuler(input, input.grid());
    }

    public static double[] solveImprovedEuler(OdeInput input) {
        return integrateImprovedEuler(input, input.grid());
    }

    public static double[] solveRungeKutta4(OdeInput input) {
        return integrateRungeKutta4(input, input.grid());
    }

    private static MethodResult euler(OdeInput input, double[] x, double[] exact) {
        double[] y = integrateEuler(input, x);
        double runge = maxRungeError(input, OdeMethod.EULER, y);
        double exactError = maxExactError(y, exact);
        return MethodResult.valid(
                OdeMethod.EULER,
                y,
                runge,
                exactError,
                accuracyStatus("Рунге", runge, input.epsilon),
                "Одношаговый метод первого порядка: y[i+1] = y[i] + h f(x[i], y[i]).");
    }

    private static MethodResult improvedEuler(OdeInput input, double[] x, double[] exact) {
        double[] y = integrateImprovedEuler(input, x);
        double runge = maxRungeError(input, OdeMethod.IMPROVED_EULER, y);
        double exactError = maxExactError(y, exact);
        return MethodResult.valid(
                OdeMethod.IMPROVED_EULER,
                y,
                runge,
                exactError,
                accuracyStatus("Рунге", runge, input.epsilon),
                "Сначала выполняется прогноз Эйлера, затем пересчет по среднему наклону.");
    }

    private static MethodResult rungeKutta4(OdeInput input, double[] x, double[] exact) {
        double[] y = integrateRungeKutta4(input, x);
        double runge = maxRungeError(input, OdeMethod.RUNGE_KUTTA_4, y);
        double exactError = maxExactError(y, exact);
        return MethodResult.valid(
                OdeMethod.RUNGE_KUTTA_4,
                y,
                runge,
                exactError,
                accuracyStatus("Рунге", runge, input.epsilon),
                "На каждом шаге вычисляются k1, k2, k3, k4; порядок точности p = 4.");
    }

    private static MethodResult adams(OdeInput input, double[] x, double[] exact) {
        if (input.steps < 4) {
            return MethodResult.invalid(OdeMethod.ADAMS, "Метод требует не менее четырех шагов.");
        }
        double[] y = integrateAdams(input, x);
        double exactError = maxExactError(y, exact);
        return MethodResult.valid(
                OdeMethod.ADAMS,
                y,
                Double.NaN,
                exactError,
                accuracyStatus("точного решения", exactError, input.epsilon),
                "Стартовые y1, y2, y3 получены методом Рунге-Кутта 4; далее предиктор и корректор Адамса.");
    }

    private static MethodResult milne(OdeInput input, double[] x, double[] exact) {
        if (input.steps < 4) {
            return MethodResult.invalid(OdeMethod.MILNE, "Метод требует не менее четырех шагов.");
        }
        double[] y = integrateMilne(input, x);
        double exactError = maxExactError(y, exact);
        return MethodResult.valid(
                OdeMethod.MILNE,
                y,
                Double.NaN,
                exactError,
                accuracyStatus("точного решения", exactError, input.epsilon),
                "Стартовые y1, y2, y3 получены методом Рунге-Кутта 4; далее прогноз и итерационная коррекция Милна.");
    }

    private static double[] exactValues(OdeInput input, double[] x) {
        double[] exact = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            exact[i] = input.exactAt(x[i]);
        }
        return exact;
    }

    private static double[] integrateEuler(OdeInput input, double[] x) {
        double[] y = initialArray(input, x);
        for (int i = 0; i < x.length - 1; i++) {
            double step = x[i + 1] - x[i];
            y[i + 1] = y[i] + step * input.function.f(x[i], y[i]);
            ensureFinite(y[i + 1]);
        }
        return y;
    }

    private static double[] integrateImprovedEuler(OdeInput input, double[] x) {
        double[] y = initialArray(input, x);
        for (int i = 0; i < x.length - 1; i++) {
            double step = x[i + 1] - x[i];
            double f0 = input.function.f(x[i], y[i]);
            double predicted = y[i] + step * f0;
            y[i + 1] = y[i] + 0.5 * step * (f0 + input.function.f(x[i + 1], predicted));
            ensureFinite(y[i + 1]);
        }
        return y;
    }

    private static double[] integrateRungeKutta4(OdeInput input, double[] x) {
        double[] y = initialArray(input, x);
        for (int i = 0; i < x.length - 1; i++) {
            y[i + 1] = rk4Step(input.function, x[i], y[i], x[i + 1] - x[i]);
            ensureFinite(y[i + 1]);
        }
        return y;
    }

    private static double[] integrateAdams(OdeInput input, double[] x) {
        double[] y = initialArray(input, x);
        seedWithRungeKutta(input, x, y);
        for (int i = 3; i < x.length - 1; i++) {
            double h = x[i + 1] - x[i];
            double f0 = input.function.f(x[i], y[i]);
            double f1 = input.function.f(x[i - 1], y[i - 1]);
            double f2 = input.function.f(x[i - 2], y[i - 2]);
            double f3 = input.function.f(x[i - 3], y[i - 3]);
            double predicted = y[i] + h / 24.0 * (55.0 * f0 - 59.0 * f1 + 37.0 * f2 - 9.0 * f3);
            double corrected = predicted;
            for (int iteration = 0; iteration < Lab6Config.CORRECTOR_MAX_ITERATIONS; iteration++) {
                double previous = corrected;
                double fNext = input.function.f(x[i + 1], previous);
                corrected = y[i] + h / 24.0 * (9.0 * fNext + 19.0 * f0 - 5.0 * f1 + f2);
                ensureFinite(corrected);
                if (Math.abs(corrected - previous) <= input.epsilon) {
                    break;
                }
            }
            y[i + 1] = corrected;
        }
        return y;
    }

    private static double[] integrateMilne(OdeInput input, double[] x) {
        double[] y = initialArray(input, x);
        seedWithRungeKutta(input, x, y);
        for (int i = 4; i < x.length; i++) {
            double h = x[i] - x[i - 1];
            double f1 = input.function.f(x[i - 3], y[i - 3]);
            double f2 = input.function.f(x[i - 2], y[i - 2]);
            double f3 = input.function.f(x[i - 1], y[i - 1]);
            double predicted = y[i - 4] + 4.0 * h / 3.0 * (2.0 * f1 - f2 + 2.0 * f3);
            double corrected = predicted;
            for (int iteration = 0; iteration < Lab6Config.CORRECTOR_MAX_ITERATIONS; iteration++) {
                double previous = corrected;
                double fPredicted = input.function.f(x[i], previous);
                corrected = y[i - 2] + h / 3.0 * (f2 + 4.0 * f3 + fPredicted);
                ensureFinite(corrected);
                if (Math.abs(corrected - previous) <= input.epsilon) {
                    break;
                }
            }
            y[i] = corrected;
        }
        return y;
    }

    private static void seedWithRungeKutta(OdeInput input, double[] x, double[] y) {
        int seedCount = Math.min(3, x.length - 1);
        for (int i = 0; i < seedCount; i++) {
            y[i + 1] = rk4Step(input.function, x[i], y[i], x[i + 1] - x[i]);
            ensureFinite(y[i + 1]);
        }
    }

    private static double rk4Step(OdeFunction function, double x, double y, double h) {
        double k1 = h * function.f(x, y);
        double k2 = h * function.f(x + h / 2.0, y + k1 / 2.0);
        double k3 = h * function.f(x + h / 2.0, y + k2 / 2.0);
        double k4 = h * function.f(x + h, y + k3);
        return y + (k1 + 2.0 * k2 + 2.0 * k3 + k4) / 6.0;
    }

    private static double[] initialArray(OdeInput input, double[] x) {
        double[] y = new double[x.length];
        y[0] = input.y0;
        return y;
    }

    private static double maxRungeError(OdeInput input, OdeMethod method, double[] coarseY) {
        double[] halfGrid = refinedGrid(input);
        double[] halfY;
        switch (method) {
            case EULER:
                halfY = integrateEuler(input, halfGrid);
                break;
            case IMPROVED_EULER:
                halfY = integrateImprovedEuler(input, halfGrid);
                break;
            case RUNGE_KUTTA_4:
                halfY = integrateRungeKutta4(input, halfGrid);
                break;
            default:
                return Double.NaN;
        }
        double denominator = Math.pow(2.0, method.order) - 1.0;
        double max = 0.0;
        for (int i = 0; i < coarseY.length; i++) {
            max = Math.max(max, Math.abs(coarseY[i] - halfY[2 * i]) / denominator);
        }
        return max;
    }

    private static double[] refinedGrid(OdeInput input) {
        int refinedSteps = input.steps * 2;
        double refinedStep = input.h / 2.0;
        double[] x = new double[refinedSteps + 1];
        for (int i = 0; i <= refinedSteps; i++) {
            x[i] = input.x0 + i * refinedStep;
        }
        x[refinedSteps] = input.xn;
        return x;
    }

    private static double maxExactError(double[] y, double[] exact) {
        double max = 0.0;
        for (int i = 0; i < y.length; i++) {
            max = Math.max(max, Math.abs(exact[i] - y[i]));
        }
        return max;
    }

    private static String accuracyStatus(String source, double error, double epsilon) {
        String comparison = error <= epsilon ? "точность достигнута" : "точность не достигнута";
        return "Оценка по " + source + ": " + format(error) + "; " + comparison + ".";
    }

    private static void ensureFinite(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Метод вышел за область конечных чисел.");
        }
    }

    private static String format(double value) {
        return InputUtils.formatDouble(value);
    }

    private OdeSolver() {
    }
}
