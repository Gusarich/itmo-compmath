package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class AnalysisResult {
    public final OdeInput input;
    public final double[] x;
    public final double[] exactY;
    public final List<MethodResult> results;

    public AnalysisResult(OdeInput input, double[] x, double[] exactY, List<MethodResult> results) {
        this.input = input;
        this.x = x.clone();
        this.exactY = exactY.clone();
        this.results = Collections.unmodifiableList(new ArrayList<>(results));
    }

    public MethodResult resultFor(OdeMethod method) {
        for (MethodResult result : results) {
            if (result.method == method) {
                return result;
            }
        }
        return null;
    }
}
