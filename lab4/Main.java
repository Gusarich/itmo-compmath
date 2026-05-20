import app.ConsoleApp;
import app.Lab4App;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        try {
            if (args.length == 0 || "--gui".equals(args[0])) {
                Lab4App.run();
                return;
            }
            ConsoleApp.run(args);
        } catch (IllegalArgumentException e) {
            System.err.println("Ошибка: " + e.getMessage());
            System.exit(2);
        } catch (IOException e) {
            System.err.println("Ошибка ввода-вывода: " + e.getMessage());
            System.exit(3);
        }
    }
}
