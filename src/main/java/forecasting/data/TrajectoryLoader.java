package forecasting.data;

import forecasting.domain.Observation;
import forecasting.domain.Trajectory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class TrajectoryLoader {

    public List<Trajectory> load(Path path) throws IOException {

        Map<Integer, List<Observation>> pedestrians =
                new TreeMap<>();

        int lineNumber = 0;

        for (String line : Files.readAllLines(path)) {

            lineNumber++;

            if (line.isBlank()) {
                continue;
            }

            String[] columns = line.trim().split("\\s+");

            if (columns.length != 8) {
                throw new IOException(
                        "Invalid row at line " + lineNumber);
            }

            try {
                int frame = (int) Double.parseDouble(columns[0]);
                int id = (int) Double.parseDouble(columns[1]);

                double x = Double.parseDouble(columns[2]);
                double y = Double.parseDouble(columns[4]);

                Observation observation =
                        new Observation(frame, x, y);

                pedestrians
                        .computeIfAbsent(id, key -> new ArrayList<>())
                        .add(observation);

            } catch (NumberFormatException e) {
                throw new IOException(
                        "Invalid number at line " + lineNumber, e);
            }
        }

        List<Trajectory> trajectories = new ArrayList<>();

        for (var entry : pedestrians.entrySet()) {
            trajectories.add(new Trajectory(
                    entry.getKey(), entry.getValue()));
        }

        return trajectories;
    }
}
