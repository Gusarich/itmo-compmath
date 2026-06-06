package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class AnalysisResult {
    public final InterpolationDataset dataset;
    public final double targetX;
    public final DifferenceTable differences;
    public final List<InterpolationResult> results;

    public AnalysisResult(
            InterpolationDataset dataset,
            double targetX,
            DifferenceTable differences,
            List<InterpolationResult> results) {
        this.dataset = dataset;
        this.targetX = targetX;
        this.differences = differences;
        this.results = Collections.unmodifiableList(new ArrayList<>(results));
    }

    public InterpolationResult resultFor(InterpolationMethod method) {
        for (InterpolationResult result : results) {
            if (result.method == method) {
                return result;
            }
        }
        return null;
    }
}
