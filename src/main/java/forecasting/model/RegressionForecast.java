package forecasting.model;

import forecasting.domain.Observation;
import forecasting.domain.ForecastWindow;
import org.apache.commons.math3.linear.*;
import java.util.ArrayList;
import java.util.List;

public class RegressionForecast implements ForecastStrategy {

    private final FeatureExtractor extractor =
            new FeatureExtractor();

    private static final int HORIZON = 5;
    private static final int FRAME_STEP = 6;

    private RealMatrix coefficients;

    public void train(List<ForecastWindow> windows) {

        if (windows.isEmpty()) {
            throw new IllegalArgumentException("No training windows");
        }

        int n = windows.size();

        double[][] features = new double[n][7];
        double[][] targets = new double[n][10];

        for (int i = 0; i < n; i++) {

            ForecastWindow window = windows.get(i);

            List<Observation> history = window.history();

            double[] motion = extractor.extract(history);

            // Reserve the first column for the intercept
            features[i][0] = 1.0;

            // Copy the six motion features
            for (int j = 0; j < motion.length; j++) {
                features[i][j + 1] = motion[j];
            }

            Observation last = history.get(history.size() - 1);

            // Calculate actual future displacements
            for (int h = 0; h < HORIZON; h++) {

                Observation future = window.future().get(h);

                double dx = future.x() - last.x();
                double dy = future.y() - last.y();

                targets[i][2 * h] = dx;
                targets[i][2 * h + 1] = dy;
            }
        }

        // Convert Java arrays into mathematical matrices
        RealMatrix x = MatrixUtils.createRealMatrix(features);
        RealMatrix y = MatrixUtils.createRealMatrix(targets);

        // Learn regression coefficients using SVD
        coefficients = new SingularValueDecomposition(x)
                .getSolver()
                .solve(y);
    }

    @Override
    public String getName() {
        return "Linear Regression";
    }

    @Override
    public List<Observation> predict(List<Observation> history) {

        if (coefficients == null) {
            throw new IllegalStateException(
                    "Model has not been trained");
        }

        double[] motion = extractor.extract(history);

        double[] input = new double[7];

        input[0] = 1.0;

        for (int j = 0; j < motion.length; j++) {
            input[j + 1] = motion[j];
        }

        // Apply learned coefficients to the new input
        double[] displacement = coefficients.preMultiply(input);

        Observation last = history.get(history.size() - 1);

        List<Observation> predictions = new ArrayList<>();

        for (int h = 0; h < HORIZON; h++) {

            double predictedX = last.x() + displacement[2 * h];
            double predictedY = last.y() + displacement[2 * h + 1];

            int predictedFrame = last.frame() + FRAME_STEP * (h + 1);

            predictions.add(new Observation(
                    predictedFrame,
                    predictedX,
                    predictedY
            ));
        }

        return predictions;
    }
}
