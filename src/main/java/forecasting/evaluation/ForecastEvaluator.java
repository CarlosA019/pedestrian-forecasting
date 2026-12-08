package forecasting.evaluation;

import forecasting.domain.Observation;
import java.util.List;

public class ForecastEvaluator {

    public record Errors(double ade, double fde) {}

    public Errors evaluate(
            List<Observation> predicted,
            List<Observation> actual) {

        if (predicted.size() != actual.size()
                || actual.isEmpty()) {
            throw new IllegalArgumentException(
                    "Invalid prediction size");
        }

        double totalError = 0.0;

        for (int i = 0; i < actual.size(); i++) {

            if (predicted.get(i).frame() != actual.get(i).frame()) {
                throw new IllegalArgumentException(
                        "Prediction frames do not match");
            }

            totalError += predicted.get(i)
                    .distanceTo(actual.get(i));
        }

        double ade = totalError / actual.size();

        int last = actual.size() - 1;

        double fde = predicted.get(last)
                .distanceTo(actual.get(last));

        return new Errors(ade, fde);
    }
}
