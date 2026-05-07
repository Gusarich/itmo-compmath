package solver;

import app.Lab3Config;
import io.InputUtils;
import model.FunctionDef;
import model.IntegrationInput;
import model.IntegrationPlan;
import model.IntegrationSegment;
import model.SingularityPoint;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public final class IntegrationAnalysis {
    private static final int AUTO_SCAN_SAMPLES = 4096;
    private static final double SINGULARITY_POWER_CONVERGENT_THRESHOLD = 0.98;
    private static final double AUTO_SIGN_FLIP_ABS_THRESHOLD = 8.0;
    private static final double AUTO_SPIKE_FACTOR = 6.0;
    private static final double AUTO_PAIR_MAGNITUDE_FACTOR = 12.0;
    private static final double AUTO_GROWTH_RATIO_THRESHOLD = 1.16;
    private static final double LOCAL_PRINCIPAL_VALUE_RADIUS_FACTOR = 0.45;

    public static void validateInput(IntegrationInput input) {
        if (input.a >= input.b) {
            throw new IllegalArgumentException("Левая граница интегрирования должна быть меньше правой.");
        }
        if (input.eps <= 0) {
            throw new IllegalArgumentException("Точность eps должна быть больше 0.");
        }
        resolvePlan(input.function, input.a, input.b);
    }

    public static IntegrationPlan resolvePlan(FunctionDef function, double a, double b) {
        IntegrationPlan structure = resolveStructure(function, a, b);
        double exact = computeReferenceIntegral(function, structure);
        return new IntegrationPlan(
                structure.originalA,
                structure.originalB,
                exact,
                structure.note,
                structure.segments,
                structure.singularities);
    }

    public static IntegrationPlan resolveStructure(FunctionDef function, double a, double b) {
        List<Double> singularPoints = normalizeSingularPoints(function, a, b, detectSingularities(function, a, b));
        List<SingularityPoint> singularities = assignPrincipalValueRadii(
                a,
                b,
                classifySingularities(function, a, b, singularPoints));
        List<IntegrationSegment> segments = buildSegments(a, b, singularities);
        ensureFiniteOnAccessibleParts(function, segments);
        return new IntegrationPlan(
                a,
                b,
                Double.NaN,
                buildNote(a, b, singularities),
                segments,
                singularities);
    }

    public static double exactIntegral(FunctionDef function, double a, double b) {
        return resolvePlan(function, a, b).exactIntegral;
    }

    public static double estimateSingularityPowerLeft(FunctionDef function, double singularPoint, double leftBoundary) {
        return estimateSingularityPower(function, singularPoint, singularPoint - leftBoundary, -1.0);
    }

    public static double estimateSingularityPowerRight(FunctionDef function, double singularPoint, double rightBoundary) {
        return estimateSingularityPower(function, singularPoint, rightBoundary - singularPoint, 1.0);
    }

    private static double computeReferenceIntegral(FunctionDef function, IntegrationPlan plan) {
        if (!function.exactValueKnown) {
            return Double.NaN;
        }
        if (!plan.isImproper()) {
            IntegrationSegment segment = plan.singleSegment();
            return function.exactIntegral(segment.left, segment.right);
        }
        return function.exactIntegral(plan.originalA, plan.originalB);
    }

    private static List<SingularityPoint> classifySingularities(
            FunctionDef function,
            double a,
            double b,
            List<Double> singularPoints) {
        List<SingularityPoint> singularities = new ArrayList<>();
        for (int i = 0; i < singularPoints.size(); i++) {
            double point = singularPoints.get(i);
            double previousCut = i == 0 ? a : singularPoints.get(i - 1);
            double nextCut = i + 1 < singularPoints.size() ? singularPoints.get(i + 1) : b;
            boolean atLeft = nearlyEquals(point, a, boundaryTolerance(a, b));
            boolean atRight = nearlyEquals(point, b, boundaryTolerance(a, b));

            double leftPower = atLeft ? Double.NaN : estimateSingularityPowerLeft(function, point, previousCut);
            double rightPower = atRight ? Double.NaN : estimateSingularityPowerRight(function, point, nextCut);
            boolean principalValue = !atLeft
                    && !atRight
                    && hasPrincipalValueSymmetry(function, point, previousCut, nextCut);

            boolean convergent;
            if (atLeft) {
                convergent = Double.isFinite(rightPower) && rightPower < SINGULARITY_POWER_CONVERGENT_THRESHOLD;
            } else if (atRight) {
                convergent = Double.isFinite(leftPower) && leftPower < SINGULARITY_POWER_CONVERGENT_THRESHOLD;
            } else {
                convergent = principalValue
                        || (Double.isFinite(leftPower)
                        && Double.isFinite(rightPower)
                        && leftPower < SINGULARITY_POWER_CONVERGENT_THRESHOLD
                        && rightPower < SINGULARITY_POWER_CONVERGENT_THRESHOLD);
            }

            if (!convergent) {
                throw new IllegalArgumentException("Интеграл не существует");
            }

            singularities.add(new SingularityPoint(point, principalValue, 0.0, atLeft, atRight, leftPower, rightPower));
        }
        return singularities;
    }

    private static List<SingularityPoint> assignPrincipalValueRadii(
            double a,
            double b,
            List<SingularityPoint> singularities) {
        List<SingularityPoint> enriched = new ArrayList<>(singularities.size());
        for (int i = 0; i < singularities.size(); i++) {
            SingularityPoint singularity = singularities.get(i);
            if (!singularity.principalValue) {
                enriched.add(singularity);
                continue;
            }

            double leftLimit = i == 0
                    ? a
                    : midpoint(singularities.get(i - 1).point, singularity.point);
            double rightLimit = i + 1 == singularities.size()
                    ? b
                    : midpoint(singularity.point, singularities.get(i + 1).point);
            double radius = Math.min(singularity.point - leftLimit, rightLimit - singularity.point);
            if (!(radius > Lab3Config.ZERO_EPS)) {
                throw new IllegalArgumentException("Интеграл не существует");
            }
            enriched.add(singularity.withPrincipalValueRadius(radius));
        }
        return enriched;
    }

    private static boolean hasPrincipalValueSymmetry(
            FunctionDef function,
            double point,
            double previousCut,
            double nextCut) {
        double radius = Math.min(point - previousCut, nextCut - point) * LOCAL_PRINCIPAL_VALUE_RADIUS_FACTOR;
        return radius > Lab3Config.ZERO_EPS && isOddAroundPoint(function, point, radius);
    }

    private static List<IntegrationSegment> buildSegments(
            double a,
            double b,
            List<SingularityPoint> singularities) {
        List<IntegrationSegment> segments = new ArrayList<>();
        double cursor = a;
        int openLeftSingularityIndex = -1;
        for (int i = 0; i < singularities.size(); i++) {
            SingularityPoint singularity = singularities.get(i);
            if (singularity.principalValue) {
                double zoneLeft = singularity.point - singularity.principalValueRadius;
                double zoneRight = singularity.point + singularity.principalValueRadius;
                if (zoneLeft - cursor > Lab3Config.ZERO_EPS) {
                    segments.add(new IntegrationSegment(cursor, zoneLeft, openLeftSingularityIndex, -1));
                }
                cursor = zoneRight;
                openLeftSingularityIndex = -1;
                continue;
            }

            if (singularity.point - cursor > Lab3Config.ZERO_EPS) {
                segments.add(new IntegrationSegment(cursor, singularity.point, openLeftSingularityIndex, i));
            }
            cursor = singularity.point;
            openLeftSingularityIndex = i;
        }
        if (b - cursor > Lab3Config.ZERO_EPS) {
            segments.add(new IntegrationSegment(cursor, b, openLeftSingularityIndex, -1));
        }
        return segments;
    }

    private static double midpoint(double left, double right) {
        return left + (right - left) / 2.0;
    }

    private static void ensureFiniteOnAccessibleParts(FunctionDef function, List<IntegrationSegment> segments) {
        for (IntegrationSegment segment : segments) {
            sampleSegment(
                    function,
                    segment.left,
                    segment.right,
                    segment.leftSingularityIndex < 0,
                    segment.rightSingularityIndex < 0);
        }
    }

    private static void sampleSegment(
            FunctionDef function,
            double left,
            double right,
            boolean includeLeft,
            boolean includeRight) {
        if (right < left || right - left <= Lab3Config.ZERO_EPS) {
            throw new IllegalArgumentException("Интервал интегрирования вырождается после исключения точки разрыва.");
        }

        int from = includeLeft ? 0 : 1;
        int to = includeRight ? Lab3Config.ANALYSIS_SAMPLES : Lab3Config.ANALYSIS_SAMPLES - 1;
        for (int i = from; i <= to; i++) {
            double t = i / (double) Lab3Config.ANALYSIS_SAMPLES;
            double x = left + (right - left) * t;
            double value = function.f.applyAsDouble(x);
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException(
                        "Функция не определена на выбранном интервале. Проверьте выбранные границы интегрирования.");
            }
        }
    }

    private static String buildNote(double a, double b, List<SingularityPoint> singularities) {
        if (singularities.isEmpty()) {
            return "Разрывов на выбранном интервале нет.";
        }

        StringBuilder builder = new StringBuilder("Обнаружены точки разрыва: ");
        for (int i = 0; i < singularities.size(); i++) {
            if (i > 0) {
                builder.append("; ");
            }

            SingularityPoint singularity = singularities.get(i);
            if (singularity.leftBoundary) {
                builder.append("a = ").append(InputUtils.formatDouble(a));
            } else if (singularity.rightBoundary) {
                builder.append("b = ").append(InputUtils.formatDouble(b));
            } else {
                builder.append("x = ").append(InputUtils.formatDouble(singularity.point));
            }

            if (singularity.principalValue) {
                builder.append(" (симметричный переход через разрыв)");
            } else {
                builder.append(" (сходящийся несобственный интеграл)");
            }
        }
        builder.append(". Интеграл вычисляется по частям.");
        return builder.toString();
    }

    private static boolean isOddAroundPoint(FunctionDef function, double center, double radius) {
        int samples = 12;
        int balancedVotes = 0;
        double finalCancellation = Double.POSITIVE_INFINITY;
        for (int i = 0; i < samples; i++) {
            double delta = radius / Math.pow(2.0, i + 4.0);
            double leftValue = function.f.applyAsDouble(center - delta);
            double rightValue = function.f.applyAsDouble(center + delta);
            if (!Double.isFinite(leftValue) || !Double.isFinite(rightValue)) {
                return false;
            }
            if (leftValue * rightValue >= 0.0) {
                return false;
            }

            double leftAbs = Math.abs(leftValue);
            double rightAbs = Math.abs(rightValue);
            double ratio = Math.min(leftAbs, rightAbs) / Math.max(leftAbs, rightAbs);
            double cancellation = Math.abs(leftValue + rightValue) / Math.max(1.0, Math.max(leftAbs, rightAbs));
            if (ratio >= 0.5) {
                balancedVotes++;
            }
            finalCancellation = cancellation;
        }
        return balancedVotes >= 8 && finalCancellation < 0.08;
    }

    private static List<Double> detectSingularities(FunctionDef function, double a, double b) {
        List<Double> points = new ArrayList<>();
        if (!Double.isFinite(safeApply(function, a))) {
            points.add(a);
        }
        if (!Double.isFinite(safeApply(function, b))) {
            addUniquePoint(points, b, a, b);
        }

        double step = (b - a) / AUTO_SCAN_SAMPLES;
        double[] xs = new double[AUTO_SCAN_SAMPLES + 1];
        double[] values = new double[AUTO_SCAN_SAMPLES + 1];
        double[] finiteAbs = new double[AUTO_SCAN_SAMPLES + 1];
        int finiteCount = 0;
        for (int i = 0; i <= AUTO_SCAN_SAMPLES; i++) {
            double x = a + step * i;
            xs[i] = x;
            values[i] = safeApply(function, x);
            if (Double.isFinite(values[i])) {
                finiteAbs[finiteCount++] = Math.abs(values[i]);
            }
        }

        double typicalMagnitude = typicalFiniteMagnitude(finiteAbs, finiteCount);
        List<Candidate> candidates = new ArrayList<>();
        for (int i = 1; i <= AUTO_SCAN_SAMPLES; i++) {
            double prevPrev = i > 1 ? values[i - 2] : Double.NaN;
            double prev = values[i - 1];
            double value = values[i];
            double prevX = xs[i - 1];
            double x = xs[i];

            if (!Double.isFinite(prev)) {
                candidates.add(new Candidate(prevX, Double.POSITIVE_INFINITY, true));
                continue;
            }
            if (!Double.isFinite(value)) {
                candidates.add(new Candidate(x, Double.POSITIVE_INFINITY, true));
                continue;
            }

            if (prev * value < 0.0
                    && Math.min(Math.abs(prev), Math.abs(value)) > AUTO_SIGN_FLIP_ABS_THRESHOLD) {
                candidates.add(new Candidate((prevX + x) / 2.0, Math.min(Math.abs(prev), Math.abs(value)), true));
            }

            if (Double.isFinite(prevPrev)
                    && Math.abs(prev) > AUTO_SPIKE_FACTOR * Math.max(1.0, Math.max(Math.abs(prevPrev), Math.abs(value)))) {
                candidates.add(new Candidate(prevX, Math.abs(prev), false));
            }

            double pairScore = Math.min(Math.abs(prev), Math.abs(value));
            double pairThreshold = Math.max(AUTO_SIGN_FLIP_ABS_THRESHOLD, typicalMagnitude * AUTO_PAIR_MAGNITUDE_FACTOR);
            if (pairScore > pairThreshold) {
                candidates.add(new Candidate((prevX + x) / 2.0, pairScore, false));
            }
        }

        candidates.sort(Candidate::comparePriority);
        for (Candidate candidate : candidates) {
            double point = refineSingularity(function, a, b, candidate.point);
            if (!confirmsSingularity(function, a, b, point)) {
                continue;
            }
            addUniquePoint(points, point, a, b);
        }

        points.sort(Comparator.naturalOrder());
        return collapseNearbyPoints(points, a, b);
    }

    private static List<Double> normalizeSingularPoints(
            FunctionDef function,
            double a,
            double b,
            List<Double> points) {
        if (points.size() <= 1) {
            return points;
        }

        List<Double> normalized = new ArrayList<>();
        double tolerance = dedupTolerance(a, b);
        int index = 0;
        while (index < points.size()) {
            int end = index + 1;
            double representative = points.get(index);
            while (end < points.size() && points.get(end) - points.get(end - 1) <= tolerance) {
                double candidate = points.get(end);
                if (!Double.isFinite(safeApply(function, candidate))) {
                    representative = candidate;
                }
                end++;
            }
            normalized.add(representative);
            index = end;
        }
        return normalized;
    }

    private static void addUniquePoint(List<Double> points, double point, double a, double b) {
        for (double existing : points) {
            if (nearlyEquals(existing, point, dedupTolerance(a, b))) {
                return;
            }
        }
        points.add(point);
    }

    private static boolean nearlyEquals(double left, double right, double tolerance) {
        return Math.abs(left - right) <= tolerance;
    }

    private static double boundaryTolerance(double a, double b) {
        return Math.max((b - a) / AUTO_SCAN_SAMPLES, 1e-9);
    }

    private static double dedupTolerance(double a, double b) {
        return Math.max(96.0 * (b - a) / AUTO_SCAN_SAMPLES, 1e-7);
    }

    private static List<Double> collapseNearbyPoints(List<Double> points, double a, double b) {
        if (points.isEmpty()) {
            return points;
        }

        List<Double> collapsed = new ArrayList<>();
        double tolerance = dedupTolerance(a, b);
        for (double point : points) {
            if (collapsed.isEmpty() || Math.abs(point - collapsed.get(collapsed.size() - 1)) > tolerance) {
                collapsed.add(point);
            }
        }
        return collapsed;
    }

    private static double refineSingularity(FunctionDef function, double a, double b, double seed) {
        double width = (b - a) / AUTO_SCAN_SAMPLES;
        double left = Math.max(a, seed - width);
        double right = Math.min(b, seed + width);
        double snapped = snapToSimpleNonFinitePoint(function, left, right, seed);
        if (Double.isFinite(snapped)) {
            return snapped;
        }
        double bestPoint = seed;
        double bestScore = singularityScore(function, seed);
        for (int round = 0; round < 5; round++) {
            double localBestPoint = bestPoint;
            double localBestScore = bestScore;
            for (int i = 0; i <= 64; i++) {
                double x = left + (right - left) * i / 64.0;
                double score = singularityScore(function, x);
                if (score > localBestScore) {
                    localBestScore = score;
                    localBestPoint = x;
                }
            }
            bestPoint = localBestPoint;
            bestScore = localBestScore;
            double shrink = (right - left) / 6.0;
            left = Math.max(a, bestPoint - shrink);
            right = Math.min(b, bestPoint + shrink);
        }
        return bestPoint;
    }

    private static double snapToSimpleNonFinitePoint(FunctionDef function, double left, double right, double seed) {
        double[] candidates = {
                0.0,
                Math.rint(seed),
                Math.floor(seed),
                Math.ceil(seed)
        };
        for (double candidate : candidates) {
            if (candidate < left || candidate > right) {
                continue;
            }
            double value = safeApply(function, candidate);
            if (!Double.isFinite(value)) {
                return candidate;
            }
        }
        return Double.NaN;
    }

    private static double singularityScore(FunctionDef function, double x) {
        double value = safeApply(function, x);
        if (!Double.isFinite(value)) {
            return Double.POSITIVE_INFINITY;
        }
        return Math.abs(value);
    }

    private static double typicalFiniteMagnitude(double[] finiteAbs, int count) {
        if (count == 0) {
            return 1.0;
        }
        double[] copy = Arrays.copyOf(finiteAbs, count);
        Arrays.sort(copy);
        return copy[count / 2];
    }

    private static boolean confirmsSingularity(FunctionDef function, double a, double b, double point) {
        double tolerance = boundaryTolerance(a, b);
        boolean atLeftBoundary = nearlyEquals(point, a, tolerance);
        boolean atRightBoundary = nearlyEquals(point, b, tolerance);
        if (atLeftBoundary && Double.isFinite(safeApply(function, a))) {
            return false;
        }
        if (atRightBoundary && Double.isFinite(safeApply(function, b))) {
            return false;
        }
        if (hasLocalBlowUp(function, a, b, point)) {
            return true;
        }
        GrowthEvidence left = point > a + Lab3Config.ZERO_EPS
                ? analyzeGrowth(function, point, a, -1.0)
                : GrowthEvidence.none();
        GrowthEvidence right = point < b - Lab3Config.ZERO_EPS
                ? analyzeGrowth(function, point, b, 1.0)
                : GrowthEvidence.none();
        if (atLeftBoundary) {
            return right.strong;
        }
        if (atRightBoundary) {
            return left.strong;
        }
        // For an interior singularity, one-sided growth only means the actual
        // blow-up lies somewhere nearby, not necessarily at this candidate point.
        return left.strong && right.strong;
    }

    private static boolean hasLocalBlowUp(FunctionDef function, double a, double b, double point) {
        double maxWindow = Math.min(point - a, b - point);
        maxWindow = Math.min(maxWindow, 2.0 * (b - a) / AUTO_SCAN_SAMPLES);
        if (!(maxWindow > Lab3Config.ZERO_EPS)) {
            return false;
        }

        double previousMax = localMaxAbs(function, point, maxWindow);
        int growthVotes = 0;
        for (int i = 0; i < 5; i++) {
            maxWindow /= 2.0;
            if (!(maxWindow > Lab3Config.ZERO_EPS)) {
                break;
            }
            double currentMax = localMaxAbs(function, point, maxWindow);
            if (!Double.isFinite(currentMax)) {
                return true;
            }
            if (currentMax > previousMax * AUTO_GROWTH_RATIO_THRESHOLD) {
                growthVotes++;
            }
            previousMax = Math.max(previousMax, currentMax);
        }
        return growthVotes >= 2;
    }

    private static double localMaxAbs(FunctionDef function, double point, double radius) {
        double best = 0.0;
        for (int i = 0; i <= 32; i++) {
            double offset = radius * (2.0 * i / 32.0 - 1.0);
            double value = safeApply(function, point + offset);
            if (!Double.isFinite(value)) {
                return Double.POSITIVE_INFINITY;
            }
            best = Math.max(best, Math.abs(value));
        }
        return best;
    }

    private static GrowthEvidence analyzeGrowth(FunctionDef function, double point, double boundary, double direction) {
        double maxDistance = direction < 0.0 ? point - boundary : boundary - point;
        if (!(maxDistance > Lab3Config.ZERO_EPS)) {
            return GrowthEvidence.none();
        }

        int strongVotes = 0;
        int usablePairs = 0;
        double baseDistance = maxDistance / 8.0;
        for (int i = 0; i < 6; i++) {
            double far = baseDistance / Math.pow(2.0, i);
            double near = far / 2.0;
            if (near <= Lab3Config.ZERO_EPS || far >= maxDistance) {
                continue;
            }
            double farValue = safeApply(function, point + direction * far);
            double nearValue = safeApply(function, point + direction * near);
            if (!Double.isFinite(farValue) || !Double.isFinite(nearValue)) {
                return new GrowthEvidence(true);
            }
            double farAbs = Math.abs(farValue);
            double nearAbs = Math.abs(nearValue);
            if (nearAbs <= Lab3Config.ZERO_EPS || farAbs <= Lab3Config.ZERO_EPS) {
                continue;
            }
            usablePairs++;
            if (nearAbs / farAbs > AUTO_GROWTH_RATIO_THRESHOLD) {
                strongVotes++;
            }
        }
        return new GrowthEvidence(usablePairs >= 2 && strongVotes >= 2);
    }

    private static double estimateSingularityPower(FunctionDef function, double singularPoint, double maxDistance, double direction) {
        double distance = Math.min(maxDistance / 64.0, 0.05);
        distance = Math.max(distance, Math.max(maxDistance * 1e-6, 1e-6));
        if (!(distance > 0.0)) {
            return Double.NaN;
        }

        double[] logs = new double[4];
        int found = 0;
        for (int i = 11; i >= 0 && found < logs.length; i--) {
            double d1 = distance / Math.pow(2.0, i);
            double d2 = d1 / 2.0;
            if (d2 <= Lab3Config.ZERO_EPS || d1 >= maxDistance) {
                continue;
            }
            double v1 = safeApply(function, singularPoint + direction * d1);
            double v2 = safeApply(function, singularPoint + direction * d2);
            if (!Double.isFinite(v1) || !Double.isFinite(v2) || Math.abs(v1) <= Lab3Config.ZERO_EPS || Math.abs(v2) <= Lab3Config.ZERO_EPS) {
                continue;
            }
            logs[found++] = Math.log(Math.abs(v2 / v1)) / Math.log(d1 / d2);
        }
        if (found == 0) {
            return Double.NaN;
        }
        double sum = 0.0;
        for (int i = 0; i < found; i++) {
            sum += logs[i];
        }
        return Math.max(0.0, sum / found);
    }

    private static double safeApply(FunctionDef function, double x) {
        try {
            return function.f.applyAsDouble(x);
        } catch (RuntimeException e) {
            return Double.NaN;
        }
    }

    private static final class Candidate {
        final double point;
        final double score;
        final boolean fromSignFlip;

        Candidate(double point, double score, boolean fromSignFlip) {
            this.point = point;
            this.score = score;
            this.fromSignFlip = fromSignFlip;
        }

        static int comparePriority(Candidate left, Candidate right) {
            if (left.fromSignFlip != right.fromSignFlip) {
                return left.fromSignFlip ? -1 : 1;
            }
            return Double.compare(right.score, left.score);
        }
    }

    private static final class GrowthEvidence {
        final boolean strong;

        GrowthEvidence(boolean strong) {
            this.strong = strong;
        }

        static GrowthEvidence none() {
            return new GrowthEvidence(false);
        }
    }

    private IntegrationAnalysis() {
    }
}
