package view;

import model.FunctionDef;
import org.knowm.xchart.*;
import org.knowm.xchart.style.Styler;
import org.knowm.xchart.style.XYStyler;
import org.knowm.xchart.style.markers.SeriesMarkers;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.math.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

public final class GraphPanel extends JPanel {
    private static final Color BACKGROUND = new Color(0xF7, 0xF6, 0xF3);
    private static final Color TEXT = new Color(0x2A, 0x28, 0x26);
    private static final Color GRID = new Color(0xE5, 0xE2, 0xDC);
    private static final Color AXIS = new Color(0xA8, 0xA2, 0x98);
    private static final Color RUST = new Color(0xA8, 0x5A, 0x48);
    private static final Color DEEP_SEA = new Color(0x2A, 0x5A, 0x70);
    private static final Color SUNFLOWER = new Color(0xD4, 0xA8, 0x28);
    private static final Color INTERVAL_BLUE = new Color(0x3B, 0x82, 0x9C);
    private static final Color SINGULARITY = new Color(0xB9, 0x1C, 0x1C);
    private static final Stroke AXIS_STROKE =
            new BasicStroke(1.1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 1f, new float[]{4f, 4f}, 0f);
    private static final int CHART_WIDTH = 860;
    private static final int CHART_HEIGHT = 620;
    private static final int FUNCTION_SAMPLES = 640;

    public GraphPanel() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(CHART_WIDTH, CHART_HEIGHT));
        setBackground(BACKGROUND);
        add(buildPlaceholder(), BorderLayout.CENTER);
    }

    public void showMessage(String message) {
        removeAll();
        add(buildPlaceholder(message), BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    public void showFunction(
            FunctionDef function,
            double plotMin,
            double plotMax,
            GraphOverlay overlay) {
        replaceChart(buildFunctionChart(function, plotMin, plotMax, overlay));
    }

    public static BufferedImage renderFunctionImage(
            FunctionDef function,
            double plotMin,
            double plotMax,
            GraphOverlay overlay,
            int width,
            int height) {
        XYChart chart = buildFunctionChart(function, plotMin, plotMax, overlay);
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(BACKGROUND);
        graphics.fillRect(0, 0, width, height);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        chart.paint(graphics, width, height);
        graphics.dispose();
        return image;
    }

    private Component buildPlaceholder() {
        return buildPlaceholder("Заполните параметры и нажмите \"Решить\"");
    }

    private Component buildPlaceholder(String message) {
        JLabel label = new JLabel("Заполните параметры и нажмите \"Решить\"", SwingConstants.CENTER);
        label.setText(message);
        label.setForeground(TEXT);
        label.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
        return label;
    }

    private void replaceChart(XYChart chart) {
        removeAll();
        StaticChartPanel chartPanel = new StaticChartPanel(chart);
        chartPanel.setBackground(BACKGROUND);
        add(chartPanel, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private static XYChart buildFunctionChart(
            FunctionDef function,
            double plotMin,
            double plotMax,
            GraphOverlay overlay) {
        XYChart chart = createChart();
        chart.setXAxisTitle("x");
        chart.setYAxisTitle("f(x)");

        XYStyler styler = chart.getStyler();
        styler.setXAxisMin(plotMin);
        styler.setXAxisMax(plotMax);

        Range yRange = estimateYRange(function, plotMin, plotMax);
        styler.setYAxisMin(yRange.min);
        styler.setYAxisMax(yRange.max);

        XYSeries xAxisSeries = chart.addSeries("_axis_x", new double[]{plotMin, plotMax}, new double[]{0.0, 0.0});
        styleAxisSeries(xAxisSeries);

        if (plotMin <= 0.0 && plotMax >= 0.0) {
            XYSeries yAxisSeries = chart.addSeries("_axis_y", new double[]{0.0, 0.0}, new double[]{yRange.min, yRange.max});
            styleAxisSeries(yAxisSeries);
        }

        addSampledSeries(chart, function.formula, RUST, plotMin, plotMax, function.f, true);

        GraphOverlay safeOverlay = overlay == null ? GraphOverlay.empty() : overlay;
        if (safeOverlay.hasSelectedInterval()) {
            double selectedLeft = Math.max(safeOverlay.selectedFrom, plotMin);
            double selectedRight = Math.min(safeOverlay.selectedTo, plotMax);
            if (selectedLeft < selectedRight) {
                addColoredFunctionSegment(
                        chart,
                        selectedLeft,
                        selectedRight,
                        function,
                        INTERVAL_BLUE,
                        "Выбранный интервал",
                        true,
                        1);
                addBoundaryPoint(chart, selectedLeft, function, INTERVAL_BLUE, "_selected_left");
                addBoundaryPoint(chart, selectedRight, function, INTERVAL_BLUE, "_selected_right");
            }
        }

        boolean effectiveLegendAvailable = true;
        int effectiveIndex = 1;
        for (GraphInterval interval : safeOverlay.effectiveIntervals) {
            double effectiveLeft = Math.max(interval.from, plotMin);
            double effectiveRight = Math.min(interval.to, plotMax);
            if (effectiveLeft >= effectiveRight) {
                continue;
            }
            effectiveIndex = addColoredFunctionSegment(
                    chart,
                    effectiveLeft,
                    effectiveRight,
                    function,
                    SUNFLOWER,
                    "Вычисляемый участок",
                    effectiveLegendAvailable,
                    effectiveIndex);
            effectiveLegendAvailable = false;
            addBoundaryPoint(chart, effectiveLeft, function, SUNFLOWER, "_effective_left_" + effectiveIndex);
            addBoundaryPoint(chart, effectiveRight, function, SUNFLOWER, "_effective_right_" + effectiveIndex);
        }

        boolean singularityLegendAvailable = true;
        int singularityIndex = 1;
        for (double point : safeOverlay.singularityPoints) {
            if (point < plotMin || point > plotMax) {
                continue;
            }
            singularityIndex = addSingularityMarker(chart, point, yRange, singularityLegendAvailable, singularityIndex);
            singularityLegendAvailable = false;
        }

        return chart;
    }

    private static int addColoredFunctionSegment(
            XYChart chart,
            double from,
            double to,
            FunctionDef function,
            Color color,
            String legendLabel,
            boolean showInLegend,
            int segmentIndex) {
        List<Double> xs = new ArrayList<>();
        List<Double> ys = new ArrayList<>();
        boolean legendStillAvailable = showInLegend;
        double previousY = 0.0;
        boolean hasPrevious = false;
        Range yRange = new Range(chart.getStyler().getYAxisMin(), chart.getStyler().getYAxisMax());
        double jumpLimit = Math.max((yRange.max - yRange.min) * 0.45, 0.3);
        for (int i = 0; i <= FUNCTION_SAMPLES / 2; i++) {
            double x = from + (to - from) * i / (double) (FUNCTION_SAMPLES / 2);
            double y = safeApply(function.f, x);
            boolean valid = Double.isFinite(y) && isWithinVisibleRange(y, yRange);
            if (valid && hasPrevious && Math.abs(y - previousY) > jumpLimit) {
                valid = false;
            }
            if (!valid) {
                segmentIndex = flushHighlightSegment(chart, xs, ys, legendStillAvailable, segmentIndex, color, legendLabel);
                legendStillAvailable = false;
                hasPrevious = false;
                continue;
            }
            xs.add(x);
            ys.add(y);
            previousY = y;
            hasPrevious = true;
        }
        return flushHighlightSegment(chart, xs, ys, legendStillAvailable, segmentIndex, color, legendLabel);
    }

    private static int flushHighlightSegment(
            XYChart chart,
            List<Double> xs,
            List<Double> ys,
            boolean showInLegend,
            int segmentIndex,
            Color color,
            String legendLabel) {
        if (xs.size() < 2) {
            xs.clear();
            ys.clear();
            return segmentIndex;
        }

        String seriesName = showInLegend ? legendLabel : "_" + legendLabel + "_" + segmentIndex;
        XYSeries highlight = chart.addSeries(seriesName, toArray(xs), toArray(ys));
        highlight.setMarker(SeriesMarkers.NONE);
        highlight.setLineColor(color);
        highlight.setLineWidth(3.1f);
        highlight.setShowInLegend(showInLegend);
        xs.clear();
        ys.clear();
        return segmentIndex + 1;
    }

    private static void addBoundaryPoint(
            XYChart chart,
            double x,
            FunctionDef function,
            Color color,
            String name) {
        double y = safeApply(function.f, x);
        if (!Double.isFinite(y)) {
            return;
        }
        Range yRange = new Range(chart.getStyler().getYAxisMin(), chart.getStyler().getYAxisMax());
        if (!isWithinVisibleRange(y, yRange)) {
            return;
        }

        XYSeries point = chart.addSeries(name + "_" + x, new double[]{x}, new double[]{y});
        point.setXYSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Scatter);
        point.setMarker(SeriesMarkers.CIRCLE);
        point.setMarkerColor(color);
        point.setLineColor(color);
        point.setLineWidth(0f);
        point.setShowInLegend(false);
    }

    private static int addSingularityMarker(
            XYChart chart,
            double x,
            Range yRange,
            boolean showInLegend,
            int markerIndex) {
        String name = showInLegend ? "Точка разрыва" : "_singularity_" + markerIndex;
        XYSeries series = chart.addSeries(name, new double[]{x, x}, new double[]{yRange.min, yRange.max});
        series.setMarker(SeriesMarkers.NONE);
        series.setLineColor(SINGULARITY);
        series.setLineStyle((BasicStroke) AXIS_STROKE);
        series.setLineWidth(1.4f);
        series.setShowInLegend(showInLegend);
        return markerIndex + 1;
    }

    private static void addSampledSeries(
            XYChart chart,
            String name,
            Color color,
            double xMin,
            double xMax,
            DoubleUnaryOperator function,
            boolean showInLegend) {
        List<Double> xs = new ArrayList<>();
        List<Double> ys = new ArrayList<>();
        boolean legendStillAvailable = showInLegend;
        int segmentIndex = 1;
        double previousY = 0.0;
        boolean hasPrevious = false;

        Range yRange = chart.getStyler().getYAxisMin() == null || chart.getStyler().getYAxisMax() == null
                ? new Range(-1.0, 1.0)
                : new Range(chart.getStyler().getYAxisMin(), chart.getStyler().getYAxisMax());
        double jumpLimit = Math.max((yRange.max - yRange.min) * 0.45, 0.3);

        for (int i = 0; i <= FUNCTION_SAMPLES; i++) {
            double x = xMin + (xMax - xMin) * i / (double) FUNCTION_SAMPLES;
            double y = safeApply(function, x);
            boolean valid = Double.isFinite(y) && isWithinVisibleRange(y, yRange);
            if (valid && hasPrevious && Math.abs(y - previousY) > jumpLimit) {
                valid = false;
            }

            if (!valid) {
                int nextSegmentIndex = flushSegment(chart, name, color, xs, ys, legendStillAvailable, segmentIndex);
                if (nextSegmentIndex != segmentIndex) {
                    legendStillAvailable = false;
                }
                segmentIndex = nextSegmentIndex;
                hasPrevious = false;
                continue;
            }

            xs.add(x);
            ys.add(y);
            previousY = y;
            hasPrevious = true;
        }

        flushSegment(chart, name, color, xs, ys, legendStillAvailable, segmentIndex);
    }

    private static int flushSegment(
            XYChart chart,
            String name,
            Color color,
            List<Double> xs,
            List<Double> ys,
            boolean showInLegend,
            int segmentIndex) {
        if (xs.size() < 2) {
            xs.clear();
            ys.clear();
            return segmentIndex;
        }

        String seriesName = showInLegend ? name : name + "#" + segmentIndex;
        XYSeries series = chart.addSeries(seriesName, toArray(xs), toArray(ys));
        series.setMarker(SeriesMarkers.NONE);
        series.setLineColor(color);
        series.setLineWidth(2.4f);
        series.setShowInLegend(showInLegend);
        xs.clear();
        ys.clear();
        return segmentIndex + 1;
    }

    private static Range estimateYRange(FunctionDef function, double xMin, double xMax) {
        List<Double> finiteValues = new ArrayList<>();
        for (int i = 0; i <= FUNCTION_SAMPLES; i++) {
            double x = xMin + (xMax - xMin) * i / (double) FUNCTION_SAMPLES;
            double value = safeApply(function.f, x);
            if (!Double.isFinite(value)) continue;
            finiteValues.add(value);
        }

        double min;
        double max;
        if (finiteValues.isEmpty()) {
            min = -1.0;
            max = 1.0;
        } else {
            finiteValues.sort(Double::compare);
            if (finiteValues.size() >= 24) {
                int trim = Math.max(1, finiteValues.size() / 50);
                min = finiteValues.get(trim);
                max = finiteValues.get(finiteValues.size() - 1 - trim);
            } else {
                min = finiteValues.get(0);
                max = finiteValues.get(finiteValues.size() - 1);
            }
        }
        min = Math.min(min, 0.0);
        max = Math.max(max, 0.0);
        double span = max - min;
        if (span < 1e-9) span = 1.0;
        double padding = span * 0.12;
        return new Range(min - padding, max + padding);
    }

    private static XYChart createChart() {
        XYChart chart = new XYChartBuilder()
                .width(CHART_WIDTH)
                .height(CHART_HEIGHT)
                .build();

        XYStyler styler = chart.getStyler();
        styler.setChartBackgroundColor(BACKGROUND);
        styler.setPlotBackgroundColor(BACKGROUND);
        styler.setPlotBorderVisible(false);
        styler.setChartTitleVisible(false);
        styler.setChartFontColor(TEXT);
        styler.setAxisTickLabelsColor(TEXT);
        styler.setAxisTickMarksColor(AXIS);
        styler.setXAxisTickLabelsColor(TEXT);
        styler.setYAxisTickLabelsColor(TEXT);
        styler.setXAxisTickMarksColor(AXIS);
        styler.setYAxisTickMarksColor(AXIS);
        styler.setPlotGridLinesVisible(true);
        styler.setPlotGridLinesColor(GRID);
        styler.setPlotGridLinesStroke(new BasicStroke(1f));
        styler.setLegendVisible(true);
        styler.setLegendPosition(Styler.LegendPosition.InsideNE);
        styler.setLegendBackgroundColor(new Color(0xFC, 0xFB, 0xF8));
        styler.setLegendBorderColor(GRID);
        styler.setXAxisDecimalPattern("0.######");
        styler.setYAxisDecimalPattern("0.######");
        styler.setToolTipsEnabled(false);
        styler.setCursorEnabled(false);
        styler.setZoomEnabled(false);
        styler.setZoomResetByButton(false);
        styler.setZoomResetByDoubleClick(false);
        styler.setChartPadding(12);
        styler.setPlotMargin(10);
        styler.setPlotContentSize(0.96);
        styler.setMarkerSize(8);
        styler.setAxisTitleFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        styler.setAxisTickLabelsFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        styler.setLegendFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));

        chart.setCustomXAxisTickLabelsFormatter(GraphPanel::formatAxisValue);
        chart.setCustomYAxisTickLabelsFormatter(GraphPanel::formatAxisValue);
        return chart;
    }

    private static void styleAxisSeries(XYSeries series) {
        series.setMarker(SeriesMarkers.NONE);
        series.setLineColor(AXIS);
        series.setLineStyle((BasicStroke) AXIS_STROKE);
        series.setLineWidth(1.1f);
        series.setShowInLegend(false);
    }

    private static double[] toArray(List<Double> values) {
        double[] result = new double[values.size()];
        for (int i = 0; i < values.size(); i++) {
            result[i] = values.get(i);
        }
        return result;
    }

    private static boolean isWithinVisibleRange(double y, Range yRange) {
        double span = yRange.max - yRange.min;
        double margin = Math.max(span * 0.08, 0.5);
        return y >= yRange.min - margin && y <= yRange.max + margin;
    }

    private static double safeApply(DoubleUnaryOperator function, double x) {
        try {
            return function.applyAsDouble(x);
        } catch (RuntimeException e) {
            return Double.NaN;
        }
    }

    private static String formatAxisValue(double value) {
        if (Math.abs(value) < 1e-10) return "0";
        BigDecimal decimal = BigDecimal.valueOf(value)
                .round(new MathContext(6, RoundingMode.HALF_UP))
                .stripTrailingZeros();
        return decimal.toPlainString();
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
            setOpaque(true);
            setPreferredSize(new Dimension(CHART_WIDTH, CHART_HEIGHT));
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
