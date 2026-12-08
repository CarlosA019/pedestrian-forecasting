package forecasting.model;

import forecasting.domain.Observation;
import java.util.List;

public class FeatureExtractor {

    private static final double DT = 0.4;

    public double[] extract(List<Observation> history) {
        if (history.size() < 3) {
            throw new IllegalArgumentException(
                "At least three observations are required"
            );
        }

        int n = history.size();

        Observation first = history.get(0);
        Observation last = history.get(n - 1);
        Observation previous = history.get(n - 2);
        Observation earlier = history.get(n - 3);

        double vx = (last.x() - previous.x()) / DT;
        double vy = (last.y() - previous.y()) / DT;

        double previousVx = (previous.x() - earlier.x()) / DT;
        double previousVy = (previous.y() - earlier.y()) / DT;

        double ax = (vx - previousVx) / DT;
        double ay = (vy - previousVy) / DT;

        double duration = (n - 1) * DT;

        double averageVx = (last.x() - first.x()) / duration;
        double averageVy = (last.y() - first.y()) / duration;

        return new double[] {
            vx, vy,
            ax, ay,
            averageVx, averageVy
        };
    }
}
