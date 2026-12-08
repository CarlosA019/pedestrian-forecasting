 package forecasting.domain;

import java.util.List;
import java.util.Comparator;

public class Trajectory {

    private final int pedestrianId;
    private final List<Observation> observations;

    public Trajectory(int pedestrianId,
                      List<Observation> observations) {
        this.pedestrianId = pedestrianId;
        this.observations = observations.stream()
                .sorted(Comparator.comparingInt(Observation::frame))
                .toList();
    }

    public int getPedestrianId() {
        return pedestrianId;
    }

    public List<Observation> getObservations() {
        return observations;
    }

    public int size() {
        return observations.size();
    }
}
