package model;

public final class IntegrationResult {
    public final double approximate;
    public final double exact;
    public final double absoluteError;
    public final double relativeError;
    public final double previousApproximation;
    public final double rungeEstimate;
    public final double step;
    public final long partitions;
    public final long refinements;
    public final int order;
    public final boolean converged;
    public final String note;

    public IntegrationResult(
            double approximate,
            double exact,
            double absoluteError,
            double relativeError,
            double previousApproximation,
            double rungeEstimate,
            double step,
            long partitions,
            long refinements,
            int order,
            boolean converged,
            String note) {
        this.approximate = approximate;
        this.exact = exact;
        this.absoluteError = absoluteError;
        this.relativeError = relativeError;
        this.previousApproximation = previousApproximation;
        this.rungeEstimate = rungeEstimate;
        this.step = step;
        this.partitions = partitions;
        this.refinements = refinements;
        this.order = order;
        this.converged = converged;
        this.note = note;
    }
}
