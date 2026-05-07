package solver;

import model.IntegrationInput;
import model.IntegrationResult;

public final class TrapezoidSolver {
    public static IntegrationResult solve(IntegrationInput input) {
        return RungeIntegrator.solve(input, 2, QuadratureFormulas::trapezoid);
    }

    private TrapezoidSolver() {
    }
}
