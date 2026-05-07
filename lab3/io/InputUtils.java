package io;

import app.Lab3Config;
import java.math.*;

public final class InputUtils {
    public static long parseLongToken(String token) {
        return parseLongToken(token, "целое число");
    }

    public static long parseLongToken(String token, String label) {
        String normalized = token == null ? "" : token.trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Не заполнено поле \"" + label + "\".");
        }
        try {
            return Long.parseLong(normalized);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Некорректное целое значение в поле \"" + label + "\": " + normalized + ".");
        }
    }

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
        if (value == 0.0d) return "0";
        BigDecimal decimal = BigDecimal.valueOf(value).stripTrailingZeros();
        return decimal.toPlainString();
    }

    public static String formatFixed(double value, int scale) {
        BigDecimal decimal = BigDecimal.valueOf(value).setScale(scale, RoundingMode.HALF_UP);
        return decimal.toPlainString();
    }

    public static int decimalScaleForTolerance(double eps) {
        ensureFinite(eps, "eps");
        if (eps <= 0.0) {
            throw new IllegalArgumentException("Точность eps должна быть больше 0.");
        }
        return Math.max(0, BigDecimal.valueOf(eps).stripTrailingZeros().scale());
    }

    public static String formatRoundedToTolerance(double value, double eps) {
        return formatFixed(value, decimalScaleForTolerance(eps));
    }

    private InputUtils() {
    }
}
