package forecasting.ui;

import forecasting.domain.ForecastWindow;
import forecasting.domain.Observation;
import forecasting.model.ForecastStrategy;
import forecasting.evaluation.ForecastAnalytics;
import forecasting.evaluation.ForecastAnalytics.WindowResult;
import forecasting.evaluation.ForecastAnalytics.Summary;

import java.util.*;

public class TrajectoryController {

    private final TrajectoryView view;

    private final ForecastAnalytics analytics =
            new ForecastAnalytics();

    private final Map<Integer, List<WindowResult>> resultsByPedestrian =
            new TreeMap<>();

    private final Map<Integer, Summary> pedestrianSummaries =
            new HashMap<>();

    private List<WindowResult> selectedResults = List.of();

    public TrajectoryController(
            TrajectoryView view,
            List<ForecastWindow> windows,
            ForecastStrategy constantVelocity,
            ForecastStrategy regression) {

        if (windows.isEmpty()) {
            throw new IllegalArgumentException("No test windows");
        }

        this.view = view;

        List<WindowResult> allResults = new ArrayList<>();

        for (ForecastWindow window : windows) {

            WindowResult result = analytics.evaluate(
                    window, constantVelocity, regression);

            allResults.add(result);

            resultsByPedestrian
                    .computeIfAbsent(
                            window.pedestrianId(),
                            id -> new ArrayList<>())
                    .add(result);
        }

        for (var entry : resultsByPedestrian.entrySet()) {

            pedestrianSummaries.put(
                    entry.getKey(),
                    analytics.summarize(entry.getValue()));
        }

        List<Integer> ids =
                new ArrayList<>(resultsByPedestrian.keySet());

        view.setPedestrians(ids);

        view.onPedestrianSelected(this::selectPedestrian);
        view.onWindowSelected(this::showWindow);

        view.getAnalyticsPanel().showOverall(
                analytics.summarize(allResults));

        selectPedestrian(ids.get(0));
    }

    private void selectPedestrian(int id) {

        selectedResults = resultsByPedestrian.get(id);

        view.setWindowCount(selectedResults.size());

        view.getAnalyticsPanel().showPedestrian(
                id, pedestrianSummaries.get(id));

        showWindow(0);
    }

    private void showWindow(int index) {

        if (index < 0 || index >= selectedResults.size()) {
            return;
        }

        WindowResult result = selectedResults.get(index);

        ForecastWindow window = result.window();

        List<Observation> history = window.history();

        view.displayTrajectories(
                history,
                window.future(),
                result.cvPrediction(),
                result.regressionPrediction());

        view.displayWindow(
                index,
                selectedResults.size(),
                history.get(history.size() - 1).frame());

        view.getAnalyticsPanel().showWindow(
                analytics.summarize(List.of(result)));
    }
}
