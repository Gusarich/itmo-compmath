package model;

import app.Lab6Config;

import java.util.function.DoubleBinaryOperator;

public enum OdeFunction {
    LECTURE_EXAMPLE(
            "y + (1 + x)y^2",
            "y' = y + (1 + x)y^2",
            (x, y) -> y + (1.0 + x) * y * y,
            (x, x0, y0) -> {
                double c = (1.0 / y0 + x0) * Math.exp(x0);
                return 1.0 / (c * Math.exp(-x) - x);
            },
            1.0,
            -1.0,
            1.5,
            0.1),
    LINEAR_SUM(
            "x + y",
            "y' = x + y",
            (x, y) -> x + y,
            (x, x0, y0) -> (y0 + x0 + 1.0) * Math.exp(x - x0) - x - 1.0,
            0.0,
            1.0,
            1.0,
            0.1),
    PARABOLA_FORCED(
            "y - x^2 + 1",
            "y' = y - x^2 + 1",
            (x, y) -> y - x * x + 1.0,
            (x, x0, y0) -> (x + 1.0) * (x + 1.0)
                    + (y0 - (x0 + 1.0) * (x0 + 1.0)) * Math.exp(x - x0),
            0.0,
            0.5,
            1.0,
            0.1),
    LINEAR_DECAY(
            "x - y",
            "y' = x - y",
            (x, y) -> x - y,
            (x, x0, y0) -> x - 1.0 + (y0 - x0 + 1.0) * Math.exp(-(x - x0)),
            0.0,
            1.0,
            2.0,
            0.2);

    public final String title;
    public final String expression;
    public final DoubleBinaryOperator derivative;
    public final ExactSolution exactSolution;
    public final double defaultX0;
    public final double defaultY0;
    public final double defaultXn;
    public final double defaultH;

    OdeFunction(
            String title,
            String expression,
            DoubleBinaryOperator derivative,
            ExactSolution exactSolution,
            double defaultX0,
            double defaultY0,
            double defaultXn,
            double defaultH) {
        this.title = title;
        this.expression = expression;
        this.derivative = derivative;
        this.exactSolution = exactSolution;
        this.defaultX0 = defaultX0;
        this.defaultY0 = defaultY0;
        this.defaultXn = defaultXn;
        this.defaultH = defaultH;
    }

    public double f(double x, double y) {
        return derivative.applyAsDouble(x, y);
    }

    public double exact(double x, double x0, double y0) {
        double value = exactSolution.valueAt(x, x0, y0);
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Точное решение не определено на выбранном интервале.");
        }
        return value;
    }

    public OdeInput defaultInput() {
        return new OdeInput(this, defaultX0, defaultY0, defaultXn, defaultH, Lab6Config.DEFAULT_EPSILON);
    }

    @Override
    public String toString() {
        return title;
    }

    @FunctionalInterface
    public interface ExactSolution {
        double valueAt(double x, double x0, double y0);
    }
}
