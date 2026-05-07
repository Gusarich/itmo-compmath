package solver;

import model.IntegrationInput;
import model.IntegrationResult;

public final class MidpointRectangleSolver {
    public static IntegrationResult solve(IntegrationInput input) {
        return RungeIntegrator.solve(input, 2, QuadratureFormulas::midpointRectangles);
    }

    private MidpointRectangleSolver() {
    }
}
