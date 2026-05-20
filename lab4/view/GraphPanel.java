package view;

import model.AnalysisResult;
import model.ApproximationDataset;
import model.ApproximationModel;
import model.ApproximationResult;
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
    private static final int SAMPLES_PER_INTERVAL = 64;
    private static final Color BACKGROUND = new Color(0xF7, 0xF6, 0xF3);
    private static final Color TEXT = new Color(0x2A, 0x28, 0x26);
    private static final Color GRID = new Color(0xE5, 0xE2, 0xDC);
    private static final Color AXIS = new Color(0xA8, 0xA2, 0x98);
    private static final Color POINT = new Color(0x2A, 0x5A, 0x70);
    private static final Color[] SERIES_COLORS = {
            new Color(0xA8, 0x5A, 0x48),
            new Color(0x2F, 0x6F, 0x57),
            new Color(0x6A, 0x5A, 0xA8),
            new Color(0xB0, 0x7C, 0x22),
            new Color(0x3D, 0x7D, 0x90),
            new Color(0x8F, 0x4A, 0x6A)
    };

    public GraphPanel() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(860, 620));
        setBackground(BACKGROUND);
        showMessage("Введите 8-12 точек и нажмите \"Решить\"");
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

    public void showAnalysis(AnalysisResult analysis, Set<ApproximationModel> visibleModels) {
        replaceChart(buildChart(analysis, visibleModels));
    }

    public void showDataset(ApproximationDataset dataset) {
        replaceChart(buildDatasetChart(dataset));
    }

    public static BufferedImage renderAnalysisImage(AnalysisResult analysis, int width, int height) {
        XYChart chart = buildChart(analysis, null);
        return renderChart(chart, width, height);
    }

    public static BufferedImage renderDatasetImage(ApproximationDataset dataset, int width, int height) {
        XYChart chart = buildDatasetChart(dataset);
        return renderChart(chart, width, height);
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

    private static XYChart buildChart(AnalysisResult analysis, Set<ApproximationModel> visibleModels) {
        Range xRange = estimateXRange(analysis.dataset);
        List<Double> sampleXs = buildSampleXs(analysis.dataset, xRange);
        Range yRange = estimateYRange(analysis, sampleXs, visibleModels);

        XYChart chart = new XYChartBuilder()
                .width(980)
                .height(680)
                .title("Аппроксимация методом наименьших квадратов")
                .xAxisTitle("x")
                .yAxisTitle("y, phi(x)")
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
        styler.setXAxisMin(xRange.min);
        styler.setXAxisMax(xRange.max);
        styler.setYAxisMin(yRange.min);
        styler.setYAxisMax(yRange.max);

        addAxes(chart, xRange, yRange);
        addPoints(chart, analysis.dataset);

        for (ApproximationResult result : analysis.approximations) {
            if (!result.valid) {
                continue;
            }
            if (visibleModels != null && !visibleModels.contains(result.model)) {
                continue;
            }
            addApproximationSeries(
                    chart,
                    result,
                    sampleXs,
                    SERIES_COLORS[result.model.ordinal() % SERIES_COLORS.length],
                    result == analysis.best);
        }
        return chart;
    }

    private static XYChart buildDatasetChart(ApproximationDataset dataset) {
        Range xRange = estimateXRange(dataset);
        Range yRange = estimateYRange(dataset);
        XYChart chart = createChart("Исходные точки");

        XYStyler styler = chart.getStyler();
        styler.setXAxisMin(xRange.min);
        styler.setXAxisMax(xRange.max);
        styler.setYAxisMin(yRange.min);
        styler.setYAxisMax(yRange.max);

        addAxes(chart, xRange, yRange);
        addPoints(chart, dataset);
        return chart;
    }

    private static XYChart createChart(String title) {
        XYChart chart = new XYChartBuilder()
                .width(980)
                .height(680)
                .title(title)
                .xAxisTitle("x")
                .yAxisTitle("y, phi(x)")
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
        styleAxis(xAxis);
        if (xRange.min <= 0.0 && xRange.max >= 0.0) {
            XYSeries yAxis = chart.addSeries("_axis_y", new double[]{0.0, 0.0}, new double[]{yRange.min, yRange.max});
            styleAxis(yAxis);
        }
    }

    private static void styleAxis(XYSeries series) {
        series.setMarker(SeriesMarkers.NONE);
        series.setLineColor(AXIS);
        series.setLineStyle(new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 1f, new float[]{4f, 4f}, 0f));
        series.setShowInLegend(false);
    }

    private static void addPoints(XYChart chart, ApproximationDataset dataset) {
        XYSeries points = chart.addSeries("Исходные точки", dataset.x, dataset.y);
        points.setXYSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Scatter);
        points.setMarker(SeriesMarkers.CIRCLE);
        points.setMarkerColor(POINT);
        points.setLineColor(POINT);
        points.setLineWidth(0f);
    }

    private static void addApproximationSeries(
            XYChart chart,
            ApproximationResult result,
            List<Double> sampleXs,
            Color color,
            boolean best) {
        List<Double> xs = new ArrayList<>();
        List<Double> ys = new ArrayList<>();
        for (double x : sampleXs) {
            double y = result.evaluator.applyAsDouble(x);
            if (Double.isFinite(y)) {
                xs.add(x);
                ys.add(y);
            }
        }
        if (xs.size() < 2) {
            return;
        }
        String name = best ? result.model.title + " (лучшая)" : result.model.title;
        XYSeries series = chart.addSeries(name, toArray(xs), toArray(ys));
        series.setMarker(SeriesMarkers.NONE);
        series.setLineColor(color);
        series.setLineWidth(best ? 3.2f : 2.0f);
    }

    private static Range estimateXRange(ApproximationDataset dataset) {
        double min = dataset.minX();
        double max = dataset.maxX();
        double width = max - min;
        double padding = paddingFor(min, max);
        return new Range(min - padding, max + padding);
    }

    private static Range estimateYRange(AnalysisResult analysis, List<Double> sampleXs, Set<ApproximationModel> visibleModels) {
        double min = analysis.dataset.minY();
        double max = analysis.dataset.maxY();
        for (ApproximationResult result : analysis.approximations) {
            if (!result.valid) {
                continue;
            }
            if (visibleModels != null && !visibleModels.contains(result.model)) {
                continue;
            }
            for (double x : sampleXs) {
                double y = result.evaluator.applyAsDouble(x);
                if (Double.isFinite(y)) {
                    min = Math.min(min, y);
                    max = Math.max(max, y);
                }
            }
        }
        double padding = paddingFor(min, max);
        return new Range(min - padding, max + padding);
    }

    private static Range estimateYRange(ApproximationDataset dataset) {
        double min = dataset.minY();
        double max = dataset.maxY();
        double padding = paddingFor(min, max);
        return new Range(min - padding, max + padding);
    }

    private static List<Double> buildSampleXs(ApproximationDataset dataset, Range xRange) {
        List<Double> anchors = new ArrayList<>();
        anchors.add(xRange.min);
        for (double x : dataset.x) {
            if (Double.isFinite(x) && x >= xRange.min && x <= xRange.max) {
                anchors.add(x);
            }
        }
        anchors.add(xRange.max);
        Collections.sort(anchors);

        List<Double> uniqueAnchors = new ArrayList<>();
        for (double x : anchors) {
            if (uniqueAnchors.isEmpty() || Double.compare(x, uniqueAnchors.get(uniqueAnchors.size() - 1)) != 0) {
                uniqueAnchors.add(x);
            }
        }

        List<Double> samples = new ArrayList<>();
        for (int i = 0; i < uniqueAnchors.size() - 1; i++) {
            double left = uniqueAnchors.get(i);
            double right = uniqueAnchors.get(i + 1);
            addSegmentSamples(samples, left, right, SAMPLES_PER_INTERVAL, i == 0);
        }
        return samples;
    }

    private static void addSegmentSamples(List<Double> samples, double left, double right, int parts, boolean includeLeft) {
        int start = includeLeft ? 0 : 1;
        for (int i = start; i <= parts; i++) {
            samples.add(left + (right - left) * i / (double) parts);
        }
    }

    private static double paddingFor(double min, double max) {
        double width = max - min;
        if (width > 0.0) {
            return width * 0.12;
        }
        double scale = Math.max(Math.max(Math.abs(min), Math.abs(max)), 1.0);
        return scale * 1e-3;
    }

    private static double[] toArray(List<Double> values) {
        double[] result = new double[values.size()];
        for (int i = 0; i < values.size(); i++) {
            result[i] = values.get(i);
        }
        return result;
    }

    private static final class Range {
        final double min;
        final double max;

        Range(double min, double max) {
            this.min = min;
            this.max = max;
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
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(TEXT);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
            int width = g.getFontMetrics().stringWidth(message);
            g.drawString(message, Math.max(24, (getWidth() - width) / 2), getHeight() / 2);
            g.dispose();
        }
    }

    private static final class StaticChartPanel extends JPanel {
        private final XYChart chart;

        StaticChartPanel(XYChart chart) {
            this.chart = chart;
            setPreferredSize(new Dimension(860, 620));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            chart.paint(g, getWidth(), getHeight());
            g.dispose();
        }
    }
}
