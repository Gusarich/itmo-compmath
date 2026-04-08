import java.util.function.DoubleBinaryOperator;

final class SystemDef {
    final int id;
    final String eq1;
    final String eq2;
    final String hint;
    final double xMin;
    final double xMax;
    final double yMin;
    final double yMax;
    final DoubleBinaryOperator f1;
    final DoubleBinaryOperator f2;
    final DoubleBinaryOperator df1dx;
    final DoubleBinaryOperator df1dy;
    final DoubleBinaryOperator df2dx;
    final DoubleBinaryOperator df2dy;

    SystemDef(int id, String eq1, String eq2, String hint,
              double xMin, double xMax, double yMin, double yMax,
              DoubleBinaryOperator f1, DoubleBinaryOperator f2,
              DoubleBinaryOperator df1dx, DoubleBinaryOperator df1dy,
              DoubleBinaryOperator df2dx, DoubleBinaryOperator df2dy) {
        this.id = id;
        this.eq1 = eq1;
        this.eq2 = eq2;
        this.hint = hint;
        this.xMin = xMin;
        this.xMax = xMax;
        this.yMin = yMin;
        this.yMax = yMax;
        this.f1 = f1;
        this.f2 = f2;
        this.df1dx = df1dx;
        this.df1dy = df1dy;
        this.df2dx = df2dx;
        this.df2dy = df2dy;
    }

    @Override
    public String toString() {
        return eq1 + "; " + eq2;
    }
}
