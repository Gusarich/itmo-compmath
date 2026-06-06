package model;

import java.util.Objects;

public final class DataPoint {
    public final double x;
    public final double y;

    public DataPoint(double x, double y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof DataPoint)) {
            return false;
        }
        DataPoint other = (DataPoint) object;
        return Double.compare(normalizeZero(x), normalizeZero(other.x)) == 0
                && Double.compare(normalizeZero(y), normalizeZero(other.y)) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(normalizeZero(x), normalizeZero(y));
    }

    private static double normalizeZero(double value) {
        return value == 0.0d ? 0.0d : value;
    }
}
