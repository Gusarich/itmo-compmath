package view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class GraphOverlay {
    public final Double selectedFrom;
    public final Double selectedTo;
    public final List<GraphInterval> effectiveIntervals;
    public final List<Double> singularityPoints;

    public GraphOverlay(
            Double selectedFrom,
            Double selectedTo,
            List<GraphInterval> effectiveIntervals,
            List<Double> singularityPoints) {
        this.selectedFrom = selectedFrom;
        this.selectedTo = selectedTo;
        this.effectiveIntervals = Collections.unmodifiableList(new ArrayList<>(effectiveIntervals));
        this.singularityPoints = Collections.unmodifiableList(new ArrayList<>(singularityPoints));
    }

    public static GraphOverlay empty() {
        return new GraphOverlay(null, null, List.of(), List.of());
    }

    public boolean hasSelectedInterval() {
        return selectedFrom != null && selectedTo != null && selectedFrom < selectedTo;
    }
}
