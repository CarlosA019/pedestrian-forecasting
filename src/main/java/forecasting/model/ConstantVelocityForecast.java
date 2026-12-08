package forecasting.model;

import forecasting.domain.Observation;
import forecasting.domain.ForecastWindow;

import java.util.ArrayList;
import java.util.List;

public class ConstantVelocityForecast implements ForecastStrategy {

    @Override
    public String getName() {
        return "Constant Velocity";
    }

    @Override
    public List<Observation> predict(List<Observation> history) {

        Observation last = history.get(history.size() - 1);
        Observation previous = history.get(history.size() - 2);

        double vx = (last.x() - previous.x())
                / ForecastWindow.TIME_STEP;

        double vy = (last.y() - previous.y())
                / ForecastWindow.TIME_STEP;

        List<Observation> predictions = new ArrayList<>();

        for (int i = 1; i <= ForecastWindow.FUTURE_SIZE; i++) {

            double time = i * ForecastWindow.TIME_STEP;

            double x = last.x() + vx * time;
            double y = last.y() + vy * time;

            int frame = last.frame()
                    + i * ForecastWindow.FRAME_STEP;

            predictions.add(new Observation(frame, x, y));
        }

        return predictions;
    }
}
