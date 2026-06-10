package app;

public final class Lab6Config {
    public static final int MIN_STEPS = 1;
    public static final int MAX_STEPS = 400;
    public static final double ZERO_EPS = 1.0e-10;
    public static final double GRID_EPS = 1.0e-7;
    public static final int CORRECTOR_MAX_ITERATIONS = 50;

    public static final double DEFAULT_X0 = 1.0;
    public static final double DEFAULT_Y0 = -1.0;
    public static final double DEFAULT_XN = 1.5;
    public static final double DEFAULT_H = 0.1;
    public static final double DEFAULT_EPSILON = 1.0e-5;

    private Lab6Config() {
    }
}
