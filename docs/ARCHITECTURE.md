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
```

## Architectural Decision Log

See the [Architectural Decision Log](DECISION_LOG.md).
