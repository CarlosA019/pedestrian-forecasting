# Pedestrian Trajectory Forecasting Using Regression Models

[![Java CI](https://github.com/CarlosA019/pedestrian-forecasting/actions/workflows/ci.yml/badge.svg)](https://github.com/CarlosA019/pedestrian-forecasting/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-17+-ED8B00)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36)
![Dataset](https://img.shields.io/badge/Dataset-ETH-2563EB)
![Model](https://img.shields.io/badge/Model-Linear_Regression-9333EA)
![Architecture](https://img.shields.io/badge/Architecture-Layered-16A34A)


A Java application that evaluates short-term pedestrian trajectory
forecasting using constant velocity and multiple linear regression
on real-world pedestrian movement data.

## Research Question

Can a trained linear regression model predict short-term pedestrian
movement more accurately than a constant velocity model?

## Motivation

Autonomous vehicles and robots need to anticipate pedestrian
movement. This project investigates whether a learned regression
model can outperform a simple constant velocity baseline while
demonstrating modular and extensible software architecture.

## Features

- Real ETH pedestrian trajectory dataset
- Two-second observation and prediction horizons
- Constant velocity forecasting
- Multiple linear regression using Singular Value Decomposition (SVD)
- Pedestrian-level training and testing separation
- Interactive Java Swing trajectory visualization
- Per-window, per-pedestrian, and overall analytics
- Distance-based prediction accuracy and model win rates
- Automated JUnit tests

## Experimental Results

![Displacement Error Comparison](docs/assets/displacement-error.svg)

| Model | ADE (m) | FDE (m) |
| --- | ---: | ---: |
| Constant Velocity | 0.2979 | 0.4977 |
| Linear Regression | 0.2366 | 0.3961 |
| Error Reduction | 20.6% | 20.4% |

Linear regression achieved lower average and final displacement
errors than the constant velocity baseline across the held-out
test windows.

However, regression does not outperform constant velocity in every
individual scenario.

### Evaluation Metrics

- **ADE (Average Displacement Error):** Average Euclidean distance
  between predicted and actual positions across the prediction horizon.
- **FDE (Final Displacement Error):** Euclidean distance between the
  final predicted position and the actual final position.

Lower values indicate better forecasting performance.

### Dataset and Experimental Setup

| Property | Value |
| --- | ---: |
| Dataset | ETH |
| Total pedestrians | 360 |
| Total observations | 8,908 |
| Training pedestrians | 288 |
| Testing pedestrians | 72 |
| Training windows | 4,510 |
| Testing windows | 898 |
| Observation horizon | 2 seconds |
| Prediction horizon | 2 seconds |
| Random seed | 42 |

Data is split by pedestrian before generating sliding windows to
prevent overlapping observations from the same pedestrian appearing
in both training and testing sets.

## Interactive Visualization

The application provides an interactive two-dimensional viewer
for comparing pedestrian trajectories.

- Blue: Observed trajectory
- Green: Actual future trajectory
- Orange: Constant velocity prediction
- Purple: Linear regression prediction

The analytics dashboard compares forecasting performance at
three levels:

1. Current prediction window
2. Selected pedestrian across all valid windows
3. Overall held-out test dataset

Users can explore displacement errors, relative error reduction,
model win rates, and prediction accuracy within distance thresholds.

## Software Architecture

The application follows a layered architecture with separation
of responsibilities between data loading, domain objects,
forecasting, evaluation, and presentation.

| Package | Responsibility |
| --- | --- |
| `forecasting.data` | Dataset loading and parsing |
| `forecasting.domain` | Observations, trajectories, and sliding windows |
| `forecasting.model` | Forecasting strategies and feature extraction |
| `forecasting.evaluation` | Error calculations and analytics |
| `forecasting.ui` | Visualization and user interaction |

### Design Patterns

- **Strategy:** Forecasting algorithms implement a common
  `ForecastStrategy` interface, allowing models to be exchanged
  without modifying the evaluation or visualization components.
- **Model-View-Controller:** Separates prediction data, presentation,
  and user interaction.
- **Dependency Inversion:** Forecasting consumers depend on a common
  interface rather than a specific forecasting implementation.

## Technologies

- Java 17+
- Maven
- Apache Commons Math
- Java Swing
- Java2D
- JUnit 5

## Getting Started

### Prerequisites

- Java 17 or newer
- Apache Maven

### Download the Dataset

From the project root:

```bash
mkdir -p data

curl -L "https://ethz.ch/content/dam/ethz/special-interest/itet/cvl/vision-dam/documents/ewap_dataset_light.tgz" \
  -o data/ewap_dataset_light.tgz

tar -xzf data/ewap_dataset_light.tgz -C data
```

Expected dataset location:

`data/ewap_dataset/seq_eth/obsmat.txt`

### Build and Run

```bash
mvn compile

mvn dependency:build-classpath \
  -Dmdep.outputFile=target/classpath.txt

java -cp "target/classes:$(cat target/classpath.txt)" forecasting.Main
```

### Run Tests

```bash
mvn test
```

## Project Structure

```text
pedestrian-forecasting/
├── data/
├── docs/
├── src/
│   ├── main/java/forecasting/
│   │   ├── data/
│   │   ├── domain/
│   │   ├── model/
│   │   ├── evaluation/
│   │   ├── ui/
│   │   └── Main.java
│   └── test/java/
├── pom.xml
└── README.md
```

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Architectural Decision Log](docs/DECISION_LOG.md)
- [Testing](docs/TESTING.md)
- [AI Usage](docs/AI_USAGE.md)

## Limitations

- Evaluation is currently limited to the ETH sequence.
- Predictions do not account for surrounding pedestrians or obstacles.
- Linear regression cannot fully represent complex or nonlinear
  pedestrian behavior.
- Predictions are deterministic and do not represent uncertainty.
- The application is a research and educational prototype, not
  a production autonomous navigation system.

## Future Work

- Evaluate generalization using additional pedestrian datasets.
- Experiment with different observation and prediction horizons.
- Explore nonlinear regression and neural network forecasting.
- Incorporate pedestrian interactions and environmental context.
- Introduce probabilistic trajectory predictions.
- Develop a more advanced visualization interface.

## References

- [ETH Zurich Walking Pedestrians Dataset](https://vision.ee.ethz.ch/datasets.html)
- [OpenTraj](https://github.com/crowdbotp/OpenTraj)
- [Apache Commons Math](https://commons.apache.org/proper/commons-math/)
