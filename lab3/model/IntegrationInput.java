package model;

public final class IntegrationInput {
    public final FunctionDef function;
    public final int method;
    public final double a;
    public final double b;
    public final double eps;

    public IntegrationInput(FunctionDef function, int method, double a, double b, double eps) {
        this.function = function;
        this.method = method;
        this.a = a;
        this.b = b;
        this.eps = eps;
    }
}
