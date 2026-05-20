package model;

import io.InputUtils;

import java.util.Arrays;

public final class ApproximationDataset {
    public final double[] x;
    public final double[] y;

    public ApproximationDataset(double[] x, double[] y) {
        if (x == null || y == null || x.length != y.length) {
            throw new IllegalArgumentException("Массивы x и y должны быть заполнены и иметь одинаковую длину.");
        }
        if (x.length == 0) {
            throw new IllegalArgumentException("Таблица исходных данных не должна быть пустой.");
        }
        this.x = Arrays.copyOf(x, x.length);
        this.y = Arrays.copyOf(y, y.length);
        for (int i = 0; i < this.x.length; i++) {
            InputUtils.ensureFinite(this.x[i], "x[" + (i + 1) + "]");
            InputUtils.ensureFinite(this.y[i], "y[" + (i + 1) + "]");
        }
    }

    public int size() {
        return x.length;
    }

    public double minX() {
        double min = x[0];
        for (double value : x) {
            min = Math.min(min, value);
        }
        return min;
    }

    public double maxX() {
        double max = x[0];
        for (double value : x) {
            max = Math.max(max, value);
        }
        return max;
    }

    public double minY() {
        double min = y[0];
        for (double value : y) {
            min = Math.min(min, value);
        }
        return min;
    }

    public double maxY() {
        double max = y[0];
        for (double value : y) {
            max = Math.max(max, value);
        }
        return max;
    }

    public double averageY() {
        double sum = 0.0;
        for (double value : y) {
            sum += value;
        }
        return sum / y.length;
    }

    public boolean hasVaryingX() {
        double first = x[0];
        for (int i = 1; i < x.length; i++) {
            if (Math.abs(x[i] - first) > 1e-12) {
                return true;
            }
        }
        return false;
    }
}
