import app.Lab5App;

public class Main {
    public static void main(String[] args) {
        try {
            Lab5App.run();
        } catch (IllegalArgumentException e) {
            System.err.println("Ошибка: " + e.getMessage());
            System.exit(2);
        }
    }
}
