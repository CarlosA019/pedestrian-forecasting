package forecasting.evaluation;

import forecasting.domain.Observation;
import forecasting.domain.ForecastWindow;
import forecasting.model.ForecastStrategy;

import java.util.List;
import java.util.Locale;

public class ForecastAnalytics {

    private static final double EPSILON = 1e-9;

    private final ForecastEvaluator evaluator =
            new ForecastEvaluator();

    public record WindowResult(
            ForecastWindow window,
            List<Observation> cvPrediction,
            List<Observation> regressionPrediction,
            ForecastEvaluator.Errors cv,
            ForecastEvaluator.Errors regression,
            int cvWithinHalfMeter,
            int cvWithinOneMeter,
            int regressionWithinHalfMeter,
            int regressionWithinOneMeter) {}

    public record Summary(
            int windows,
            int points,
            double cvADE,
            double cvFDE,
            double regressionADE,
            double regressionFDE,
            int regressionWins,
            int cvWins,
            int ties,
            double cvHalfMeterRate,
            double cvOneMeterRate,
            double regressionHalfMeterRate,
            double regressionOneMeterRate) {

        public double regressionWinRate() {
            return 100.0 * regressionWins / windows;
        }

        public double cvWinRate() {
            return 100.0 * cvWins / windows;
        }

        public double tieRate() {
            return 100.0 * ties / windows;
        }
    }

    public WindowResult evaluate(
            ForecastWindow window,
            ForecastStrategy cvModel,
            ForecastStrategy regressionModel) {

        List<Observation> cv =
                List.copyOf(cvModel.predict(window.history()));

        List<Observation> regression =
                List.copyOf(regressionModel.predict(window.history()));

        return new WindowResult(
                window,
                cv,
                regression,
                evaluator.evaluate(cv, window.future()),
                evaluator.evaluate(regression, window.future()),
                countWithin(cv, window.future(), 0.5),
                countWithin(cv, window.future(), 1.0),
                countWithin(regression, window.future(), 0.5),
                countWithin(regression, window.future(), 1.0)
        );
    }

    private int countWithin(
            List<Observation> predicted,
            List<Observation> actual,
            double threshold) {

        int count = 0;

        for (int i = 0; i < actual.size(); i++) {
            if (predicted.get(i).distanceTo(actual.get(i))
                    <= threshold) {
                count++;
            }
        }

        return count;
    }

    public Summary summarize(List<WindowResult> results) {

        if (results.isEmpty()) {
            throw new IllegalArgumentException("No results to summarize");
        }

        double cvADE = 0;
        double cvFDE = 0;
        double regressionADE = 0;
        double regressionFDE = 0;

        int cvWins = 0;
        int regressionWins = 0;
        int ties = 0;

        int points = 0;

        int cvHalf = 0;
        int cvOne = 0;
        int regHalf = 0;
        int regOne = 0;

        for (WindowResult result : results) {

            cvADE += result.cv().ade();
            cvFDE += result.cv().fde();

            regressionADE += result.regression().ade();
            regressionFDE += result.regression().fde();

            points += result.window().future().size();

            cvHalf += result.cvWithinHalfMeter();
            cvOne += result.cvWithinOneMeter();

            regHalf += result.regressionWithinHalfMeter();
            regOne += result.regressionWithinOneMeter();

            double difference =
                    result.cv().ade() - result.regression().ade();

            if (Math.abs(difference) <= EPSILON) {
                ties++;
            } else if (difference > 0) {
                regressionWins++;
            } else {
                cvWins++;
            }
        }

        int n = results.size();

        return new Summary(
                n,
                points,
                cvADE / n,
                cvFDE / n,
                regressionADE / n,
                regressionFDE / n,
                regressionWins,
                cvWins,
                ties,
                100.0 * cvHalf / points,
                100.0 * cvOne / points,
                100.0 * regHalf / points,
                100.0 * regOne / points
        );
    }

    public static String comparison(double cv, double regression) {

        if (cv <= EPSILON && regression <= EPSILON) {
            return "Both models predict perfectly";
        }

        if (Math.abs(cv - regression) <= EPSILON) {
            return "Constant velocity and regression models tie";
        }

        if (cv <= EPSILON) {
            return "Constant velocity predicts perfectly";
        }

        double improvement = 100.0 * (cv - regression) / cv;

        if (improvement > 0) {
            return String.format(Locale.US,
                    "Regression: %.1f%% lower error", improvement);
        }

        return String.format(Locale.US,
                "Regression: %.1f%% higher error", -improvement);
    }
}
