package solver;

import model.IntegrationInput;
import model.IntegrationResult;

public final class LeftRectangleSolver {
    public static IntegrationResult solve(IntegrationInput input) {
        return RungeIntegrator.solve(input, 1, QuadratureFormulas::leftRectangles);
    }

    private LeftRectangleSolver() {
    }
}
