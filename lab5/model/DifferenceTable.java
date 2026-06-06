package model;

public final class DifferenceTable {
    public final double[][] finite;
    public final double[][] divided;

    public DifferenceTable(double[][] finite, double[][] divided) {
        this.finite = finite;
        this.divided = divided;
    }
}
