import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

final class Lab2App {
    private static final Color APP_BG = new Color(0xF3, 0xF1, 0xEC);
    private static final Color CARD_BG = new Color(0xFB, 0xFA, 0xF7);
    private static final Color BORDER = new Color(0xDC, 0xD8, 0xD1);
    private static final Color TEXT = new Color(0x2A, 0x28, 0x26);
    private static final Color MUTED = new Color(0x6E, 0x69, 0x62);
    private static final Color SUCCESS_COLOR = new Color(21, 128, 61);
    private static final Color WARNING_COLOR = new Color(180, 83, 9);
    private static final Color ERROR_COLOR = new Color(185, 28, 28);
    private static final MethodOption[] EQUATION_METHODS = {
            new MethodOption(Lab2Config.METHOD_CHORD, "Метод хорд"),
            new MethodOption(Lab2Config.METHOD_SECANT, "Метод секущих"),
            new MethodOption(Lab2Config.METHOD_SIMPLE_ITERATION, "Метод простой итерации")
    };

    static void run() {
        SwingUtilities.invokeLater(() -> new Lab2App().show());
    }

    private final JFrame frame;

    private Lab2App() {
        frame = new JFrame("ЛР2. Нелинейные уравнения и системы");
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
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        tabs.setBackground(APP_BG);
        tabs.addTab("Нелинейное уравнение", new EquationTab());
        tabs.addTab("Система уравнений", new SystemTab());
        return tabs;
    }

    private static EquationSolution solveEquation(EquationInput input, EquationIntervalAnalysis analysis) {
        if (input.method == Lab2Config.METHOD_CHORD) return ChordSolver.solve(input, analysis);
        if (input.method == Lab2Config.METHOD_SECANT) return SecantSolver.solve(input, analysis);
        return SimpleIterationSolver.solve(input, analysis);
    }

    private static void validateEquationInput(EquationInput input) {
        if (input.a >= input.b) throw new IllegalArgumentException("Левая граница должна быть меньше правой");
        if (input.eps <= 0) throw new IllegalArgumentException("eps должен быть больше 0");
        if (input.maxIter <= 0) throw new IllegalArgumentException("M должен быть больше 0");
    }

    private static void validateSystemInput(SystemInput input) {
        if (input.eps <= 0) throw new IllegalArgumentException("eps должен быть больше 0");
        if (input.maxIter <= 0) throw new IllegalArgumentException("M должен быть больше 0");
    }

    private static MethodOption equationMethodById(int id) {
        for (MethodOption option : EQUATION_METHODS) {
            if (option.id == id) return option;
        }
        throw new IllegalArgumentException("Для варианта 10 метод " + id + " не предусмотрен");
    }

    private static JTextField createField(String value) {
        JTextField field = new JTextField(value, 12);
        field.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        return field;
    }

    private static File inputFileFromField(JTextField fileField) {
        String path = fileField.getText().trim();
        if (path.isEmpty()) throw new IllegalArgumentException("Введите имя файла");
        return new File(path);
    }

    private static File outputFileFromField(JTextField fileField) {
        String path = fileField.getText().trim();
        if (path.isEmpty()) throw new IllegalArgumentException("Введите имя файла для сохранения");
        return new File(path);
    }

    private static JTextArea createTextArea(int rows) {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setRows(rows);
        area.setOpaque(false);
        area.setBorder(null);
        area.setForeground(MUTED);
        area.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        return area;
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

    private static JPanel createTwoColumnRow(JComponent left, JComponent right) {
        JPanel panel = new JPanel(new GridLayout(1, 2, 12, 0));
        panel.setOpaque(false);
        panel.add(left);
        panel.add(right);
        return panel;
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

    private static void addResultRow(JPanel panel, GridBagConstraints gbc, int row, String label, JLabel value) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel(label), gbc);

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
            addResultRow(grid, gbc, i, (String) rows[i][0], (JLabel) rows[i][1]);
        }
        return grid;
    }

    private static void clearLabels(JLabel... labels) {
        for (JLabel label : labels) {
            label.setText("—");
        }
    }

    private static void appendLine(StringBuilder builder, String label, String value) {
        builder.append(label).append(" = ").append(value).append('\n');
    }

    private static JPanel createSelectionBody(JPanel grid, JTextArea hintArea) {
        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setOpaque(false);
        body.add(grid, BorderLayout.NORTH);
        JScrollPane hintScroll = createTextAreaScroll(hintArea, new Dimension(260, 58), BorderFactory.createEmptyBorder());
        body.add(hintScroll, BorderLayout.CENTER);
        return body;
    }

    private static JPanel createFileBody(JTextField inputFileField, JTextField outputFileField, String noteText, JButton loadButton) {
        JPanel fileGrid = createFormGrid(new Object[][]{
                {"Файл ввода", inputFileField},
                {"Файл вывода", outputFileField}
        });

        JTextArea fileNote = createHintArea();
        fileNote.setRows(2);
        fileNote.setText(noteText);

        JPanel loadRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        loadRow.setOpaque(false);
        loadRow.add(loadButton);

        JPanel fileBody = new JPanel(new BorderLayout(0, 10));
        fileBody.setOpaque(false);
        fileBody.add(fileGrid, BorderLayout.NORTH);
        fileBody.add(fileNote, BorderLayout.CENTER);
        fileBody.add(loadRow, BorderLayout.SOUTH);
        return fileBody;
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
            sidebar.add(createResultPanel(), BorderLayout.CENTER);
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

    private static final class EquationResultPanel extends BaseResultPanel {
        final JLabel rootValue = createValueLabel();
        final JLabel functionValue = createValueLabel();
        final JLabel iterationsValue = createValueLabel();
        final JLabel diffValue = createValueLabel();

        EquationResultPanel() {
            super("Результат");
            JPanel grid = createResultGrid(new Object[][]{
                    {"Корень x", rootValue},
                    {"f(x)", functionValue},
                    {"Итерации", iterationsValue},
                    {"|x_k - x_(k-1)|", diffValue},
                    {"Состояние", stateValue}
            });

            contentPanel.add(grid, BorderLayout.NORTH);
        }

        void showResult(EquationSolution result) {
            rootValue.setText(InputUtils.formatDouble(result.root));
            functionValue.setText(InputUtils.formatDouble(result.functionValue));
            iterationsValue.setText(Long.toString(result.iterations));
            diffValue.setText(InputUtils.formatDouble(result.lastDiff));
            stateValue.setText(result.converged ? "Сошлось" : "Точность не достигнута");
        }

        void clear() {
            clearLabels(rootValue, functionValue, iterationsValue, diffValue, stateValue);
        }
    }

    private static final class SystemResultPanel extends BaseResultPanel {
        final JLabel xValue = createValueLabel();
        final JLabel yValue = createValueLabel();
        final JLabel iterationsValue = createValueLabel();
        final JLabel dxValue = createValueLabel();
        final JLabel dyValue = createValueLabel();
        final JLabel f1Value = createValueLabel();
        final JLabel f2Value = createValueLabel();

        SystemResultPanel() {
            super("Результат");
            JPanel grid = createResultGrid(new Object[][]{
                    {"x", xValue},
                    {"y", yValue},
                    {"Итерации", iterationsValue},
                    {"dx", dxValue},
                    {"dy", dyValue},
                    {"F1(x, y)", f1Value},
                    {"F2(x, y)", f2Value},
                    {"Состояние", stateValue}
            });

            contentPanel.add(grid, BorderLayout.NORTH);
        }

        void showResult(SystemSolution result) {
            xValue.setText(InputUtils.formatDouble(result.x));
            yValue.setText(InputUtils.formatDouble(result.y));
            iterationsValue.setText(Long.toString(result.iterations));
            dxValue.setText(InputUtils.formatDouble(result.dx));
            dyValue.setText(InputUtils.formatDouble(result.dy));
            f1Value.setText(InputUtils.formatDouble(result.f1));
            f2Value.setText(InputUtils.formatDouble(result.f2));
            stateValue.setText(result.converged ? "Сошлось" : "Точность не достигнута");
        }

        void clear() {
            clearLabels(xValue, yValue, iterationsValue, dxValue, dyValue, f1Value, f2Value, stateValue);
        }
    }

    private final class EquationTab extends BaseTab {
        private final JComboBox<EquationDef> equationBox = new JComboBox<>(EquationCatalog.getAll());
        private final JComboBox<MethodOption> methodBox = new JComboBox<>(EQUATION_METHODS);
        private final JTextField aField = createField("0");
        private final JTextField bField = createField("1");
        private final JTextField epsField = createField("0.001");
        private final JTextField maxIterField = createField("1000");
        private final JTextField inputFileField = createField("equation.txt");
        private final JTextField outputFileField = createField("equation-result.txt");
        private final EquationResultPanel resultPanel = new EquationResultPanel();
        private EquationInput lastInput;
        private EquationIntervalAnalysis lastAnalysis;
        private EquationSolution lastResult;

        EquationTab() {
            equationBox.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
            methodBox.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));

            JPanel selectionBody = createSelectionBody(
                    createFormGrid(new Object[][]{
                            {"Уравнение", equationBox},
                            {"Метод", methodBox}
                    }),
                    hintArea);

            JPanel parametersGrid = createFormGrid(new Object[][]{
                    {"Левая граница a", aField},
                    {"Правая граница b", bField},
                    {"Точность eps", epsField},
                    {"Макс. итераций M", maxIterField}
            });

            JButton loadButton = createButton("Загрузить из файла");
            JButton saveButton = createButton("Сохранить");
            JButton solveButton = createButton("Решить");
            makeActionButtonCompact(solveButton);
            makeActionButtonCompact(saveButton);

            JPanel fileBody = createFileBody(
                    inputFileField,
                    outputFileField,
                    "Ввод: equationId methodId a b eps M",
                    loadButton);

            JPanel actionsBody = createActionsBody(statusLabel, solveButton, saveButton);

            JPanel selectionCard = createCardPanel("Выбор задачи", selectionBody);
            JPanel parametersCard = createCardPanel("Численные параметры", parametersGrid);
            JPanel fileCard = createCardPanel("Загрузка из файла", fileBody);
            JPanel actionsCard = createCardPanel("Действия", actionsBody);

            JPanel sidebar = createSidebar();
            sidebar.add(
                    createSidebarTop(
                            selectionCard,
                            parametersCard,
                            createTwoColumnRow(fileCard, actionsCard)),
                    BorderLayout.NORTH);
            finishLayout(sidebar);

            equationBox.addActionListener(e -> {
                updateHint();
                refreshEquationPreview(true);
            });
            addChangeListener(aField, () -> refreshEquationPreview(false));
            addChangeListener(bField, () -> refreshEquationPreview(false));
            loadButton.addActionListener(e -> loadFromFile());
            solveButton.addActionListener(e -> solveTask());
            saveButton.addActionListener(e -> saveResult());

            updateHint();
            refreshEquationPreview(false);
        }

        private void updateHint() {
            EquationDef equation = (EquationDef) equationBox.getSelectedItem();
            hintArea.setText(equation == null ? "" : equation.hint);
        }

        @Override
        JComponent createResultPanel() {
            return resultPanel;
        }

        private void clearState() {
            resultPanel.clear();
            lastInput = null;
            lastAnalysis = null;
            lastResult = null;
        }

        private void refreshEquationPreview(boolean announce) {
            EquationDef equation = (EquationDef) equationBox.getSelectedItem();
            if (equation == null) return;

            clearState();
            double[] bounds = tryReadPreviewBounds();
            if (bounds != null) {
                graphPanel.showEquation(equation, bounds[0], bounds[1], null);
            }
            if (announce) {
                setStatus("Выбрано новое уравнение. График обновлен.", MUTED);
            }
        }

        private double[] tryReadPreviewBounds() {
            try {
                double a = InputUtils.parseDoubleToken(aField.getText().trim());
                double b = InputUtils.parseDoubleToken(bField.getText().trim());
                if (a >= b) return null;
                return new double[]{a, b};
            } catch (IllegalArgumentException e) {
                return null;
            }
        }

        private void solveTask() {
            try {
                EquationDef equation = (EquationDef) equationBox.getSelectedItem();
                MethodOption method = (MethodOption) methodBox.getSelectedItem();
                if (equation == null || method == null) {
                    throw new IllegalArgumentException("Не удалось определить уравнение или метод");
                }

                EquationInput input = new EquationInput(
                        equation,
                        method.id,
                        InputUtils.parseDoubleToken(aField.getText().trim()),
                        InputUtils.parseDoubleToken(bField.getText().trim()),
                        InputUtils.parseDoubleToken(epsField.getText().trim()),
                        InputUtils.parseLongToken(maxIterField.getText().trim()));
                validateEquationInput(input);

                graphPanel.showEquation(input.equation, input.a, input.b, null);
                EquationIntervalAnalysis analysis = EquationAnalysis.analyzeInterval(input.equation, input.a, input.b);
                EquationSolution result = solveEquation(input, analysis);
                graphPanel.showEquation(input.equation, input.a, input.b, result.root);
                resultPanel.showResult(result);
                lastInput = input;
                lastAnalysis = analysis;
                lastResult = result;
                setStatus(result.converged ? "Решение получено." : "Решение найдено, но требуемая точность не достигнута.",
                        result.converged ? SUCCESS_COLOR : WARNING_COLOR);
            } catch (IllegalArgumentException e) {
                setStatus(e.getMessage(), ERROR_COLOR);
            }
        }

        private void loadFromFile() {
            try (Scanner fin = new Scanner(inputFileFromField(inputFileField))) {
                if (!fin.hasNext()) throw new IllegalArgumentException("Файл пуст");
                EquationDef equation = EquationCatalog.byId((int) InputUtils.parseLongToken(fin.next()));
                if (!fin.hasNext()) throw new IllegalArgumentException("В файле нет methodId");
                MethodOption method = equationMethodById((int) InputUtils.parseLongToken(fin.next()));
                if (!fin.hasNext()) throw new IllegalArgumentException("В файле нет a");
                double a = InputUtils.parseDoubleToken(fin.next());
                if (!fin.hasNext()) throw new IllegalArgumentException("В файле нет b");
                double b = InputUtils.parseDoubleToken(fin.next());
                if (!fin.hasNext()) throw new IllegalArgumentException("В файле нет eps");
                double eps = InputUtils.parseDoubleToken(fin.next());
                if (!fin.hasNext()) throw new IllegalArgumentException("В файле нет M");
                long maxIter = InputUtils.parseLongToken(fin.next());
                if (fin.hasNext()) throw new IllegalArgumentException("В файле лишние данные после M");

                equationBox.setSelectedItem(equation);
                methodBox.setSelectedItem(method);
                aField.setText(InputUtils.formatDouble(a));
                bField.setText(InputUtils.formatDouble(b));
                epsField.setText(InputUtils.formatDouble(eps));
                maxIterField.setText(Long.toString(maxIter));
                setStatus("Параметры загружены из файла.", MUTED);
            } catch (FileNotFoundException e) {
                setStatus("Файл не найден: " + inputFileField.getText().trim(), ERROR_COLOR);
            } catch (IllegalArgumentException e) {
                setStatus(e.getMessage(), ERROR_COLOR);
            }
        }

        private void saveResult() {
            try {
                if (lastInput == null || lastAnalysis == null || lastResult == null) {
                    throw new IllegalArgumentException("Сначала получите решение, затем сохраняйте результат");
                }

                File output = outputFileFromField(outputFileField);
                try (Writer writer = new OutputStreamWriter(new FileOutputStream(output), StandardCharsets.UTF_8)) {
                    writer.write(buildEquationReport(lastInput, lastAnalysis, lastResult));
                }
                setStatus("Результат сохранен в файл.", SUCCESS_COLOR);
            } catch (IOException e) {
                setStatus("Не удалось сохранить файл: " + e.getMessage(), ERROR_COLOR);
            } catch (IllegalArgumentException e) {
                setStatus(e.getMessage(), ERROR_COLOR);
            }
        }

        private String buildEquationReport(EquationInput input, EquationIntervalAnalysis analysis, EquationSolution result) {
            StringBuilder builder = new StringBuilder();
            builder.append("Уравнение: ").append(input.equation.formula).append('\n');
            builder.append("Метод: ").append(equationMethodById(input.method).name).append('\n');
            builder.append("Интервал: [")
                    .append(InputUtils.formatDouble(input.a))
                    .append("; ")
                    .append(InputUtils.formatDouble(input.b))
                    .append("]\n");
            appendLine(builder, "eps", InputUtils.formatDouble(input.eps));
            appendLine(builder, "M", Long.toString(input.maxIter));
            appendLine(builder, "Корень x", InputUtils.formatDouble(result.root));
            appendLine(builder, "f(x)", InputUtils.formatDouble(result.functionValue));
            appendLine(builder, "Итерации", Long.toString(result.iterations));
            appendLine(builder, "|x_k - x_(k-1)|", InputUtils.formatDouble(result.lastDiff));
            appendLine(builder, "Состояние", result.converged ? "Сошлось" : "Точность не достигнута");

            boolean endpointRoot = result.iterations == 0 && (analysis.leftIsRoot || analysis.rightIsRoot);
            if (endpointRoot) {
                appendLine(builder, "Детали", "Корень совпадает с одной из границ интервала.");
                return builder.toString();
            }

            if (input.method == Lab2Config.METHOD_CHORD) {
                appendLine(
                        builder,
                        "Неподвижный конец",
                        result.fixedSide == 0 ? "a = " + InputUtils.formatDouble(input.a)
                                : "b = " + InputUtils.formatDouble(input.b));
                appendLine(builder, "Начальное приближение x0", InputUtils.formatDouble(result.x0));
                return builder.toString();
            }

            if (input.method == Lab2Config.METHOD_SECANT) {
                appendLine(builder, "Начальные приближения x0", InputUtils.formatDouble(result.x0));
                appendLine(builder, "Начальные приближения x1", InputUtils.formatDouble(result.x1));
                return builder.toString();
            }

            appendLine(builder, "Преобразование", "phi(x) = x + lambda * f(x)");
            appendLine(builder, "lambda", InputUtils.formatDouble(result.lambda));
            appendLine(builder, "q", InputUtils.formatDouble(result.q));
            appendLine(builder, "Начальное приближение x0", InputUtils.formatDouble(result.x0));
            return builder.toString();
        }
    }

    private final class SystemTab extends BaseTab {
        private final JComboBox<SystemDef> systemBox = new JComboBox<>(SystemCatalog.getAll());
        private final JTextField x0Field = createField("0");
        private final JTextField y0Field = createField("0");
        private final JTextField epsField = createField("0.001");
        private final JTextField maxIterField = createField("1000");
        private final JTextField inputFileField = createField("system.txt");
        private final JTextField outputFileField = createField("system-result.txt");
        private final SystemResultPanel resultPanel = new SystemResultPanel();
        private SystemInput lastInput;
        private SystemSolution lastResult;

        SystemTab() {
            systemBox.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
            JLabel methodLabel = new JLabel("Метод Ньютона");
            methodLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
            methodLabel.setForeground(TEXT);

            JPanel selectionBody = createSelectionBody(
                    createFormGrid(new Object[][]{
                            {"Система", systemBox},
                            {"Метод", methodLabel}
                    }),
                    hintArea);

            JPanel parametersGrid = createFormGrid(new Object[][]{
                    {"Начальное приближение x0", x0Field},
                    {"Начальное приближение y0", y0Field},
                    {"Точность eps", epsField},
                    {"Макс. итераций M", maxIterField}
            });

            JButton loadButton = createButton("Загрузить из файла");
            JButton saveButton = createButton("Сохранить");
            JButton solveButton = createButton("Решить");
            makeActionButtonCompact(solveButton);
            makeActionButtonCompact(saveButton);

            JPanel fileBody = createFileBody(
                    inputFileField,
                    outputFileField,
                    "Ввод: systemId x0 y0 eps M",
                    loadButton);

            JPanel actionsBody = createActionsBody(statusLabel, solveButton, saveButton);

            JPanel selectionCard = createCardPanel("Выбор задачи", selectionBody);
            JPanel parametersCard = createCardPanel("Численные параметры", parametersGrid);
            JPanel fileCard = createCardPanel("Загрузка из файла", fileBody);
            JPanel actionsCard = createCardPanel("Действия", actionsBody);

            JPanel sidebar = createSidebar();
            sidebar.add(
                    createSidebarTop(
                            selectionCard,
                            parametersCard,
                            createTwoColumnRow(fileCard, actionsCard)),
                    BorderLayout.NORTH);
            finishLayout(sidebar);

            systemBox.addActionListener(e -> {
                updateHint();
                refreshSystemPreview(true);
            });
            loadButton.addActionListener(e -> loadFromFile());
            solveButton.addActionListener(e -> solveTask());
            saveButton.addActionListener(e -> saveResult());

            updateHint();
            refreshSystemPreview(false);
        }

        private void updateHint() {
            SystemDef system = (SystemDef) systemBox.getSelectedItem();
            hintArea.setText(system == null ? "" : system.hint);
        }

        @Override
        JComponent createResultPanel() {
            return resultPanel;
        }

        private void clearState() {
            resultPanel.clear();
            lastInput = null;
            lastResult = null;
        }

        private void refreshSystemPreview(boolean announce) {
            SystemDef system = (SystemDef) systemBox.getSelectedItem();
            if (system == null) return;

            graphPanel.showSystem(system, null, null);
            clearState();
            if (announce) {
                setStatus("Выбрана новая система. График обновлен.", MUTED);
            }
        }

        private void solveTask() {
            try {
                SystemDef system = (SystemDef) systemBox.getSelectedItem();
                if (system == null) throw new IllegalArgumentException("Не удалось определить систему");

                SystemInput input = new SystemInput(
                        system,
                        InputUtils.parseDoubleToken(x0Field.getText().trim()),
                        InputUtils.parseDoubleToken(y0Field.getText().trim()),
                        InputUtils.parseDoubleToken(epsField.getText().trim()),
                        InputUtils.parseLongToken(maxIterField.getText().trim()));
                validateSystemInput(input);

                graphPanel.showSystem(input.system, null, null);
                SystemSolution result = SystemNewtonSolver.solve(input);
                graphPanel.showSystem(input.system, result.x, result.y);
                resultPanel.showResult(result);
                lastInput = input;
                lastResult = result;
                setStatus(result.converged ? "Решение получено." : "Решение найдено, но требуемая точность не достигнута.",
                        result.converged ? SUCCESS_COLOR : WARNING_COLOR);
            } catch (IllegalArgumentException e) {
                setStatus(e.getMessage(), ERROR_COLOR);
            }
        }

        private void loadFromFile() {
            try (Scanner fin = new Scanner(inputFileFromField(inputFileField))) {
                if (!fin.hasNext()) throw new IllegalArgumentException("Файл пуст");
                SystemDef system = SystemCatalog.byId((int) InputUtils.parseLongToken(fin.next()));
                if (!fin.hasNext()) throw new IllegalArgumentException("В файле нет x0");
                double x0 = InputUtils.parseDoubleToken(fin.next());
                if (!fin.hasNext()) throw new IllegalArgumentException("В файле нет y0");
                double y0 = InputUtils.parseDoubleToken(fin.next());
                if (!fin.hasNext()) throw new IllegalArgumentException("В файле нет eps");
                double eps = InputUtils.parseDoubleToken(fin.next());
                if (!fin.hasNext()) throw new IllegalArgumentException("В файле нет M");
                long maxIter = InputUtils.parseLongToken(fin.next());
                if (fin.hasNext()) throw new IllegalArgumentException("В файле лишние данные после M");

                systemBox.setSelectedItem(system);
                x0Field.setText(InputUtils.formatDouble(x0));
                y0Field.setText(InputUtils.formatDouble(y0));
                epsField.setText(InputUtils.formatDouble(eps));
                maxIterField.setText(Long.toString(maxIter));
                setStatus("Параметры загружены из файла.", MUTED);
            } catch (FileNotFoundException e) {
                setStatus("Файл не найден: " + inputFileField.getText().trim(), ERROR_COLOR);
            } catch (IllegalArgumentException e) {
                setStatus(e.getMessage(), ERROR_COLOR);
            }
        }

        private void saveResult() {
            try {
                if (lastInput == null || lastResult == null) {
                    throw new IllegalArgumentException("Сначала получите решение, затем сохраняйте результат");
                }

                File output = outputFileFromField(outputFileField);
                try (Writer writer = new OutputStreamWriter(new FileOutputStream(output), StandardCharsets.UTF_8)) {
                    writer.write(buildSystemReport(lastInput, lastResult));
                }
                setStatus("Результат сохранен в файл.", SUCCESS_COLOR);
            } catch (IOException e) {
                setStatus("Не удалось сохранить файл: " + e.getMessage(), ERROR_COLOR);
            } catch (IllegalArgumentException e) {
                setStatus(e.getMessage(), ERROR_COLOR);
            }
        }

        private String buildSystemReport(SystemInput input, SystemSolution result) {
            StringBuilder builder = new StringBuilder();
            builder.append("Система:\n");
            builder.append("1) ").append(input.system.eq1).append('\n');
            builder.append("2) ").append(input.system.eq2).append('\n');
            builder.append("Метод: Метод Ньютона\n");
            appendLine(builder, "Начальное приближение x0", InputUtils.formatDouble(input.x0));
            appendLine(builder, "Начальное приближение y0", InputUtils.formatDouble(input.y0));
            appendLine(builder, "eps", InputUtils.formatDouble(input.eps));
            appendLine(builder, "M", Long.toString(input.maxIter));
            appendLine(builder, "x", InputUtils.formatDouble(result.x));
            appendLine(builder, "y", InputUtils.formatDouble(result.y));
            appendLine(builder, "F1(x, y)", InputUtils.formatDouble(result.f1));
            appendLine(builder, "F2(x, y)", InputUtils.formatDouble(result.f2));
            appendLine(builder, "Итерации", Long.toString(result.iterations));
            appendLine(builder, "dx", InputUtils.formatDouble(result.dx));
            appendLine(builder, "dy", InputUtils.formatDouble(result.dy));
            appendLine(builder, "Состояние", result.converged ? "Сошлось" : "Точность не достигнута");
            return builder.toString();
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
}
