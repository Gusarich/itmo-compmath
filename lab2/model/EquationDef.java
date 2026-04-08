import java.util.function.DoubleUnaryOperator;

final class EquationDef {
    final int id;
    final String formula;
    final String hint;
    final DoubleUnaryOperator f;
    final DoubleUnaryOperator df;
    final DoubleUnaryOperator d2f;

    EquationDef(int id, String formula, String hint,
                DoubleUnaryOperator f, DoubleUnaryOperator df, DoubleUnaryOperator d2f) {
        this.id = id;
        this.formula = formula;
        this.hint = hint;
        this.f = f;
        this.df = df;
        this.d2f = d2f;
    }

    @Override
    public String toString() {
        return formula;
    }
}
