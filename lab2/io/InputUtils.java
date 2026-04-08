import java.math.*;

final class InputUtils {
    static long parseLongToken(String token) {
        try {
            return Long.parseLong(token);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректное целое число: " + token);
        }
    }

    static double parseDoubleToken(String token) {
        String normalized = token.replace(',', '.');
        try {
            double value = Double.parseDouble(normalized);
            ensureFinite(value, token);
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Некорректное число: " + token + ". Используйте число с точкой или запятой.");
        }
    }

    static void ensureFinite(double value, String name) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Некорректное значение " + name + ": " + value);
        }
    }

    static String formatDouble(double value) {
        BigDecimal decimal = BigDecimal.valueOf(value).stripTrailingZeros();
        return decimal.toPlainString();
    }

    private InputUtils() {
    }
}
