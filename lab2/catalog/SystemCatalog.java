final class SystemCatalog {
    private static final SystemDef[] ALL = {
            new SystemDef(
                    1,
                    "sin(x + 0.5) - y - 1 = 0",
                    "cos(y - 2) + x = 0",
                    "Рекомендуемое окно графика: x in [-1.2; 1.2], y in [-2.2; 0.2]. Начальное приближение: x0 = 0, y0 = 0.",
                    -1.2, 1.2, -2.2, 0.2,
                    (x, y) -> Math.sin(x + 0.5) - y - 1.0,
                    (x, y) -> Math.cos(y - 2.0) + x,
                    (x, y) -> Math.cos(x + 0.5),
                    (x, y) -> -1.0,
                    (x, y) -> 1.0,
                    (x, y) -> -Math.sin(y - 2.0)),
            new SystemDef(
                    2,
                    "x^2 + y^2 - 4 = 0",
                    "-3x^2 + y = 0",
                    "Рекомендуемое окно графика: x in [-1.5; 1.5], y in [-0.5; 4.5]. Удобное начальное приближение: x0 = 1, y0 = 2.",
                    -1.5, 1.5, -0.5, 4.5,
                    (x, y) -> x * x + y * y - 4.0,
                    (x, y) -> -3.0 * x * x + y,
                    (x, y) -> 2.0 * x,
                    (x, y) -> 2.0 * y,
                    (x, y) -> -6.0 * x,
                    (x, y) -> 1.0),
            new SystemDef(
                    3,
                    "sin(x + y) - 1.4x = 0",
                    "x^2 + y^2 - 1 = 0",
                    "Рекомендуемое окно графика: x in [-1.5; 1.5], y in [-1.5; 1.5]. Удобное начальное приближение: x0 = 0.7, y0 = 0.7.",
                    -1.5, 1.5, -1.5, 1.5,
                    (x, y) -> Math.sin(x + y) - 1.4 * x,
                    (x, y) -> x * x + y * y - 1.0,
                    (x, y) -> Math.cos(x + y) - 1.4,
                    (x, y) -> Math.cos(x + y),
                    (x, y) -> 2.0 * x,
                    (x, y) -> 2.0 * y)
    };

    static SystemDef[] getAll() {
        return ALL.clone();
    }

    static SystemDef byId(int id) {
        for (SystemDef system : ALL) {
            if (system.id == id) return system;
        }
        throw new IllegalArgumentException("Неизвестный номер системы: " + id);
    }

    private SystemCatalog() {
    }
}
