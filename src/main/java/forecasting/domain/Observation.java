package forecasting.domain;

public record Observation(int frame, double x, double y) {

    public double distanceTo(Observation other) {
        return Math.hypot(x - other.x(), y - other.y());
    }
}
