final class ChordSolver {
    static EquationSolution solve(EquationInput input, EquationIntervalAnalysis analysis) {
        if (analysis.leftIsRoot) return EquationSolution.endpointRoot(input.a, analysis.fa);
        if (analysis.rightIsRoot) return EquationSolution.endpointRoot(input.b, analysis.fb);

        double fixed = EquationAnalysis.chooseEndpointBySecondDerivative(
                input.equation, input.a, input.b, analysis.fa, analysis.fb);
        boolean fixedLeft = Math.abs(fixed - input.a) <= Lab2Config.ZERO_EPS;
        double x = fixedLeft ? input.b : input.a;
        double fixedValue = fixedLeft ? analysis.fa : analysis.fb;

        long iterations = 0;
        boolean converged = false;
        double diff = 0.0;
        while (iterations < input.maxIter) {
            iterations++;
            double fx = input.equation.f.applyAsDouble(x);
            double denominator = fixedValue - fx;
            if (Math.abs(denominator) <= Lab2Config.ZERO_EPS) {
                throw new IllegalArgumentException("Знаменатель в методе хорд обратился в 0");
            }

            double next = x - (fixed - x) / denominator * fx;
            InputUtils.ensureFinite(next, "x(k+1)");
            diff = Math.abs(next - x);
            x = next;

            double fNext = input.equation.f.applyAsDouble(x);
            if (diff <= input.eps || Math.abs(fNext) <= input.eps) {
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
                fixedLeft ? input.b : input.a,
                0.0,
                0.0,
                0.0,
                fixedLeft ? 0 : 1);
    }

    private ChordSolver() {
    }
}
