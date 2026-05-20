package solver;

import app.Lab4Config;
import io.InputUtils;
import model.AnalysisResult;
import model.ApproximationDataset;
import model.ApproximationModel;
import model.ApproximationResult;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

public final class LeastSquares {
    public static AnalysisResult analyze(ApproximationDataset dataset) {
        List<ApproximationResult> results = new ArrayList<>();
        results.add(fitLinear(dataset));
        results.add(fitPolynomial(dataset, ApproximationModel.POLYNOMIAL_2, 2));
        results.add(fitPolynomial(dataset, ApproximationModel.POLYNOMIAL_3, 3));
        results.add(fitExponential(dataset));
        results.add(fitLogarithmic(dataset));
        results.add(fitPower(dataset));
        return new AnalysisResult(dataset, results);
    }

    private static ApproximationResult fitLinear(ApproximationDataset dataset) {
        try {
            double[] coefficients = linearCoefficients(dataset.x, dataset.y, ApproximationModel.LINEAR.title);
            double a = coefficients[0];
            double b = coefficients[1];
            return buildResult(
                    dataset,
                    ApproximationModel.LINEAR,
                    new double[]{a, b},
                    "a = " + InputUtils.formatDouble(a) + ", b = " + InputUtils.formatDouble(b),
                    "phi(x) = " + InputUtils.formatDouble(a) + "*x + " + InputUtils.formatDouble(b),
                    x -> a * x + b,
                    pearsonCorrelation(dataset));
        } catch (IllegalArgumentException e) {
            return ApproximationResult.invalid(ApproximationModel.LINEAR, e.getMessage());
        }
    }

    private static ApproximationResult fitPolynomial(
            ApproximationDataset dataset,
            ApproximationModel model,
            int degree) {
        try {
            double[] coefficients = polynomialCoefficients(dataset, degree);
            DoubleUnaryOperator evaluator = x -> {
                double value = 0.0;
                double power = 1.0;
                for (double coefficient : coefficients) {
                    value += coefficient * power;
                    power *= x;
                }
                return value;
            };
            return buildResult(
                    dataset,
                    model,
                    coefficients,
                    polynomialCoefficientText(coefficients),
                    polynomialFormula(coefficients),
                    evaluator,
                    Double.NaN);
        } catch (IllegalArgumentException e) {
            return ApproximationResult.invalid(model, e.getMessage());
        }
    }

    private static ApproximationResult fitExponential(ApproximationDataset dataset) {
        try {
            for (int i = 0; i < dataset.size(); i++) {
                if (dataset.y[i] <= 0.0) {
                    throw new IllegalArgumentException("Экспоненциальная аппроксимация требует y_i > 0 для ln(y_i).");
                }
            }
            double[] transformedY = new double[dataset.size()];
            for (int i = 0; i < dataset.size(); i++) {
                transformedY[i] = Math.log(dataset.y[i]);
            }
            double[] line = linearCoefficients(dataset.x, transformedY, ApproximationModel.EXPONENTIAL.title);
            double a = Math.exp(line[1]);
            double b = line[0];
            return buildResult(
                    dataset,
                    ApproximationModel.EXPONENTIAL,
                    new double[]{a, b},
                    "a = " + InputUtils.formatDouble(a) + ", b = " + InputUtils.formatDouble(b),
                    "phi(x) = " + InputUtils.formatDouble(a) + "*e^(" + InputUtils.formatDouble(b) + "*x)",
                    x -> a * Math.exp(b * x),
                    Double.NaN);
        } catch (IllegalArgumentException e) {
            return ApproximationResult.invalid(ApproximationModel.EXPONENTIAL, e.getMessage());
        }
    }

    private static ApproximationResult fitLogarithmic(ApproximationDataset dataset) {
        try {
            double[] transformedX = new double[dataset.size()];
            for (int i = 0; i < dataset.size(); i++) {
                if (dataset.x[i] <= 0.0) {
                    throw new IllegalArgumentException("Логарифмическая аппроксимация требует x_i > 0 для ln(x_i).");
                }
                transformedX[i] = Math.log(dataset.x[i]);
            }
            double[] line = linearCoefficients(transformedX, dataset.y, ApproximationModel.LOGARITHMIC.title);
            double a = line[0];
            double b = line[1];
            return buildResult(
                    dataset,
                    ApproximationModel.LOGARITHMIC,
                    new double[]{a, b},
                    "a = " + InputUtils.formatDouble(a) + ", b = " + InputUtils.formatDouble(b),
                    "phi(x) = " + InputUtils.formatDouble(a) + "*ln(x) + " + InputUtils.formatDouble(b),
                    x -> a * Math.log(x) + b,
                    Double.NaN);
        } catch (IllegalArgumentException e) {
            return ApproximationResult.invalid(ApproximationModel.LOGARITHMIC, e.getMessage());
        }
    }

    private static ApproximationResult fitPower(ApproximationDataset dataset) {
        try {
            double[] transformedX = new double[dataset.size()];
            double[] transformedY = new double[dataset.size()];
            for (int i = 0; i < dataset.size(); i++) {
                if (dataset.x[i] <= 0.0 || dataset.y[i] <= 0.0) {
                    throw new IllegalArgumentException("Степенная аппроксимация требует x_i > 0 и y_i > 0 для логарифмирования.");
                }
                transformedX[i] = Math.log(dataset.x[i]);
                transformedY[i] = Math.log(dataset.y[i]);
            }
            double[] line = linearCoefficients(transformedX, transformedY, ApproximationModel.POWER.title);
            double a = Math.exp(line[1]);
            double b = line[0];
            return buildResult(
                    dataset,
                    ApproximationModel.POWER,
                    new double[]{a, b},
                    "a = " + InputUtils.formatDouble(a) + ", b = " + InputUtils.formatDouble(b),
                    "phi(x) = " + InputUtils.formatDouble(a) + "*x^" + InputUtils.formatDouble(b),
                    x -> a * Math.pow(x, b),
                    Double.NaN);
        } catch (IllegalArgumentException e) {
            return ApproximationResult.invalid(ApproximationModel.POWER, e.getMessage());
        }
    }

    private static double[] linearCoefficients(double[] x, double[] y, String label) {
        int n = x.length;
        double sx = 0.0;
        double sy = 0.0;
        double sxx = 0.0;
        double sxy = 0.0;
        for (int i = 0; i < n; i++) {
            sx += x[i];
            sy += y[i];
            sxx += x[i] * x[i];
            sxy += x[i] * y[i];
        }

        double delta = sxx * n - sx * sx;
        if (Math.abs(delta) < Lab4Config.ZERO_EPS) {
            throw new IllegalArgumentException(label + ": определитель системы равен нулю, коэффициенты не определены.");
        }
        double slope = (sxy * n - sx * sy) / delta;
        double intercept = (sxx * sy - sx * sxy) / delta;
        return new double[]{slope, intercept};
    }

    private static double[] polynomialCoefficients(ApproximationDataset dataset, int degree) {
        int size = degree + 1;
        double[][] matrix = new double[size][size];
        double[] right = new double[size];

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                matrix[row][col] = sumPower(dataset.x, row + col);
            }
            right[row] = sumPowerTimesY(dataset, row);
        }
        return LinearAlgebra.solve(matrix, right);
    }

    private static double sumPower(double[] x, int power) {
        double sum = 0.0;
        for (double value : x) {
            sum += Math.pow(value, power);
        }
        return sum;
    }

    private static double sumPowerTimesY(ApproximationDataset dataset, int power) {
        double sum = 0.0;
        for (int i = 0; i < dataset.size(); i++) {
            sum += Math.pow(dataset.x[i], power) * dataset.y[i];
        }
        return sum;
    }

    private static ApproximationResult buildResult(
            ApproximationDataset dataset,
            ApproximationModel model,
            double[] coefficients,
            String coefficientText,
            String formula,
            DoubleUnaryOperator evaluator,
            double pearsonCorrelation) {
        double[] approximated = new double[dataset.size()];
        double[] residuals = new double[dataset.size()];
        double deviationMeasure = 0.0;
        for (int i = 0; i < dataset.size(); i++) {
            double phi = evaluator.applyAsDouble(dataset.x[i]);
            InputUtils.ensureFinite(phi, model.title + ": phi(x_" + (i + 1) + ")");
            approximated[i] = phi;
            residuals[i] = phi - dataset.y[i];
            deviationMeasure += residuals[i] * residuals[i];
        }

        double standardDeviation = Math.sqrt(deviationMeasure / dataset.size());
        double determination = determination(dataset, deviationMeasure);
        return ApproximationResult.valid(
                model,
                formula,
                coefficientText,
                coefficients,
                approximated,
                residuals,
                deviationMeasure,
                standardDeviation,
                determination,
                determinationMessage(determination),
                pearsonCorrelation,
                "Расчет выполнен по методу наименьших квадратов.",
                evaluator);
    }

    private static double determination(ApproximationDataset dataset, double deviationMeasure) {
        double averageY = dataset.averageY();
        double total = 0.0;
        for (double value : dataset.y) {
            double diff = value - averageY;
            total += diff * diff;
        }
        if (total < Lab4Config.ZERO_EPS) {
            return deviationMeasure < Lab4Config.ZERO_EPS ? 1.0 : 0.0;
        }
        return 1.0 - deviationMeasure / total;
    }

    private static String determinationMessage(double r2) {
        if (!Double.isFinite(r2)) {
            return "Достоверность аппроксимации не определена.";
        }
        if (r2 >= 0.95) {
            return "Высокая точность аппроксимации: модель хорошо описывает явление.";
        }
        if (r2 >= 0.75) {
            return "Удовлетворительная аппроксимация: модель в целом адекватно описывает явление.";
        }
        if (r2 >= 0.5) {
            return "Слабая аппроксимация: модель слабо описывает явление.";
        }
        return "Точность аппроксимации недостаточна, модель требует изменения.";
    }

    private static double pearsonCorrelation(ApproximationDataset dataset) {
        double averageX = 0.0;
        double averageY = 0.0;
        for (int i = 0; i < dataset.size(); i++) {
            averageX += dataset.x[i];
            averageY += dataset.y[i];
        }
        averageX /= dataset.size();
        averageY /= dataset.size();

        double numerator = 0.0;
        double xx = 0.0;
        double yy = 0.0;
        for (int i = 0; i < dataset.size(); i++) {
            double dx = dataset.x[i] - averageX;
            double dy = dataset.y[i] - averageY;
            numerator += dx * dy;
            xx += dx * dx;
            yy += dy * dy;
        }
        double denominator = Math.sqrt(xx * yy);
        return denominator < Lab4Config.ZERO_EPS ? Double.NaN : numerator / denominator;
    }

    private static String polynomialCoefficientText(double[] coefficients) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < coefficients.length; i++) {
            if (i > 0) builder.append(", ");
            builder.append("a").append(i).append(" = ").append(InputUtils.formatDouble(coefficients[i]));
        }
        return builder.toString();
    }

    private static String polynomialFormula(double[] coefficients) {
        StringBuilder builder = new StringBuilder("phi(x) = ");
        for (int i = 0; i < coefficients.length; i++) {
            if (i > 0) builder.append(" + ");
            builder.append(InputUtils.formatDouble(coefficients[i]));
            if (i == 1) {
                builder.append("*x");
            } else if (i > 1) {
                builder.append("*x^").append(i);
            }
        }
        return builder.toString();
    }

    private LeastSquares() {
    }
}
