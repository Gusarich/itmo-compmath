package model;

public final class IntegrationSegment {
    public final double left;
    public final double right;
    public final int leftSingularityIndex;
    public final int rightSingularityIndex;

    public IntegrationSegment(double left, double right, int leftSingularityIndex, int rightSingularityIndex) {
        this.left = left;
        this.right = right;
        this.leftSingularityIndex = leftSingularityIndex;
        this.rightSingularityIndex = rightSingularityIndex;
    }
}
