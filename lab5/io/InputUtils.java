package io;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class InputUtils {
    public static double parseDoubleToken(String token) {
        return parseDoubleToken(token, "число");
    }

    public static double parseDoubleToken(String token, String label) {
        String trimmed = token == null ? "" : token.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Не заполнено поле \"" + label + "\".");
        }

        String normalized = trimmed.replace(',', '.');
        try {
            double value = Double.parseDouble(normalized);
            ensureFinite(value, label);
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Некорректное число в поле \"" + label + "\": " + trimmed
                            + ". Используйте число с точкой или запятой.");
        }
    }

    public static void ensureFinite(double value, String name) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(
                    "Значение \"" + name + "\" выходит за допустимый диапазон типа double.");
        }
    }

    public static String formatDouble(double value) {
        if (!Double.isFinite(value)) return "не определено";
        if (value == 0.0d) return "0";
        BigDecimal decimal = BigDecimal.valueOf(value).stripTrailingZeros();
        return decimal.toPlainString();
    }

    public static String formatFixed(double value, int scale) {
        if (!Double.isFinite(value)) return "не определено";
        BigDecimal decimal = BigDecimal.valueOf(value).setScale(scale, RoundingMode.HALF_UP);
        return decimal.toPlainString();
    }

    private InputUtils() {
    }
}
