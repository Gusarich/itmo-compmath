import app.Lab5Config;
import model.AnalysisResult;
import model.InterpolationDataset;
import model.InterpolationFunction;
import model.InterpolationMethod;
import model.InterpolationResult;
import solver.Interpolation;
import view.GraphPanel;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.Locale;

public final class ReportAssetsMain {
    public static void main(String[] args) throws IOException {
        Path directory = Path.of("report_assets");
        Files.createDirectories(directory);

        InterpolationDataset variant10 = Lab5Config.variant10Dataset();
        AnalysisResult variant10X1 = Interpolation.analyze(variant10, 2.355);
        saveAnalysis(directory.resolve("variant10_x1_all_methods.png"),
                variant10X1,
                EnumSet.allOf(InterpolationMethod.class));
        saveAnalysis(directory.resolve("variant10_x2_all_methods.png"),
                Interpolation.analyze(variant10, 2.254),
                EnumSet.allOf(InterpolationMethod.class));
        saveProgramExample(directory.resolve("program_example.png"), variant10X1);

        InterpolationDataset generated = InterpolationDataset.fromFunction(
                InterpolationFunction.COS_EXP,
                -1.0,
                1.0,
                9);
        saveAnalysis(directory.resolve("generated_function_all_methods.png"),
                Interpolation.analyze(generated, 0.35),
                EnumSet.allOf(InterpolationMethod.class));

        InterpolationDataset odd = InterpolationDataset.fromFunction(
                InterpolationFunction.SIN,
                0.0,
                0.6,
                7);
        saveAnalysis(directory.resolve("odd_stirling.png"),
                Interpolation.analyze(odd, 0.3),
                EnumSet.of(
                        InterpolationMethod.LAGRANGE,
                        InterpolationMethod.GAUSS_FORWARD,
                        InterpolationMethod.GAUSS_BACKWARD,
                        InterpolationMethod.STIRLING));

        InterpolationDataset even = InterpolationDataset.fromFunction(
                InterpolationFunction.SIN,
                0.0,
                0.5,
                6);
        saveAnalysis(directory.resolve("even_bessel.png"),
                Interpolation.analyze(even, 0.35),
                EnumSet.of(
                        InterpolationMethod.LAGRANGE,
                        InterpolationMethod.GAUSS_FORWARD,
                        InterpolationMethod.GAUSS_BACKWARD,
                        InterpolationMethod.BESSEL));
    }

    private static void saveAnalysis(
            Path path,
            AnalysisResult analysis,
            EnumSet<InterpolationMethod> methods) throws IOException {
        BufferedImage image = GraphPanel.renderAnalysisImage(analysis, methods, 1280, 820);
        ImageIO.write(image, "png", path.toFile());
        System.out.println("saved " + path);
    }

    private static void saveProgramExample(Path path, AnalysisResult analysis) throws IOException {
        int width = 1440;
        int height = 920;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Color background = new Color(0xF3, 0xF1, 0xEC);
        Color card = new Color(0xFB, 0xFA, 0xF7);
        Color border = new Color(0xDC, 0xD8, 0xD1);
        Color text = new Color(0x2A, 0x28, 0x26);
        Color muted = new Color(0x6E, 0x69, 0x62);
        Color accent = new Color(0x2A, 0x5A, 0x70);

        graphics.setColor(background);
        graphics.fillRect(0, 0, width, height);
        graphics.setColor(text);
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        graphics.drawString("ЛР5. Интерполяция функции", 24, 42);

        drawCard(graphics, 24, 68, 410, 824, card, border, "Исходные данные");
        drawCard(graphics, 458, 68, 958, 560, card, border, "График интерполяции");
        drawCard(graphics, 458, 650, 958, 242, card, border, "Результаты методов");

        graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
        graphics.setColor(muted);
        graphics.drawString("Файл выбирается пользователем", 48, 122);
        graphics.drawString("Аргумент X: " + formatValue(analysis.targetX), 48, 154);
        drawButton(graphics, 48, 178, 150, 36, "Рассчитать", accent);
        drawButton(graphics, 214, 178, 150, 36, "Из файла", accent);

        drawPointTable(graphics, analysis, 48, 242, 360, 270, border, text, muted);

        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        graphics.setColor(text);
        graphics.drawString("Статус", 48, 560);
        graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 17));
        graphics.setColor(new Color(0x15, 0x80, 0x3D));
        graphics.drawString("Расчет выполнен для " + analysis.results.size() + " методов.", 48, 592);
        graphics.setColor(muted);
        graphics.drawString("Сетка равноотстоящая, h = " + formatValue(analysis.dataset.step), 48, 622);
        graphics.drawString("Показаны все реализованные графики.", 48, 652);

        BufferedImage chart = GraphPanel.renderAnalysisImage(
                analysis,
                EnumSet.allOf(InterpolationMethod.class),
                900,
                500);
        graphics.drawImage(chart, 486, 112, null);

        drawResultTable(graphics, analysis, 486, 704, 884, 158, border, text, muted);
        graphics.dispose();
        ImageIO.write(image, "png", path.toFile());
        System.out.println("saved " + path);
    }

    private static void drawCard(
            Graphics2D graphics,
            int x,
            int y,
            int width,
            int height,
            Color fill,
            Color border,
            String title) {
        graphics.setColor(fill);
        graphics.fillRoundRect(x, y, width, height, 10, 10);
        graphics.setColor(border);
        graphics.setStroke(new BasicStroke(1.2f));
        graphics.drawRoundRect(x, y, width, height, 10, 10);
        graphics.setColor(new Color(0x2A, 0x28, 0x26));
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        graphics.drawString(title, x + 18, y + 34);
    }

    private static void drawButton(Graphics2D graphics, int x, int y, int width, int height, String title, Color accent) {
        graphics.setColor(new Color(0xE8, 0xF0, 0xF3));
        graphics.fillRoundRect(x, y, width, height, 8, 8);
        graphics.setColor(accent);
        graphics.drawRoundRect(x, y, width, height, 8, 8);
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        FontMetrics metrics = graphics.getFontMetrics();
        int textX = x + (width - metrics.stringWidth(title)) / 2;
        int textY = y + (height + metrics.getAscent()) / 2 - 4;
        graphics.drawString(title, textX, textY);
    }

    private static void drawPointTable(
            Graphics2D graphics,
            AnalysisResult analysis,
            int x,
            int y,
            int width,
            int height,
            Color border,
            Color text,
            Color muted) {
        graphics.setColor(border);
        graphics.drawRect(x, y, width, height);
        int rowHeight = height / 8;
        int colWidth = width / 2;
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        graphics.setColor(muted);
        graphics.drawString("x", x + 18, y + 23);
        graphics.drawString("y", x + colWidth + 18, y + 23);
        for (int row = 0; row <= 8; row++) {
            int lineY = y + row * rowHeight;
            graphics.setColor(border);
            graphics.drawLine(x, lineY, x + width, lineY);
        }
        graphics.drawLine(x + colWidth, y, x + colWidth, y + height);

        graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        graphics.setColor(text);
        for (int i = 0; i < analysis.dataset.x.length; i++) {
            int rowY = y + (i + 1) * rowHeight + 23;
            graphics.drawString(formatValue(analysis.dataset.x[i]), x + 18, rowY);
            graphics.drawString(formatValue(analysis.dataset.y[i]), x + colWidth + 18, rowY);
        }
    }

    private static void drawResultTable(
            Graphics2D graphics,
            AnalysisResult analysis,
            int x,
            int y,
            int width,
            int height,
            Color border,
            Color text,
            Color muted) {
        graphics.setColor(border);
        graphics.drawRect(x, y, width, height);
        int rowHeight = height / 10;
        int valueX = x + 520;
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        graphics.setColor(muted);
        graphics.drawString("Метод", x + 14, y + 22);
        graphics.drawString("P(X)", valueX, y + 22);
        for (int row = 0; row <= 10; row++) {
            int lineY = y + row * rowHeight;
            graphics.setColor(border);
            graphics.drawLine(x, lineY, x + width, lineY);
        }
        graphics.drawLine(valueX - 20, y, valueX - 20, y + height);

        graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        graphics.setColor(text);
        for (int i = 0; i < analysis.results.size(); i++) {
            InterpolationResult result = analysis.results.get(i);
            int rowY = y + (i + 1) * rowHeight + 22;
            graphics.drawString(result.method.title, x + 14, rowY);
            graphics.drawString(result.valid ? formatValue(result.value) : result.status, valueX, rowY);
        }
    }

    private static String formatValue(double value) {
        String text = String.format(Locale.US, "%.10f", value);
        return text.replaceAll("0+$", "").replaceAll("\\.$", "").replace('.', ',');
    }

    private ReportAssetsMain() {
    }
}
