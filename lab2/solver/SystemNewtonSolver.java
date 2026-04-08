final class SystemNewtonSolver {
    static SystemSolution solve(SystemInput input) {
        double x = input.x0;
        double y = input.y0;
        long iterations = 0;
        boolean converged = false;
        double dx = 0.0;
        double dy = 0.0;

        while (iterations < input.maxIter) {
            iterations++;
            double f1 = input.system.f1.applyAsDouble(x, y);
            double f2 = input.system.f2.applyAsDouble(x, y);
            double a = input.system.df1dx.applyAsDouble(x, y);
            double b = input.system.df1dy.applyAsDouble(x, y);
            double c = input.system.df2dx.applyAsDouble(x, y);
            double d = input.system.df2dy.applyAsDouble(x, y);
            double det = a * d - b * c;

            InputUtils.ensureFinite(det, "det(J)");
            if (Math.abs(det) <= Lab2Config.ZERO_EPS) {
                throw new IllegalArgumentException("Якобиан вырожден или почти вырожден в текущей точке");
            }

            dx = (b * f2 - d * f1) / det;
            dy = (c * f1 - a * f2) / det;
            InputUtils.ensureFinite(dx, "dx");
            InputUtils.ensureFinite(dy, "dy");

            x += dx;
            y += dy;
            InputUtils.ensureFinite(x, "x");
            InputUtils.ensureFinite(y, "y");

            if (Math.max(Math.abs(dx), Math.abs(dy)) <= input.eps) {
                converged = true;
                break;
            }
        }

        return new SystemSolution(
                x,
                y,
                input.system.f1.applyAsDouble(x, y),
                input.system.f2.applyAsDouble(x, y),
                Math.abs(dx),
                Math.abs(dy),
                iterations,
                converged);
    }

    private SystemNewtonSolver() {
    }
}
