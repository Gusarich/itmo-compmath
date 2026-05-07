package app;

import catalog.FunctionCatalog;
import io.ExpressionParser;
import io.InputUtils;
import model.FunctionDef;
import model.IntegrationInput;
import model.IntegrationPlan;
import model.IntegrationResult;
import model.IntegrationSegment;
import model.SingularityPoint;
import solver.IntegrationAnalysis;
import solver.LeftRectangleSolver;
import solver.MidpointRectangleSolver;
import solver.RightRectangleSolver;
import solver.SimpsonSolver;
import solver.TrapezoidSolver;
import view.GraphInterval;
import view.GraphOverlay;
import view.GraphPanel;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import java.awt.*;
import java.util.function.DoubleUnaryOperator;

public final class Lab3App {
    private static final Color APP_BG = new Color(0xF3, 0xF1, 0xEC);
    private static final Color CARD_BG = new Color(0xFB, 0xFA, 0xF7);
    private static final Color BORDER = new Color(0xDC, 0xD8, 0xD1);
    private static final Color TEXT = new Color(0x2A, 0x28, 0x26);
    private static final Color MUTED = new Color(0x6E, 0x69, 0x62);
    private static final Color SUCCESS_COLOR = new Color(21, 128, 61);
    private static final Color WARNING_COLOR = new Color(180, 83, 9);
    private static final Color ERROR_COLOR = new Color(185, 28, 28);
    private static final MethodOption[] METHODS = {
            new MethodOption(Lab3Config.METHOD_LEFT_RECT, "Левые прямоугольники"),
            new MethodOption(Lab3Config.METHOD_RIGHT_RECT, "Правые прямоугольники"),
            new MethodOption(Lab3Config.METHOD_MIDPOINT_RECT, "Средние прямоугольники"),
            new MethodOption(Lab3Config.METHOD_TRAPEZOID, "Трапеции"),
            new MethodOption(Lab3Config.METHOD_SIMPSON, "Симпсона")
    };

    public static void run() {
        SwingUtilities.invokeLater(() -> new Lab3App().show());
    }

    private final JFrame frame;

    private Lab3App() {
        frame = new JFrame("ЛР3. Численное интегрирование");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setContentPane(buildContent());
        frame.setSize(1440, 980);
        frame.setMinimumSize(new Dimension(1180, 820));
        frame.setLocationRelativeTo(null);
    }

    private void show() {
        Rectangle bounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        frame.setBounds(bounds);
        frame.setVisible(true);
    }

    private JComponent buildContent() {
        return new IntegrationTab();
    }

    private static IntegrationResult solveIntegral(IntegrationInput input) {
        if (input.method == Lab3Config.METHOD_LEFT_RECT) return LeftRectangleSolver.solve(input);
        if (input.method == Lab3Config.METHOD_RIGHT_RECT) return RightRectangleSolver.solve(input);
        if (input.method == Lab3Config.METHOD_MIDPOINT_RECT) return MidpointRectangleSolver.solve(input);
        if (input.method == Lab3Config.METHOD_TRAPEZOID) return TrapezoidSolver.solve(input);
        return SimpsonSolver.solve(input);
    }

    private static MethodOption methodById(int id) {
        for (MethodOption option : METHODS) {
            if (option.id == id) return option;
        }
        throw new IllegalArgumentException("Неизвестный номер метода: " + id);
    }

    private static JTextField createField(String value) {
        JTextField field = new JTextField(value, 12);
        field.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        return field;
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

    private static final class WrappingTextArea extends JTextArea {
        @Override
        public Dimension getPreferredSize() {
            Container parent = getParent();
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

    private static JTextArea createHintArea() {
        return createTextArea(2);
    }

    private static JLabel createValueLabel() {
        JLabel label = new JLabel("—");
        label.setForeground(TEXT);
        label.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        return label;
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
        button.setPreferredSize(new Dimension(170, 34));
    }

    private static JPanel createCardPanel(String title, JComponent body) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(true);
        panel.setBackground(CARD_BG);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(14, 14, 14, 14)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(TEXT);
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private static JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BorderLayout(0, 12));
        sidebar.setOpaque(true);
        sidebar.setBackground(APP_BG);
        sidebar.setBorder(new EmptyBorder(4, 4, 4, 4));
        return sidebar;
    }

    private static JPanel createButtonsColumn(JButton... buttons) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(0, 0, 6, 0);
        for (int i = 0; i < buttons.length; i++) {
            JButton button = buttons[i];
            button.setMinimumSize(button.getPreferredSize());
            button.setMaximumSize(button.getPreferredSize());
            gbc.gridy = i;
            gbc.insets = new Insets(0, 0, i + 1 < buttons.length ? 6 : 0, 0);
            panel.add(button, gbc);
        }
        return panel;
    }

    private static JPanel createFormGrid(Object[][] rows) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.NORTHWEST;
        for (int i = 0; i < rows.length; i++) {
            addField(panel, gbc, i, (String) rows[i][0], (Component) rows[i][1]);
        }
        return panel;
    }

    private static JScrollPane createTextAreaScroll(JTextArea area, Dimension preferredSize, Border border) {
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(border);
        scroll.getViewport().setBackground(CARD_BG);
        if (preferredSize != null) {
            scroll.setPreferredSize(preferredSize);
        }
        return scroll;
    }

    private static JPanel createSidebarTop(JComponent... sections) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        for (int i = 0; i < sections.length; i++) {
            sections[i].setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(sections[i]);
            if (i + 1 < sections.length) {
                panel.add(Box.createVerticalStrut(12));
            }
        }
        return panel;
    }

    private static String methodFormulaText(MethodOption method) {
        if (method == null) return "Выберите метод, чтобы увидеть рабочую формулу.";
        if (method.id == Lab3Config.METHOD_LEFT_RECT) {
            return "Левые прямоугольники\n"
                    + "I ≈ h * Σ f(x_i), i = 0..n-1\n"
                    + "h = (b - a) / n\n"
                    + "Лекция: составная формула имеет порядок O(h), поэтому в правиле Рунге используется k = 1.";
        }
        if (method.id == Lab3Config.METHOD_RIGHT_RECT) {
            return "Правые прямоугольники\n"
                    + "I ≈ h * Σ f(x_i), i = 1..n\n"
                    + "h = (b - a) / n\n"
                    + "Лекция: составная формула имеет порядок O(h), поэтому в правиле Рунге используется k = 1.";
        }
        if (method.id == Lab3Config.METHOD_MIDPOINT_RECT) {
            return "Средние прямоугольники\n"
                    + "I ≈ h * Σ f(x_{i-1/2}), i = 1..n\n"
                    + "x_{i-1/2} = (x_{i-1} + x_i) / 2\n"
                    + "Оценка из лекции: |R| <= max|f''(x)| * (b - a)^3 / (24 * n^2)\n"
                    + "Порядок точности O(h^2), в правиле Рунге используется k = 2.";
        }
        if (method.id == Lab3Config.METHOD_TRAPEZOID) {
            return "Трапеции\n"
                    + "I ≈ h * ((f(x_0) + f(x_n)) / 2 + Σ f(x_i), i = 1..n-1)\n"
                    + "h = (b - a) / n\n"
                    + "Оценка из лекции: |R| <= max|f''(x)| * (b - a)^3 / (12 * n^2)\n"
                    + "Порядок точности O(h^2), в правиле Рунге используется k = 2.";
        }
        return "Симпсона\n"
                + "I ≈ (h / 3) * (f(x_0) + f(x_n) + 4 * Σ f(x_i) по нечётным i + 2 * Σ f(x_i) по чётным i)\n"
                + "n должно быть чётным, h = (b - a) / n\n"
                + "Оценка из лекции: |R| <= max|f''''(x)| * (b - a)^5 / (180 * n^4)\n"
                + "Порядок точности O(h^4), в правиле Рунге используется k = 4.";
    }

    private static String rungeAlgorithmText() {
        return "Алгоритм последовательного уточнения\n"
                + "1. Программа стартует с n = 4.\n"
                + "2. Сначала считает I(h), затем I(h/2) при удвоении числа разбиений.\n"
                + "3. Оценка по правилу Рунге: R ≈ |I(h/2) - I(h)| / (2^k - 1).\n"
                + "4. Если R > eps, число разбиений снова удваивается.\n"
                + "5. Если R <= eps, за ответ принимается I(h/2), округленное в соответствии с требуемой точностью eps.\n"
                + "6. На экран выводятся I(h), I(h/2), округленное значение, число разбиений, шаг и оценка Рунге.\n"
                + "   Для встроенных функций дополнительно показывается точное значение и погрешности.\n"
                + "7. Если на интервале есть разрыв, программа учитывает его автоматически.";
    }

    public static double[] presetIntegrationBounds(FunctionDef function) {
        return new double[]{function.previewMin, function.previewMax};
    }

    private static void addChangeListener(JTextField field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                action.run();
            }
        });
    }

    private static void addField(JPanel panel, GridBagConstraints gbc, int row, String label, Component component) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setForeground(MUTED);
        fieldLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        panel.add(fieldLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(component, gbc);
    }

    private static JLabel createResultLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        return label;
    }

    private static void addResultRow(JPanel panel, GridBagConstraints gbc, int row, String label, JLabel value) {
        addResultRow(panel, gbc, row, createResultLabel(label), value);
    }

    private static void addResultRow(JPanel panel, GridBagConstraints gbc, int row, JLabel label, JLabel value) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(value, gbc);
    }

    private static JPanel createResultGrid(Object[][] rows) {
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < rows.length; i++) {
            Object label = rows[i][0];
            if (label instanceof JLabel resultLabel) {
                addResultRow(grid, gbc, i, resultLabel, (JLabel) rows[i][1]);
            } else {
                addResultRow(grid, gbc, i, (String) label, (JLabel) rows[i][1]);
            }
        }
        return grid;
    }

    private static void clearLabels(JLabel... labels) {
        for (JLabel label : labels) {
            label.setText("—");
        }
    }

    private static String formatDisplayDouble(double value) {
        return Double.isFinite(value) ? InputUtils.formatDouble(value) : "—";
    }

    private static String formatRoundedApproximation(IntegrationResult result, double eps) {
        if (!result.converged || !Double.isFinite(result.approximate)) {
            return "—";
        }
        return InputUtils.formatRoundedToTolerance(result.approximate, eps);
    }

    private static String formatRelativeError(double value) {
        if (Double.isNaN(value)) return "—";
        return InputUtils.formatDouble(value);
    }

    private static JPanel createSelectionBody(JPanel grid, JTextArea hintArea) {
        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setOpaque(false);
        body.add(grid, BorderLayout.NORTH);
        JScrollPane hintScroll = createTextAreaScroll(hintArea, new Dimension(260, 76), BorderFactory.createEmptyBorder());
        body.add(hintScroll, BorderLayout.CENTER);
        return body;
    }

    private static JPanel createActionsBody(JTextArea statusLabel, JButton... buttons) {
        JPanel actionsBody = new JPanel();
        actionsBody.setLayout(new BoxLayout(actionsBody, BoxLayout.Y_AXIS));
        actionsBody.setOpaque(false);

        JPanel buttonsColumn = createButtonsColumn(buttons);
        buttonsColumn.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionsBody.add(buttonsColumn);

        statusLabel.setBorder(new EmptyBorder(8, 0, 0, 0));
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionsBody.add(statusLabel);
        return actionsBody;
    }

    private static FunctionOption[] buildFunctionOptions() {
        FunctionDef[] functions = FunctionCatalog.getAll();
        FunctionOption[] options = new FunctionOption[functions.length + 1];
        for (int i = 0; i < functions.length; i++) {
            options[i] = FunctionOption.builtin(functions[i]);
        }
        options[functions.length] = FunctionOption.custom();
        return options;
    }

    private static double[] parseSingularPoints(String text) {
        String trimmed = text == null ? "" : text.trim();
        if (trimmed.isEmpty()) {
            return new double[0];
        }
        String[] parts = trimmed.split(";");
        double[] result = new double[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = InputUtils.parseDoubleToken(parts[i], "Особые точки");
        }
        return result;
    }

    private abstract static class BaseTab extends JPanel {
        final JTextArea hintArea = createHintArea();
        final JTextArea statusLabel = createStatusArea();
        final GraphPanel graphPanel = new GraphPanel();

        BaseTab() {
            setLayout(new BorderLayout(12, 12));
            setBackground(APP_BG);
            setBorder(new EmptyBorder(12, 12, 12, 12));
            graphPanel.setBorder(new CompoundBorder(
                    new LineBorder(BORDER, 1, true),
                    new EmptyBorder(10, 10, 10, 10)));
        }

        void setStatus(String text, Color color) {
            statusLabel.setForeground(color);
            statusLabel.setText(text);
        }

        void finishLayout(JPanel sidebar) {
            JComponent resultPanel = createResultPanel();
            JScrollPane resultScroll = new JScrollPane(resultPanel);
            resultScroll.setBorder(BorderFactory.createEmptyBorder());
            resultScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            resultScroll.getVerticalScrollBar().setUnitIncrement(16);
            resultScroll.getViewport().setBackground(APP_BG);
            sidebar.add(resultScroll, BorderLayout.CENTER);
            sidebar.setPreferredSize(new Dimension(560, 0));

            JPanel content = new JPanel(new BorderLayout(12, 0));
            content.setOpaque(false);
            content.add(sidebar, BorderLayout.WEST);
            content.add(graphPanel, BorderLayout.CENTER);
            add(content, BorderLayout.CENTER);
        }

        abstract JComponent createResultPanel();
    }

    private abstract static class BaseResultPanel extends JPanel {
        final JLabel stateValue = createValueLabel();
        final JTextArea detailsArea = createHintArea();
        final JPanel contentPanel = new JPanel(new BorderLayout(0, 12));

        BaseResultPanel(String title) {
            setLayout(new BorderLayout(0, 12));
            setOpaque(true);
            setBackground(CARD_BG);
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setBorder(new CompoundBorder(
                    new LineBorder(BORDER, 1, true),
                    new EmptyBorder(14, 14, 14, 14)));

            JLabel titleLabel = new JLabel(title);
            titleLabel.setForeground(TEXT);
            titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));

            contentPanel.setOpaque(false);
            add(titleLabel, BorderLayout.NORTH);
            add(contentPanel, BorderLayout.CENTER);
        }

        void setDetails(String text) {
            detailsArea.setText(text);
        }
    }

    private static final class IntegrationResultPanel extends BaseResultPanel {
        final JLabel exactLabel = createResultLabel("I точное");
        final JLabel absErrorLabel = createResultLabel("|Iточн - Iприб|");
        final JLabel relErrorLabel = createResultLabel("Относительная погрешность δ");
        final JLabel approximateValue = createValueLabel();
        final JLabel roundedApproximationValue = createValueLabel();
        final JLabel previousApproximationValue = createValueLabel();
        final JLabel exactValue = createValueLabel();
        final JLabel absErrorValue = createValueLabel();
        final JLabel relErrorValue = createValueLabel();
        final JLabel partitionsValue = createValueLabel();
        final JLabel refinementsValue = createValueLabel();
        final JLabel rungeValue = createValueLabel();
        final JLabel stepValue = createValueLabel();

        IntegrationResultPanel() {
            super("Результат");
            JPanel grid = createResultGrid(new Object[][]{
                    {"I приближенное", approximateValue},
                    {"I округленное по eps", roundedApproximationValue},
                    {"I(h) предыдущее", previousApproximationValue},
                    {exactLabel, exactValue},
                    {absErrorLabel, absErrorValue},
                    {relErrorLabel, relErrorValue},
                    {"Число разбиений n", partitionsValue},
                    {"Число уточнений", refinementsValue},
                    {"Оценка Рунге", rungeValue},
                    {"Шаг h", stepValue},
                    {"Состояние", stateValue}
            });
            contentPanel.add(grid, BorderLayout.NORTH);
            detailsArea.setRows(3);
            detailsArea.setFocusable(false);
            JPanel detailsPanel = new JPanel(new BorderLayout());
            detailsPanel.setOpaque(false);
            detailsPanel.setBorder(new EmptyBorder(8, 0, 0, 0));
            detailsPanel.add(detailsArea, BorderLayout.CENTER);
            contentPanel.add(detailsPanel, BorderLayout.SOUTH);
        }

        void showResult(IntegrationResult result, double eps, boolean showExact) {
            approximateValue.setText(formatDisplayDouble(result.approximate));
            roundedApproximationValue.setText(formatRoundedApproximation(result, eps));
            previousApproximationValue.setText(formatDisplayDouble(result.previousApproximation));
            exactValue.setText(showExact ? formatDisplayDouble(result.exact) : "—");
            absErrorValue.setText(showExact ? formatDisplayDouble(result.absoluteError) : "—");
            relErrorValue.setText(showExact ? formatRelativeError(result.relativeError) : "—");
            exactLabel.setVisible(showExact);
            exactValue.setVisible(showExact);
            absErrorLabel.setVisible(showExact);
            absErrorValue.setVisible(showExact);
            relErrorLabel.setVisible(showExact);
            relErrorValue.setVisible(showExact);
            partitionsValue.setText(Long.toString(result.partitions));
            refinementsValue.setText(Long.toString(result.refinements));
            rungeValue.setText(formatDisplayDouble(result.rungeEstimate));
            stepValue.setText(formatDisplayDouble(result.step));
            stateValue.setText(result.converged ? "Точность достигнута" : "Достигнут лимит уточнений");
            setDetails(result.note);
        }

        void clear() {
            clearLabels(
                    approximateValue,
                    roundedApproximationValue,
                    previousApproximationValue,
                    exactValue,
                    absErrorValue,
                    relErrorValue,
                    partitionsValue,
                    refinementsValue,
                    rungeValue,
                    stepValue,
                    stateValue);
            setDetails(" ");
        }
    }

    private static final class IntegrationTab extends BaseTab {
        private final JComboBox<FunctionOption> functionBox = new JComboBox<>(buildFunctionOptions());
        private final JComboBox<MethodOption> methodBox = new JComboBox<>(METHODS);
        private final JTextField customExpressionField = createField("sin(x) + x^2");
        private final JTextField aField = createField("2");
        private final JTextField bField = createField("4");
        private final JTextField epsField = createField("0.001");
        private final IntegrationResultPanel resultPanel = new IntegrationResultPanel();
        private final JTextArea formulaArea = createTextArea(9);
        private final JPanel customFunctionPanel;

        IntegrationTab() {
            functionBox.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
            methodBox.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
            formulaArea.setRows(9);

            JPanel selectionFields = createFormGrid(new Object[][]{
                    {"Функция", functionBox},
                    {"Метод", methodBox}
            });
            customFunctionPanel = createCustomFunctionBody();
            customFunctionPanel.setBorder(new EmptyBorder(4, 0, 0, 0));
            customFunctionPanel.setVisible(false);

            JPanel selectionBody = new JPanel(new BorderLayout(0, 8));
            selectionBody.setOpaque(false);
            selectionBody.add(selectionFields, BorderLayout.NORTH);

            JPanel selectionCenter = new JPanel();
            selectionCenter.setLayout(new BoxLayout(selectionCenter, BoxLayout.Y_AXIS));
            selectionCenter.setOpaque(false);
            customFunctionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
            hintArea.setAlignmentX(Component.LEFT_ALIGNMENT);
            selectionCenter.add(customFunctionPanel);
            selectionCenter.add(hintArea);
            selectionBody.add(selectionCenter, BorderLayout.CENTER);

            JPanel parametersGrid = createFormGrid(new Object[][]{
                    {"Левая граница a", aField},
                    {"Правая граница b", bField},
                    {"Точность eps", epsField}
            });

            JButton solveButton = createButton("Решить");
            makeActionButtonCompact(solveButton);
            JPanel actionsBody = createActionsBody(statusLabel, solveButton);

            JPanel selectionCard = createCardPanel("Выбор задачи", selectionBody);
            JPanel parametersCard = createCardPanel("Численные параметры", parametersGrid);
            JPanel actionsCard = createCardPanel("Действия", actionsBody);

            JPanel sidebar = createSidebar();
            sidebar.add(
                    createSidebarTop(
                            selectionCard,
                            parametersCard,
                            actionsCard),
                    BorderLayout.NORTH);
            finishLayout(sidebar);

            functionBox.addActionListener(e -> {
                applyPresetBoundsForSelection();
                updateCustomCardVisibility();
                updateHint();
                refreshPreview(true);
            });
            methodBox.addActionListener(e -> updateFormulaPanel());
            addChangeListener(aField, () -> refreshPreview(false));
            addChangeListener(bField, () -> refreshPreview(false));
            addChangeListener(customExpressionField, () -> {
                updateHint();
                refreshPreview(false);
            });
            solveButton.addActionListener(e -> solveTask());

            updateCustomCardVisibility();
            updateHint();
            updateFormulaPanel();
            refreshPreview(false);
            resultPanel.clear();
        }

        @Override
        JComponent createResultPanel() {
            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            panel.setOpaque(false);

            resultPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

            panel.add(resultPanel);
            return panel;
        }

        private JPanel createCustomFunctionBody() {
            JPanel fields = createFormGrid(new Object[][]{
                    {"f(x)", customExpressionField}
            });

            JPanel body = new JPanel(new BorderLayout(0, 8));
            body.setOpaque(false);
            body.add(fields, BorderLayout.NORTH);
            return body;
        }

        private FunctionDef resolveSelectedFunction() {
            FunctionOption selected = (FunctionOption) functionBox.getSelectedItem();
            if (selected == null) {
                throw new IllegalArgumentException("Не удалось определить выбранную функцию.");
            }
            if (!selected.custom) {
                return selected.function;
            }

            String expression = customExpressionField.getText().trim();
            double[] previewRange = currentPreviewRange();
            ExpressionParser.parse(expression, "f(x)");
            return FunctionDef.custom(expression, previewRange[0], previewRange[1]);
        }

        private void applyPresetBoundsForSelection() {
            FunctionOption selected = (FunctionOption) functionBox.getSelectedItem();
            if (selected == null || selected.custom) {
                return;
            }
            double[] bounds = presetIntegrationBounds(selected.function);
            aField.setText(InputUtils.formatDouble(bounds[0]));
            bField.setText(InputUtils.formatDouble(bounds[1]));
        }

        private double[] currentPreviewRange() {
            try {
                double a = InputUtils.parseDoubleToken(aField.getText().trim(), "Левая граница a");
                double b = InputUtils.parseDoubleToken(bField.getText().trim(), "Правая граница b");
                double padding = a < b ? Math.max((b - a) * 0.16, 0.35) : 1.0;
                return new double[]{Math.min(a, b) - padding, Math.max(a, b) + padding};
            } catch (IllegalArgumentException e) {
                return new double[]{-5.0, 5.0};
            }
        }

        private void updateHint() {
            FunctionOption selected = (FunctionOption) functionBox.getSelectedItem();
            if (selected == null) {
                hintArea.setText("");
                return;
            }
            try {
                FunctionDef function = selected.custom ? resolveSelectedFunction() : selected.function;
                String text = "f(x) = " + function.formula;
                if (function.exactValueKnown) {
                    text += "\nF(x) = " + function.primitiveFormula;
                }
                hintArea.setText(text);
            } catch (IllegalArgumentException e) {
                hintArea.setText("Введите корректное выражение f(x): " + e.getMessage());
            }
        }

        private void updateCustomCardVisibility() {
            FunctionOption selected = (FunctionOption) functionBox.getSelectedItem();
            customFunctionPanel.setVisible(selected != null && selected.custom);
            revalidate();
            repaint();
        }

        private void updateFormulaPanel() {
            MethodOption method = (MethodOption) methodBox.getSelectedItem();
            formulaArea.setText(methodFormulaText(method) + "\n\n" + rungeAlgorithmText());
            formulaArea.setCaretPosition(0);
        }

        private void clearState() {
            resultPanel.clear();
        }

        private void refreshPreview(boolean announce) {
            clearState();
            try {
                FunctionDef function = resolveSelectedFunction();
                showPreview(function);
                if (announce) {
                    setStatus("Выбрана новая функция. Предпросмотр обновлен.", MUTED);
                }
            } catch (IllegalArgumentException e) {
                graphPanel.showMessage("Предпросмотр недоступен: " + e.getMessage());
                if (announce) {
                    setStatus(e.getMessage(), WARNING_COLOR);
                }
            }
        }

        private void showPreview(FunctionDef function) {
            try {
                double a = InputUtils.parseDoubleToken(aField.getText().trim(), "Левая граница a");
                double b = InputUtils.parseDoubleToken(bField.getText().trim(), "Правая граница b");
                if (a >= b) {
                    graphPanel.showFunction(function, function.previewMin, function.previewMax, GraphOverlay.empty());
                    return;
                }
                IntegrationPlan plan = null;
                try {
                    plan = IntegrationAnalysis.resolvePlan(function, a, b);
                } catch (IllegalArgumentException ignored) {
                    // For preview keep the user-selected interval visible even if it is not integrable.
                }
                showPlanPreview(function, a, b, plan);
            } catch (IllegalArgumentException e) {
                graphPanel.showFunction(function, function.previewMin, function.previewMax, GraphOverlay.empty());
            }
        }

        private void showPlanPreview(FunctionDef function, double a, double b, IntegrationPlan plan) {
            double padding = Math.max((b - a) * 0.16, 0.35);
            double plotMin = Math.min(function.previewMin, a - padding);
            double plotMax = Math.max(function.previewMax, b + padding);
            graphPanel.showFunction(function, plotMin, plotMax, buildGraphOverlay(a, b, plan));
        }

        private GraphOverlay buildGraphOverlay(double a, double b, IntegrationPlan plan) {
            java.util.List<GraphInterval> effectiveIntervals = new java.util.ArrayList<>();
            java.util.List<Double> singularityPoints = new java.util.ArrayList<>();
            if (plan != null) {
                for (IntegrationSegment segment : plan.segments) {
                    if (segment.right - segment.left > Lab3Config.ZERO_EPS) {
                        effectiveIntervals.add(new GraphInterval(segment.left, segment.right));
                    }
                }
                for (SingularityPoint singularity : plan.singularities) {
                    singularityPoints.add(singularity.point);
                    if (singularity.principalValue && singularity.principalValueRadius > Lab3Config.ZERO_EPS) {
                        effectiveIntervals.add(new GraphInterval(
                                singularity.point - singularity.principalValueRadius,
                                singularity.point + singularity.principalValueRadius));
                    }
                }
            }
            return new GraphOverlay(a, b, effectiveIntervals, singularityPoints);
        }

        private void solveTask() {
            try {
                FunctionDef function = resolveSelectedFunction();
                MethodOption method = (MethodOption) methodBox.getSelectedItem();
                if (method == null) {
                    throw new IllegalArgumentException("Не удалось определить метод интегрирования.");
                }

                IntegrationInput input = new IntegrationInput(
                        function,
                        method.id,
                        InputUtils.parseDoubleToken(aField.getText().trim(), "Левая граница a"),
                        InputUtils.parseDoubleToken(bField.getText().trim(), "Правая граница b"),
                        InputUtils.parseDoubleToken(epsField.getText().trim(), "Точность eps"));

                IntegrationPlan plan = IntegrationAnalysis.resolvePlan(function, input.a, input.b);
                showPlanPreview(input.function, input.a, input.b, plan);
                IntegrationResult result = solveIntegral(input);
                resultPanel.showResult(result, input.eps, function.exactValueKnown);
                setStatus(
                        result.converged
                                ? "Интеграл вычислен с требуемой точностью."
                                : "Получено приближение, но лимит уточнений исчерпан. Попробуйте другой метод или меньшую точность.",
                        result.converged ? SUCCESS_COLOR : WARNING_COLOR);
            } catch (IllegalArgumentException e) {
                setStatus(e.getMessage(), ERROR_COLOR);
            }
        }

    }

    private static final class MethodOption {
        final int id;
        final String name;

        MethodOption(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private static final class FunctionOption {
        final FunctionDef function;
        final boolean custom;
        final String label;

        private FunctionOption(FunctionDef function, boolean custom, String label) {
            this.function = function;
            this.custom = custom;
            this.label = label;
        }

        static FunctionOption builtin(FunctionDef function) {
            return new FunctionOption(function, false, function.formula);
        }

        static FunctionOption custom() {
            return new FunctionOption(null, true, "Пользовательская функция");
        }

        @Override
        public String toString() {
            return label;
        }
    }

}
