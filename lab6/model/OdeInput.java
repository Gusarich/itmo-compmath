package model;

import app.Lab6Config;

public final class OdeInput {
    public final OdeFunction function;
    public final double x0;
    public final double y0;
    public final double xn;
    public final double h;
    public final double epsilon;
    public final int steps;

    public OdeInput(OdeFunction function, double x0, double y0, double xn, double h, double epsilon) {
        if (function == null) {
            throw new IllegalArgumentException("Не выбрано дифференциальное уравнение.");
        }
        ensureFinite(x0, "x0");
        ensureFinite(y0, "y0");
        ensureFinite(xn, "xn");
        ensureFinite(h, "h");
        ensureFinite(epsilon, "epsilon");
        if (xn <= x0) {
            throw new IllegalArgumentException("Правая граница интервала должна быть больше x0.");
        }
        if (h <= 0.0) {
            throw new IllegalArgumentException("Шаг h должен быть положительным.");
        }
        if (epsilon <= 0.0) {
            throw new IllegalArgumentException("Точность epsilon должна быть положительной.");
        }
        double rawSteps = (xn - x0) / h;
        int roundedSteps = (int) Math.round(rawSteps);
        if (roundedSteps < Lab6Config.MIN_STEPS || roundedSteps > Lab6Config.MAX_STEPS) {
            throw new IllegalArgumentException("Количество шагов должно быть от "
                    + Lab6Config.MIN_STEPS + " до " + Lab6Config.MAX_STEPS + ". H > " + (xn - x0) / 400);
        }
        double reconstructed = x0 + roundedSteps * h;
        double scale = Math.max(1.0, Math.max(Math.abs(xn), Math.abs(reconstructed)));
        if (Math.abs(reconstructed - xn) > Lab6Config.GRID_EPS * scale) {
            throw new IllegalArgumentException("Интервал [x0, xn] должен делиться на шаг h без остатка.");
        }

        this.function = function;
        this.x0 = x0;
        this.y0 = y0;
        this.xn = reconstructed;
        this.h = h;
        this.epsilon = epsilon;
        this.steps = roundedSteps;
    }

    public double[] grid() {
        double[] x = new double[steps + 1];
        for (int i = 0; i <= steps; i++) {
            x[i] = x0 + i * h;
        }
        return x;
    }

    public double exactAt(double x) {
        return function.exact(x, x0, y0);
    }

    private static void ensureFinite(double value, String label) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Значение \"" + label + "\" должно быть конечным числом.");
        }
    }
}
