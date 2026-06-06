package model;

import java.util.function.DoubleUnaryOperator;

public final class InterpolationResult {
    public final InterpolationMethod method;
    public final boolean valid;
    public final double value;
    public final String status;
    public final String details;
    public final DoubleUnaryOperator evaluator;

    private InterpolationResult(
            InterpolationMethod method,
            boolean valid,
            double value,
            String status,
            String details,
            DoubleUnaryOperator evaluator) {
        this.method = method;
        this.valid = valid;
        this.value = value;
        this.status = status;
        this.details = details;
        this.evaluator = evaluator;
    }

    public static InterpolationResult valid(
            InterpolationMethod method,
            double value,
            String status,
            String details,
            DoubleUnaryOperator evaluator) {
        return new InterpolationResult(method, true, value, status, details, evaluator);
    }

    public static InterpolationResult invalid(InterpolationMethod method, String status) {
        return new InterpolationResult(method, false, Double.NaN, status, "", null);
    }
}
