package solver;

import model.IntegrationInput;
import model.IntegrationResult;

public final class RightRectangleSolver {
    public static IntegrationResult solve(IntegrationInput input) {
        return RungeIntegrator.solve(input, 1, QuadratureFormulas::rightRectangles);
    }

    private RightRectangleSolver() {
    }
}
