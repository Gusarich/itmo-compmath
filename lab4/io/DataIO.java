package io;

import app.Lab4Config;
import model.ApproximationDataset;
import model.DataPoint;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class DataIO {
    public static ApproximationDataset read(Path path) throws IOException {
        return parsePoints(Files.readString(path, StandardCharsets.UTF_8));
    }

    public static void write(Path path, String text) throws IOException {
        Files.writeString(path, text, StandardCharsets.UTF_8);
    }

    public static ApproximationDataset parsePoints(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Входные данные пусты. Укажите пары x y по одной точке в строке.");
        }

        List<DataPoint> points = new ArrayList<>();
        String[] lines = text.split("\\R");
        for (int i = 0; i < lines.length; i++) {
            String raw = lines[i];
            String line = stripComment(raw).trim();
            if (line.isEmpty()) {
                continue;
            }
            points.add(parsePointLine(line, i + 1));
        }
        return fromPoints(points);
    }

    public static ApproximationDataset fromPoints(List<DataPoint> points) {
        if (points.size() < Lab4Config.MIN_POINTS || points.size() > Lab4Config.MAX_POINTS) {
            throw new IllegalArgumentException(
                    "Таблица y = f(x) должна содержать от "
                            + Lab4Config.MIN_POINTS + " до " + Lab4Config.MAX_POINTS
                            + " точек, сейчас: " + points.size() + ".");
        }
        int uniqueCount = countUniquePoints(points);
        if (uniqueCount < Lab4Config.MIN_POINTS || uniqueCount > Lab4Config.MAX_POINTS) {
            throw new IllegalArgumentException(
                    "Таблица y = f(x) должна содержать от "
                            + Lab4Config.MIN_POINTS + " до " + Lab4Config.MAX_POINTS
                            + " уникальных точек, сейчас: " + uniqueCount
                            + " из " + points.size() + ".");
        }

        double[] x = new double[points.size()];
        double[] y = new double[points.size()];
        for (int i = 0; i < points.size(); i++) {
            x[i] = points.get(i).x;
            y[i] = points.get(i).y;
        }
        ApproximationDataset dataset = new ApproximationDataset(x, y);
        if (!dataset.hasVaryingX()) {
            throw new IllegalArgumentException("Все значения x совпадают. Метод наименьших квадратов требует разные узлы x.");
        }
        return dataset;
    }

    public static int countUniquePoints(List<DataPoint> points) {
        Set<DataPoint> uniquePoints = new HashSet<>(points);
        return uniquePoints.size();
    }

    private static DataPoint parsePointLine(String line, int lineNumber) {
        String[] parts = line.contains(";")
                ? line.split("\\s*;\\s*")
                : line.trim().split("\\s+");
        if (parts.length != 2) {
            throw new IllegalArgumentException(
                    "Строка " + lineNumber + " должна содержать ровно два числа: x и y. "
                            + "Если используете десятичную запятую, разделяйте x и y пробелом или точкой с запятой.");
        }
        double x = InputUtils.parseDoubleToken(parts[0], "x в строке " + lineNumber);
        double y = InputUtils.parseDoubleToken(parts[1], "y в строке " + lineNumber);
        return new DataPoint(x, y);
    }

    private static String stripComment(String line) {
        int hash = line.indexOf('#');
        return hash >= 0 ? line.substring(0, hash) : line;
    }

    private DataIO() {
    }
}
