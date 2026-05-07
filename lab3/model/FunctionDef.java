package model;

import io.ExpressionParser;
import io.InputUtils;
import solver.ReferenceIntegrator;

import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;

public final class FunctionDef {
    public final int id;
    public final String formula;
    public final String primitiveFormula;
    public final double previewMin;
    public final double previewMax;
    public final DoubleUnaryOperator f;
    public final DoubleUnaryOperator primitive;
    public final boolean exactValueKnown;
    private final DoubleBinaryOperator exactIntegralEvaluator;

    private FunctionDef(
            int id,
            String formula,
            String primitiveFormula,
            double previewMin,
            double previewMax,
            DoubleUnaryOperator f,
            DoubleUnaryOperator primitive,
            DoubleBinaryOperator exactIntegralEvaluator) {
        this.id = id;
        this.formula = formula;
        this.primitiveFormula = primitiveFormula == null || primitiveFormula.isBlank()
                ? "вычисляется автоматически"
                : primitiveFormula;
        this.previewMin = previewMin;
        this.previewMax = previewMax;
        this.f = f;
        this.primitive = primitive;
        this.exactIntegralEvaluator = exactIntegralEvaluator;
        this.exactValueKnown = exactIntegralEvaluator != null;
    }

    public static FunctionDef parsed(
            int id,
            String formula,
            String primitiveFormula,
            double previewMin,
            double previewMax) {
        DoubleUnaryOperator evaluator = ExpressionParser.parse(formula, "f(x)");
        DoubleUnaryOperator primitive = primitiveFormula == null || primitiveFormula.isBlank()
                ? null
                : ExpressionParser.parse(primitiveFormula, "F(x)");
        DoubleBinaryOperator exactEvaluator = primitive == null
                ? null
                : (a, b) -> primitive.applyAsDouble(b) - primitive.applyAsDouble(a);
        return new FunctionDef(id, formula, primitiveFormula, previewMin, previewMax, evaluator, primitive, exactEvaluator);
    }

    public static FunctionDef custom(String formula, double previewMin, double previewMax) {
        return parsed(0, formula, "", previewMin, previewMax);
    }

    public static FunctionDef technical(String formula, DoubleUnaryOperator evaluator) {
        return new FunctionDef(-1, formula, "", 0.0, 1.0, evaluator, null, null);
    }

    public double exactIntegral(double a, double b) {
        double value = exactIntegralEvaluator != null
                ? exactIntegralEvaluator.applyAsDouble(a, b)
                : ReferenceIntegrator.integrate(this, a, b);
        InputUtils.ensureFinite(value, "I");
        return value;
    }

    @Override
    public String toString() {
        return formula;
    }
}
