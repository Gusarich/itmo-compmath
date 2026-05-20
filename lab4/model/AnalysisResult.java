package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class AnalysisResult {
    public final ApproximationDataset dataset;
    public final List<ApproximationResult> approximations;
    public final ApproximationResult best;

    public AnalysisResult(ApproximationDataset dataset, List<ApproximationResult> approximations) {
        this.dataset = dataset;
        this.approximations = Collections.unmodifiableList(new ArrayList<>(approximations));
        this.best = findBest(this.approximations);
    }

    private static ApproximationResult findBest(List<ApproximationResult> results) {
        ApproximationResult best = null;
        for (ApproximationResult result : results) {
            if (!result.valid) {
                continue;
            }
            if (best == null || result.standardDeviation < best.standardDeviation) {
                best = result;
            }
        }
        return best;
    }
}
