package solver;

import model.IntegrationInput;
import model.IntegrationResult;

public final class SimpsonSolver {
    public static IntegrationResult solve(IntegrationInput input) {
        return RungeIntegrator.solve(input, 4, QuadratureFormulas::simpson);
    }

    private SimpsonSolver() {
    }
}
