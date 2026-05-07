package solver;

import io.InputUtils;
import model.FunctionDef;

public final class QuadratureFormulas {
    public static double leftRectangles(FunctionDef function, double a, double b, int n) {
        double h = (b - a) / n;
        double sum = 0.0;
        for (int i = 0; i < n; i++) {
            double x = a + i * h;
            double value = function.f.applyAsDouble(x);
            InputUtils.ensureFinite(value, "f(x_i)");
            sum += value;
        }
        return sum * h;
    }

    public static double rightRectangles(FunctionDef function, double a, double b, int n) {
        double h = (b - a) / n;
        double sum = 0.0;
        for (int i = 1; i <= n; i++) {
            double x = a + i * h;
            double value = function.f.applyAsDouble(x);
            InputUtils.ensureFinite(value, "f(x_i)");
            sum += value;
        }
        return sum * h;
    }

    public static double midpointRectangles(FunctionDef function, double a, double b, int n) {
        double h = (b - a) / n;
        double sum = 0.0;
        for (int i = 0; i < n; i++) {
            double x = a + (i + 0.5) * h;
            double value = function.f.applyAsDouble(x);
            InputUtils.ensureFinite(value, "f(x_i-1/2)");
            sum += value;
        }
        return sum * h;
    }

    public static double trapezoid(FunctionDef function, double a, double b, int n) {
        double leftValue = function.f.applyAsDouble(a);
        double rightValue = function.f.applyAsDouble(b);
        InputUtils.ensureFinite(leftValue, "f(a)");
        InputUtils.ensureFinite(rightValue, "f(b)");

        double h = (b - a) / n;
        double sum = 0.5 * (leftValue + rightValue);
        for (int i = 1; i < n; i++) {
            double x = a + i * h;
            double value = function.f.applyAsDouble(x);
            InputUtils.ensureFinite(value, "f(x_i)");
            sum += value;
        }
        return sum * h;
    }

    public static double simpson(FunctionDef function, double a, double b, int n) {
        if (n % 2 != 0) {
            throw new IllegalArgumentException("Для формулы Симпсона число разбиений должно быть четным");
        }

        double leftValue = function.f.applyAsDouble(a);
        double rightValue = function.f.applyAsDouble(b);
        InputUtils.ensureFinite(leftValue, "f(a)");
        InputUtils.ensureFinite(rightValue, "f(b)");

        double h = (b - a) / n;
        double sum = leftValue + rightValue;
        for (int i = 1; i < n; i++) {
            double x = a + i * h;
            double value = function.f.applyAsDouble(x);
            InputUtils.ensureFinite(value, "f(x_i)");
            sum += (i % 2 == 0 ? 2.0 : 4.0) * value;
        }
        return sum * h / 3.0;
    }

    private QuadratureFormulas() {
    }
}
