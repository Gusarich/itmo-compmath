import org.knowm.xchart.*;
import org.knowm.xchart.style.Styler;
import org.knowm.xchart.style.XYStyler;
import org.knowm.xchart.style.markers.SeriesMarkers;

import javax.swing.*;
import java.awt.*;
import java.math.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

final class GraphPanel extends JPanel {
    private static final Color BACKGROUND = new Color(0xF7, 0xF6, 0xF3);
    private static final Color TEXT = new Color(0x2A, 0x28, 0x26);
    private static final Color GRID = new Color(0xE5, 0xE2, 0xDC);
    private static final Color AXIS = new Color(0xA8, 0xA2, 0x98);
    private static final Color RUST = new Color(0xA8, 0x5A, 0x48);
    private static final Color DEEP_SEA = new Color(0x2A, 0x5A, 0x70);
    private static final Color SUNFLOWER = new Color(0xD4, 0xA8, 0x28);
    private static final Stroke AXIS_STROKE =
            new BasicStroke(1.1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 1f, new float[]{4f, 4f}, 0f);
    private static final int CHART_WIDTH = 860;
    private static final int CHART_HEIGHT = 620;
    private static final int EQUATION_SAMPLES = 480;
    private static final int SYSTEM_SAMPLES = 720;

    GraphPanel() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(CHART_WIDTH, CHART_HEIGHT));
        setBackground(BACKGROUND);
        add(buildPlaceholder(), BorderLayout.CENTER);
    }

    void showEquation(EquationDef equation, double xMin, double xMax, Double root) {
        replaceChart(buildEquationChart(equation, xMin, xMax, root));
    }

    void showSystem(SystemDef system, Double x, Double y) {
        replaceChart(buildSystemChart(system, x, y));
    }

    private Component buildPlaceholder() {
        JLabel label = new JLabel("Заполните параметры и нажмите \"Решить\"", SwingConstants.CENTER);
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

    private XYChart buildEquationChart(EquationDef equation, double xMin, double xMax, Double root) {
        XYChart chart = createChart(false);
        chart.setXAxisTitle("x");
        chart.setYAxisTitle("f(x)");

        double[] xData = sampleX(xMin, xMax, EQUATION_SAMPLES);
        double[] yData = sampleY(equation.f, xData);
        Range yRange = paddedRange(yData, 0.0);

        XYStyler styler = chart.getStyler();
        styler.setXAxisMin(xMin);
        styler.setXAxisMax(xMax);
        styler.setYAxisMin(yRange.min);
        styler.setYAxisMax(yRange.max);

        XYSeries axisSeries = chart.addSeries("_axis_x", new double[]{xMin, xMax}, new double[]{0.0, 0.0});
        styleAxisSeries(axisSeries);

        XYSeries functionSeries = chart.addSeries("f(x)", xData, yData);
        styleLineSeries(functionSeries, RUST, true);

        if (root != null) {
            XYSeries rootSeries = chart.addSeries("Корень", new double[]{root}, new double[]{0.0});
            rootSeries.setXYSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Scatter);
            rootSeries.setMarker(SeriesMarkers.CIRCLE);
            rootSeries.setMarkerColor(SUNFLOWER);
            rootSeries.setLineColor(SUNFLOWER);
            rootSeries.setLineWidth(0f);
            rootSeries.setShowInLegend(false);
        }

        return chart;
    }

    private XYChart buildSystemChart(SystemDef system, Double solutionX, Double solutionY) {
        XYChart chart = createChart(true);
        chart.setXAxisTitle("x");
        chart.setYAxisTitle("y");

        XYStyler styler = chart.getStyler();
        styler.setXAxisMin(system.xMin);
        styler.setXAxisMax(system.xMax);
        styler.setYAxisMin(system.yMin);
        styler.setYAxisMax(system.yMax);

        XYSeries xAxisSeries = chart.addSeries("_axis_x", new double[]{system.xMin, system.xMax}, new double[]{0.0, 0.0});
        styleAxisSeries(xAxisSeries);

        XYSeries yAxisSeries = chart.addSeries("_axis_y", new double[]{0.0, 0.0}, new double[]{system.yMin, system.yMax});
        styleAxisSeries(yAxisSeries);

        addSystemSeries(chart, system);

        if (solutionX != null && solutionY != null) {
            XYSeries solutionSeries = chart.addSeries("Решение", new double[]{solutionX}, new double[]{solutionY});
            solutionSeries.setXYSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Scatter);
            solutionSeries.setMarker(SeriesMarkers.CIRCLE);
            solutionSeries.setMarkerColor(SUNFLOWER);
            solutionSeries.setLineColor(SUNFLOWER);
            solutionSeries.setLineWidth(0f);
            solutionSeries.setShowInLegend(true);
        }

        return chart;
    }

    private XYChart createChart(boolean legendVisible) {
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
        styler.setLegendVisible(legendVisible);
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

    private void addSystemSeries(XYChart chart, SystemDef system) {
        switch (system.id) {
            case 1:
                addSampledSeries(
                        chart,
                        system.eq1,
                        RUST,
                        true,
                        system.xMin,
                        system.xMax,
                        x -> Math.sin(x + 0.5) - 1.0,
                        system.yMin,
                        system.yMax);
                addSampledSeries(
                        chart,
                        system.eq2,
                        DEEP_SEA,
                        true,
                        Math.max(system.xMin, -1.0),
                        Math.min(system.xMax, 1.0),
                        x -> 2.0 - Math.acos(-x),
                        system.yMin,
                        system.yMax);
                return;
            case 2:
                addSampledSeries(
                        chart,
                        system.eq1,
                        RUST,
                        true,
                        Math.max(system.xMin, -2.0),
                        Math.min(system.xMax, 2.0),
                        x -> Math.sqrt(4.0 - x * x),
                        system.yMin,
                        system.yMax);
                addSampledSeries(
                        chart,
                        system.eq1,
                        RUST,
                        false,
                        Math.max(system.xMin, -2.0),
                        Math.min(system.xMax, 2.0),
                        x -> -Math.sqrt(4.0 - x * x),
                        system.yMin,
                        system.yMax);
                addSampledSeries(
                        chart,
                        system.eq2,
                        DEEP_SEA,
                        true,
                        system.xMin,
                        system.xMax,
                        x -> 3.0 * x * x,
                        system.yMin,
                        system.yMax);
                return;
            case 3:
                double trigMin = Math.max(system.xMin, -1.0 / 1.4);
                double trigMax = Math.min(system.xMax, 1.0 / 1.4);
                addSampledSeries(
                        chart,
                        system.eq1,
                        RUST,
                        true,
                        trigMin,
                        trigMax,
                        x -> Math.asin(1.4 * x) - x,
                        system.yMin,
                        system.yMax);
                addSampledSeries(
                        chart,
                        system.eq1,
                        RUST,
                        false,
                        trigMin,
                        trigMax,
                        x -> -Math.PI - Math.asin(1.4 * x) - x,
                        system.yMin,
                        system.yMax);
                addSampledSeries(
                        chart,
                        system.eq2,
                        DEEP_SEA,
                        true,
                        Math.max(system.xMin, -1.0),
                        Math.min(system.xMax, 1.0),
                        x -> Math.sqrt(1.0 - x * x),
                        system.yMin,
                        system.yMax);
                addSampledSeries(
                        chart,
                        system.eq2,
                        DEEP_SEA,
                        false,
                        Math.max(system.xMin, -1.0),
                        Math.min(system.xMax, 1.0),
                        x -> -Math.sqrt(1.0 - x * x),
                        system.yMin,
                        system.yMax);
                return;
            default:
                throw new IllegalArgumentException("Для системы " + system.id + " не задана конфигурация графика");
        }
    }

    private void addSampledSeries(
            XYChart chart,
            String name,
            Color color,
            boolean showInLegend,
            double xMin,
            double xMax,
            DoubleUnaryOperator function,
            double yMin,
            double yMax) {
        if (xMin >= xMax) return;

        List<Double> xs = new ArrayList<>();
        List<Double> ys = new ArrayList<>();
        boolean legendStillAvailable = showInLegend;
        int segmentIndex = 1;
        double jumpLimit = Math.max((yMax - yMin) * 0.45, 0.25);
        double previousY = 0.0;
        boolean hasPrevious = false;

        for (int i = 0; i <= SYSTEM_SAMPLES; i++) {
            double x = xMin + (xMax - xMin) * i / (double) SYSTEM_SAMPLES;
            double y = function.applyAsDouble(x);
            boolean valid = Double.isFinite(y) && y >= yMin && y <= yMax;
            if (valid && hasPrevious && Math.abs(y - previousY) > jumpLimit) {
                valid = false;
            }

            if (!valid) {
                segmentIndex = flushSegment(chart, name, color, xs, ys, legendStillAvailable, segmentIndex);
                if (!xs.isEmpty()) {
                    legendStillAvailable = false;
                    xs.clear();
                    ys.clear();
                }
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

    private int flushSegment(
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
        styleLineSeries(series, color, showInLegend);
        xs.clear();
        ys.clear();
        return segmentIndex + 1;
    }

    private static void styleAxisSeries(XYSeries series) {
        series.setMarker(SeriesMarkers.NONE);
        series.setLineColor(AXIS);
        series.setLineStyle((BasicStroke) AXIS_STROKE);
        series.setLineWidth(1.1f);
        series.setShowInLegend(false);
    }

    private static void styleLineSeries(XYSeries series, Color color, boolean showInLegend) {
        series.setMarker(SeriesMarkers.NONE);
        series.setLineColor(color);
        series.setLineWidth(2.4f);
        series.setShowInLegend(showInLegend);
    }

    private static double[] sampleX(double xMin, double xMax, int count) {
        double[] values = new double[count + 1];
        for (int i = 0; i <= count; i++) {
            values[i] = xMin + (xMax - xMin) * i / (double) count;
        }
        return values;
    }

    private static double[] sampleY(DoubleUnaryOperator function, double[] xData) {
        double[] values = new double[xData.length];
        for (int i = 0; i < xData.length; i++) {
            values[i] = function.applyAsDouble(xData[i]);
        }
        return values;
    }

    private static Range paddedRange(double[] values, double anchor) {
        double min = anchor;
        double max = anchor;
        for (double value : values) {
            if (!Double.isFinite(value)) continue;
            min = Math.min(min, value);
            max = Math.max(max, value);
        }

        double span = max - min;
        if (span < 1e-9) span = 1.0;
        double padding = span * 0.12;
        return new Range(min - padding, max + padding);
    }

    private static double[] toArray(List<Double> values) {
        double[] result = new double[values.size()];
        for (int i = 0; i < values.size(); i++) {
            result[i] = values.get(i);
        }
        return result;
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
