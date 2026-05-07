package solver;

import app.Lab3Config;
import model.FunctionDef;
import model.IntegrationInput;
import model.IntegrationPlan;
import model.IntegrationResult;
import model.IntegrationSegment;
import model.SingularityPoint;

public final class RungeIntegrator {
    public static IntegrationResult solve(IntegrationInput input, int order, IntegrationFormula formula) {
        IntegrationAnalysis.validateInput(input);
        IntegrationPlan plan = IntegrationAnalysis.resolvePlan(input.function, input.a, input.b);
        if (!plan.hasRegularSegments()) {
            AggregateComputation computation = solvePrincipalValueOnly(input.function, plan, input.eps, order, formula);
            return buildResult(computation, plan.exactIntegral, plan.note, order);
        }
        if (!plan.isImproper()) {
            IntegrationSegment segment = plan.singleSegment();
            RegularComputation computation = solveRegular(
                    input.function,
                    segment.left,
                    segment.right,
                    input.eps,
                    Lab3Config.MAX_REFINEMENTS,
                    order,
                    formula);
            return buildResult(computation, plan.exactIntegral, plan.note, order);
        }
        return solveImproper(input, plan, order, formula);
    }

    private static IntegrationResult solveImproper(
            IntegrationInput input,
            IntegrationPlan plan,
            int order,
            IntegrationFormula formula) {
        AggregateComputation computation = solveImproperStep(
                input.function,
                plan,
                input.eps,
                Lab3Config.MAX_REFINEMENTS,
                order,
                formula);
        return buildResult(computation, plan.exactIntegral, plan.note, order);
    }

    private static AggregateComputation solveImproperStep(
            FunctionDef function,
            IntegrationPlan plan,
            double eps,
            long maxRefinements,
            int order,
            IntegrationFormula formula) {
        AggregateComputation total = null;
        int partCount = plan.segments.size() + principalValueZoneCount(plan);
        double partEps = eps / Math.max(1, partCount);
        for (IntegrationSegment segment : plan.segments) {
            AggregateComputation part = solveSegment(
                    function,
                    plan,
                    segment,
                    partEps,
                    maxRefinements,
                    order,
                    formula);
            total = combine(total, part);
        }
        for (SingularityPoint singularity : plan.singularities) {
            if (singularity.principalValue) {
                total = combine(total, solvePrincipalValueZone(function, singularity, partEps, maxRefinements, order, formula));
            }
        }
        if (total != null) {
            return total;
        }
        return new AggregateComputation(0.0, 0.0, 0.0, Double.NaN, 0, 0, true);
    }

    private static AggregateComputation solveSegment(
            FunctionDef function,
            IntegrationPlan plan,
            IntegrationSegment segment,
            double eps,
            long maxRefinements,
            int order,
            IntegrationFormula formula) {
        SingularityPoint leftSingularity = segment.leftSingularityIndex < 0
                ? null
                : plan.singularities.get(segment.leftSingularityIndex);
        SingularityPoint rightSingularity = segment.rightSingularityIndex < 0
                ? null
                : plan.singularities.get(segment.rightSingularityIndex);

        if (segment.right - segment.left <= Lab3Config.ZERO_EPS) {
            return null;
        }

        boolean regularizeLeft = leftSingularity != null;
        boolean regularizeRight = rightSingularity != null;

        if (regularizeLeft && regularizeRight) {
            double mid = (segment.left + segment.right) / 2.0;
            AggregateComputation left = toAggregate(solveRegularizedEndpoint(
                    function,
                    segment.left,
                    mid,
                    leftSingularity.rightPower,
                    true,
                    eps / 2.0,
                    maxRefinements,
                    order,
                    formula));
            AggregateComputation right = toAggregate(solveRegularizedEndpoint(
                    function,
                    mid,
                    segment.right,
                    rightSingularity.leftPower,
                    false,
                    eps / 2.0,
                    maxRefinements,
                    order,
                    formula));
            return combine(left, right);
        }

        if (regularizeLeft) {
            return toAggregate(solveRegularizedEndpoint(
                    function,
                    segment.left,
                    segment.right,
                    leftSingularity.rightPower,
                    true,
                    eps,
                    maxRefinements,
                    order,
                    formula));
        }

        if (regularizeRight) {
            return toAggregate(solveRegularizedEndpoint(
                    function,
                    segment.left,
                    segment.right,
                    rightSingularity.leftPower,
                    false,
                    eps,
                    maxRefinements,
                    order,
                    formula));
        }

        return toAggregate(solveRegular(
                function,
                segment.left,
                segment.right,
                eps,
                maxRefinements,
                order,
                formula));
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

    private static AggregateComputation solvePrincipalValueOnly(
            FunctionDef function,
            IntegrationPlan plan,
            double eps,
            int order,
            IntegrationFormula formula) {
        AggregateComputation total = null;
        int zoneCount = principalValueZoneCount(plan);
        double zoneEps = eps / Math.max(1, zoneCount);
        for (SingularityPoint singularity : plan.singularities) {
            if (singularity.principalValue) {
                total = combine(total, solvePrincipalValueZone(
                        function,
                        singularity,
                        zoneEps,
                        Lab3Config.MAX_REFINEMENTS,
                        order,
                        formula));
            }
        }
        if (total != null) {
            return total;
        }
        return new AggregateComputation(0.0, 0.0, 0.0, Double.NaN, 0, 0, true);
    }

    private static RegularComputation solvePrincipalValueZone(
            FunctionDef function,
            SingularityPoint singularity,
            double eps,
            long maxRefinements,
            int order,
            IntegrationFormula formula) {
        double upper = Math.sqrt(singularity.principalValueRadius);
        FunctionDef transformed = technicalFunction(
                "pv@" + singularity.point,
                t -> {
                    if (t <= 0.0) {
                        return 0.0;
                    }
                    double offset = t * t;
                    return (function.f.applyAsDouble(singularity.point - offset)
                            + function.f.applyAsDouble(singularity.point + offset)) * 2.0 * t;
                });
        return solveRegular(transformed, 0.0, upper, eps, maxRefinements, order, formula);
    }

    private static RegularComputation solveRegularizedEndpoint(
            FunctionDef function,
            double a,
            double b,
            double power,
            boolean leftBoundary,
            double eps,
            long maxRefinements,
            int order,
            IntegrationFormula formula) {
        int q = chooseRegularizationDegree(power);
        double length = b - a;
        double upper = Math.pow(length, 1.0 / q);
        double minT = Math.pow(Math.max(length * 1e-12, 1e-18), 1.0 / q);
        FunctionDef transformed = technicalFunction(
                leftBoundary
                        ? "f(a + t^" + q + ") * " + q + " * t^(" + (q - 1) + ")"
                        : "f(b - t^" + q + ") * " + q + " * t^(" + (q - 1) + ")",
                t -> {
                    double s = Math.max(t, minT);
                    double x = leftBoundary
                            ? a + Math.pow(s, q)
                            : b - Math.pow(s, q);
                    return function.f.applyAsDouble(x) * q * Math.pow(s, q - 1);
                });
        return solveRegular(transformed, 0.0, upper, eps, maxRefinements, order, formula);
    }

    private static int chooseRegularizationDegree(double power) {
        double safePower = Math.min(Math.max(power, 0.0), 0.95);
        return Math.max(2, (int) Math.ceil(1.2 / (1.0 - safePower)));
    }

    private static FunctionDef technicalFunction(String formula, java.util.function.DoubleUnaryOperator evaluator) {
        return FunctionDef.technical(formula, evaluator);
    }

    private static IntegrationResult buildResult(AggregateComputation computation, double exact, String note, int order) {
        double absoluteError = Math.abs(exact - computation.approximate);
        double relativeError = Math.abs(exact) <= Lab3Config.ZERO_EPS
                ? Double.NaN
                : absoluteError / Math.abs(exact);

        return new IntegrationResult(
                computation.approximate,
                exact,
                absoluteError,
                relativeError,
                computation.previousApproximation,
                computation.rungeEstimate,
                computation.step,
                computation.partitions,
                computation.refinements,
                order,
                computation.converged,
                note);
    }

    private static IntegrationResult buildResult(RegularComputation computation, double exact, String note, int order) {
        return buildResult(
                new AggregateComputation(
                        computation.approximate,
                        computation.previousApproximation,
                        computation.rungeEstimate,
                        computation.step,
                        computation.partitions,
                        computation.refinements,
                        computation.converged),
                exact,
                note,
                order);
    }

    private static RegularComputation solveRegular(
            FunctionDef function,
            double a,
            double b,
            double eps,
            long maxRefinements,
            int order,
            IntegrationFormula formula) {
        int n = Lab3Config.INITIAL_PARTITIONS;
        double coarse = formula.integrate(function, a, b, n);
        double current = coarse;
        double previousApproximation = coarse;
        double rungeEstimate = Double.POSITIVE_INFINITY;
        long refinements = 0;
        boolean converged = false;

        while (refinements < maxRefinements) {
            int nextN = n * 2;
            current = formula.integrate(function, a, b, nextN);
            rungeEstimate = Math.abs(current - coarse) / (Math.pow(2.0, order) - 1.0);
            previousApproximation = coarse;
            refinements++;
            n = nextN;
            if (rungeEstimate <= eps) {
                converged = true;
                break;
            }
            coarse = current;
        }

        return new RegularComputation(
                current,
                previousApproximation,
                rungeEstimate,
                (b - a) / n,
                n,
                refinements,
                converged);
    }

    private static AggregateComputation combine(AggregateComputation total, RegularComputation part) {
        return combine(total, toAggregate(part));
    }

    private static AggregateComputation combine(AggregateComputation total, AggregateComputation part) {
        if (part == null) {
            return total;
        }
        if (total == null) {
            return part;
        }
        return new AggregateComputation(
                total.approximate + part.approximate,
                total.previousApproximation + part.previousApproximation,
                Math.max(total.rungeEstimate, part.rungeEstimate),
                Double.isNaN(total.step) ? part.step : Math.min(total.step, part.step),
                total.partitions + part.partitions,
                total.refinements + part.refinements,
                total.converged && part.converged);
    }

    private static AggregateComputation toAggregate(RegularComputation computation) {
        return new AggregateComputation(
                computation.approximate,
                computation.previousApproximation,
                computation.rungeEstimate,
                computation.step,
                computation.partitions,
                computation.refinements,
                computation.converged);
    }

    private static final class RegularComputation {
        final double approximate;
        final double previousApproximation;
        final double rungeEstimate;
        final double step;
        final long partitions;
        final long refinements;
        final boolean converged;

        RegularComputation(
                double approximate,
                double previousApproximation,
                double rungeEstimate,
                double step,
                long partitions,
                long refinements,
                boolean converged) {
            this.approximate = approximate;
            this.previousApproximation = previousApproximation;
            this.rungeEstimate = rungeEstimate;
            this.step = step;
            this.partitions = partitions;
            this.refinements = refinements;
            this.converged = converged;
        }
    }

    private static final class AggregateComputation {
        final double approximate;
        final double previousApproximation;
        final double rungeEstimate;
        final double step;
        final long partitions;
        final long refinements;
        final boolean converged;

        AggregateComputation(
                double approximate,
                double previousApproximation,
                double rungeEstimate,
                double step,
                long partitions,
                long refinements,
                boolean converged) {
            this.approximate = approximate;
            this.previousApproximation = previousApproximation;
            this.rungeEstimate = rungeEstimate;
            this.step = step;
            this.partitions = partitions;
            this.refinements = refinements;
            this.converged = converged;
        }
    }

    private RungeIntegrator() {
    }
}
