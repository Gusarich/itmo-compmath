package app;

import io.DataIO;
import io.InputUtils;
import model.AnalysisResult;
import model.DataPoint;
import model.InterpolationDataset;
import model.InterpolationFunction;
import model.InterpolationResult;
import solver.Interpolation;
import view.GraphPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.TableModelEvent;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumnModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.DoubleUnaryOperator;

public final class Lab5App {
    private static final Color APP_BG = new Color(0xF3, 0xF1, 0xEC);
    private static final Color CARD_BG = new Color(0xFB, 0xFA, 0xF7);
    private static final Color BORDER = new Color(0xDC, 0xD8, 0xD1);
    private static final Color TEXT = new Color(0x2A, 0x28, 0x26);
    private static final Color MUTED = new Color(0x6E, 0x69, 0x62);
    private static final Color ROW_ALT = new Color(0xF5, 0xF3, 0xEF);
    private static final Color INVALID_ROW = new Color(0xF1, 0xEF, 0xEA);
    private static final Color SELECTION_BG = new Color(0xD9, 0xE8, 0xEE);
    private static final Color SUCCESS_COLOR = new Color(21, 128, 61);
    private static final Color WARNING_COLOR = new Color(180, 83, 9);
    private static final Color ERROR_COLOR = new Color(185, 28, 28);

    public static void run() {
        SwingUtilities.invokeLater(() -> new Lab5App().show());
    }

    private final JFrame frame;

    private Lab5App() {
        frame = new JFrame("ЛР5. Интерполяция функции");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setContentPane(new InterpolationTab());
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
        area.setColumns(34);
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
        button.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        button.setMargin(new Insets(7, 10, 7, 10));
        return button;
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

    private static JPanel createSection(String title) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(true);
        panel.setBackground(CARD_BG);
        panel.setBorder(new CompoundBorder(new LineBorder(BORDER), new EmptyBorder(10, 10, 10, 10)));
        JLabel label = new JLabel(title);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        label.setForeground(TEXT);
        panel.add(label, BorderLayout.NORTH);
        return panel;
    }

    private static void configureTable(JTable table) {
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
        String text = String.format(Locale.US, "%.8f", value);
        return text.replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    private static final class InterpolationTab extends JPanel {
        private final PointTableModel pointTableModel = new PointTableModel();
        private final JTable pointTable = new JTable(pointTableModel);
        private final ResultTableModel resultTableModel = new ResultTableModel();
        private final JTable resultTable = new JTable(resultTableModel);
        private final DifferenceTableModel finiteTableModel = new DifferenceTableModel(true);
        private final JTable finiteTable = new JTable(finiteTableModel);
        private final DifferenceTableModel dividedTableModel = new DifferenceTableModel(false);
        private final JTable dividedTable = new JTable(dividedTableModel);
        private final JTextField targetField = new JTextField();
        private final JComboBox<InterpolationFunction> functionCombo = new JComboBox<>(InterpolationFunction.values());
        private final JTextField leftField = new JTextField();
        private final JTextField rightField = new JTextField();
        private final JTextField countField = new JTextField("9");
        private final JLabel pointCountLabel = new JLabel();
        private final JTextArea statusArea = createStatusArea();
        private final JTextArea detailsArea = createTextArea(6);
        private final GraphPanel graphPanel = new GraphPanel();
        private AnalysisResult currentAnalysis;
        private boolean updatingTable;
        private String activeSourceName;
        private DoubleUnaryOperator activeSourceFunction;

        InterpolationTab() {
            setLayout(new BorderLayout(12, 12));
            setBackground(APP_BG);
            setBorder(new EmptyBorder(12, 12, 12, 12));
            configureTables();
            configureFunctionDefaults();

            JPanel left = new JPanel(new BorderLayout(0, 10));
            left.setOpaque(false);
            left.setPreferredSize(new Dimension(440, 720));
            left.add(buildControlPanel(), BorderLayout.NORTH);
            left.add(createScroll(pointTable, null), BorderLayout.CENTER);
            left.add(buildStatusPanel(), BorderLayout.SOUTH);

            JPanel right = new JPanel(new BorderLayout(0, 10));
            right.setOpaque(false);
            right.add(graphPanel, BorderLayout.CENTER);
            right.add(buildResultsPanel(), BorderLayout.SOUTH);

            JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
            split.setBorder(null);
            split.setResizeWeight(0.0);
            split.setDividerLocation(452);
            split.setOpaque(false);
            add(split, BorderLayout.CENTER);

            pointTableModel.addTableModelListener(event -> {
                if (event.getType() == TableModelEvent.UPDATE && !updatingTable) {
                    activeSourceName = null;
                    activeSourceFunction = null;
                    currentAnalysis = null;
                    resultTableModel.clear();
                    finiteTableModel.clear();
                    dividedTableModel.clear();
                    updateDetails();
                    updatePointCount();
                }
            });
            resultTable.getSelectionModel().addListSelectionListener(e -> updateDetails());
            updatePointCount();
            updateDetails();
        }

        private void configureTables() {
            configureTable(pointTable);
            configureTable(resultTable);
            configureTable(finiteTable);
            configureTable(dividedTable);
            pointTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
            resultTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            TableColumnModel pointColumns = pointTable.getColumnModel();
            pointColumns.getColumn(0).setPreferredWidth(160);
            pointColumns.getColumn(1).setPreferredWidth(160);
            resultTable.getColumnModel().getColumn(0).setPreferredWidth(300);
            resultTable.getColumnModel().getColumn(1).setPreferredWidth(120);
            resultTable.getColumnModel().getColumn(2).setPreferredWidth(360);
        }

        private void configureFunctionDefaults() {
            InterpolationFunction function = (InterpolationFunction) functionCombo.getSelectedItem();
            if (function != null) {
                leftField.setText(InputUtils.formatDouble(function.defaultLeft));
                rightField.setText(InputUtils.formatDouble(function.defaultRight));
            }
            functionCombo.addActionListener(e -> {
                InterpolationFunction selected = (InterpolationFunction) functionCombo.getSelectedItem();
                if (selected != null) {
                    leftField.setText(InputUtils.formatDouble(selected.defaultLeft));
                    rightField.setText(InputUtils.formatDouble(selected.defaultRight));
                }
            });
        }

        private JPanel buildControlPanel() {
            JPanel outer = new JPanel(new BorderLayout(0, 10));
            outer.setOpaque(false);

            JPanel input = createSection("Данные и аргумент");
            JPanel form = new JPanel(new GridBagLayout());
            form.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(3, 3, 3, 3);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;

            addLabel(form, gbc, 0, "Аргумент X:");
            gbc.gridx = 1;
            gbc.gridy = 0;
            gbc.gridwidth = 2;
            targetField.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
            form.add(targetField, gbc);
            gbc.gridwidth = 1;

            JButton loadFile = createButton("Выбрать файл");
            JButton solve = createButton("Решить");
            JButton clear = createButton("Очистить");
            JButton add = createButton("+ узел");
            JButton remove = createButton("Удалить");

            JPanel buttonGrid = new JPanel(new GridLayout(0, 2, 6, 6));
            buttonGrid.setOpaque(false);
            for (JButton button : new JButton[]{loadFile, solve, clear, add, remove}) {
                buttonGrid.add(button);
            }
            gbc.gridx = 0;
            gbc.gridy = 1;
            gbc.gridwidth = 3;
            form.add(buttonGrid, gbc);
            input.add(form, BorderLayout.CENTER);

            loadFile.addActionListener(e -> loadInputFile());
            solve.addActionListener(e -> solve());
            clear.addActionListener(e -> clearTable());
            add.addActionListener(e -> addPoint());
            remove.addActionListener(e -> removeSelectedPoints());

            JPanel functionPanel = buildFunctionPanel();

            outer.add(input, BorderLayout.NORTH);
            JPanel stack = new JPanel(new BorderLayout(0, 10));
            stack.setOpaque(false);
            stack.add(functionPanel, BorderLayout.NORTH);
            outer.add(stack, BorderLayout.CENTER);
            return outer;
        }

        private JPanel buildFunctionPanel() {
            JPanel section = createSection("Табулирование функции");
            JPanel form = new JPanel(new GridBagLayout());
            form.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(3, 3, 3, 3);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;

            addLabel(form, gbc, 0, "f(x):");
            gbc.gridx = 1;
            gbc.gridy = 0;
            gbc.gridwidth = 3;
            form.add(functionCombo, gbc);
            gbc.gridwidth = 1;

            addLabel(form, gbc, 1, "a:");
            gbc.gridx = 1;
            gbc.gridy = 1;
            form.add(leftField, gbc);
            addLabel(form, gbc, 2, "b:");
            gbc.gridx = 1;
            gbc.gridy = 2;
            form.add(rightField, gbc);
            addLabel(form, gbc, 3, "n:");
            gbc.gridx = 1;
            gbc.gridy = 3;
            form.add(countField, gbc);

            JButton generate = createButton("Сгенерировать");
            gbc.gridx = 0;
            gbc.gridy = 4;
            gbc.gridwidth = 4;
            form.add(generate, gbc);
            generate.addActionListener(e -> generateFunctionTable());
            section.add(form, BorderLayout.CENTER);
            return section;
        }

        private JPanel buildStatusPanel() {
            JPanel panel = new JPanel(new BorderLayout(0, 6));
            panel.setOpaque(false);
            pointCountLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
            pointCountLabel.setForeground(MUTED);
            panel.add(pointCountLabel, BorderLayout.NORTH);
            panel.add(statusArea, BorderLayout.CENTER);
            return panel;
        }

        private JPanel buildResultsPanel() {
            JPanel panel = new JPanel(new BorderLayout(0, 8));
            panel.setOpaque(false);
            panel.setPreferredSize(new Dimension(900, 330));

            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Методы", createScroll(resultTable, null));
            tabs.addTab("Конечные разности", createScroll(finiteTable, null));
            tabs.addTab("Разделенные разности", createScroll(dividedTable, null));
            tabs.addTab("Пояснение", createScroll(detailsArea, null));
            panel.add(tabs, BorderLayout.CENTER);
            return panel;
        }

        private void addLabel(JPanel form, GridBagConstraints gbc, int row, String text) {
            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.gridwidth = 1;
            gbc.weightx = 0.0;
            JLabel label = new JLabel(text);
            label.setForeground(MUTED);
            label.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
            form.add(label, gbc);
            gbc.weightx = 1.0;
        }

        private void loadInputFile() {
            JFileChooser chooser = new JFileChooser(Path.of(".").toFile());
            chooser.setDialogTitle("Выберите файл с исходными данными");
            int choice = chooser.showOpenDialog(this);
            if (choice != JFileChooser.APPROVE_OPTION) {
                return;
            }
            Path file = chooser.getSelectedFile().toPath();
            try {
                DataIO.ParsedInput input = DataIO.read(file);
                setDataset(input.dataset, input.targetX != null ? input.targetX : middle(input.dataset));
                activeSourceName = input.dataset.sourceName;
                activeSourceFunction = input.dataset.sourceFunction;
                setStatus("Файл загружен: " + file.getFileName(), SUCCESS_COLOR);
                solve();
            } catch (IOException | IllegalArgumentException e) {
                setStatus("Не удалось загрузить файл: " + e.getMessage(), ERROR_COLOR);
            }
        }

        private void generateFunctionTable() {
            try {
                InterpolationFunction function = (InterpolationFunction) functionCombo.getSelectedItem();
                double left = InputUtils.parseDoubleToken(leftField.getText(), "левая граница");
                double right = InputUtils.parseDoubleToken(rightField.getText(), "правая граница");
                int count = Integer.parseInt(countField.getText().trim());
                InterpolationDataset dataset = InterpolationDataset.fromFunction(function, left, right, count);
                activeSourceName = dataset.sourceName;
                activeSourceFunction = dataset.sourceFunction;
                setDataset(dataset, middle(dataset));
                solve();
            } catch (NumberFormatException e) {
                setStatus("Количество узлов должно быть целым числом.", ERROR_COLOR);
            } catch (IllegalArgumentException e) {
                setStatus(e.getMessage(), ERROR_COLOR);
            }
        }

        private void solve() {
            try {
                InterpolationDataset dataset = readDatasetFromTable();
                double targetX = InputUtils.parseDoubleToken(targetField.getText(), "аргумент интерполяции");
                currentAnalysis = Interpolation.analyze(dataset, targetX);
                resultTableModel.setAnalysis(currentAnalysis);
                finiteTableModel.setAnalysis(currentAnalysis);
                dividedTableModel.setAnalysis(currentAnalysis);
                updateGraph();
                updateDetails();
                if (currentAnalysis.dataset.uniformGrid) {
                    setStatus("Расчет выполнен. Сетка равноотстоящая, h = "
                            + formatTableNumber(currentAnalysis.dataset.step) + ".",
                            SUCCESS_COLOR);
                } else {
                    setStatus("Расчет выполнен. Для неравномерной сетки доступны Лагранж и Ньютон с разделенными разностями.",
                            WARNING_COLOR);
                }
                if (resultTable.getRowCount() > 0) {
                    resultTable.setRowSelectionInterval(0, 0);
                }
            } catch (IllegalArgumentException e) {
                currentAnalysis = null;
                resultTableModel.clear();
                finiteTableModel.clear();
                dividedTableModel.clear();
                updateDetails();
                graphPanel.showMessage("Исправьте входные данные");
                setStatus(e.getMessage(), ERROR_COLOR);
            }
        }

        private void clearTable() {
            updatingTable = true;
            pointTableModel.clear();
            updatingTable = false;
            activeSourceName = null;
            activeSourceFunction = null;
            currentAnalysis = null;
            resultTableModel.clear();
            finiteTableModel.clear();
            dividedTableModel.clear();
            updateDetails();
            graphPanel.showMessage("Введите таблицу узлов и аргумент интерполяции");
            updatePointCount();
            setStatus("Таблица очищена.", WARNING_COLOR);
        }

        private void addPoint() {
            pointTableModel.addEmpty();
            updatePointCount();
            int row = pointTableModel.getRowCount() - 1;
            pointTable.setRowSelectionInterval(row, row);
        }

        private void removeSelectedPoints() {
            int[] rows = pointTable.getSelectedRows();
            if (rows.length == 0) {
                setStatus("Выберите строки для удаления.", WARNING_COLOR);
                return;
            }
            for (int i = rows.length - 1; i >= 0; i--) {
                pointTableModel.remove(rows[i]);
            }
            updatePointCount();
        }

        private void setDataset(InterpolationDataset dataset, double targetX) {
            updatingTable = true;
            pointTableModel.setPoints(dataset.points());
            updatingTable = false;
            targetField.setText(InputUtils.formatDouble(targetX));
            updatePointCount();
        }

        private InterpolationDataset readDatasetFromTable() {
            List<DataPoint> points = pointTableModel.getPoints();
            if (activeSourceName == null || activeSourceFunction == null) {
                return DataIO.fromPoints(points);
            }
            double[] x = new double[points.size()];
            double[] y = new double[points.size()];
            for (int i = 0; i < points.size(); i++) {
                x[i] = points.get(i).x;
                y[i] = points.get(i).y;
            }
            return new InterpolationDataset(x, y, activeSourceName, activeSourceFunction);
        }

        private void updateGraph() {
            if (currentAnalysis == null) {
                return;
            }
            graphPanel.showAnalysis(currentAnalysis);
        }

        private void updateDetails() {
            if (currentAnalysis == null) {
                detailsArea.setText("Выполните расчет, чтобы увидеть пояснения по методам.");
                detailsArea.setCaretPosition(0);
                return;
            }

            StringBuilder builder = new StringBuilder();
            builder.append("Аргумент X = ")
                    .append(InputUtils.formatDouble(currentAnalysis.targetX))
                    .append("\n\n");
            for (int i = 0; i < currentAnalysis.results.size(); i++) {
                if (i > 0) {
                    builder.append("\n\n");
                }
                appendResultDetails(builder, currentAnalysis.results.get(i));
            }
            detailsArea.setText(builder.toString());
            detailsArea.setCaretPosition(0);
        }

        private void appendResultDetails(StringBuilder builder, InterpolationResult result) {
            builder.append(result.method.title).append('\n');
            if (result.valid) {
                builder.append("P(")
                        .append(InputUtils.formatDouble(currentAnalysis.targetX))
                        .append(") = ")
                        .append(InputUtils.formatDouble(result.value))
                        .append('\n')
                        .append(result.status)
                        .append('\n')
                        .append(result.details);
            } else {
                builder.append("Метод не рассчитан: ").append(result.status);
            }
        }

        private void updatePointCount() {
            int filled = pointTableModel.getFilledRowCount();
            pointCountLabel.setText("Заполнено узлов: " + filled
                    + ". Минимум: " + Lab5Config.MIN_POINTS
                    + ", максимум: " + Lab5Config.MAX_POINTS + ".");
        }

        private void setStatus(String text, Color color) {
            statusArea.setText(text);
            statusArea.setForeground(color);
            statusArea.setCaretPosition(0);
        }

        private double middle(InterpolationDataset dataset) {
            return 0.5 * (dataset.minX() + dataset.maxX());
        }
    }

    private static final class PointTableModel extends AbstractTableModel {
        private final List<String[]> rows = new ArrayList<>();

        PointTableModel() {
            for (int i = 0; i < 7; i++) {
                addEmpty();
            }
        }

        void setPoints(List<DataPoint> points) {
            rows.clear();
            for (DataPoint point : points) {
                rows.add(new String[]{InputUtils.formatDouble(point.x), InputUtils.formatDouble(point.y)});
            }
            fireTableDataChanged();
        }

        List<DataPoint> getPoints() {
            List<DataPoint> points = new ArrayList<>();
            for (int i = 0; i < rows.size(); i++) {
                String xText = rows.get(i)[0] == null ? "" : rows.get(i)[0].trim();
                String yText = rows.get(i)[1] == null ? "" : rows.get(i)[1].trim();
                if (xText.isEmpty() && yText.isEmpty()) {
                    continue;
                }
                if (xText.isEmpty() || yText.isEmpty()) {
                    throw new IllegalArgumentException("Строка " + (i + 1) + " заполнена не полностью.");
                }
                points.add(new DataPoint(
                        InputUtils.parseDoubleToken(xText, "x в строке " + (i + 1)),
                        InputUtils.parseDoubleToken(yText, "y в строке " + (i + 1))));
            }
            return points;
        }

        int getFilledRowCount() {
            int count = 0;
            for (String[] row : rows) {
                String xText = row[0] == null ? "" : row[0].trim();
                String yText = row[1] == null ? "" : row[1].trim();
                if (!xText.isEmpty() || !yText.isEmpty()) {
                    count++;
                }
            }
            return count;
        }

        void addEmpty() {
            rows.add(new String[]{"", ""});
            fireTableRowsInserted(rows.size() - 1, rows.size() - 1);
        }

        void remove(int row) {
            rows.remove(row);
            fireTableRowsDeleted(row, row);
        }

        void clear() {
            rows.clear();
            for (int i = 0; i < 7; i++) {
                rows.add(new String[]{"", ""});
            }
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return 2;
        }

        @Override
        public String getColumnName(int column) {
            return column == 0 ? "x_i" : "y_i";
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            return rows.get(rowIndex)[columnIndex];
        }

        @Override
        public void setValueAt(Object value, int rowIndex, int columnIndex) {
            rows.get(rowIndex)[columnIndex] = value == null ? "" : value.toString();
            fireTableCellUpdated(rowIndex, columnIndex);
        }

        @Override
        public boolean isCellEditable(int rowIndex, int columnIndex) {
            return true;
        }
    }

    private static final class ResultTableModel extends AbstractTableModel {
        private AnalysisResult analysis;

        void setAnalysis(AnalysisResult analysis) {
            this.analysis = analysis;
            fireTableDataChanged();
        }

        void clear() {
            this.analysis = null;
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return analysis == null ? 0 : analysis.results.size();
        }

        @Override
        public int getColumnCount() {
            return 3;
        }

        @Override
        public String getColumnName(int column) {
            switch (column) {
                case 0:
                    return "Метод";
                case 1:
                    return "P(x)";
                default:
                    return "Статус";
            }
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            InterpolationResult result = analysis.results.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return result.method.title;
                case 1:
                    return result.valid ? formatTableNumber(result.value) : "н/д";
                default:
                    return result.status;
            }
        }
    }

    private static final class DifferenceTableModel extends AbstractTableModel {
        private final boolean finite;
        private AnalysisResult analysis;

        DifferenceTableModel(boolean finite) {
            this.finite = finite;
        }

        void setAnalysis(AnalysisResult analysis) {
            this.analysis = analysis;
            fireTableStructureChanged();
        }

        void clear() {
            this.analysis = null;
            fireTableStructureChanged();
        }

        @Override
        public int getRowCount() {
            return analysis == null ? 0 : analysis.dataset.size();
        }

        @Override
        public int getColumnCount() {
            return analysis == null ? 0 : analysis.dataset.size() + 1;
        }

        @Override
        public String getColumnName(int column) {
            if (column == 0) {
                return "x_i";
            }
            int order = column - 1;
            if (finite) {
                return order == 0 ? "y_i" : "Δ^" + order + "y";
            }
            return order == 0 ? "f[x_i]" : "разд. " + order;
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            if (columnIndex == 0) {
                return formatTableNumber(analysis.dataset.x[rowIndex]);
            }
            int order = columnIndex - 1;
            if (rowIndex + order >= analysis.dataset.size()) {
                return "";
            }
            double value = finite
                    ? analysis.differences.finite[order][rowIndex]
                    : analysis.differences.divided[order][rowIndex];
            return formatTableNumber(value);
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
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            if (!isSelected) {
                Color background = row % 2 == 0 ? CARD_BG : ROW_ALT;
                if (table.getModel() instanceof ResultTableModel) {
                    ResultTableModel model = (ResultTableModel) table.getModel();
                    if (model.analysis != null && row < model.analysis.results.size()
                            && !model.analysis.results.get(row).valid) {
                        background = INVALID_ROW;
                    }
                }
                component.setBackground(background);
            }
            component.setForeground(TEXT);
            if (table.getModel() instanceof ResultTableModel && column == 1) {
                setHorizontalAlignment(RIGHT);
            } else {
                setHorizontalAlignment(LEFT);
            }
            return component;
        }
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
}
