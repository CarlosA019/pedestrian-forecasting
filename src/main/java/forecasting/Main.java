package forecasting;

import forecasting.data.TrajectoryLoader;
import forecasting.domain.*;
import forecasting.model.*;
import forecasting.ui.*;
import javax.swing.SwingUtilities;
import forecasting.evaluation.ForecastEvaluator;

import java.nio.file.Path;
import java.util.*;

public class Main {

    public static void main(String[] args) throws Exception {

        TrajectoryLoader loader = new TrajectoryLoader();

        List<Trajectory> trajectories = loader.load(
                Path.of("data/ewap_dataset/seq_eth/obsmat.txt"));

        Collections.shuffle(trajectories, new Random(42));

        int split = (int) (trajectories.size() * 0.8);

        List<Trajectory> training = trajectories.subList(0, split);
        List<Trajectory> testing = trajectories.subList(
                split, trajectories.size());

        WindowGenerator generator = new WindowGenerator();

        List<ForecastWindow> trainWindows = new ArrayList<>();
        List<ForecastWindow> testWindows = new ArrayList<>();

        for (Trajectory trajectory : training) {
            trainWindows.addAll(generator.generate(trajectory));
        }

        for (Trajectory trajectory : testing) {
            testWindows.addAll(generator.generate(trajectory));
        }

        System.out.println("Pedestrians: " + trajectories.size());
        System.out.println("Training pedestrians: " + training.size());
        System.out.println("Testing pedestrians: " + testing.size());
        System.out.println("Training windows: " + trainWindows.size());
        System.out.println("Testing windows: " + testWindows.size());

        RegressionForecast regression = new RegressionForecast();

        regression.train(trainWindows);

        List<ForecastStrategy> models = List.of(
                new ConstantVelocityForecast(),
                regression
        );

        for (ForecastStrategy model : models) {
            evaluateModel(model, testWindows);
        }

        SwingUtilities.invokeLater(() -> {

            TrajectoryView view = new TrajectoryView();

            new TrajectoryController(
                    view,
                    testWindows,
                    models.get(0),
                    models.get(1));

            view.setVisible(true);
        });
    }

    private static void evaluateModel(
            ForecastStrategy model,
            List<ForecastWindow> windows) {

        if (windows.isEmpty()) {
            throw new IllegalStateException("No valid test windows");
        }

        ForecastEvaluator evaluator = new ForecastEvaluator();

        double totalADE = 0;
        double totalFDE = 0;

        for (ForecastWindow window : windows) {

            List<Observation> predicted =
                    model.predict(window.history());

            ForecastEvaluator.Errors errors =
                    evaluator.evaluate(predicted, window.future());

            totalADE += errors.ade();
            totalFDE += errors.fde();
        }

        System.out.println("\nModel: " + model.getName());

        System.out.printf("ADE: %.4f meters%n",
                totalADE / windows.size());

        System.out.printf("FDE: %.4f meters%n",
                totalFDE / windows.size());
    }
}
