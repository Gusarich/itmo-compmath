final class SecantSolver {
    static EquationSolution solve(EquationInput input, EquationIntervalAnalysis analysis) {
        if (analysis.leftIsRoot) return EquationSolution.endpointRoot(input.a, analysis.fa);
        if (analysis.rightIsRoot) return EquationSolution.endpointRoot(input.b, analysis.fb);

        double x0 = EquationAnalysis.chooseEndpointBySecondDerivative(
                input.equation, input.a, input.b, analysis.fa, analysis.fb);
        double x1 = chooseNearbyPoint(input, x0);
        double prev = x0;
        double cur = x1;

        long iterations = 0;
        boolean converged = false;
        double diff = Math.abs(cur - prev);
        while (iterations < input.maxIter) {
            iterations++;
            double fPrev = input.equation.f.applyAsDouble(prev);
            double fCur = input.equation.f.applyAsDouble(cur);
            double denominator = fCur - fPrev;
            if (Math.abs(denominator) <= Lab2Config.ZERO_EPS) {
                throw new IllegalArgumentException("Знаменатель в методе секущих обратился в 0");
            }

            double next = cur - (cur - prev) / denominator * fCur;
            InputUtils.ensureFinite(next, "x(k+1)");
            diff = Math.abs(next - cur);
            prev = cur;
            cur = next;

            double fNext = input.equation.f.applyAsDouble(cur);
            if (diff <= input.eps || Math.abs(fNext) <= input.eps) {
                converged = true;
                break;
            }
        }

        return new EquationSolution(
                cur,
                input.equation.f.applyAsDouble(cur),
                diff,
                iterations,
                converged,
                x0,
                x1,
                0.0,
                0.0,
                -1);
    }

    private static double chooseNearbyPoint(EquationInput input, double x0) {
        double interval = input.b - input.a;
        double delta = Math.min(interval / 10.0, Math.max(input.eps, 1e-3));
        if (Math.abs(x0 - input.a) <= Lab2Config.ZERO_EPS) {
            return x0 + delta;
        }
        return x0 - delta;
    }

    private SecantSolver() {
    }
}
