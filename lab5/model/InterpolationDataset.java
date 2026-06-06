package model;

import app.Lab5Config;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

public final class InterpolationDataset {
    public final double[] x;
    public final double[] y;
    public final String sourceName;
    public final DoubleUnaryOperator sourceFunction;
    public final boolean uniformGrid;
    public final double step;

    public InterpolationDataset(double[] x, double[] y) {
        this(x, y, null, null);
    }

    public InterpolationDataset(
            double[] x,
            double[] y,
            String sourceName,
            DoubleUnaryOperator sourceFunction) {
        if (x == null || y == null || x.length != y.length) {
            throw new IllegalArgumentException("Массивы x и y должны быть одинаковой длины.");
        }
        if (x.length < Lab5Config.MIN_POINTS || x.length > Lab5Config.MAX_POINTS) {
            throw new IllegalArgumentException(
                    "Таблица должна содержать от " + Lab5Config.MIN_POINTS
                            + " до " + Lab5Config.MAX_POINTS + " узлов, сейчас: " + x.length + ".");
        }

        List<DataPoint> points = new ArrayList<>();
        for (int i = 0; i < x.length; i++) {
            ensureFinite(x[i], "x" + i);
            ensureFinite(y[i], "y" + i);
            points.add(new DataPoint(x[i], y[i]));
        }
        points.sort(Comparator.comparingDouble(point -> point.x));

        this.x = new double[points.size()];
        this.y = new double[points.size()];
        for (int i = 0; i < points.size(); i++) {
            if (i > 0 && Math.abs(points.get(i).x - points.get(i - 1).x) < Lab5Config.ZERO_EPS) {
                throw new IllegalArgumentException("Значения x должны быть попарно различны. Повтор: x = "
                        + points.get(i).x + ".");
            }
            this.x[i] = points.get(i).x;
            this.y[i] = points.get(i).y;
        }

        this.sourceName = sourceName;
        this.sourceFunction = sourceFunction;
        double detectedStep = detectStep(this.x);
        this.uniformGrid = Double.isFinite(detectedStep);
        this.step = uniformGrid ? detectedStep : Double.NaN;
    }

    public static InterpolationDataset fromFunction(
            InterpolationFunction function,
            double left,
            double right,
            int count) {
        if (function == null) {
            throw new IllegalArgumentException("Не выбрана функция для табулирования.");
        }
        if (count < Lab5Config.MIN_POINTS || count > Lab5Config.MAX_POINTS) {
            throw new IllegalArgumentException("Количество узлов должно быть от "
                    + Lab5Config.MIN_POINTS + " до " + Lab5Config.MAX_POINTS + ".");
        }
        ensureFinite(left, "левая граница");
        ensureFinite(right, "правая граница");
        if (right <= left) {
            throw new IllegalArgumentException("Правая граница интервала должна быть больше левой.");
        }

        double[] x = new double[count];
        double[] y = new double[count];
        double h = (right - left) / (count - 1);
        for (int i = 0; i < count; i++) {
            x[i] = left + i * h;
            y[i] = function.valueAt(x[i]);
            ensureFinite(y[i], function.expression);
        }
        return new InterpolationDataset(x, y, function.expression, function.operator);
    }

    public int size() {
        return x.length;
    }

    public double minX() {
        return x[0];
    }

    public double maxX() {
        return x[x.length - 1];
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

    public List<DataPoint> points() {
        List<DataPoint> result = new ArrayList<>();
        for (int i = 0; i < x.length; i++) {
            result.add(new DataPoint(x[i], y[i]));
        }
        return result;
    }

    private static double detectStep(double[] x) {
        if (x.length < 2) {
            return Double.NaN;
        }
        double h = x[1] - x[0];
        if (Math.abs(h) < Lab5Config.ZERO_EPS) {
            return Double.NaN;
        }
        for (int i = 2; i < x.length; i++) {
            double current = x[i] - x[i - 1];
            double scale = Math.max(1.0, Math.max(Math.abs(h), Math.abs(current)));
            if (Math.abs(current - h) > Lab5Config.GRID_EPS * scale) {
                return Double.NaN;
            }
        }
        return h;
    }

    private static void ensureFinite(double value, String label) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Значение \"" + label + "\" должно быть конечным числом.");
        }
    }
}
