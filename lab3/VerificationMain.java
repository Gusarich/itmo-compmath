import catalog.FunctionCatalog;
import app.Lab3App;
import io.InputUtils;
import model.FunctionDef;
import model.IntegrationInput;
import model.IntegrationResult;
import model.IntegrationPlan;
import solver.IntegrationAnalysis;
import solver.MidpointRectangleSolver;
import solver.SimpsonSolver;
import solver.TrapezoidSolver;
import view.GraphOverlay;
import view.GraphPanel;

import java.awt.image.BufferedImage;

public class VerificationMain {
    private static final double TOL = 1e-9;

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");
        verifyVariantTen();
        verifyImproperIntegrals();
        verifyTeacherSpecificOneOverXRule();
        verifyDivergentCases();
        verifyCommaInput();
        verifyHumanReadableErrors();
        verifyHighPrecisionFormatting();
        verifyToleranceRounding();
        verifyPresetBounds();
        verifyCustomFunctions();
        verifyBuiltInSixthFunction();
        verifyTrickyCases();
        verifyMultipleSingularities();
        System.out.println("verification PASSED");
    }

    private static void verifyVariantTen() {
        FunctionDef function = FunctionCatalog.byId(1);
        double exact = function.exactIntegral(2.0, 4.0);
        double midpoint = MidpointRectangleSolver.solve(new IntegrationInput(function, 3, 2.0, 4.0, 1e-6)).approximate;
        double trapezoid = TrapezoidSolver.solve(new IntegrationInput(function, 4, 2.0, 4.0, 1e-6)).approximate;
        double simpson = SimpsonSolver.solve(new IntegrationInput(function, 5, 2.0, 4.0, 1e-6)).approximate;

        assertClose("variant10 exact", 26.0, exact, TOL);
        assertClose("variant10 midpoint", 26.0, midpoint, 1e-4);
        assertClose("variant10 trapezoid", 26.0, trapezoid, 1e-4);
        assertClose("variant10 simpson", 26.0, simpson, TOL);
    }

    private static void verifyImproperIntegrals() {
        IntegrationResult left = MidpointRectangleSolver.solve(
                new IntegrationInput(FunctionCatalog.byId(2), 3, 0.0, 4.0, 1e-4));
        IntegrationResult right = MidpointRectangleSolver.solve(
                new IntegrationInput(FunctionCatalog.byId(3), 3, 0.0, 1.0, 1e-4));
        IntegrationResult interior = TrapezoidSolver.solve(
                new IntegrationInput(FunctionCatalog.byId(4), 4, -1.0, 4.0, 1e-4));

        assertClose("improper left", 4.0, left.approximate, 2e-4);
        assertClose("improper right", 2.0, right.approximate, 2e-4);
        assertClose("improper interior", 6.0, interior.approximate, 2e-4);
    }

    private static void verifyTeacherSpecificOneOverXRule() {
        FunctionDef function = FunctionCatalog.byId(5);
        IntegrationResult symmetric = SimpsonSolver.solve(
                new IntegrationInput(function, 5, -1.0, 1.0, 1e-6));
        IntegrationResult tail = SimpsonSolver.solve(
                new IntegrationInput(function, 5, -1.0, 2.0, 1e-6));
        IntegrationResult leftTail = SimpsonSolver.solve(
                new IntegrationInput(function, 5, -2.0, 1.0, 1e-6));

        assertClose("1/x symmetric cancellation", 0.0, symmetric.approximate, TOL);
        assertClose("1/x remaining tail", Math.log(2.0), tail.approximate, 1e-5);
        assertClose("1/x remaining left tail", -Math.log(2.0), leftTail.approximate, 1e-5);
    }

    private static void verifyDivergentCases() {
        expectIntegralDoesNotExist(new IntegrationInput(FunctionCatalog.byId(5), 5, 0.0, 1.0, 1e-6));
        expectIntegralDoesNotExist(new IntegrationInput(FunctionCatalog.byId(5), 5, -1.0, 0.0, 1e-6));
    }

    private static void verifyCommaInput() {
        assertClose("comma a", 2.5, InputUtils.parseDoubleToken("2,5", "a"), TOL);
        assertClose("comma eps", 0.001, InputUtils.parseDoubleToken("0,001", "eps"), TOL);
    }

    private static void verifyHumanReadableErrors() {
        expectMessage(
                "empty a",
                "Не заполнено поле \"Левая граница a\".",
                () -> InputUtils.parseDoubleToken("   ", "Левая граница a"));
        expectMessage(
                "invalid eps",
                "Некорректное число в поле \"Точность eps\": abc. Используйте число с точкой или запятой.",
                () -> InputUtils.parseDoubleToken("abc", "Точность eps"));
    }

    private static void verifyHighPrecisionFormatting() {
        String formatted = InputUtils.formatDouble(0.00000000000000012345);
        if (!"0.00000000000000012345".equals(formatted)) {
            throw new IllegalStateException("Unexpected high precision format: " + formatted);
        }
        System.out.println("high precision formatting OK: " + formatted);
    }

    private static void verifyToleranceRounding() {
        String thousandths = InputUtils.formatRoundedToTolerance(25.999999046325684, 0.001);
        String hundredths = InputUtils.formatRoundedToTolerance(0.693147652819419, 0.02);
        if (!"26.000".equals(thousandths)) {
            throw new IllegalStateException("Unexpected rounding for eps=0.001: " + thousandths);
        }
        if (!"0.69".equals(hundredths)) {
            throw new IllegalStateException("Unexpected rounding for eps=0.02: " + hundredths);
        }
        System.out.println("tolerance rounding OK: " + thousandths + ", " + hundredths);
    }

    private static void verifyPresetBounds() {
        double[] first = Lab3App.presetIntegrationBounds(FunctionCatalog.byId(1));
        double[] sixth = Lab3App.presetIntegrationBounds(FunctionCatalog.byId(6));
        assertClose("preset bounds #1 left", 1.6, first[0], TOL);
        assertClose("preset bounds #1 right", 4.4, first[1], TOL);
        assertClose("preset bounds #6 left", -2.0, sixth[0], TOL);
        assertClose("preset bounds #6 right", 2.0, sixth[1], TOL);
        System.out.println("preset bounds OK");
    }

    private static void verifyChartsForSingularFunctions() {
        BufferedImage oneOverX = GraphPanel.renderFunctionImage(
                FunctionCatalog.byId(5), -2.0, 2.0, GraphOverlay.empty(), 800, 500);
        BufferedImage sqrtAbs = GraphPanel.renderFunctionImage(
                FunctionCatalog.byId(4), -2.0, 4.0, GraphOverlay.empty(), 800, 500);
        if (oneOverX.getWidth() != 800 || oneOverX.getHeight() != 500) {
            throw new IllegalStateException("Unexpected chart size for 1/x preview");
        }
        if (sqrtAbs.getWidth() != 800 || sqrtAbs.getHeight() != 500) {
            throw new IllegalStateException("Unexpected chart size for 1/sqrt(|x|) preview");
        }
        System.out.println("singular charts OK");
    }

    private static void verifyCustomFunctions() {
        FunctionDef regular = FunctionDef.custom(
                "exp(-x^2)",
                -0.2,
                1.2);
        IntegrationResult regularResult = SimpsonSolver.solve(
                new IntegrationInput(regular, 5, 0.0, 1.0, 1e-8));
        assertClose("custom regular reference", 0.7468241328124271, regularResult.exact, 1e-9);
        assertClose("custom regular simpson", 0.7468241328124271, regularResult.approximate, 1e-6);

        FunctionDef improper = FunctionDef.custom(
                "1 / sqrt(x)",
                -0.1,
                4.5);
        IntegrationResult improperResult = MidpointRectangleSolver.solve(
                new IntegrationInput(improper, 3, 0.0, 4.0, 1e-6));
        assertClose("custom improper exact", 4.0, improperResult.exact, 3e-6);
        assertClose("custom improper midpoint", 4.0, improperResult.approximate, 1e-4);

        FunctionDef symmetric = FunctionDef.custom(
                "1 / x",
                -2.0,
                2.0);
        IntegrationResult symmetricResult = SimpsonSolver.solve(
                new IntegrationInput(symmetric, 5, -1.0, 2.0, 1e-6));
        assertClose("custom symmetric exact", Math.log(2.0), symmetricResult.exact, 1e-7);
        assertClose("custom symmetric simpson", Math.log(2.0), symmetricResult.approximate, 1e-5);
        System.out.println("custom functions OK");
    }

    private static void verifyBuiltInSixthFunction() {
        FunctionDef function = FunctionCatalog.byId(6);
        IntegrationResult symmetricTwoPoles = SimpsonSolver.solve(
                new IntegrationInput(function, 6, -2.0, 2.0, 1e-6));
        assertClose("builtin #6 exact", -Math.log(3.0), symmetricTwoPoles.exact, 3e-5);
        assertClose("builtin #6 simpson", -Math.log(3.0), symmetricTwoPoles.approximate, 3e-4);
        System.out.println("built-in sixth function OK");
    }

    private static void verifyTrickyCases() {
        FunctionDef leftShifted = FunctionDef.custom(
                "1 / sqrt(x - 1)",
                0.7,
                3.3);
        IntegrationResult leftShiftedResult = SimpsonSolver.solve(
                new IntegrationInput(leftShifted, 5, 1.0, 3.0, 1e-6));
        assertClose("tricky shifted left exact", 2.0 * Math.sqrt(2.0), leftShiftedResult.exact, 2e-5);
        assertClose("tricky shifted left simpson", 2.0 * Math.sqrt(2.0), leftShiftedResult.approximate, 2e-4);

        FunctionDef rightShifted = FunctionDef.custom(
                "1 / sqrt(2 - x)",
                -0.3,
                2.3);
        IntegrationResult rightShiftedResult = MidpointRectangleSolver.solve(
                new IntegrationInput(rightShifted, 3, 0.0, 2.0, 1e-6));
        assertClose("tricky shifted right exact", 2.0 * Math.sqrt(2.0), rightShiftedResult.exact, 2e-5);
        assertClose("tricky shifted right midpoint", 2.0 * Math.sqrt(2.0), rightShiftedResult.approximate, 2e-4);

        FunctionDef absInterior = FunctionDef.custom(
                "1 / sqrt(abs(x))",
                -1.3,
                4.3);
        IntegrationResult absInteriorResult = TrapezoidSolver.solve(
                new IntegrationInput(absInterior, 4, -1.0, 4.0, 1e-6));
        assertClose("tricky abs interior exact", 6.0, absInteriorResult.exact, 2e-5);
        assertClose("tricky abs interior trapezoid", 6.0, absInteriorResult.approximate, 3e-4);

        FunctionDef shiftedPrincipalValue = FunctionDef.custom(
                "1 / (x - 1)",
                -0.3,
                3.3);
        IntegrationResult pvZero = SimpsonSolver.solve(
                new IntegrationInput(shiftedPrincipalValue, 5, 0.0, 2.0, 1e-6));
        IntegrationResult pvTail = SimpsonSolver.solve(
                new IntegrationInput(shiftedPrincipalValue, 5, 0.0, 3.0, 1e-6));
        assertClose("tricky pv zero exact", 0.0, pvZero.exact, 1e-8);
        assertClose("tricky pv zero simpson", 0.0, pvZero.approximate, 1e-8);
        assertClose("tricky pv tail exact", Math.log(2.0), pvTail.exact, 2e-5);
        assertClose("tricky pv tail simpson", Math.log(2.0), pvTail.approximate, 2e-4);

        FunctionDef principalValueWithRegularTail = FunctionDef.custom(
                "1 / (x - 1) + 2",
                -0.3,
                2.3);
        IntegrationResult pvWithRegular = SimpsonSolver.solve(
                new IntegrationInput(principalValueWithRegularTail, 5, 0.0, 2.0, 1e-6));
        assertClose("tricky pv + regular exact", 4.0, pvWithRegular.exact, 2e-5);
        assertClose("tricky pv + regular simpson", 4.0, pvWithRegular.approximate, 2e-4);

        FunctionDef divergentSquare = FunctionDef.custom(
                "1 / ((x - 1)^2)",
                -0.3,
                2.3);
        expectIntegralDoesNotExist(new IntegrationInput(divergentSquare, 5, 0.0, 2.0, 1e-6));

        FunctionDef logarithmicEndpoint = FunctionDef.custom(
                "ln(x) / sqrt(x)",
                -0.1,
                1.2);
        IntegrationResult logarithmicResult = SimpsonSolver.solve(
                new IntegrationInput(logarithmicEndpoint, 5, 0.0, 1.0, 1e-6));
        assertClose("tricky log endpoint exact", -4.0, logarithmicResult.exact, 2e-4);
        assertClose("tricky log endpoint simpson", -4.0, logarithmicResult.approximate, 3e-4);
        System.out.println("tricky cases OK");
    }

    private static void verifyMultipleSingularities() {
        FunctionDef doublePrincipalValue = FunctionDef.custom(
                "1 / x + 1 / (x - 1)",
                -3.0,
                3.0);
        IntegrationResult symmetricTwoPoles = SimpsonSolver.solve(
                new IntegrationInput(doublePrincipalValue, 5, -2.0, 2.0, 1e-6));
        assertClose("multi pv exact", -Math.log(3.0), symmetricTwoPoles.exact, 3e-5);
        assertClose("multi pv simpson", -Math.log(3.0), symmetricTwoPoles.approximate, 3e-4);

        IntegrationResult onePoleInside = SimpsonSolver.solve(
                new IntegrationInput(doublePrincipalValue, 5, -2.0, 0.5, 1e-6));
        assertClose("multi one pole remaining exact", -Math.log(24.0), onePoleInside.exact, 3e-5);
        assertClose("multi one pole remaining simpson", -Math.log(24.0), onePoleInside.approximate, 3e-4);

        FunctionDef divergentMix = FunctionDef.custom(
                "1 / x + 1 / ((x - 1)^2)",
                -3.0,
                3.0);
        expectIntegralDoesNotExist(new IntegrationInput(divergentMix, 5, -2.0, 2.0, 1e-6));

        IntegrationPlan onePolePreview = IntegrationAnalysis.resolveStructure(doublePrincipalValue, 0.9, 2.0);
        if (onePolePreview.singularities.size() != 1) {
            throw new IllegalStateException("Expected exactly one singularity on [0.9; 2], got "
                    + onePolePreview.singularities.size());
        }
        assertClose("multi singularity preview point", 1.0, onePolePreview.singularities.get(0).point, 1e-9);

        IntegrationPlan nearBoundaryPreview = IntegrationAnalysis.resolveStructure(doublePrincipalValue, 0.01, 2.0);
        if (nearBoundaryPreview.singularities.size() != 1) {
            throw new IllegalStateException("Expected exactly one singularity on [0.01; 2], got "
                    + nearBoundaryPreview.singularities.size());
        }
        assertClose("near-boundary singularity preview point", 1.0, nearBoundaryPreview.singularities.get(0).point, 1e-9);
        System.out.println("multiple singularities OK");
    }

    private static void expectIntegralDoesNotExist(IntegrationInput input) {
        try {
            SimpsonSolver.solve(input);
            throw new IllegalStateException("Expected \"Интеграл не существует\" for " + input.function.formula);
        } catch (IllegalArgumentException e) {
            if (!"Интеграл не существует".equals(e.getMessage())) {
                throw new IllegalStateException("Unexpected message: " + e.getMessage(), e);
            }
        }
    }

    private static void expectMessage(String label, String expectedMessage, ThrowingRunnable action) {
        try {
            action.run();
            throw new IllegalStateException("Expected exception for " + label);
        } catch (IllegalArgumentException e) {
            if (!expectedMessage.equals(e.getMessage())) {
                throw new IllegalStateException(
                        label + " expected message=\"" + expectedMessage + "\" actual=\"" + e.getMessage() + "\"",
                        e);
            }
            System.out.println(label + " OK: " + e.getMessage());
        }
    }

    private static void assertContains(String label, String text, String expectedFragment) {
        if (!text.contains(expectedFragment)) {
            throw new IllegalStateException(label + " missing fragment: " + expectedFragment);
        }
    }

    private static void assertClose(String label, double expected, double actual, double tolerance) {
        if (Math.abs(expected - actual) > tolerance) {
            throw new IllegalStateException(
                    label + " expected=" + expected + " actual=" + actual + " tolerance=" + tolerance);
        }
        System.out.println(label + " OK: " + actual);
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run();
    }
}
