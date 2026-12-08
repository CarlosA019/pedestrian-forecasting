# Software Architecture

## Architectural style

Layered architecture, with MVC-style separation in the
presentation layer.

```mermaid
flowchart TD
    Main --> Data[Data layer]
    Main --> Model[Forecasting layer]
    Main --> Controller
    Controller --> Evaluation[Evaluation layer]
    Controller --> View
    Data --> Domain
    Model --> Domain
    Evaluation --> Model
    Evaluation --> Domain
    View --> Domain

### Architectural decision log

```bash
cat > docs/DECISION_LOG.md <<'EOF'
# Architectural Decision Log

## ADR-001: Layered architecture

Decision: Separate data, domain, forecasting, evaluation
and presentation.

Rationale: The application has distinct responsibilities
and needs interchangeable forecasting algorithms.

Trade-off: More classes and interfaces than a monolithic
implementation, in exchange for maintainability and testing.

## ADR-002: ETH dataset

Decision: Use real prerecorded ETH pedestrian annotations.

Rationale: Provides position measurements and actual future
trajectories without requiring computer vision processing.

Trade-off: The initial experiment is limited to one scene.

## ADR-003: Strategy pattern

Decision: Define a common ForecastStrategy interface.

Rationale: Allow constant velocity, regression and future
models to share the same evaluation and presentation code.

## ADR-004: Apache Commons Math and SVD

Decision: Implement feature extraction and training data
construction in Java, using Apache Commons Math for
least-squares regression.

Rationale: Provides numerical matrix operations without
requiring a larger machine learning framework.

## ADR-005: Pedestrian-level data separation

Decision: Split pedestrian IDs before generating windows.

Rationale: Reduce leakage between overlapping windows
belonging to the same pedestrian.

Trade-off: Only one seeded split is evaluated initially.

## ADR-006: Swing instead of JavaFX

Decision: Use Swing and Java2D for the desktop interface.

Rationale: Reduce dependency and configuration complexity
while preserving interactive visualization requirements.

## ADR-007: Three-level analytics

Decision: Display current window, selected pedestrian and
overall test performance.

Rationale: Aggregate accuracy alone hides differences
between individual trajectories and prediction windows.

## ADR-008: Cached prediction results

Decision: Calculate test predictions once for the viewer
and cache pedestrian summaries.

Rationale: Avoid repeatedly running forecasting algorithms
whenever the user changes the selected window.

Trade-off: Additional memory usage for faster interaction.

## ADR-009: Accuracy thresholds and ties

Decision: Report percentages within 0.5 and 1 meter, along
with relative error improvements and ADE win rates.

Rationale: Regression does not have a universal percentage
accuracy score. Distance thresholds are interpretable.

Ties are counted separately. Perfect baseline predictions
are handled without division by zero.
