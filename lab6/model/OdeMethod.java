package model;

public enum OdeMethod {
    EULER("Метод Эйлера", "Эйлер", 1, false),
    IMPROVED_EULER("Усовершенствованный метод Эйлера", "Эйлер уточн.", 2, false),
    RUNGE_KUTTA_4("Метод Рунге-Кутта 4-го порядка", "Рунге-Кутта 4", 4, false),
    ADAMS("Метод Адамса", "Адамс", 4, true),
    MILNE("Метод Милна", "Милн", 4, true);

    public final String title;
    public final String graphTitle;
    public final int order;
    public final boolean multistep;

    OdeMethod(String title, String graphTitle, int order, boolean multistep) {
        this.title = title;
        this.graphTitle = graphTitle;
        this.order = order;
        this.multistep = multistep;
    }
}
