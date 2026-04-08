final class SystemSolution {
    final double x;
    final double y;
    final double f1;
    final double f2;
    final double dx;
    final double dy;
    final long iterations;
    final boolean converged;

    SystemSolution(double x, double y, double f1, double f2, double dx, double dy, long iterations, boolean converged) {
        this.x = x;
        this.y = y;
        this.f1 = f1;
        this.f2 = f2;
        this.dx = dx;
        this.dy = dy;
        this.iterations = iterations;
        this.converged = converged;
    }
}
