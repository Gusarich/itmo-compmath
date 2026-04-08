final class EquationSolution {
    final double root;
    final double functionValue;
    final double lastDiff;
    final long iterations;
    final boolean converged;
    final double x0;
    final double x1;
    final double lambda;
    final double q;
    final int fixedSide;

    EquationSolution(double root, double functionValue, double lastDiff, long iterations, boolean converged,
                     double x0, double x1, double lambda, double q, int fixedSide) {
        this.root = root;
        this.functionValue = functionValue;
        this.lastDiff = lastDiff;
        this.iterations = iterations;
        this.converged = converged;
        this.x0 = x0;
        this.x1 = x1;
        this.lambda = lambda;
        this.q = q;
        this.fixedSide = fixedSide;
    }

    static EquationSolution endpointRoot(double x, double fx) {
        return new EquationSolution(x, fx, 0.0, 0, true, x, 0.0, 0.0, 0.0, -1);
    }
}
