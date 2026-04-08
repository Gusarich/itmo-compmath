final class EquationCatalog {
    private static final EquationDef[] ALL = {
            new EquationDef(
                    1,
                    "x^3 - 3.125x^2 - 3.5x + 2.458",
                    "Рекомендуемые интервалы изоляции: [-1.5; -1], [0; 1], [3; 4].",
                    x -> x * x * x - 3.125 * x * x - 3.5 * x + 2.458,
                    x -> 3.0 * x * x - 6.25 * x - 3.5,
                    x -> 6.0 * x - 6.25),
            new EquationDef(
                    2,
                    "x^3 - x + 4",
                    "Рекомендуемый интервал: [-2; -1]. На нем расположен единственный корень.",
                    x -> x * x * x - x + 4.0,
                    x -> 3.0 * x * x - 1.0,
                    x -> 6.0 * x),
            new EquationDef(
                    3,
                    "cos(x) - x",
                    "Рекомендуемый интервал: [0; 1]. На нем расположен единственный корень.",
                    x -> Math.cos(x) - x,
                    x -> -Math.sin(x) - 1.0,
                    x -> -Math.cos(x)),
            new EquationDef(
                    4,
                    "exp(-x) - x",
                    "Рекомендуемый интервал: [0; 1]. На нем расположен единственный корень.",
                    x -> Math.exp(-x) - x,
                    x -> -Math.exp(-x) - 1.0,
                    x -> Math.exp(-x)),
            new EquationDef(
                    4,
                    "1 / x - 2",
                    "",
                    x -> 1 / x - 2,
                    x -> - 1 / (x * x),
                    x -> 2 / (x * x * x))
    };

    static EquationDef[] getAll() {
        return ALL.clone();
    }

    static EquationDef byId(int id) {
        for (EquationDef equation : ALL) {
            if (equation.id == id) return equation;
        }
        throw new IllegalArgumentException("Неизвестный номер уравнения: " + id);
    }

    private EquationCatalog() {
    }
}
