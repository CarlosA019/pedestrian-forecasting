package forecasting.ui;

import forecasting.domain.Observation;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class TrajectoryView extends JFrame {

    private final TrajectoryPanel panel = new TrajectoryPanel();

    private final AnalyticsPanel analyticsPanel = new AnalyticsPanel();

    public AnalyticsPanel getAnalyticsPanel() {
        return analyticsPanel;
    }

    private final JComboBox<Integer> pedestrianSelector =
            new JComboBox<>();

    private final JSlider windowSlider = new JSlider();

    private final JLabel windowLabel = new JLabel();
    private final JLabel frameLabel = new JLabel();

    private final JLabel cvErrors = new JLabel();
    private final JLabel regressionErrors = new JLabel();

    private final JLabel overallResults = new JLabel();

    private boolean updatingControls = false;

    public TrajectoryView() {

        super("Pedestrian Trajectory Forecasting");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel controls = new JPanel(new FlowLayout());

        controls.add(new JLabel("Pedestrian:"));
        controls.add(pedestrianSelector);
        controls.add(new JLabel("Window:"));

        windowSlider.setPreferredSize(new Dimension(200, 40));

        controls.add(windowSlider);
        controls.add(windowLabel);
        controls.add(frameLabel);

        add(controls, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);
        add(analyticsPanel, BorderLayout.EAST);

        JPanel information = new JPanel(new GridLayout(0, 1, 5, 5));

        information.setBorder(
                BorderFactory.createEmptyBorder(10, 20, 15, 20));

        information.add(new JLabel(
                "Prediction horizon: 2.0 seconds"));

        JPanel legend = new JPanel(new FlowLayout());

        addLegend(legend, "Observed", new Color(37, 99, 235));
        addLegend(legend, "Actual", new Color(22, 163, 74));
        addLegend(legend, "Constant Velocity", new Color(234, 88, 12));
        addLegend(legend, "Regression", new Color(147, 51, 234));

        information.add(legend);

        add(information, BorderLayout.SOUTH);

        pack();

        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
    }

    private void addLegend(JPanel legend, String name, Color color) {

        JLabel label = new JLabel("● " + name);

        label.setForeground(color);

        legend.add(label);
    }

    public void setPedestrians(List<Integer> ids) {

        updatingControls = true;

        pedestrianSelector.removeAllItems();

        for (Integer id : ids) {
            pedestrianSelector.addItem(id);
        }

        updatingControls = false;
    }

    public void setWindowCount(int count) {

        updatingControls = true;

        windowSlider.setMinimum(0);
        windowSlider.setMaximum(Math.max(0, count - 1));
        windowSlider.setValue(0);
        windowSlider.setEnabled(count > 1);

        updatingControls = false;
    }

    public void onPedestrianSelected(Consumer<Integer> action) {

        pedestrianSelector.addActionListener(event -> {

            Integer id = (Integer)
                    pedestrianSelector.getSelectedItem();

            if (!updatingControls && id != null) {
                action.accept(id);
            }
        });
    }

    public void onWindowSelected(IntConsumer action) {

        windowSlider.addChangeListener(event -> {

            if (!updatingControls) {
                action.accept(windowSlider.getValue());
            }
        });
    }

    public void displayTrajectories(
            List<Observation> history,
            List<Observation> actual,
            List<Observation> cv,
            List<Observation> regression) {

        panel.setTrajectories(history, actual, cv, regression);
    }

    public void displayWindow(int index, int count, int frame) {

        windowLabel.setText((index + 1) + " / " + count);
        frameLabel.setText("Frame: " + frame);
    }

    public void displayErrors(
            double cvADE, double cvFDE,
            double regressionADE, double regressionFDE) {

        cvErrors.setText(String.format(
                "Selected window — Constant Velocity: ADE %.4f m | FDE %.4f m",
                cvADE, cvFDE));

        regressionErrors.setText(String.format(
                "Selected window — Linear Regression: ADE %.4f m | FDE %.4f m",
                regressionADE, regressionFDE));
    }

    public void displayOverallResults(
            double cvADE, double cvFDE,
            double regressionADE, double regressionFDE) {

        overallResults.setText(String.format(
                "<html><b>Overall test results</b><br>"
                + "Constant Velocity: ADE %.4f m | FDE %.4f m<br>"
                + "Linear Regression: ADE %.4f m | FDE %.4f m</html>",
                cvADE, cvFDE, regressionADE, regressionFDE));
    }
}
