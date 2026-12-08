# Testing and Verification

## Automated testing

JUnit 5 tests cover:

- Euclidean distance calculations
- Chronological trajectory ordering
- Sliding window generation
- Short trajectories and missing frames
- Constant velocity predictions
- Regression on synthetic straight-line movement
- ADE and FDE calculations
- Invalid prediction lengths and frames
- Analytics comparisons, ties and zero baselines
- Aggregate accuracy calculations

Run the test suite:

    mvn test

## Manual verification

- Compare plotted trajectories against raw ETH coordinates.
- Select multiple pedestrians.
- Move the prediction window slider.
- Verify current-window analytics change with the selection.
- Verify pedestrian statistics remain stable within that person.
- Verify overall test statistics remain unchanged.
- Compare GUI aggregate errors with CLI results.

## Known limitations

The automated tests use controlled synthetic examples.
The real ETH evaluation complements these tests but does
not establish performance on unseen environments.
