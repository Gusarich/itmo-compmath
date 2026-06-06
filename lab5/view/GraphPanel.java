package view;

import model.AnalysisResult;
import model.InterpolationDataset;
import model.InterpolationMethod;
import model.InterpolationResult;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;
import org.knowm.xchart.XYSeries;
import org.knowm.xchart.style.Styler;
import org.knowm.xchart.style.XYStyler;
import org.knowm.xchart.style.markers.SeriesMarkers;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public final class GraphPanel extends JPanel {
    private static final int SAMPLES_PER_INTERVAL = 80;
    private static final Color BACKGROUND = new Color(0xF7, 0xF6, 0xF3);
    private static final Color TEXT = new Color(0x2A, 0x28, 0x26);
    private static final Color GRID = new Color(0xE5, 0xE2, 0xDC);
    private static final Color AXIS = new Color(0xA8, 0xA2, 0x98);
    private static final Color POINT = new Color(0x2A, 0x5A, 0x70);
    private static final Color SOURCE = new Color(0x35, 0x35, 0x35);
    private static final Color TARGET = new Color(0x92, 0x31, 0x31);
    private static final Color[] SERIES_COLORS = {
            new Color(0xA8, 0x5A, 0x48),
            new Color(0x2F, 0x6F, 0x57),
            new Color(0x6A, 0x5A, 0xA8),
            new Color(0xB0, 0x7C, 0x22),
            new Color(0x3D, 0x7D, 0x90),
            new Color(0x8F, 0x4A, 0x6A),
            new Color(0x4C, 0x78, 0x3B),
            new Color(0xA4, 0x56, 0x2B),
            new Color(0x47, 0x65, 0xA8)
    };

    public GraphPanel() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(860, 620));
        setBackground(BACKGROUND);
        showMessage("Введите таблицу узлов и аргумент интерполяции");
    }

    public void showMessage(String message) {
        removeAll();
        add(new Placeholder(message), BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    public void showAnalysis(AnalysisResult analysis) {
        replaceChart(buildChart(analysis, null));
    }

    public void showAnalysis(AnalysisResult analysis, Set<InterpolationMethod> visibleMethods) {
        replaceChart(buildChart(analysis, visibleMethods));
    }

    public void showDataset(InterpolationDataset dataset) {
        replaceChart(buildDatasetChart(dataset));
    }

    public static BufferedImage renderAnalysisImage(AnalysisResult analysis, int width, int height) {
        return renderChart(buildChart(analysis, null), width, height);
    }

    public static BufferedImage renderAnalysisImage(
            AnalysisResult analysis,
            Set<InterpolationMethod> visibleMethods,
            int width,
            int height) {
        return renderChart(buildChart(analysis, visibleMethods), width, height);
    }

    public static BufferedImage renderDatasetImage(InterpolationDataset dataset, int width, int height) {
        return renderChart(buildDatasetChart(dataset), width, height);
    }

    private static BufferedImage renderChart(XYChart chart, int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(BACKGROUND);
        graphics.fillRect(0, 0, width, height);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        chart.paint(graphics, width, height);
        graphics.dispose();
        return image;
    }

    private void replaceChart(XYChart chart) {
        removeAll();
        StaticChartPanel chartPanel = new StaticChartPanel(chart);
        chartPanel.setBackground(BACKGROUND);
        add(chartPanel, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private static XYChart buildChart(AnalysisResult analysis, Set<InterpolationMethod> visibleMethods) {
        Range xRange = estimateXRange(analysis.dataset, analysis.targetX);
        List<Double> sampleXs = buildSampleXs(analysis.dataset, xRange);
        Range yRange = estimateYRange(analysis, sampleXs, visibleMethods);

        XYChart chart = createChart("Интерполяция функции");
        XYStyler styler = chart.getStyler();
        styler.setXAxisMin(xRange.min);
        styler.setXAxisMax(xRange.max);
        styler.setYAxisMin(yRange.min);
        styler.setYAxisMax(yRange.max);

        addAxes(chart, xRange, yRange);
        addSourceFunction(chart, analysis.dataset, sampleXs);
        addPoints(chart, analysis.dataset);
        addTargetLine(chart, analysis.targetX, yRange);

        for (InterpolationResult result : analysis.results) {
            if (!result.valid) {
                continue;
            }
            if (visibleMethods != null && !visibleMethods.contains(result.method)) {
                continue;
            }
            addInterpolationSeries(chart, result, sampleXs);
        }
        return chart;
    }

    private static XYChart buildDatasetChart(InterpolationDataset dataset) {
        Range xRange = estimateXRange(dataset, 0.5 * (dataset.minX() + dataset.maxX()));
        List<Double> sampleXs = buildSampleXs(dataset, xRange);
        Range yRange = estimateYRange(dataset, sampleXs);
        XYChart chart = createChart("Исходная таблица");

        XYStyler styler = chart.getStyler();
        styler.setXAxisMin(xRange.min);
        styler.setXAxisMax(xRange.max);
        styler.setYAxisMin(yRange.min);
        styler.setYAxisMax(yRange.max);

        addAxes(chart, xRange, yRange);
        addSourceFunction(chart, dataset, sampleXs);
        addPoints(chart, dataset);
        return chart;
    }

    private static XYChart createChart(String title) {
        XYChart chart = new XYChartBuilder()
                .width(980)
                .height(680)
                .title(title)
                .xAxisTitle("x")
                .yAxisTitle("y")
                .build();

        XYStyler styler = chart.getStyler();
        styler.setChartBackgroundColor(BACKGROUND);
        styler.setPlotBackgroundColor(BACKGROUND);
        styler.setPlotBorderVisible(false);
        styler.setLegendPosition(Styler.LegendPosition.InsideNE);
        styler.setLegendBackgroundColor(BACKGROUND);
        styler.setLegendBorderColor(GRID);
        styler.setAxisTickLabelsColor(TEXT);
        styler.setChartFontColor(TEXT);
        styler.setChartTitleFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        styler.setAxisTitleFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        styler.setAxisTickLabelsFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        styler.setPlotGridLinesColor(GRID);
        return chart;
    }

    private static void addAxes(XYChart chart, Range xRange, Range yRange) {
        XYSeries xAxis = chart.addSeries("_axis_x", new double[]{xRange.min, xRange.max}, new double[]{0.0, 0.0});
        styleDashed(xAxis, AXIS, 1.0f);
        xAxis.setShowInLegend(false);
        if (xRange.min <= 0.0 && xRange.max >= 0.0) {
            XYSeries yAxis = chart.addSeries("_axis_y", new double[]{0.0, 0.0}, new double[]{yRange.min, yRange.max});
            styleDashed(yAxis, AXIS, 1.0f);
            yAxis.setShowInLegend(false);
        }
    }

    private static void addSourceFunction(XYChart chart, InterpolationDataset dataset, List<Double> sampleXs) {
        if (dataset.sourceFunction == null) {
            return;
        }
        List<Double> ys = new ArrayList<>();
        for (double x : sampleXs) {
            double y = dataset.sourceFunction.applyAsDouble(x);
            ys.add(Double.isFinite(y) ? y : Double.NaN);
        }
        XYSeries series = chart.addSeries("Заданная функция", sampleXs, ys);
        series.setMarker(SeriesMarkers.NONE);
        series.setLineColor(SOURCE);
        series.setLineWidth(2.2f);
        series.setLineStyle(new BasicStroke(2.2f));
    }

    private static void addPoints(XYChart chart, InterpolationDataset dataset) {
        XYSeries points = chart.addSeries("Узлы таблицы", dataset.x, dataset.y);
        points.setXYSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Scatter);
        points.setMarker(SeriesMarkers.CIRCLE);
        points.setMarkerColor(POINT);
        points.setLineColor(POINT);
        points.setLineWidth(0f);
    }

    private static void addTargetLine(XYChart chart, double targetX, Range yRange) {
        XYSeries target = chart.addSeries("Аргумент x", new double[]{targetX, targetX}, new double[]{yRange.min, yRange.max});
        styleDashed(target, TARGET, 1.5f);
    }

    private static void addInterpolationSeries(
            XYChart chart,
            InterpolationResult result,
            List<Double> sampleXs) {
        List<Double> ys = new ArrayList<>();
        for (double x : sampleXs) {
            double y = result.evaluator.applyAsDouble(x);
            ys.add(Double.isFinite(y) ? y : Double.NaN);
        }
        XYSeries series = chart.addSeries(result.method.graphTitle, sampleXs, ys);
        series.setMarker(SeriesMarkers.NONE);
        series.setLineColor(SERIES_COLORS[result.method.ordinal() % SERIES_COLORS.length]);
        series.setLineWidth(result.method == InterpolationMethod.LAGRANGE ? 2.6f : 1.7f);
        series.setLineStyle(lineStyleFor(result.method));
    }

    private static BasicStroke lineStyleFor(InterpolationMethod method) {
        float width = method == InterpolationMethod.LAGRANGE ? 2.6f : 1.7f;
        switch (method.ordinal() % 4) {
            case 1:
                return new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{7f, 4f}, 0f);
            case 2:
                return new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{3f, 4f}, 0f);
            case 3:
                return new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{9f, 3f, 2f, 3f}, 0f);
            default:
                return new BasicStroke(width);
        }
    }

    private static void styleDashed(XYSeries series, Color color, float width) {
        series.setMarker(SeriesMarkers.NONE);
        series.setLineColor(color);
        series.setLineStyle(new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 1f, new float[]{4f, 4f}, 0f));
    }

    private static Range estimateXRange(InterpolationDataset dataset, double targetX) {
        double min = Math.min(dataset.minX(), targetX);
        double max = Math.max(dataset.maxX(), targetX);
        double span = Math.max(1.0e-6, max - min);
        double padding = span * 0.08;
        return new Range(min - padding, max + padding);
    }

    private static Range estimateYRange(AnalysisResult analysis, List<Double> sampleXs, Set<InterpolationMethod> visibleMethods) {
        List<Double> values = new ArrayList<>();
        for (double y : analysis.dataset.y) {
            addFinite(values, y);
        }
        if (analysis.dataset.sourceFunction != null) {
            for (double x : sampleXs) {
                addFinite(values, analysis.dataset.sourceFunction.applyAsDouble(x));
            }
        }
        for (InterpolationResult result : analysis.results) {
            if (!result.valid) {
                continue;
            }
            if (visibleMethods != null && !visibleMethods.contains(result.method)) {
                continue;
            }
            for (double x : sampleXs) {
                addFinite(values, result.evaluator.applyAsDouble(x));
            }
            addFinite(values, result.value);
        }
        return padded(values);
    }

    private static Range estimateYRange(InterpolationDataset dataset, List<Double> sampleXs) {
        List<Double> values = new ArrayList<>();
        for (double y : dataset.y) {
            addFinite(values, y);
        }
        if (dataset.sourceFunction != null) {
            for (double x : sampleXs) {
                addFinite(values, dataset.sourceFunction.applyAsDouble(x));
            }
        }
        return padded(values);
    }

    private static void addFinite(List<Double> values, double value) {
        if (Double.isFinite(value)) {
            values.add(value);
        }
    }

    private static Range padded(List<Double> values) {
        if (values.isEmpty()) {
            return new Range(-1.0, 1.0);
        }
        double min = Collections.min(values);
        double max = Collections.max(values);
        if (Math.abs(max - min) < 1.0e-9) {
            min -= 1.0;
            max += 1.0;
        }
        double span = max - min;
        double padding = Math.max(1.0e-6, span * 0.10);
        return new Range(min - padding, max + padding);
    }

    private static List<Double> buildSampleXs(InterpolationDataset dataset, Range xRange) {
        int count = Math.max(300, (dataset.size() - 1) * SAMPLES_PER_INTERVAL);
        List<Double> values = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            double ratio = count == 1 ? 0.0 : (double) i / (count - 1);
            values.add(xRange.min + ratio * (xRange.max - xRange.min));
        }
        return values;
    }

    private static final class Range {
        final double min;
        final double max;

        Range(double min, double max) {
            this.min = min;
            this.max = max;
        }
    }

    private static final class StaticChartPanel extends JPanel {
        private final XYChart chart;

        StaticChartPanel(XYChart chart) {
            this.chart = chart;
            setPreferredSize(new Dimension(980, 680));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            chart.paint(g2, getWidth(), getHeight());
            g2.dispose();
        }
    }

    private static final class Placeholder extends JPanel {
        private final String message;

        Placeholder(String message) {
            this.message = message;
            setBackground(BACKGROUND);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(TEXT);
            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
            int width = g2.getFontMetrics().stringWidth(message);
            g2.drawString(message, Math.max(20, (getWidth() - width) / 2), Math.max(40, getHeight() / 2));
            g2.dispose();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(860, 620);
        }
    }
}
