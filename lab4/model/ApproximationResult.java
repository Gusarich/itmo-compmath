package model;

import java.util.Arrays;
import java.util.function.DoubleUnaryOperator;

public final class ApproximationResult {
    public final ApproximationModel model;
    public final boolean valid;
    public final String formula;
    public final String coefficientText;
    public final double[] coefficients;
    public final double[] approximated;
    public final double[] residuals;
    public final double deviationMeasure;
    public final double standardDeviation;
    public final double determination;
    public final String determinationMessage;
    public final double pearsonCorrelation;
    public final String note;
    public final DoubleUnaryOperator evaluator;

    private ApproximationResult(
            ApproximationModel model,
            boolean valid,
            String formula,
            String coefficientText,
            double[] coefficients,
            double[] approximated,
            double[] residuals,
            double deviationMeasure,
            double standardDeviation,
            double determination,
            String determinationMessage,
            double pearsonCorrelation,
            String note,
            DoubleUnaryOperator evaluator) {
        this.model = model;
        this.valid = valid;
        this.formula = formula;
        this.coefficientText = coefficientText;
        this.coefficients = coefficients == null ? new double[0] : Arrays.copyOf(coefficients, coefficients.length);
        this.approximated = approximated == null ? new double[0] : Arrays.copyOf(approximated, approximated.length);
        this.residuals = residuals == null ? new double[0] : Arrays.copyOf(residuals, residuals.length);
        this.deviationMeasure = deviationMeasure;
        this.standardDeviation = standardDeviation;
        this.determination = determination;
        this.determinationMessage = determinationMessage;
        this.pearsonCorrelation = pearsonCorrelation;
        this.note = note;
        this.evaluator = evaluator;
    }

    public static ApproximationResult valid(
            ApproximationModel model,
            String formula,
            String coefficientText,
            double[] coefficients,
            double[] approximated,
            double[] residuals,
            double deviationMeasure,
            double standardDeviation,
            double determination,
            String determinationMessage,
            double pearsonCorrelation,
            String note,
            DoubleUnaryOperator evaluator) {
        return new ApproximationResult(
                model,
                true,
                formula,
                coefficientText,
                coefficients,
                approximated,
                residuals,
                deviationMeasure,
                standardDeviation,
                determination,
                determinationMessage,
                pearsonCorrelation,
                note,
                evaluator);
    }

    public static ApproximationResult invalid(ApproximationModel model, String note) {
        return new ApproximationResult(
                model,
                false,
                model.template,
                "",
                null,
                null,
                null,
                Double.NaN,
                Double.NaN,
                Double.NaN,
                "",
                Double.NaN,
                note,
                null);
    }
}
