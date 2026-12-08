package forecasting;

import forecasting.domain.*;
import forecasting.model.*;
import forecasting.evaluation.*;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ForecastingTest {

    private static final double EPS = 1e-8;

    private List<Observation> straightPath(int count) {
        List<Observation> observations = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            observations.add(
                    new Observation(i * 6, i * 0.4, 0));
        }

        return observations;
    }

    @Test
    void observationCalculatesEuclideanDistance() {

        Observation a = new Observation(0, 0, 0);
        Observation b = new Observation(6, 3, 4);

        assertEquals(5.0, a.distanceTo(b), EPS);
    }

    @Test
    void trajectorySortsObservations() {

        Trajectory trajectory = new Trajectory(
                1,
                List.of(
                        new Observation(12, 2, 0),
                        new Observation(0, 0, 0),
                        new Observation(6, 1, 0)
                ));

        assertEquals(0,
                trajectory.getObservations().get(0).frame());

        assertEquals(12,
                trajectory.getObservations().get(2).frame());
    }

    @Test
    void slidingWindowGeneratesCorrectCount() {

        Trajectory trajectory =
                new Trajectory(1, straightPath(15));

        List<ForecastWindow> windows =
                new WindowGenerator().generate(trajectory);

        assertEquals(5, windows.size());
        assertEquals(6, windows.get(0).history().size());
        assertEquals(5, windows.get(0).future().size());
    }

    @Test
    void shortTrajectoryProducesNoWindows() {

        Trajectory trajectory =
                new Trajectory(1, straightPath(10));

        assertTrue(
                new WindowGenerator().generate(trajectory).isEmpty());
    }

    @Test
    void slidingWindowRejectsMissingFrames() {

        List<Observation> observations = straightPath(12);

        observations.remove(5);

        Trajectory trajectory =
                new Trajectory(1, observations);

        assertTrue(
                new WindowGenerator().generate(trajectory).isEmpty());
    }

    @Test
    void constantVelocityPredictsStraightMovement() {

        List<Observation> observations = straightPath(11);

        ForecastStrategy model = new ConstantVelocityForecast();

        List<Observation> predicted =
                model.predict(observations.subList(0, 6));

        ForecastEvaluator.Errors errors =
                new ForecastEvaluator().evaluate(
                        predicted, observations.subList(6, 11));

        assertEquals(0.0, errors.ade(), EPS);
        assertEquals(0.0, errors.fde(), EPS);
    }

    @Test
    void evaluatorMeasuresKnownErrors() {

        List<Observation> actual = List.of(
                new Observation(6, 0, 0),
                new Observation(12, 0, 0));

        List<Observation> predicted = List.of(
                new Observation(6, 1, 0),
                new Observation(12, 3, 0));

        ForecastEvaluator.Errors errors =
                new ForecastEvaluator().evaluate(predicted, actual);

        assertEquals(2.0, errors.ade(), EPS);
        assertEquals(3.0, errors.fde(), EPS);
    }

    @Test
    void evaluatorRejectsMismatchedFrames() {

        assertThrows(IllegalArgumentException.class, () ->
                new ForecastEvaluator().evaluate(
                        List.of(new Observation(0, 0, 0)),
                        List.of(new Observation(6, 0, 0))));
    }

    @Test
    void evaluatorRejectsDifferentPredictionLengths() {

        assertThrows(IllegalArgumentException.class, () ->
                new ForecastEvaluator().evaluate(
                        List.of(),
                        List.of(new Observation(6, 0, 0))));
    }

    @Test
    void regressionLearnsStraightMovement() {

        Trajectory trajectory =
                new Trajectory(1, straightPath(30));

        List<ForecastWindow> windows =
                new WindowGenerator().generate(trajectory);

        RegressionForecast regression = new RegressionForecast();

        regression.train(windows);

        // A separate synthetic trajectory with a different origin.
        List<Observation> test = new ArrayList<>();

        for (Observation o : straightPath(11)) {
            test.add(new Observation(
                    o.frame(), o.x() + 10, o.y() + 5));
        }

        ForecastEvaluator.Errors errors =
                new ForecastEvaluator().evaluate(
                        regression.predict(test.subList(0, 6)),
                        test.subList(6, 11));

        assertEquals(0.0, errors.ade(), EPS);
        assertEquals(0.0, errors.fde(), EPS);
    }

    @Test
    void analyticsHandlesTies() {

        assertEquals(
                "Constant velocity and regression models tie",
                ForecastAnalytics.comparison(0.5, 0.5));
    }

    @Test
    void analyticsHandlesPerfectPredictions() {

        assertEquals(
                "Both models predict perfectly",
                ForecastAnalytics.comparison(0, 0));
    }

    @Test
    void analyticsHandlesZeroBaseline() {

        assertEquals(
                "Constant velocity predicts perfectly",
                ForecastAnalytics.comparison(0, 0.5));
    }

    @Test
    void analyticsReportsRelativeImprovement() {

        assertEquals(
                "Regression: 20.0% lower error",
                ForecastAnalytics.comparison(0.5, 0.4));
    }

    @Test
    void analyticsAggregatesPerfectPredictions() {

        ForecastWindow window = new WindowGenerator()
                .generate(new Trajectory(1, straightPath(11)))
                .get(0);

        ForecastAnalytics analytics = new ForecastAnalytics();

        ForecastStrategy model = new ConstantVelocityForecast();

        var result = analytics.evaluate(window, model, model);

        var summary = analytics.summarize(List.of(result));

        assertEquals(1, summary.windows());
        assertEquals(5, summary.points());
        assertEquals(1, summary.ties());

        assertEquals(100.0, summary.tieRate(), EPS);
        assertEquals(100.0, summary.cvHalfMeterRate(), EPS);
        assertEquals(100.0, summary.regressionOneMeterRate(), EPS);
    }
}
