package app;

public final class Lab3Config {
    public static final int METHOD_LEFT_RECT = 1;
    public static final int METHOD_RIGHT_RECT = 2;
    public static final int METHOD_MIDPOINT_RECT = 3;
    public static final int METHOD_TRAPEZOID = 4;
    public static final int METHOD_SIMPSON = 5;

    public static final int INITIAL_PARTITIONS = 4;
    public static final long MAX_REFINEMENTS = 20;
    public static final int ANALYSIS_SAMPLES = 480;
    public static final double ZERO_EPS = 1e-12;

    private Lab3Config() {
    }
}
