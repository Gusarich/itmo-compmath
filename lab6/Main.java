import app.Lab6App;

public class Main {
    public static void main(String[] args) {
        try {
            Lab6App.run();
        } catch (IllegalArgumentException e) {
            System.err.println("Ошибка: " + e.getMessage());
            System.exit(2);
        }
    }
}
