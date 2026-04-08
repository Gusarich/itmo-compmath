final class EquationIntervalAnalysis {
    final double fa;
    final double fb;
    final int derivativeSign;
    final boolean leftIsRoot;
    final boolean rightIsRoot;

    EquationIntervalAnalysis(double fa, double fb, int derivativeSign, boolean leftIsRoot, boolean rightIsRoot) {
        this.fa = fa;
        this.fb = fb;
        this.derivativeSign = derivativeSign;
        this.leftIsRoot = leftIsRoot;
        this.rightIsRoot = rightIsRoot;
    }
}
