final class EquationInput {
    final EquationDef equation;
    final int method;
    final double a;
    final double b;
    final double eps;
    final long maxIter;

    EquationInput(EquationDef equation, int method, double a, double b, double eps, long maxIter) {
        this.equation = equation;
        this.method = method;
        this.a = a;
        this.b = b;
        this.eps = eps;
        this.maxIter = maxIter;
    }
}
