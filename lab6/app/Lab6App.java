package app;

import io.InputUtils;
import model.AnalysisResult;
import model.MethodResult;
import model.OdeFunction;
import model.OdeInput;
import solver.OdeSolver;
import view.GraphPanel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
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

public final class Lab6App {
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
        SwingUtilities.invokeLater(() -> new Lab6App().show());
    }

    private final JFrame frame;

    private Lab6App() {
        frame = new JFrame("ЛР6. Численное решение ОДУ");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setContentPane(new OdeTab());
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
        return InputUtils.formatDouble(value);
    }

    private static final class OdeTab extends JPanel {
        private final JComboBox<OdeFunction> functionCombo = new JComboBox<>(OdeFunction.values());
        private final JTextField x0Field = new JTextField();
        private final JTextField y0Field = new JTextField();
        private final JTextField xnField = new JTextField();
        private final JTextField hField = new JTextField();
        private final JTextField epsilonField = new JTextField();
        private final ResultTableModel resultTableModel = new ResultTableModel();
        private final JTable resultTable = new JTable(resultTableModel);
        private final ValuesTableModel valuesTableModel = new ValuesTableModel();
        private final JTable valuesTable = new JTable(valuesTableModel);
        private final JTextArea statusArea = createStatusArea();
        private final JTextArea detailsArea = createTextArea(7);
        private final GraphPanel graphPanel = new GraphPanel();
        private AnalysisResult currentAnalysis;

        OdeTab() {
            setLayout(new BorderLayout(12, 12));
            setBackground(APP_BG);
            setBorder(new EmptyBorder(12, 12, 12, 12));
            configureTables();
            configureDefaults();

            JPanel left = new JPanel(new BorderLayout(0, 10));
            left.setOpaque(false);
            left.setPreferredSize(new Dimension(440, 720));
            left.add(buildControlPanel(), BorderLayout.NORTH);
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

            resultTable.getSelectionModel().addListSelectionListener(e -> updateDetails());
            updateDetails();
        }

        private void configureTables() {
            configureTable(resultTable);
            configureTable(valuesTable);
            resultTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            TableColumnModel resultColumns = resultTable.getColumnModel();
            resultColumns.getColumn(0).setPreferredWidth(280);
            resultColumns.getColumn(1).setPreferredWidth(120);
            resultColumns.getColumn(2).setPreferredWidth(120);
            resultColumns.getColumn(3).setPreferredWidth(360);
        }

        private void configureDefaults() {
            loadDefaults((OdeFunction) functionCombo.getSelectedItem());
            functionCombo.addActionListener(e -> loadDefaults((OdeFunction) functionCombo.getSelectedItem()));
        }

        private void loadDefaults(OdeFunction function) {
            if (function == null) {
                return;
            }
            x0Field.setText(InputUtils.formatDouble(function.defaultX0));
            y0Field.setText(InputUtils.formatDouble(function.defaultY0));
            xnField.setText(InputUtils.formatDouble(function.defaultXn));
            hField.setText(InputUtils.formatDouble(function.defaultH));
            epsilonField.setText(InputUtils.formatDouble(Lab6Config.DEFAULT_EPSILON));
        }

        private JPanel buildControlPanel() {
            JPanel outer = new JPanel(new BorderLayout(0, 10));
            outer.setOpaque(false);

            JPanel input = createSection("Задача Коши");
            JPanel form = new JPanel(new GridBagLayout());
            form.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(3, 3, 3, 3);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;

            addLabel(form, gbc, 0, "y' = f(x, y):");
            gbc.gridx = 1;
            gbc.gridy = 0;
            gbc.gridwidth = 2;
            form.add(functionCombo, gbc);
            gbc.gridwidth = 1;

            addField(form, gbc, 1, "x0:", x0Field);
            addField(form, gbc, 2, "y0:", y0Field);
            addField(form, gbc, 3, "xn:", xnField);
            addField(form, gbc, 4, "h:", hField);
            addField(form, gbc, 5, "epsilon:", epsilonField);

            JButton solve = createButton("Решить");
            JButton reset = createButton("По умолчанию");

            JPanel buttonGrid = new JPanel(new GridLayout(0, 2, 6, 6));
            buttonGrid.setOpaque(false);
            for (JButton button : new JButton[]{solve, reset}) {
                buttonGrid.add(button);
            }
            gbc.gridx = 0;
            gbc.gridy = 6;
            gbc.gridwidth = 3;
            form.add(buttonGrid, gbc);
            input.add(form, BorderLayout.CENTER);

            solve.addActionListener(e -> solve());
            reset.addActionListener(e -> loadDefaults((OdeFunction) functionCombo.getSelectedItem()));

            outer.add(input, BorderLayout.NORTH);
            return outer;
        }

        private JPanel buildStatusPanel() {
            JPanel panel = new JPanel(new BorderLayout(0, 6));
            panel.setOpaque(false);
            panel.add(statusArea, BorderLayout.CENTER);
            return panel;
        }

        private JPanel buildResultsPanel() {
            JPanel panel = new JPanel(new BorderLayout(0, 8));
            panel.setOpaque(false);
            panel.setPreferredSize(new Dimension(900, 330));

            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Методы", createScroll(resultTable, null));
            tabs.addTab("Таблица значений", createScroll(valuesTable, null));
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

        private void addField(JPanel form, GridBagConstraints gbc, int row, String label, JTextField field) {
            addLabel(form, gbc, row, label);
            gbc.gridx = 1;
            gbc.gridy = row;
            gbc.gridwidth = 2;
            field.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
            form.add(field, gbc);
            gbc.gridwidth = 1;
        }

        private void solve() {
            try {
                OdeInput input = readInput();
                currentAnalysis = OdeSolver.analyze(input);
                resultTableModel.setAnalysis(currentAnalysis);
                valuesTableModel.setAnalysis(currentAnalysis);
                graphPanel.showAnalysis(currentAnalysis);
                updateDetails();
                setStatus("Расчет выполнен: " + input.steps + " шагов, h = "
                        + formatTableNumber(input.h) + ".", SUCCESS_COLOR);
                if (resultTable.getRowCount() > 0) {
                    resultTable.setRowSelectionInterval(0, 0);
                }
            } catch (IllegalArgumentException e) {
                currentAnalysis = null;
                resultTableModel.clear();
                valuesTableModel.clear();
                updateDetails();
                graphPanel.showMessage("Исправьте входные данные");
                setStatus(e.getMessage(), ERROR_COLOR);
            }
        }

        private OdeInput readInput() {
            return new OdeInput(
                    (OdeFunction) functionCombo.getSelectedItem(),
                    InputUtils.parseDoubleToken(x0Field.getText(), "x0"),
                    InputUtils.parseDoubleToken(y0Field.getText(), "y0"),
                    InputUtils.parseDoubleToken(xnField.getText(), "xn"),
                    InputUtils.parseDoubleToken(hField.getText(), "h"),
                    InputUtils.parseDoubleToken(epsilonField.getText(), "epsilon"));
        }

        private void updateDetails() {
            if (currentAnalysis == null) {
                detailsArea.setText("Выполните расчет, чтобы увидеть пояснения по методам.");
                detailsArea.setCaretPosition(0);
                return;
            }

            StringBuilder builder = new StringBuilder();
            builder.append(currentAnalysis.input.function.expression)
                    .append("\n")
                    .append("y(").append(InputUtils.formatDouble(currentAnalysis.input.x0)).append(") = ")
                    .append(InputUtils.formatDouble(currentAnalysis.input.y0))
                    .append(", [")
                    .append(InputUtils.formatDouble(currentAnalysis.input.x0))
                    .append("; ")
                    .append(InputUtils.formatDouble(currentAnalysis.input.xn))
                    .append("], h = ")
                    .append(InputUtils.formatDouble(currentAnalysis.input.h))
                    .append(", epsilon = ")
                    .append(InputUtils.formatDouble(currentAnalysis.input.epsilon))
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

        private void appendResultDetails(StringBuilder builder, MethodResult result) {
            builder.append(result.method.title).append('\n');
            if (result.valid) {
                builder.append(result.status)
                        .append('\n')
                        .append("max |y_exact - y| = ")
                        .append(InputUtils.formatDouble(result.maxExactError));
                if (!result.method.multistep) {
                    builder.append("\nОценка Рунге = ")
                            .append(InputUtils.formatDouble(result.maxRungeError));
                }
                builder.append('\n').append(result.details);
            } else {
                builder.append("Метод не рассчитан: ").append(result.status);
            }
        }

        private void setStatus(String text, Color color) {
            statusArea.setText(text);
            statusArea.setForeground(color);
            statusArea.setCaretPosition(0);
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
            return 4;
        }

        @Override
        public String getColumnName(int column) {
            switch (column) {
                case 0:
                    return "Метод";
                case 1:
                    return "Рунге";
                case 2:
                    return "max ошибка";
                default:
                    return "Статус";
            }
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            MethodResult result = analysis.results.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return result.method.title;
                case 1:
                    return result.valid && !result.method.multistep ? formatTableNumber(result.maxRungeError) : "н/д";
                case 2:
                    return result.valid ? formatTableNumber(result.maxExactError) : "н/д";
                default:
                    return result.status;
            }
        }
    }

    private static final class ValuesTableModel extends AbstractTableModel {
        private AnalysisResult analysis;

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
            return analysis == null ? 0 : analysis.x.length;
        }

        @Override
        public int getColumnCount() {
            return analysis == null ? 0 : analysis.results.size() + 2;
        }

        @Override
        public String getColumnName(int column) {
            if (column == 0) {
                return "x_i";
            }
            if (column == 1) {
                return "точное y";
            }
            return analysis.results.get(column - 2).method.graphTitle;
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            if (columnIndex == 0) {
                return formatTableNumber(analysis.x[rowIndex]);
            }
            if (columnIndex == 1) {
                return formatTableNumber(analysis.exactY[rowIndex]);
            }
            MethodResult result = analysis.results.get(columnIndex - 2);
            if (!result.valid || rowIndex >= result.y.length) {
                return "";
            }
            return formatTableNumber(result.y[rowIndex]);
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
            if (column > 0 && column < 3) {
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
