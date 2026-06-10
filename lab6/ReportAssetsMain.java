import app.Lab6Config;
import io.InputUtils;
import model.AnalysisResult;
import model.MethodResult;
import model.OdeFunction;
import model.OdeInput;
import model.OdeMethod;
import solver.OdeSolver;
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

public final class ReportAssetsMain {
    public static void main(String[] args) throws IOException {
        Path directory = Path.of("report_assets");
        Files.createDirectories(directory);

        OdeInput variant10 = new OdeInput(
                OdeFunction.LECTURE_EXAMPLE,
                Lab6Config.DEFAULT_X0,
                Lab6Config.DEFAULT_Y0,
                Lab6Config.DEFAULT_XN,
                Lab6Config.DEFAULT_H,
                Lab6Config.DEFAULT_EPSILON);
        AnalysisResult variantAnalysis = OdeSolver.analyze(variant10);
        saveAnalysis(directory.resolve("variant10_required_methods.png"),
                variantAnalysis,
                EnumSet.of(OdeMethod.EULER, OdeMethod.RUNGE_KUTTA_4, OdeMethod.MILNE));
        saveAnalysis(directory.resolve("variant10_all_methods.png"),
                variantAnalysis,
                EnumSet.allOf(OdeMethod.class));
        saveProgramExample(directory.resolve("program_example.png"), variantAnalysis);
        saveProgramExample(directory.resolve("screenshot_variant10.png"), variantAnalysis);

        AnalysisResult linear = OdeSolver.analyze(new OdeInput(
                OdeFunction.LINEAR_SUM,
                0.0,
                1.0,
                1.0,
                0.1,
                Lab6Config.DEFAULT_EPSILON));
        saveAnalysis(directory.resolve("linear_sum.png"), linear, EnumSet.allOf(OdeMethod.class));

        AnalysisResult parabola = OdeSolver.analyze(new OdeInput(
                OdeFunction.PARABOLA_FORCED,
                0.0,
                0.5,
                1.0,
                0.1,
                Lab6Config.DEFAULT_EPSILON));
        saveAnalysis(directory.resolve("parabola_forced.png"), parabola, EnumSet.allOf(OdeMethod.class));
        saveProgramExample(directory.resolve("screenshot_parabola_forced.png"), parabola);

        AnalysisResult decay = OdeSolver.analyze(new OdeInput(
                OdeFunction.LINEAR_DECAY,
                0.0,
                1.0,
                2.0,
                0.2,
                Lab6Config.DEFAULT_EPSILON));
        saveProgramExample(directory.resolve("screenshot_linear_decay_table.png"), decay);
    }

    private static void saveAnalysis(
            Path path,
            AnalysisResult analysis,
            EnumSet<OdeMethod> methods) throws IOException {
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
        graphics.drawString("ЛР6. Численное решение ОДУ", 24, 42);

        drawCard(graphics, 24, 68, 410, 824, card, border, "Задача Коши");
        drawCard(graphics, 458, 68, 958, 560, card, border, "График решения");
        drawCard(graphics, 458, 650, 958, 242, card, border, "Результаты методов");

        graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 17));
        graphics.setColor(muted);
        int y = 122;
        graphics.drawString(analysis.input.function.expression, 48, y);
        y += 34;
        graphics.drawString("x0 = " + formatValue(analysis.input.x0)
                + ", y0 = " + formatValue(analysis.input.y0), 48, y);
        y += 30;
        graphics.drawString("xn = " + formatValue(analysis.input.xn)
                + ", h = " + formatValue(analysis.input.h), 48, y);
        y += 30;
        graphics.drawString("epsilon = " + formatValue(analysis.input.epsilon), 48, y);
        drawButton(graphics, 48, 242, 150, 36, "Решить", accent);
        drawButton(graphics, 214, 242, 150, 36, "По умолчанию", accent);

        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        graphics.setColor(new Color(0x15, 0x80, 0x3D));
        graphics.drawString("Расчет выполнен: " + analysis.input.steps + " шагов.", 48, 330);
        graphics.setColor(muted);
        graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 17));
        graphics.drawString("Показаны точное и приближенные решения.", 48, 362);

        BufferedImage chart = GraphPanel.renderAnalysisImage(
                analysis,
                EnumSet.of(OdeMethod.EULER, OdeMethod.RUNGE_KUTTA_4, OdeMethod.MILNE),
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
        int rowHeight = height / 6;
        int methodX = x + 14;
        int rungeX = x + 360;
        int exactX = x + 650;
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        graphics.setColor(muted);
        graphics.drawString("Метод", methodX, y + 22);
        graphics.drawString("Рунге", rungeX, y + 22);
        graphics.drawString("max ошибка", exactX, y + 22);
        for (int row = 0; row <= 6; row++) {
            int lineY = y + row * rowHeight;
            graphics.setColor(border);
            graphics.drawLine(x, lineY, x + width, lineY);
        }
        graphics.drawLine(rungeX - 16, y, rungeX - 16, y + height);
        graphics.drawLine(exactX - 16, y, exactX - 16, y + height);

        graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        graphics.setColor(text);
        for (int i = 0; i < analysis.results.size(); i++) {
            MethodResult result = analysis.results.get(i);
            int rowY = y + (i + 1) * rowHeight + 22;
            graphics.drawString(result.method.title, methodX, rowY);
            graphics.drawString(result.method.multistep ? "н/д" : formatValue(result.maxRungeError), rungeX, rowY);
            graphics.drawString(formatValue(result.maxExactError), exactX, rowY);
        }
    }

    private static void drawCentered(Graphics2D g, String text, int centerX, int baselineY) {
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(text, centerX - metrics.stringWidth(text) / 2, baselineY);
    }

    private static String formatValue(double value) {
        return InputUtils.formatDouble(value);
    }

    private ReportAssetsMain() {
    }
}
