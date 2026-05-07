package model;

public final class SingularityPoint {
    public final double point;
    public final boolean principalValue;
    public final double principalValueRadius;
    public final boolean leftBoundary;
    public final boolean rightBoundary;
    public final double leftPower;
    public final double rightPower;

    public SingularityPoint(
            double point,
            boolean principalValue,
            double principalValueRadius,
            boolean leftBoundary,
            boolean rightBoundary,
            double leftPower,
            double rightPower) {
        this.point = point;
        this.principalValue = principalValue;
        this.principalValueRadius = principalValueRadius;
        this.leftBoundary = leftBoundary;
        this.rightBoundary = rightBoundary;
        this.leftPower = leftPower;
        this.rightPower = rightPower;
    }

    public boolean isInterior() {
        return !leftBoundary && !rightBoundary;
    }

    public SingularityPoint withPrincipalValueRadius(double radius) {
        return new SingularityPoint(
                point,
                principalValue,
                radius,
                leftBoundary,
                rightBoundary,
                leftPower,
                rightPower);
    }
}
