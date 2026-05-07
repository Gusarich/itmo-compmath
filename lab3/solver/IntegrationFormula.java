package solver;

import model.FunctionDef;

public interface IntegrationFormula {
    double integrate(FunctionDef function, double a, double b, int n);
}
