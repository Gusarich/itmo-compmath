package solver;

import app.Lab3Config;
import io.InputUtils;
import model.FunctionDef;
import model.IntegrationPlan;
import model.IntegrationSegment;
import model.SingularityPoint;

public final class ReferenceIntegrator {
    private static final double BASE_EPS = 1e-10;
    private static final int MAX_DEPTH = 24;

    public static double integrate(FunctionDef function, double a, double b) {
        IntegrationPlan plan = IntegrationAnalysis.resolveStructure(function, a, b);
        if (!plan.hasRegularSegments()) {
            return integratePrincipalValueZones(function, plan);
        }
        if (!plan.isImproper()) {
            IntegrationSegment segment = plan.singleSegment();
            return integrateRegular(function, segment.left, segment.right, BASE_EPS);
        }
        return integrateImproper(function, plan);
    }

    private static double integrateImproper(FunctionDef function, IntegrationPlan plan) {
        double current = integrateImproperStructured(function, plan);
        InputUtils.ensureFinite(current, "I_ref");
        return current;
    }

    private static double integrateImproperStructured(FunctionDef function, IntegrationPlan plan) {
        double total = 0.0;
        int partCount = plan.segments.size() + principalValueZoneCount(plan);
        double partEps = BASE_EPS / Math.max(1, partCount);
        for (IntegrationSegment segment : plan.segments) {
            total += integrateSegment(function, plan, segment, partEps);
        }
        for (SingularityPoint singularity : plan.singularities) {
            if (singularity.principalValue) {
                total += integratePrincipalValueZone(function, singularity, partEps);
            }
        }
        return total;
    }

    private static double integrateSegment(
            FunctionDef function,
            IntegrationPlan plan,
            IntegrationSegment segment,
            double eps) {
        SingularityPoint leftSingularity = segment.leftSingularityIndex < 0
                ? null
                : plan.singularities.get(segment.leftSingularityIndex);
        SingularityPoint rightSingularity = segment.rightSingularityIndex < 0
                ? null
                : plan.singularities.get(segment.rightSingularityIndex);

        if (segment.right - segment.left <= Lab3Config.ZERO_EPS) {
            return 0.0;
        }

        boolean regularizeLeft = leftSingularity != null;
        boolean regularizeRight = rightSingularity != null;

        if (regularizeLeft && regularizeRight) {
            double mid = (segment.left + segment.right) / 2.0;
            return integrateRegularizedEndpoint(function, segment.left, mid, leftSingularity.rightPower, true, eps / 2.0)
                    + integrateRegularizedEndpoint(function, mid, segment.right, rightSingularity.leftPower, false, eps / 2.0);
        }
        if (regularizeLeft) {
            return integrateRegularizedEndpoint(function, segment.left, segment.right, leftSingularity.rightPower, true, eps);
        }
        if (regularizeRight) {
            return integrateRegularizedEndpoint(function, segment.left, segment.right, rightSingularity.leftPower, false, eps);
        }
        return integrateRegular(function, segment.left, segment.right, eps);
    }

    private static int principalValueZoneCount(IntegrationPlan plan) {
        int count = 0;
        for (SingularityPoint singularity : plan.singularities) {
            if (singularity.principalValue) {
                count++;
            }
        }
        return count;
    }

    private static double integratePrincipalValueZones(FunctionDef function, IntegrationPlan plan) {
        double total = 0.0;
        int zoneCount = principalValueZoneCount(plan);
        double zoneEps = BASE_EPS / Math.max(1, zoneCount);
        for (SingularityPoint singularity : plan.singularities) {
            if (singularity.principalValue) {
                total += integratePrincipalValueZone(function, singularity, zoneEps);
            }
        }
        return total;
    }

    private static double integratePrincipalValueZone(FunctionDef function, SingularityPoint singularity, double eps) {
        double radius = singularity.principalValueRadius;
        double upper = Math.sqrt(radius);
        return integrateRegular(
                technicalFunction(t -> {
                    if (t <= 0.0) {
                        return 0.0;
                    }
                    double offset = t * t;
                    return (function.f.applyAsDouble(singularity.point - offset)
                            + function.f.applyAsDouble(singularity.point + offset)) * 2.0 * t;
                }),
                0.0,
                upper,
                eps);
    }

    private static double integrateRegularizedEndpoint(
            FunctionDef function,
            double a,
            double b,
            double power,
            boolean leftBoundary,
            double eps) {
        int q = chooseRegularizationDegree(power);
        double length = b - a;
        double upper = Math.pow(length, 1.0 / q);
        double minT = Math.pow(Math.max(length * 1e-12, 1e-18), 1.0 / q);
        return integrateRegular(
                technicalFunction(t -> {
                    double s = Math.max(t, minT);
                    double x = leftBoundary
                            ? a + Math.pow(s, q)
                            : b - Math.pow(s, q);
                    return function.f.applyAsDouble(x) * q * Math.pow(s, q - 1);
                }),
                0.0,
                upper,
                eps);
    }

    private static double integrateRegular(FunctionDef function, double a, double b, double eps) {
        double fa = function.f.applyAsDouble(a);
        double fb = function.f.applyAsDouble(b);
        double mid = (a + b) / 2.0;
        double fm = function.f.applyAsDouble(mid);
        if (!Double.isFinite(fa) || !Double.isFinite(fb) || !Double.isFinite(fm)) {
            throw new IllegalArgumentException(
                    "Не удалось вычислить значение интеграла: функция не определена на выбранном интервале.");
        }
        double whole = simpson(a, b, fa, fm, fb);
        double value = adaptiveSimpson(function, a, b, fa, fm, fb, whole, eps, MAX_DEPTH);
        InputUtils.ensureFinite(value, "I_ref");
        return value;
    }

    private static double adaptiveSimpson(
            FunctionDef function,
            double a,
            double b,
            double fa,
            double fm,
            double fb,
            double whole,
            double eps,
            int depth) {
        double m = (a + b) / 2.0;
        double lm = (a + m) / 2.0;
        double rm = (m + b) / 2.0;
        double flm = function.f.applyAsDouble(lm);
        double frm = function.f.applyAsDouble(rm);
        if (!Double.isFinite(flm) || !Double.isFinite(frm)) {
            throw new IllegalArgumentException(
                    "Не удалось вычислить значение интеграла: функция не определена на выбранном интервале.");
        }

        double left = simpson(a, m, fa, flm, fm);
        double right = simpson(m, b, fm, frm, fb);
        double delta = left + right - whole;
        if (depth <= 0 || Math.abs(delta) <= 15.0 * eps) {
            return left + right + delta / 15.0;
        }
        return adaptiveSimpson(function, a, m, fa, flm, fm, left, eps / 2.0, depth - 1)
                + adaptiveSimpson(function, m, b, fm, frm, fb, right, eps / 2.0, depth - 1);
    }

    private static double simpson(double a, double b, double fa, double fm, double fb) {
        return (b - a) * (fa + 4.0 * fm + fb) / 6.0;
    }

    private static int chooseRegularizationDegree(double power) {
        double safePower = Math.min(Math.max(power, 0.0), 0.95);
        return Math.max(2, (int) Math.ceil(1.2 / (1.0 - safePower)));
    }

    private static FunctionDef technicalFunction(java.util.function.DoubleUnaryOperator evaluator) {
        return FunctionDef.technical("g(t)", evaluator);
    }

    private ReferenceIntegrator() {
    }
}
