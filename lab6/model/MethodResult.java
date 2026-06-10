package model;

public final class MethodResult {
    public final OdeMethod method;
    public final boolean valid;
    public final double[] y;
    public final double maxRungeError;
    public final double maxExactError;
    public final String status;
    public final String details;

    private MethodResult(
            OdeMethod method,
            boolean valid,
            double[] y,
            double maxRungeError,
            double maxExactError,
            String status,
            String details) {
        this.method = method;
        this.valid = valid;
        this.y = y;
        this.maxRungeError = maxRungeError;
        this.maxExactError = maxExactError;
        this.status = status;
        this.details = details;
    }

    public static MethodResult valid(
            OdeMethod method,
            double[] y,
            double maxRungeError,
            double maxExactError,
            String status,
            String details) {
        return new MethodResult(method, true, y, maxRungeError, maxExactError, status, details);
    }

    public static MethodResult invalid(OdeMethod method, String status) {
        return new MethodResult(method, false, new double[0], Double.NaN, Double.NaN, status, "");
    }
}
