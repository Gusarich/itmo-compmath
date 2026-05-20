package app;

import io.DataIO;
import io.ReportFormatter;
import model.AnalysisResult;
import model.ApproximationDataset;
import solver.LeastSquares;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public final class ConsoleApp {
    public static void run(String[] args) throws IOException {
        Options options = Options.parse(args);
        if (options.help) {
            System.out.println(helpText());
            return;
        }
        if (options.gui) {
            Lab4App.run();
            return;
        }

        ApproximationDataset dataset;
        if (options.example) {
            dataset = DataIO.parsePoints(exampleText());
        } else if (options.inputPath != null) {
            dataset = DataIO.read(options.inputPath);
        } else {
            String stdin = new String(System.in.readAllBytes(), StandardCharsets.UTF_8);
            dataset = DataIO.parsePoints(stdin);
        }

        AnalysisResult analysis = LeastSquares.analyze(dataset);
        String report = ReportFormatter.formatAnalysis(analysis);
        System.out.print(report);
        if (options.outputPath != null) {
            DataIO.write(options.outputPath, report);
        }
    }

    private static String helpText() {
        return "Использование:\n"
                + "  java Main --gui\n"
                + "  java Main --cli --file input.txt [--out result.txt]\n"
                + "  java Main --cli < input.txt\n\n"
                + "Формат входных данных: 8-12 строк и 8-12 уникальных точек, в каждой строке два числа x y. "
                + "Десятичная точка и десятичная запятая поддерживаются.";
    }

    private static String exampleText() {
        return "1,2 7,4\n"
                + "2,9 9,5\n"
                + "4,1 11,1\n"
                + "5,5 12,9\n"
                + "6,7 14,6\n"
                + "7,8 17,3\n"
                + "9,2 18,2\n"
                + "10,3 20,7\n";
    }

    private static final class Options {
        boolean help;
        boolean gui;
        boolean example;
        Path inputPath;
        Path outputPath;

        static Options parse(String[] args) {
            Options options = new Options();
            for (int i = 0; i < args.length; i++) {
                String arg = args[i];
                if ("--help".equals(arg) || "-h".equals(arg)) {
                    options.help = true;
                } else if ("--gui".equals(arg)) {
                    options.gui = true;
                } else if ("--cli".equals(arg)) {
                    // Explicit marker for readability; no state is needed.
                } else if ("--example".equals(arg)) {
                    options.example = true;
                } else if ("--file".equals(arg)) {
                    i = requireNext(args, i, "--file");
                    options.inputPath = Path.of(args[i]);
                } else if ("--out".equals(arg)) {
                    i = requireNext(args, i, "--out");
                    options.outputPath = Path.of(args[i]);
                } else {
                    throw new IllegalArgumentException("Неизвестный аргумент командной строки: " + arg + ".");
                }
            }
            return options;
        }

        private static int requireNext(String[] args, int index, String option) {
            if (index + 1 >= args.length) {
                throw new IllegalArgumentException("После " + option + " должен быть указан путь к файлу.");
            }
            return index + 1;
        }
    }

    private ConsoleApp() {
    }
}
