package model;

public enum InterpolationMethod {
    LAGRANGE("Лагранж", "Лагранж"),
    NEWTON_DIVIDED_FORWARD("Ньютон с разделенными разностями, 1-я формула", "Ньютон разд. 1"),
    NEWTON_DIVIDED_BACKWARD("Ньютон с разделенными разностями, 2-я формула", "Ньютон разд. 2"),
    NEWTON_FINITE_FORWARD("Ньютон с конечными разностями, 1-я формула", "Ньютон кон. 1"),
    NEWTON_FINITE_BACKWARD("Ньютон с конечными разностями, 2-я формула", "Ньютон кон. 2"),
    GAUSS_FORWARD("Гаусс, 1-я формула", "Гаусс 1"),
    GAUSS_BACKWARD("Гаусс, 2-я формула", "Гаусс 2"),
    STIRLING("Стирлинг", "Стирлинг"),
    BESSEL("Бессель", "Бессель");

    public final String title;
    public final String graphTitle;

    InterpolationMethod(String title, String graphTitle) {
        this.title = title;
        this.graphTitle = graphTitle;
    }
}
