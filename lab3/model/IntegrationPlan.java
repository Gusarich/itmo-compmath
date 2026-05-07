package model;

import app.Lab3Config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class IntegrationPlan {
    public final double originalA;
    public final double originalB;
    public final double exactIntegral;
    public final String note;
    public final List<IntegrationSegment> segments;
    public final List<SingularityPoint> singularities;

    public IntegrationPlan(
            double originalA,
            double originalB,
            double exactIntegral,
            String note,
            List<IntegrationSegment> segments,
            List<SingularityPoint> singularities) {
        this.originalA = originalA;
        this.originalB = originalB;
        this.exactIntegral = exactIntegral;
        this.note = note;
        this.segments = Collections.unmodifiableList(new ArrayList<>(segments));
        this.singularities = Collections.unmodifiableList(new ArrayList<>(singularities));
    }

    public boolean hasRegularSegments() {
        for (IntegrationSegment segment : segments) {
            if (segment.right - segment.left > Lab3Config.ZERO_EPS) {
                return true;
            }
        }
        return false;
    }

    public boolean hasSingleSegment() {
        return segments.size() == 1 && segments.get(0).right - segments.get(0).left > Lab3Config.ZERO_EPS;
    }

    public IntegrationSegment singleSegment() {
        if (!hasSingleSegment()) {
            throw new IllegalStateException("Интегральный план содержит не один сегмент.");
        }
        return segments.get(0);
    }

    public boolean isImproper() {
        return !singularities.isEmpty();
    }
}
