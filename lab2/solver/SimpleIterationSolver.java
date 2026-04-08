import java.util.function.DoubleUnaryOperator;

final class SimpleIterationSolver {
    static EquationSolution solve(EquationInput input, EquationIntervalAnalysis analysis) {
        if (analysis.leftIsRoot) return EquationSolution.endpointRoot(input.a, analysis.fa);
        if (analysis.rightIsRoot) return EquationSolution.endpointRoot(input.b, analysis.fb);

        double maxAbsDerivative = EquationAnalysis.maxAbsOnInterval(input.equation.df, input.a, input.b);
        if (maxAbsDerivative <= Lab2Config.DERIVATIVE_EPS) {
            throw new IllegalArgumentException("Невозможно построить phi(x): производная слишком мала");
        }

        double lambda = analysis.derivativeSign > 0 ? -1.0 / maxAbsDerivative : 1.0 / maxAbsDerivative;
        DoubleUnaryOperator phiPrime = x -> 1.0 + lambda * input.equation.df.applyAsDouble(x);
        double q = EquationAnalysis.maxAbsOnInterval(phiPrime, input.a, input.b);
        if (q >= 1.0) {
            throw new IllegalArgumentException("Достаточное условие сходимости не выполняется: q >= 1");
        }

        double start = EquationAnalysis.chooseSimpleIterationStart(input, analysis);
        double x = start;
        long iterations = 0;
        boolean converged = false;
        double diff = 0.0;
        while (iterations < input.maxIter) {
            iterations++;
            double next = x + lambda * input.equation.f.applyAsDouble(x);
            InputUtils.ensureFinite(next, "x(k+1)");
            diff = Math.abs(next - x);
            x = next;

            double fx = input.equation.f.applyAsDouble(x);
            if (diff <= input.eps || Math.abs(fx) <= input.eps) {
                converged = true;
                break;
            }
        }

        return new EquationSolution(
                x,
                input.equation.f.applyAsDouble(x),
                diff,
                iterations,
                converged,
                start,
                0.0,
                lambda,
                q,
                -1);
    }

    private SimpleIterationSolver() {
    }
}
