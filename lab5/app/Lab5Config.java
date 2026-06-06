package app;

import model.InterpolationDataset;

public final class Lab5Config {
    public static final int MIN_POINTS = 3;
    public static final int MAX_POINTS = 40;
    public static final double ZERO_EPS = 1.0e-10;
    public static final double GRID_EPS = 1.0e-7;

    public static final double[] VARIANT10_X = {
            2.10, 2.15, 2.20, 2.25, 2.30, 2.35, 2.40
    };

    public static final double[] VARIANT10_Y = {
            3.7587, 4.1861, 4.9218, 5.3487, 5.9275, 6.4193, 7.0839
    };

    public static final double VARIANT10_X1 = 2.355;
    public static final double VARIANT10_X2 = 2.254;

    public static InterpolationDataset variant10Dataset() {
        return new InterpolationDataset(VARIANT10_X, VARIANT10_Y);
    }

    private Lab5Config() {
    }
}
