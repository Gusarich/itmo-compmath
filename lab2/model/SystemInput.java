final class SystemInput {
    final SystemDef system;
    final double x0;
    final double y0;
    final double eps;
    final long maxIter;

    SystemInput(SystemDef system, double x0, double y0, double eps, long maxIter) {
        this.system = system;
        this.x0 = x0;
        this.y0 = y0;
        this.eps = eps;
        this.maxIter = maxIter;
    }
}
