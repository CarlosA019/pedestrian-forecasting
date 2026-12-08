package forecasting.domain;

import java.util.List;

public record ForecastWindow(
        int pedestrianId,
        List<Observation> history,
        List<Observation> future) {

    public static final int HISTORY_SIZE = 6;
    public static final int FUTURE_SIZE = 5;
    public static final int FRAME_STEP = 6;
    public static final double TIME_STEP = 0.4;

    public ForecastWindow {
        history = List.copyOf(history);
        future = List.copyOf(future);
    }
}
