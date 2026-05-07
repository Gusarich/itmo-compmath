package catalog;

import model.FunctionDef;

public final class FunctionCatalog {
    private static final FunctionDef[] ALL = {
            FunctionDef.parsed(1, "x^3 - 3 * x^2 + 7 * x - 10", "x^4 / 4 - x^3 + 7 * x^2 / 2 - 10 * x", 1.6, 4.4),
            FunctionDef.parsed(2, "1 / sqrt(x)", "2 * sqrt(x)", -0.1, 4.5),
            FunctionDef.parsed(3, "1 / sqrt(1 - x)", "-2 * sqrt(1 - x)", -0.2, 1.2),
            FunctionDef.parsed(4, "1 / sqrt(abs(x))", "", -4.2, 4.2),
            FunctionDef.parsed(5, "1 / x", "ln(abs(x))", -4.0, 4.0),
            FunctionDef.parsed(6, "1 / x + 1 / (x - 1)", "ln(abs(x)) + ln(abs(x - 1))", -2.0, 2.0)
    };

    public static FunctionDef[] getAll() {
        return ALL.clone();
    }

    public static FunctionDef byId(int id) {
        for (FunctionDef function : ALL) {
            if (function.id == id) return function;
        }
        throw new IllegalArgumentException("Неизвестный номер функции: " + id);
    }

    private FunctionCatalog() {
    }
}
