package model;

import java.util.function.DoubleUnaryOperator;

public enum InterpolationFunction {
    SIN("sin(x)", "y = sin(x)", Math::sin, -3.0, 3.0),
    POLYNOMIAL("x^3 - 2x + 1", "y = x^3 - 2x + 1", x -> x * x * x - 2.0 * x + 1.0, -2.0, 2.0),
    COS_EXP("cos(x) + e^(x/3)", "y = cos(x) + e^(x/3)", x -> Math.cos(x) + Math.exp(x / 3.0), -2.0, 2.0),
    LOG_SHIFTED("ln(x + 3) + x/2", "y = ln(x + 3) + x/2", x -> Math.log(x + 3.0) + x / 2.0, -2.5, 4.0);

    public final String title;
    public final String expression;
    public final DoubleUnaryOperator operator;
    public final double defaultLeft;
    public final double defaultRight;

    InterpolationFunction(
            String title,
            String expression,
            DoubleUnaryOperator operator,
            double defaultLeft,
            double defaultRight) {
        this.title = title;
        this.expression = expression;
        this.operator = operator;
        this.defaultLeft = defaultLeft;
        this.defaultRight = defaultRight;
    }

    public double valueAt(double x) {
        return operator.applyAsDouble(x);
    }

    @Override
    public String toString() {
        return title;
    }
}
