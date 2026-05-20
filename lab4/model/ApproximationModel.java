package model;

public enum ApproximationModel {
    LINEAR("Линейная функция", "phi(x) = a*x + b"),
    POLYNOMIAL_2("Полином 2-й степени", "phi(x) = a0 + a1*x + a2*x^2"),
    POLYNOMIAL_3("Полином 3-й степени", "phi(x) = a0 + a1*x + a2*x^2 + a3*x^3"),
    EXPONENTIAL("Экспоненциальная функция", "phi(x) = a*e^(b*x)"),
    LOGARITHMIC("Логарифмическая функция", "phi(x) = a*ln(x) + b"),
    POWER("Степенная функция", "phi(x) = a*x^b");

    public final String title;
    public final String template;

    ApproximationModel(String title, String template) {
        this.title = title;
        this.template = template;
    }
}
