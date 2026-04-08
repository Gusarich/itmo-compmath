import java.util.function.DoubleUnaryOperator;

final class EquationAnalysis {
    static EquationIntervalAnalysis analyzeInterval(EquationDef equation, double a, double b) {
        double fa = equation.f.applyAsDouble(a);
        double fb = equation.f.applyAsDouble(b);
        InputUtils.ensureFinite(fa, "f(a)");
        InputUtils.ensureFinite(fb, "f(b)");

        boolean leftIsRoot = Math.abs(fa) <= Lab2Config.ZERO_EPS;
        boolean rightIsRoot = Math.abs(fb) <= Lab2Config.ZERO_EPS;
        if (!leftIsRoot && !rightIsRoot && fa * fb > 0) {
            // throw new IllegalArgumentException("На интервале не обнаружена смена знака функции");
        }

        int derivativeSign = derivativeSignOnInterval(equation.df, a, b);
        if (derivativeSign == 0) {
            throw new IllegalArgumentException(
                    "На интервале не удалось подтвердить единственность корня; выберите меньший интервал");
        }

        return new EquationIntervalAnalysis(fa, fb, derivativeSign, leftIsRoot, rightIsRoot);
    }

    static double maxAbsOnInterval(DoubleUnaryOperator operator, double a, double b) {
        double max = 0.0;
        for (int i = 0; i <= Lab2Config.ANALYSIS_SAMPLES; i++) {
            double x = interpolate(a, b, i, Lab2Config.ANALYSIS_SAMPLES);
            double value = operator.applyAsDouble(x);
            InputUtils.ensureFinite(value, "Значение функции при анализе интервала");
            max = Math.max(max, Math.abs(value));
        }
        return max;
    }

    static double chooseEndpointBySecondDerivative(EquationDef equation, double a, double b, double fa, double fb) {
        double left = equation.d2f.applyAsDouble(a);
        double right = equation.d2f.applyAsDouble(b);
        InputUtils.ensureFinite(left, "f''(a)");
        InputUtils.ensureFinite(right, "f''(b)");

        boolean fixLeft = fa * left > 0;
        boolean fixRight = fb * right > 0;

        if (fixLeft && !fixRight) return a;
        if (fixRight && !fixLeft) return b;
        if (fixLeft) return Math.abs(fa) <= Math.abs(fb) ? a : b;
        if (fixRight) return Math.abs(fb) < Math.abs(fa) ? b : a;
        throw new IllegalArgumentException("Не удалось выбрать начальное приближение по правилу f(x) * f''(x) > 0");
    }

    static double chooseSimpleIterationStart(EquationInput input, EquationIntervalAnalysis analysis) {
        return chooseEndpointBySecondDerivative(input.equation, input.a, input.b, analysis.fa, analysis.fb);
    }

    private static int derivativeSignOnInterval(DoubleUnaryOperator derivative, double a, double b) {
        int sign = 0;
        for (int i = 0; i <= Lab2Config.ANALYSIS_SAMPLES; i++) {
            double x = interpolate(a, b, i, Lab2Config.ANALYSIS_SAMPLES);
            double value = derivative.applyAsDouble(x);
            InputUtils.ensureFinite(value, "f'(x)");
            if (Math.abs(value) <= Lab2Config.DERIVATIVE_EPS) return 0;
            int currentSign = value > 0 ? 1 : -1;
            if (sign == 0) sign = currentSign;
            else if (sign != currentSign) return 0;
        }
        return sign;
    }

    private static double interpolate(double a, double b, int i, int n) {
        return a + (b - a) * i / (double) n;
    }

    private EquationAnalysis() {
    }
}
