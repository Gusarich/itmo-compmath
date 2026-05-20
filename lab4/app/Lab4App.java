package app;

import io.DataIO;
import io.InputUtils;
import io.ReportFormatter;
import model.AnalysisResult;
import model.ApproximationModel;
import model.ApproximationDataset;
import model.ApproximationResult;
import model.DataPoint;
import solver.LeastSquares;
import view.GraphPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class Lab4App {
    private static final Color APP_BG = new Color(0xF3, 0xF1, 0xEC);
    private static final Color CARD_BG = new Color(0xFB, 0xFA, 0xF7);
    private static final Color BORDER = new Color(0xDC, 0xD8, 0xD1);
    private static final Color TEXT = new Color(0x2A, 0x28, 0x26);
    private static final Color MUTED = new Color(0x6E, 0x69, 0x62);
    private static final Color ROW_ALT = new Color(0xF5, 0xF3, 0xEF);
    private static final Color BEST_ROW = new Color(0xE7, 0xF2, 0xEA);
    private static final Color INVALID_ROW = new Color(0xF1, 0xEF, 0xEA);
    private static final Color SELECTION_BG = new Color(0xD9, 0xE8, 0xEE);
    private static final Color SUCCESS_COLOR = new Color(21, 128, 61);
    private static final Color WARNING_COLOR = new Color(180, 83, 9);
    private static final Color ERROR_COLOR = new Color(185, 28, 28);

    public static void run() {
        SwingUtilities.invokeLater(() -> new Lab4App().show());
    }

    private final JFrame frame;

    private Lab4App() {
        frame = new JFrame("ЛР4. Аппроксимация методом наименьших квадратов");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setContentPane(new ApproximationTab());
        frame.setSize(1440, 980);
        frame.setMinimumSize(new Dimension(1180, 820));
        frame.setLocationRelativeTo(null);
    }

    private void show() {
        Rectangle bounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        frame.setBounds(bounds);
        frame.setVisible(true);
    }

    private static JTextArea createTextArea(int rows) {
        JTextArea area = new WrappingTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setRows(rows);
        area.setColumns(38);
        area.setOpaque(false);
        area.setBorder(null);
        area.setForeground(MUTED);
        area.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        return area;
    }

    private static JTextArea createStatusArea() {
        JTextArea area = createTextArea(3);
        area.setText(" ");
        area.setFocusable(false);
        return area;
    }

    private static JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        button.setMargin(new Insets(9, 14, 9, 14));
        return button;
    }

    private static void makeActionButtonCompact(JButton button) {
        button.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        button.setMargin(new Insets(6, 10, 6, 10));
        button.setPreferredSize(new Dimension(190, 34));
    }

    private static JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout(0, 12));
        sidebar.setOpaque(true);
        sidebar.setBackground(APP_BG);
        sidebar.setBorder(new EmptyBorder(4, 4, 4, 4));
        return sidebar;
    }

    private static JScrollPane createScroll(Component component, Dimension preferredSize) {
        JScrollPane scroll = new JScrollPane(component);
        scroll.setBorder(new LineBorder(BORDER));
        scroll.getViewport().setBackground(CARD_BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);
        if (preferredSize != null) {
            scroll.setPreferredSize(preferredSize);
        }
        return scroll;
    }

    private static void configureDataTable(JTable table) {
        table.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        table.getTableHeader().setForeground(MUTED);
        table.getTableHeader().setBackground(new Color(0xEF, 0xEC, 0xE6));
        table.getTableHeader().setReorderingAllowed(false);
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(SELECTION_BG);
        table.setSelectionForeground(TEXT);
        table.setDefaultRenderer(Object.class, new LabTableCellRenderer());
    }

    private static String formatTableNumber(double value) {
        if (!Double.isFinite(value)) {
            return "н/д";
        }
        String text = String.format(Locale.US, "%.6f", value);
        return text.replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    private static String formatSummaryNumber(double value) {
        if (!Double.isFinite(value)) {
            return "н/д";
        }
        String text = String.format(Locale.US, "%.3f", value);
        return text.replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    private static final class WrappingTextArea extends JTextArea {
        @Override
        public Dimension getPreferredSize() {
            Component parent = getParent();
            if (parent != null) {
                int width = Math.max(180, parent.getWidth());
                if (width > 0 && width != getWidth()) {
                    setSize(width, Short.MAX_VALUE);
                }
            }
            return super.getPreferredSize();
        }

        @Override
        public Dimension getMinimumSize() {
            return getPreferredSize();
        }
    }

    private static final class ApproximationTab extends JPanel {
        private final PointTableModel pointTableModel = new PointTableModel();
        private final JTable pointTable = new JTable(pointTableModel);
        private final SummaryTableModel summaryTableModel = new SummaryTableModel();
        private final JTable summaryTable = new JTable(summaryTableModel);
        private final DetailTableModel detailTableModel = new DetailTableModel();
        private final JTable detailTable = new JTable(detailTableModel);
        private final JLabel pointCountLabel = new JLabel();
        private final JTextArea selectedResultArea = createTextArea(6);
        private final JLabel detailTitle = new JLabel("Значения в узлах появятся после расчета.");
        private final JTextArea statusLabel = createStatusArea();
        private final GraphPanel graphPanel = new GraphPanel();
        private final Map<ApproximationModel, JCheckBox> graphCheckBoxes = new EnumMap<>(ApproximationModel.class);
        private final JTabbedPane sidebarTabs = new JTabbedPane();
        private AnalysisResult currentAnalysis;
        private boolean updatingTable;
        private boolean updatingGraphControls;

        ApproximationTab() {
            setLayout(new BorderLayout(12, 12));
            setBackground(APP_BG);
            setBorder(new EmptyBorder(12, 12, 12, 12));
            configureTables();
            configureGraphControls();

            JButton sampleButton = createButton("Загрузить пример");
            JButton clearButton = createButton("Очистить таблицу");
            JButton addPointButton = createButton("+ точка");
            JButton removePointButton = createButton("Удалить");
            JButton loadButton = createButton("Загрузить input.txt");
            JButton solveButton = createButton("Решить");
            JButton saveButton = createButton("Сохранить result.txt");
            for (JButton button : new JButton[]{
                    sampleButton,
                    clearButton,
                    addPointButton,
                    removePointButton,
                    loadButton,
                    solveButton,
                    saveButton}) {
                makeActionButtonCompact(button);
            }

            sampleButton.addActionListener(e -> loadSample());
            clearButton.addActionListener(e -> clearTable());
            addPointButton.addActionListener(e -> addPointRow());
            removePointButton.addActionListener(e -> removeSelectedPointRow());
            loadButton.addActionListener(e -> loadFile());
            solveButton.addActionListener(e -> solveTask());
            saveButton.addActionListener(e -> saveResult());

            JPanel sidebar = buildSidebar(
                    sampleButton,
                    clearButton,
                    addPointButton,
                    removePointButton,
                    loadButton,
                    solveButton,
                    saveButton);

            graphPanel.setBorder(new CompoundBorder(
                    new LineBorder(BORDER, 1, true),
                    new EmptyBorder(10, 10, 10, 10)));

            JPanel content = new JPanel(new BorderLayout(12, 0));
            content.setOpaque(false);
            content.add(sidebar, BorderLayout.WEST);
            content.add(graphPanel, BorderLayout.CENTER);
            add(content, BorderLayout.CENTER);

            loadSample();
            setStatus("Пример загружен. Можно заменить точки вручную, загрузить файл или сразу решить задачу.", MUTED);
        }

        private JPanel buildSidebar(
                JButton sampleButton,
                JButton clearButton,
                JButton addPointButton,
                JButton removePointButton,
                JButton loadButton,
                JButton solveButton,
                JButton saveButton) {
            JPanel sidebar = createSidebar();
            sidebar.setPreferredSize(new Dimension(620, 0));
            sidebar.add(buildCommandPanel(loadButton, solveButton, saveButton), BorderLayout.NORTH);

            sidebarTabs.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
            sidebarTabs.addTab("Данные", buildDataBody(sampleButton, addPointButton, removePointButton, clearButton));
            sidebarTabs.addTab("Результаты", buildResultsBody());
            sidebar.add(sidebarTabs, BorderLayout.CENTER);
            return sidebar;
        }

        private JPanel buildCommandPanel(JButton loadButton, JButton solveButton, JButton saveButton) {
            JPanel panel = new JPanel(new BorderLayout(0, 10));
            panel.setOpaque(true);
            panel.setBackground(CARD_BG);
            panel.setBorder(new CompoundBorder(
                    new LineBorder(BORDER, 1, true),
                    new EmptyBorder(12, 12, 12, 12)));

            JLabel title = new JLabel("ЛР4. Аппроксимация");
            title.setForeground(TEXT);
            title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
            panel.add(title, BorderLayout.NORTH);

            JPanel actions = new JPanel(new GridBagLayout());
            actions.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridy = 0;
            gbc.insets = new Insets(0, 0, 0, 8);
            gbc.anchor = GridBagConstraints.WEST;
            addToolbarButton(actions, gbc, 0, loadButton, 180);
            addToolbarButton(actions, gbc, 1, solveButton, 105);
            addToolbarButton(actions, gbc, 2, saveButton, 190);
            gbc.gridx = 3;
            gbc.weightx = 1.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            actions.add(Box.createHorizontalGlue(), gbc);

            JPanel center = new JPanel(new BorderLayout(0, 8));
            center.setOpaque(false);
            center.add(actions, BorderLayout.NORTH);
            statusLabel.setBorder(new EmptyBorder(2, 0, 0, 0));
            center.add(statusLabel, BorderLayout.CENTER);
            panel.add(center, BorderLayout.CENTER);
            return panel;
        }

        private static void addToolbarButton(
                JPanel panel,
                GridBagConstraints gbc,
                int column,
                JButton button,
                int width) {
            button.setPreferredSize(new Dimension(width, 34));
            button.setMinimumSize(new Dimension(width, 34));
            gbc.gridx = column;
            gbc.weightx = 0.0;
            gbc.fill = GridBagConstraints.NONE;
            panel.add(button, gbc);
        }

        private void configureTables() {
            configureDataTable(pointTable);
            pointTable.setRowHeight(26);
            pointTable.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
            pointTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            TableColumnModel pointColumns = pointTable.getColumnModel();
            pointColumns.getColumn(0).setPreferredWidth(200);
            pointColumns.getColumn(1).setPreferredWidth(200);
            pointTableModel.addTableModelListener(e -> handlePointTableChanged());
            pointCountLabel.setForeground(MUTED);
            pointCountLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));

            configureDataTable(summaryTable);
            summaryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            summaryTable.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
            int[] widths = {160, 80, 70, 70, 56, 88};
            for (int i = 0; i < widths.length; i++) {
                summaryTable.getColumnModel().getColumn(i).setMinWidth(widths[i]);
                summaryTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            }
            summaryTable.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    updateSelectedResultDetails();
                }
            });

            selectedResultArea.setText("Выберите модель после расчета.");
            selectedResultArea.setForeground(TEXT);
            selectedResultArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));

            configureDataTable(detailTable);
            detailTable.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            detailTable.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
            int[] detailWidths = {36, 76, 76, 108, 108, 100};
            for (int i = 0; i < detailWidths.length; i++) {
                detailTable.getColumnModel().getColumn(i).setMinWidth(detailWidths[i]);
                detailTable.getColumnModel().getColumn(i).setPreferredWidth(detailWidths[i]);
            }
        }

        private void configureGraphControls() {
            for (ApproximationModel model : ApproximationModel.values()) {
                JCheckBox checkBox = new JCheckBox(model.title);
                checkBox.setOpaque(false);
                checkBox.setForeground(TEXT);
                checkBox.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
                checkBox.setEnabled(false);
                checkBox.addActionListener(e -> {
                    if (!updatingGraphControls) {
                        refreshAnalysisGraph();
                    }
                });
                graphCheckBoxes.put(model, checkBox);
            }
        }

        private JPanel buildDataBody(
                JButton sampleButton,
                JButton addPointButton,
                JButton removePointButton,
                JButton clearButton) {
            JPanel body = new JPanel(new BorderLayout(0, 8));
            body.setOpaque(true);
            body.setBackground(CARD_BG);
            body.setBorder(new EmptyBorder(12, 12, 12, 12));
            body.add(pointCountLabel, BorderLayout.NORTH);
            body.add(createScroll(pointTable, null), BorderLayout.CENTER);

            JPanel buttons = new JPanel(new GridBagLayout());
            buttons.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridy = 0;
            gbc.insets = new Insets(0, 0, 0, 8);
            addToolbarButton(buttons, gbc, 0, sampleButton, 155);
            addToolbarButton(buttons, gbc, 1, addPointButton, 105);
            addToolbarButton(buttons, gbc, 2, removePointButton, 110);
            addToolbarButton(buttons, gbc, 3, clearButton, 150);
            gbc.gridx = 4;
            gbc.weightx = 1.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            buttons.add(Box.createHorizontalGlue(), gbc);
            buttons.setBorder(new EmptyBorder(6, 0, 0, 0));
            body.add(buttons, BorderLayout.SOUTH);
            return body;
        }

        private JPanel buildResultsBody() {
            JPanel body = new JPanel(new BorderLayout(0, 8));
            body.setOpaque(true);
            body.setBackground(CARD_BG);
            body.setBorder(new EmptyBorder(12, 12, 12, 12));

            JPanel topPanel = new JPanel(new BorderLayout(0, 8));
            topPanel.setOpaque(false);
            JScrollPane summaryScroll = createScroll(summaryTable, new Dimension(560, 198));
            summaryScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            topPanel.add(summaryScroll, BorderLayout.NORTH);
            topPanel.add(buildGraphControlsPanel(), BorderLayout.CENTER);
            body.add(topPanel, BorderLayout.NORTH);

            JPanel selectedPanel = new JPanel(new BorderLayout(0, 8));
            selectedPanel.setOpaque(false);
            JScrollPane selectedInfoScroll = createScroll(selectedResultArea, new Dimension(560, 132));
            selectedInfoScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            selectedPanel.add(selectedInfoScroll, BorderLayout.NORTH);

            JPanel detailsPanel = new JPanel(new BorderLayout(0, 6));
            detailsPanel.setOpaque(false);
            detailTitle.setForeground(MUTED);
            detailTitle.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
            detailsPanel.add(detailTitle, BorderLayout.NORTH);
            JScrollPane detailsScroll = createScroll(detailTable, null);
            detailsScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            detailsPanel.add(detailsScroll, BorderLayout.CENTER);
            selectedPanel.add(detailsPanel, BorderLayout.CENTER);
            body.add(selectedPanel, BorderLayout.CENTER);
            return body;
        }

        private JPanel buildGraphControlsPanel() {
            JPanel panel = new JPanel(new GridBagLayout());
            panel.setOpaque(false);
            panel.setBorder(new EmptyBorder(2, 0, 2, 0));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(0, 0, 2, 12);
            gbc.anchor = GridBagConstraints.WEST;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            for (int i = 0; i < ApproximationModel.values().length; i++) {
                ApproximationModel model = ApproximationModel.values()[i];
                gbc.gridx = i % 2;
                gbc.gridy = i / 2;
                gbc.weightx = 1.0;
                panel.add(graphCheckBoxes.get(model), gbc);
            }
            return panel;
        }

        private void loadSample() {
            String[][] rows = {
                    {"1,2", "7,4"},
                    {"2,9", "9,5"},
                    {"4,1", "11,1"},
                    {"5,5", "12,9"},
                    {"6,7", "14,6"},
                    {"7,8", "17,3"},
                    {"9,2", "18,2"},
                    {"10,3", "20,7"}
            };
            updatingTable = true;
            try {
                pointTableModel.clear();
                for (String[] row : rows) {
                    pointTableModel.addPoint(row[0], row[1]);
                }
            } finally {
                updatingTable = false;
            }
            updatePointCount();
            currentAnalysis = null;
            clearResults();
            refreshPointPreview();
        }

        private void clearTable() {
            updatingTable = true;
            try {
                stopPointEditing();
                pointTableModel.clear();
                for (int i = 0; i < Lab4Config.MIN_POINTS; i++) {
                    pointTableModel.addEmptyRow();
                }
                pointTable.clearSelection();
            } finally {
                updatingTable = false;
            }
            updatePointCount();
            currentAnalysis = null;
            clearResults();
            refreshPointPreview();
            setStatus("Таблица очищена. Оставлены " + Lab4Config.MIN_POINTS + " пустых строк по условию задания.", MUTED);
        }

        private void addPointRow() {
            if (pointTableModel.getRowCount() >= Lab4Config.MAX_POINTS) {
                setStatus("Больше " + Lab4Config.MAX_POINTS + " точек добавить нельзя по условию задания.", WARNING_COLOR);
                return;
            }
            pointTableModel.addEmptyRow();
            int row = pointTableModel.getRowCount() - 1;
            pointTable.setRowSelectionInterval(row, row);
            pointTable.scrollRectToVisible(pointTable.getCellRect(row, 0, true));
            pointTable.editCellAt(row, 0);
            pointTable.requestFocusInWindow();
            updatePointCount();
        }

        private void removeSelectedPointRow() {
            stopPointEditing();
            if (pointTableModel.getRowCount() <= Lab4Config.MIN_POINTS) {
                setStatus("Меньше " + Lab4Config.MIN_POINTS + " точек оставить нельзя по условию задания.", WARNING_COLOR);
                return;
            }
            int row = pointTable.getSelectedRow();
            if (row < 0) {
                row = pointTableModel.getRowCount() - 1;
            }
            if (row < 0) {
                setStatus("В таблице нет строк для удаления.", WARNING_COLOR);
                return;
            }
            pointTableModel.removeRow(row);
            pointTable.clearSelection();
            updatePointCount();
            setStatus("Строка удалена.", MUTED);
        }

        private void stopPointEditing() {
            if (pointTable.isEditing()) {
                pointTable.getCellEditor().stopCellEditing();
            }
        }

        private void loadFile() {
            Path inputPath = Path.of(Lab4Config.FIXED_INPUT_FILE);
            try {
                ApproximationDataset dataset = DataIO.read(inputPath);
                fillTable(dataset);
                setStatus("Файл загружен: " + inputPath.toAbsolutePath(), SUCCESS_COLOR);
            } catch (IOException e) {
                setStatus("Не удалось прочитать " + Lab4Config.FIXED_INPUT_FILE + ": " + e.getMessage(), ERROR_COLOR);
            } catch (IllegalArgumentException e) {
                setStatus(e.getMessage(), ERROR_COLOR);
            }
        }

        private void saveResult() {
            if (currentAnalysis == null) {
                setStatus("Сначала выполните расчет, затем сохраните результат.", WARNING_COLOR);
                return;
            }
            Path outputPath = Path.of(Lab4Config.FIXED_OUTPUT_FILE);
            try {
                DataIO.write(outputPath, ReportFormatter.formatAnalysis(currentAnalysis));
                setStatus("Результат сохранен: " + outputPath.toAbsolutePath(), SUCCESS_COLOR);
            } catch (IOException e) {
                setStatus("Не удалось сохранить файл: " + e.getMessage(), ERROR_COLOR);
            }
        }

        private void solveTask() {
            try {
                ApproximationDataset dataset = readDatasetFromTable();
                currentAnalysis = LeastSquares.analyze(dataset);
                summaryTableModel.setAnalysis(currentAnalysis);
                resetGraphControlsToBest();
                selectBestResultRow();
                updateSelectedResultDetails();
                refreshAnalysisGraph();
                sidebarTabs.setSelectedIndex(1);
                if (currentAnalysis.best == null) {
                    setStatus("Расчет завершен, но ни одна модель не была построена.", WARNING_COLOR);
                } else {
                    setStatus(
                            "Лучшая функция: " + currentAnalysis.best.model.title
                                    + ", delta = " + formatSummaryNumber(currentAnalysis.best.standardDeviation) + ".",
                            SUCCESS_COLOR);
                }
            } catch (IllegalArgumentException e) {
                setStatus(e.getMessage(), ERROR_COLOR);
            }
        }

        private ApproximationDataset readDatasetFromTable() {
            List<DataPoint> points = new ArrayList<>();
            for (int row = 0; row < pointTableModel.getRowCount(); row++) {
                String xText = cellText(row, 0);
                String yText = cellText(row, 1);
                if (xText.isBlank() && yText.isBlank()) {
                    continue;
                }
                if (xText.isBlank() || yText.isBlank()) {
                    throw new IllegalArgumentException("Строка " + (row + 1) + " заполнена не полностью.");
                }
                double x = InputUtils.parseDoubleToken(xText, "x в строке " + (row + 1));
                double y = InputUtils.parseDoubleToken(yText, "y в строке " + (row + 1));
                points.add(new DataPoint(x, y));
            }
            return DataIO.fromPoints(points);
        }

        private String cellText(int row, int column) {
            Object value = pointTableModel.getValueAt(row, column);
            return value == null ? "" : value.toString().trim();
        }

        private void fillTable(ApproximationDataset dataset) {
            updatingTable = true;
            try {
                pointTableModel.clear();
                for (int i = 0; i < dataset.size(); i++) {
                    pointTableModel.addPoint(
                            InputUtils.formatDouble(dataset.x[i]),
                            InputUtils.formatDouble(dataset.y[i]));
                }
            } finally {
                updatingTable = false;
            }
            updatePointCount();
            currentAnalysis = null;
            clearResults();
            refreshPointPreview();
        }

        private void handlePointTableChanged() {
            if (updatingTable) {
                return;
            }
            currentAnalysis = null;
            clearResults();
            updatePointCount();
            refreshPointPreview();
        }

        private void updatePointCount() {
            int complete = 0;
            int partial = 0;
            List<DataPoint> completePoints = new ArrayList<>();
            for (int row = 0; row < pointTableModel.getRowCount(); row++) {
                String xText = cellText(row, 0);
                String yText = cellText(row, 1);
                boolean hasX = !xText.isBlank();
                boolean hasY = !yText.isBlank();
                if (hasX && hasY) {
                    complete++;
                    try {
                        double x = InputUtils.parseDoubleToken(xText);
                        double y = InputUtils.parseDoubleToken(yText);
                        completePoints.add(new DataPoint(x, y));
                    } catch (IllegalArgumentException ignored) {
                        // Некорректные числа подсвечиваются при запуске расчета.
                    }
                } else if (hasX || hasY) {
                    partial++;
                }
            }
            int unique = DataIO.countUniquePoints(completePoints);
            String text = "Точек: " + complete + " / " + Lab4Config.MAX_POINTS
                    + ", уникальных: " + unique
                    + ", минимум для расчета: " + Lab4Config.MIN_POINTS;
            if (partial > 0) {
                text += ", незавершенных строк: " + partial;
            }
            pointCountLabel.setText(text);
        }

        private void clearResults() {
            summaryTableModel.clear();
            detailTableModel.clear();
            selectedResultArea.setText("Результаты появятся после расчета.");
            detailTitle.setText("Значения в узлах появятся после расчета.");
            clearGraphControls();
        }

        private void clearGraphControls() {
            updatingGraphControls = true;
            try {
                for (JCheckBox checkBox : graphCheckBoxes.values()) {
                    checkBox.setSelected(false);
                    checkBox.setEnabled(false);
                }
            } finally {
                updatingGraphControls = false;
            }
        }

        private void resetGraphControlsToBest() {
            updatingGraphControls = true;
            try {
                for (ApproximationResult result : currentAnalysis.approximations) {
                    JCheckBox checkBox = graphCheckBoxes.get(result.model);
                    checkBox.setEnabled(result.valid);
                    checkBox.setSelected(result.valid && result == currentAnalysis.best);
                }
            } finally {
                updatingGraphControls = false;
            }
        }

        private void refreshAnalysisGraph() {
            if (currentAnalysis == null) {
                return;
            }
            graphPanel.showAnalysis(currentAnalysis, selectedGraphModels());
        }

        private Set<ApproximationModel> selectedGraphModels() {
            Set<ApproximationModel> models = new LinkedHashSet<>();
            for (ApproximationModel model : ApproximationModel.values()) {
                JCheckBox checkBox = graphCheckBoxes.get(model);
                if (checkBox.isEnabled() && checkBox.isSelected()) {
                    models.add(model);
                }
            }
            return models;
        }

        private void selectBestResultRow() {
            if (currentAnalysis == null || currentAnalysis.best == null) {
                if (summaryTable.getRowCount() > 0) {
                    summaryTable.setRowSelectionInterval(0, 0);
                }
                return;
            }
            for (int row = 0; row < currentAnalysis.approximations.size(); row++) {
                if (currentAnalysis.approximations.get(row) == currentAnalysis.best) {
                    summaryTable.setRowSelectionInterval(row, row);
                    return;
                }
            }
        }

        private void updateSelectedResultDetails() {
            if (currentAnalysis == null || summaryTable.getSelectedRow() < 0) {
                detailTableModel.clear();
                selectedResultArea.setText("Выберите модель в верхней таблице.");
                detailTitle.setText("Выберите модель в верхней таблице.");
                return;
            }
            int row = summaryTable.getSelectedRow();
            if (row >= currentAnalysis.approximations.size()) {
                detailTableModel.clear();
                selectedResultArea.setText("Выберите модель в верхней таблице.");
                detailTitle.setText("Выберите модель в верхней таблице.");
                return;
            }
            ApproximationResult result = currentAnalysis.approximations.get(row);
            selectedResultArea.setText(selectedResultText(result));
            selectedResultArea.setCaretPosition(0);
            if (!result.valid) {
                detailTableModel.clear();
                detailTitle.setText("Модель недоступна для этих данных.");
                return;
            }
            detailTableModel.setResult(currentAnalysis.dataset, result);
            detailTitle.setText("Значения в узлах для модели: " + result.model.title);
        }

        private String selectedResultText(ApproximationResult result) {
            StringBuilder text = new StringBuilder();
            text.append(result.model.title).append('\n');
            if (!result.valid) {
                text.append("Статус: не рассчитана\n");
                text.append("Причина: ").append(result.note);
                return text.toString();
            }
            text.append(result.formula).append('\n');
            text.append(result.coefficientText).append('\n');
            text.append("S = ").append(formatTableNumber(result.deviationMeasure))
                    .append(", δ = ").append(formatTableNumber(result.standardDeviation))
                    .append(", R² = ").append(formatTableNumber(result.determination));
            if (result.model == ApproximationModel.LINEAR) {
                text.append(", r = ").append(formatTableNumber(result.pearsonCorrelation));
            }
            text.append('\n').append(result.determinationMessage);
            return text.toString();
        }

        private void refreshPointPreview() {
            try {
                ApproximationDataset dataset = readPreviewDatasetFromTable();
                graphPanel.showDataset(dataset);
            } catch (IllegalArgumentException e) {
                graphPanel.showMessage(e.getMessage());
            }
        }

        private ApproximationDataset readPreviewDatasetFromTable() {
            List<DataPoint> points = new ArrayList<>();
            for (int row = 0; row < pointTableModel.getRowCount(); row++) {
                String xText = cellText(row, 0);
                String yText = cellText(row, 1);
                if (xText.isBlank() && yText.isBlank()) {
                    continue;
                }
                if (xText.isBlank() || yText.isBlank()) {
                    continue;
                }
                double x = InputUtils.parseDoubleToken(xText, "x в строке " + (row + 1));
                double y = InputUtils.parseDoubleToken(yText, "y в строке " + (row + 1));
                points.add(new DataPoint(x, y));
            }
            if (points.isEmpty()) {
                throw new IllegalArgumentException("Введите точки: график появится сразу после первой пары x и y.");
            }
            double[] x = new double[points.size()];
            double[] y = new double[points.size()];
            for (int i = 0; i < points.size(); i++) {
                x[i] = points.get(i).x;
                y[i] = points.get(i).y;
            }
            return new ApproximationDataset(x, y);
        }

        private void setStatus(String text, Color color) {
            statusLabel.setForeground(color);
            statusLabel.setText(text);
        }
    }

    private static final class PointTableModel extends DefaultTableModel {
        PointTableModel() {
            super(new String[]{"x_i", "y_i"}, 0);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return true;
        }

        void clear() {
            setRowCount(0);
        }

        void addEmptyRow() {
            addRow(new Object[]{"", ""});
        }

        void addPoint(String x, String y) {
            addRow(new Object[]{x, y});
        }
    }

    private static final class SummaryTableModel extends DefaultTableModel {
        private int bestRow = -1;

        SummaryTableModel() {
            super(new String[]{"Модель", "S", "δ", "R²", "r", "Оценка"}, 0);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        void clear() {
            bestRow = -1;
            setRowCount(0);
        }

        void setAnalysis(AnalysisResult analysis) {
            clear();
            for (ApproximationResult result : analysis.approximations) {
                int row = getRowCount();
                if (result == analysis.best) {
                    bestRow = row;
                }
                if (result.valid) {
                    addRow(new Object[]{
                            shortModelTitle(result.model),
                            formatSummaryNumber(result.deviationMeasure),
                            formatSummaryNumber(result.standardDeviation),
                            formatSummaryNumber(result.determination),
                            result.model == model.ApproximationModel.LINEAR
                                    ? formatSummaryNumber(result.pearsonCorrelation)
                                    : "н/д",
                            shortDeterminationLabel(result)
                    });
                } else {
                    addRow(new Object[]{
                            shortModelTitle(result.model),
                            "н/д",
                            "н/д",
                            "н/д",
                            "н/д",
                            "н/д"
                    });
                }
            }
        }

        boolean isBestRow(int row) {
            return row == bestRow;
        }

        private static String shortModelTitle(model.ApproximationModel model) {
            switch (model) {
                case LINEAR:
                    return "Линейная";
                case POLYNOMIAL_2:
                    return "Полином 2";
                case POLYNOMIAL_3:
                    return "Полином 3";
                case EXPONENTIAL:
                    return "Экспонента";
                case LOGARITHMIC:
                    return "Логарифм.";
                case POWER:
                    return "Степенная";
                default:
                    return model.title;
            }
        }

        private static String shortDeterminationLabel(ApproximationResult result) {
            double r2 = result.determination;
            if (!Double.isFinite(r2)) {
                return "не определено";
            }
            if (r2 >= 0.95) {
                return "высокая";
            }
            if (r2 >= 0.75) {
                return "удовл.";
            }
            if (r2 >= 0.5) {
                return "слабая";
            }
            return "недостат.";
        }
    }

    private static final class DetailTableModel extends DefaultTableModel {
        DetailTableModel() {
            super(new String[]{"i", "x_i", "y_i", "phi(x_i)", "epsilon_i", "epsilon_i²"}, 0);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        void clear() {
            setRowCount(0);
        }

        void setResult(ApproximationDataset dataset, ApproximationResult result) {
            clear();
            for (int i = 0; i < dataset.size(); i++) {
                addRow(new Object[]{
                        i + 1,
                        InputUtils.formatDouble(dataset.x[i]),
                        InputUtils.formatDouble(dataset.y[i]),
                        formatTableNumber(result.approximated[i]),
                        formatTableNumber(result.residuals[i]),
                        formatTableNumber(result.residuals[i] * result.residuals[i])
                });
            }
        }
    }

    private static final class LabTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column) {
            Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            setForeground(TEXT);
            setFont(table.getFont());

            if (!isSelected) {
                component.setBackground(row % 2 == 0 ? CARD_BG : ROW_ALT);
                if (table.getModel() instanceof SummaryTableModel) {
                    SummaryTableModel model = (SummaryTableModel) table.getModel();
                    Object firstMetric = table.getModel().getValueAt(row, 1);
                    if (model.isBestRow(row)) {
                        component.setBackground(BEST_ROW);
                    } else if ("н/д".equals(firstMetric)) {
                        component.setBackground(INVALID_ROW);
                        setForeground(MUTED);
                    }
                }
            }

            String columnName = table.getColumnName(column);
            if ("S".equals(columnName)
                    || "δ".equals(columnName)
                    || "R²".equals(columnName)
                    || "r".equals(columnName)
                    || "x_i".equals(columnName)
                    || "y_i".equals(columnName)
                    || "phi(x_i)".equals(columnName)
                    || "epsilon_i".equals(columnName)
                    || "epsilon_i²".equals(columnName)) {
                setHorizontalAlignment(RIGHT);
            } else if ("i".equals(columnName)) {
                setHorizontalAlignment(CENTER);
            } else {
                setHorizontalAlignment(LEFT);
            }

            return component;
        }
    }
}
