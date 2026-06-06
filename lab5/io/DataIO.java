package io;

import app.Lab5Config;
import model.DataPoint;
import model.InterpolationDataset;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class DataIO {
    public static ParsedInput read(Path path) throws IOException {
        return parse(Files.readString(path, StandardCharsets.UTF_8));
    }

    public static ParsedInput parse(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Входные данные пусты. Укажите target=<x> и пары x y.");
        }

        List<DataPoint> points = new ArrayList<>();
        Double targetX = null;
        String[] lines = text.split("\\R");
        for (int i = 0; i < lines.length; i++) {
            String raw = lines[i];
            String line = stripComment(raw).trim();
            if (line.isEmpty()) {
                continue;
            }
            int equals = line.indexOf('=');
            if (equals > 0) {
                String key = line.substring(0, equals).trim().toLowerCase(java.util.Locale.ROOT);
                String value = line.substring(equals + 1).trim();
                if ("target".equals(key) || "x".equals(key) || "argument".equals(key)) {
                    targetX = InputUtils.parseDoubleToken(value, "аргумент интерполяции");
                    continue;
                }
            }
            points.add(parsePointLine(line, i + 1));
        }
        return new ParsedInput(fromPoints(points), targetX);
    }

    public static InterpolationDataset parseDataset(String text) {
        return parse(text).dataset;
    }

    public static InterpolationDataset fromPoints(List<DataPoint> points) {
        if (points == null || points.size() < Lab5Config.MIN_POINTS || points.size() > Lab5Config.MAX_POINTS) {
            int count = points == null ? 0 : points.size();
            throw new IllegalArgumentException(
                    "Таблица y = f(x) должна содержать от "
                            + Lab5Config.MIN_POINTS + " до " + Lab5Config.MAX_POINTS
                            + " узлов, сейчас: " + count + ".");
        }

        double[] x = new double[points.size()];
        double[] y = new double[points.size()];
        for (int i = 0; i < points.size(); i++) {
            x[i] = points.get(i).x;
            y[i] = points.get(i).y;
        }
        return new InterpolationDataset(x, y);
    }

    private static DataPoint parsePointLine(String line, int lineNumber) {
        String[] parts = line.contains(";")
                ? line.split("\\s*;\\s*")
                : line.trim().split("\\s+");
        if (parts.length != 2) {
            throw new IllegalArgumentException(
                    "Строка " + lineNumber + " должна содержать ровно два числа: x и y. "
                            + "Десятичную запятую можно использовать, но x и y нужно разделять пробелом или точкой с запятой.");
        }
        double x = InputUtils.parseDoubleToken(parts[0], "x в строке " + lineNumber);
        double y = InputUtils.parseDoubleToken(parts[1], "y в строке " + lineNumber);
        return new DataPoint(x, y);
    }

    private static String stripComment(String line) {
        int hash = line.indexOf('#');
        return hash >= 0 ? line.substring(0, hash) : line;
    }

    public static final class ParsedInput {
        public final InterpolationDataset dataset;
        public final Double targetX;

        public ParsedInput(InterpolationDataset dataset, Double targetX) {
            this.dataset = dataset;
            this.targetX = targetX;
        }
    }

    private DataIO() {
    }
}
