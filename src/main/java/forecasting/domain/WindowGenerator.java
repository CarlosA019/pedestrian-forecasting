package forecasting.domain;

import java.util.ArrayList;
import java.util.List;

public class WindowGenerator {

    public List<ForecastWindow> generate(Trajectory trajectory) {

        List<ForecastWindow> windows = new ArrayList<>();
        List<Observation> points = trajectory.getObservations();

        int total = ForecastWindow.HISTORY_SIZE
                  + ForecastWindow.FUTURE_SIZE;

        for (int i = 0; i + total <= points.size(); i++) {

            List<Observation> segment =
                    points.subList(i, i + total);

            boolean continuous = true;

            for (int j = 1; j < segment.size(); j++) {
                if (segment.get(j).frame()
                        - segment.get(j - 1).frame()
                        != ForecastWindow.FRAME_STEP) {
                    continuous = false;
                    break;
                }
            }

            if (!continuous) {
                continue;
            }

            windows.add(new ForecastWindow(
                    trajectory.getPedestrianId(),
                    segment.subList(0, ForecastWindow.HISTORY_SIZE),
                    segment.subList(ForecastWindow.HISTORY_SIZE, total)
            ));
        }

        return windows;
    }
}
