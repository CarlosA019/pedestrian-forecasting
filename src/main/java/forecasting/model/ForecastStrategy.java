package forecasting.model;

import forecasting.domain.Observation;
import java.util.List;

public interface ForecastStrategy {

    String getName();

    List<Observation> predict(List<Observation> history);
}
