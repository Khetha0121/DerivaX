# DerivaX

**Historical Forex Research, Market Replay and Virtual Trading Simulation**

DerivaX is an educational, research-first platform for exploring historical foreign-exchange markets, testing trading hypotheses and, in later milestones, simulating trades and studying derivatives and portfolio risk.

The project combines a **Java / Spring Boot backend**, a **React / TypeScript dashboard**, and a **Python / Jupyter Research Lab**. It is designed to keep experimental research separate from the presentation of validated results.

> **Educational simulation only.** DerivaX is not a brokerage, does not execute live trades, and does not provide investment recommendations.

## Platform preview

<<<<<<< HEAD
The following images are **design mockups**, not screenshots of the current running application. They illustrate the direction of the DerivaX interface. The data-quality chart is from an exploratory notebook and shows why gap auditing matters.

| Dashboard concept | Replay concept |
| --- | --- |
| ![DerivaX dashboard design concept](docs/screenshots/dashboard-concept.png) | ![DerivaX replay design concept](docs/screenshots/replay-concept.png) |

| Platform vision | Data-quality analysis |
| --- | --- |
| ![DerivaX platform vision mockup](docs/screenshots/platform-vision.png) | ![EUR/USD historical price chart with a data gap](docs/screenshots/data-quality.png) |

### Research, analysis and simulation concepts

These additional visuals illustrate **planned** DerivaX capabilities. The metrics, trades, charts and notebook outputs in these mockups are illustrative, not verified backtest results or screenshots of implemented features.

| Strategy analysis and risk analytics | Virtual trading simulation |
| --- | --- |
| ![Concept mockup showing strategy performance, drawdown, return distribution and walk-forward analysis](docs/screenshots/strategy-analysis-concept.png) | ![Concept mockup showing simulated trading, a virtual order ticket, trade ledger and historical replay](docs/screenshots/virtual-simulation-concept.png) |

**Research Lab and historical data analysis**

![Concept mockup of the DerivaX Research Lab with Python notebooks, data coverage, OHLC aggregation and statistical diagnostics](docs/screenshots/research-lab-concept.png)

Replace these images with real application captures as the platform evolves.
=======
The screenshot gallery below is ready for images captured from the running application. Add your own screenshots to `docs/screenshots/` using these filenames. The images are intentionally not represented as existing features until real captures are added.

| Historical market dashboard | Market replay and candle inspection |
| --- | --- |
| ![Historical market dashboard](docs/screenshots/dashboard.png) | ![Market replay interface](docs/screenshots/market-replay.png) |

| Data quality analysis | Research notebook results |
| --- | --- |
| ![Data quality analysis](docs/screenshots/data-quality.png) | ![Research notebook](docs/screenshots/research-notebook.png) |

**Screenshot status:** These paths are placeholders. Until screenshots are added, GitHub will show missing images. To avoid broken images, remove this gallery temporarily or add the captures before pushing.
>>>>>>> 1e983a99b49dadfe67163a2e12e1986d8c9a4d78

## Current capabilities

### Backend: Java and Spring Boot

- Domain models for currency pairs, Forex candles, quotes, orders and European options.
- CSV-based historical market-data import and in-memory data access.
- Historical candle endpoint: `GET /api/market/candles`.
- Automated JUnit and Spring Boot tests.

### Frontend: React and TypeScript

- Historical Forex candlestick charts using Lightweight Charts.
- Market replay controls and candle inspection.
- OHLC display and market statistics.
- API integration with the Spring Boot backend.

### Research Lab: Python and Jupyter

- A dedicated Python environment for exploratory market research.
- Historical candle loading and data-quality audits.
- Detection of invalid OHLC values, duplicate timestamps and gaps.
- An educational data-quality notebook with explanations and visualizations.
- HistData minute-data importer code for producing hourly OHLC candles, with coverage reporting.

**Data status:** HistData EUR/USD archives for 2017–2025 are being integrated and validated. The presence of an importer or downloaded data does **not** mean the data has passed quality checks or is approved for backtesting. Existing demonstration CSVs may contain significant gaps.

## Architecture

### Current platform architecture

The frontend requests historical candles from the Spring Boot API. The Python Research Lab is a separate workflow for importing and auditing historical data. Importing research outputs into the backend is a future integration step.

```mermaid
flowchart TB
    User["Researcher"] --> UI["React / TypeScript Dashboard"]
    UI --> Chart["Candlestick Charts"]
    UI --> Replay["Historical Market Replay"]
    UI -->|"GET /api/market/candles"| Controller["HistoricalFxCandleController"]

    subgraph Backend["Java / Spring Boot Backend"]
        Controller --> Service["HistoricalFxDataService"]
        Service --> Provider["HistoricalFxDataProvider"]
        Provider --> CsvImporter["CsvHistoricalFxDataImporter"]
        CsvImporter --> DemoCsv["Bundled Historical CSV Files"]
    end

    subgraph Research["Python / Jupyter Research Lab"]
        Raw["Original HistData M1 ZIP Archives"] --> Importer["HistData Importer"]
        Importer --> Audit["Minute Validation and Gap Audit"]
        Audit --> Hourly["Hourly OHLC Aggregation"]
        Hourly --> Processed["Processed Candles and Audit Reports"]
        Notebook["Jupyter Notebooks"] --> Audit
        Notebook --> Processed
    end

    Processed -.->|"Planned data integration"| DemoCsv
```

The dashed arrow denotes planned integration, not a current automatic data pipeline.

### UML class diagram: Java domain and market data

This is a **simplified conceptual class diagram** based on the current source-file inventory. It shows responsibilities and dependencies, not verified Java field types, method signatures or inheritance relationships. Consult the Java source for implementation details.

```mermaid
classDiagram
    direction LR

    class CurrencyPair
    class FxCandle
    class FxQuote
    class FxOrder
    class EuropeanOption

    class FxTimeframe {
        <<enumeration>>
    }
    class OrderSide {
        <<enumeration>>
        BUY
        SELL
    }
    class OptionType {
        <<enumeration>>
        CALL
        PUT
    }

    class FxMarketDataProvider {
        <<interface>>
    }
    class HistoricalFxDataProvider {
        <<interface>>
    }
    class InMemoryHistoricalFxDataProvider
    class CsvHistoricalFxDataImporter
    class HistoricalFxDataService
    class HistoricalFxCandleController

    FxOrder ..> OrderSide : uses
    EuropeanOption ..> OptionType : uses
    FxCandle ..> CurrencyPair : associated concept
    FxCandle ..> FxTimeframe : associated concept

    HistoricalFxCandleController ..> HistoricalFxDataService : requests candles
    HistoricalFxDataService ..> HistoricalFxDataProvider : accesses historical data
    InMemoryHistoricalFxDataProvider ..> HistoricalFxDataProvider : provider role
    CsvHistoricalFxDataImporter ..> FxCandle : parses candles
    InMemoryHistoricalFxDataProvider ..> FxCandle : stores candles
```

### Planned research and simulation architecture

The following diagram is a **target design**, not a depiction of implemented backtesting or virtual-trading functionality.

```mermaid
flowchart LR
    Data["Validated Historical Data"] --> Backtester["Event-Driven Backtester"]
    Hypotheses["Strategy Hypotheses"] --> Backtester
    Costs["Spreads and Execution Cost Model"] --> Backtester
    Backtester --> Ledger["Reproducible Trade Ledger"]
    Ledger --> Risk["Performance and Risk Analytics"]
    Risk --> Robustness["Out-of-Sample / Walk-Forward Tests"]
    Robustness --> Reports["Research Reports"]
    Reports --> Dashboard["Dashboard Results"]
    Ledger --> Simulator["Future Virtual Trading Engine"]
    Simulator --> Dashboard
```

## Technology stack

| Layer | Technology |
| --- | --- |
| Backend | Java 21, Spring Boot 3.5, Maven |
| Frontend | React, TypeScript, Vite, Lightweight Charts |
| Research | Python, pandas, NumPy, SciPy, Matplotlib, JupyterLab, pytest |
| Data | Historical Forex CSV and HistData minute archives |
| Testing | JUnit, Spring Boot Test, pytest, frontend lint/build checks |

## Repository structure

```text
.
├── frontend/                     # React dashboard
├── research/
│   ├── data/                     # Data loading, audits and importers
│   ├── notebooks/                # Educational research notebooks
│   ├── tests/                    # Python tests
│   └── datasets/
│       ├── raw_data/EURUSD/      # Local source archives (not committed)
│       └── processed/EURUSD/     # Generated research outputs (not committed)
├── src/
│   ├── main/java/com/derivax/    # Spring Boot application
│   ├── main/resources/           # Configuration and demo market data
│   └── test/                     # Java tests
├── pom.xml
└── README.md
```

## Getting started

### Requirements

- JDK 21
- Maven 3.9+
- Node.js and npm compatible with the frontend's `package.json`
- Python and a virtual environment for the optional Research Lab

### 1. Run the backend

```powershell
mvn test
mvn spring-boot:run
```

The default Spring Boot port is **8080**, unless overridden in local configuration. During development, DerivaX has also been run on port **8090** when other services occupied the default port.

Example endpoint:

```text
GET http://localhost:8080/api/market/candles
```

Refer to the controller implementation for the supported query parameters.

### 2. Run the frontend

In another terminal:

```powershell
cd frontend
npm install
npm run dev
```

Open the local address printed by Vite. Make sure the frontend API configuration points to the running backend.

### 3. Run the Research Lab

From the repository root, activate the existing research virtual environment or create one and install the research dependencies.

```powershell
.\research\.venv\Scripts\python.exe -m pytest research\tests -v
.\research\.venv\Scripts\python.exe -m jupyter lab
```

Open `research/notebooks/01_data_quality.ipynb` in JupyterLab.

### 4. Import a HistData archive

Place the original ZIP file in `research/datasets/raw_data/EURUSD/`, then run:

```powershell
.\research\.venv\Scripts\python.exe `
    research\data\histdata_importer.py `
    research\datasets\raw_data\EURUSD\HISTDATA_COM_MT_EURUSD_M12025.zip `
    --output research\datasets\processed\EURUSD
```

The importer is designed to preserve the source ZIP, generate hourly candles and record coverage and audit metadata. Verify the output before using it in any research experiment.

**Timestamp caution:** Source timestamps must not be assumed to be UTC until the provider's timezone convention has been verified.

## Research principles

1. **Data quality first.** Reject or flag invalid observations, unexplained gaps and ambiguous timestamps.
2. **No look-ahead bias.** A simulated decision must use only information available at that point in historical time.
3. **Reproducibility.** Record source files, transformations, assumptions and experiment settings.
4. **Execution realism.** Future backtests must explicitly model spreads, slippage and other costs.
5. **Out-of-sample evaluation.** Distinguish hypothesis development from independent testing.
6. **Risk-aware analysis.** Evaluate drawdown, dispersion, sample size and uncertainty, not only total returns.

## Roadmap

| Area | Status | Planned work |
| --- | --- | --- |
| Core backend and domain models | Implemented foundation | Extend as simulation requirements mature |
| Historical market-data API | Implemented | Improve source management and validation |
| React historical dashboard | Implemented foundation | Refine visualization and research-result presentation |
| Research environment and data audits | Implemented foundation | Expand coverage and diagnostics |
| HistData M1 to H1 integration | In progress | Validate annual archives and timezone conventions |
| Strategy hypotheses and backtesting | Planned | Trade ledger, no look-ahead bias, execution assumptions |
| Robustness and walk-forward analysis | Planned | Out-of-sample and regime-aware testing |
| Risk and performance analytics | Planned | Drawdown, expectancy, Sharpe, Sortino, Calmar |
| Virtual trade simulation | Planned | Orders, positions and portfolio accounting |
| Derivatives pricing and Greeks | Planned | Pricing and risk analytics after the research foundation |

## Screenshots and analysis visuals

<<<<<<< HEAD
Images live in `docs/screenshots/`. Replace the concept images with real dashboard and replay captures as those features evolve. Keep captions accurate so readers can distinguish implemented functionality from design concepts.
=======
To add real images to this README:

1. Create `docs/screenshots/`.
2. Capture the actual running dashboard, replay view and notebook plots.
3. Save them as `dashboard.png`, `market-replay.png`, `data-quality.png` and `research-notebook.png`.
4. Commit the images and update captions when the UI changes.

Do not present mockups or future-feature concepts as screenshots of completed functionality. Label design concepts clearly if they are added later.
>>>>>>> 1e983a99b49dadfe67163a2e12e1986d8c9a4d78

## Data and licensing notes

Large historical source archives and generated research datasets are excluded from Git through `.gitignore`. Reproduction requires obtaining data from the original provider and following its usage terms. Source attribution and dataset provenance should be recorded in the research outputs.

## Project status

DerivaX is an active educational software project. Its current focus is **historical data integrity and the Python Research Lab**, ahead of strategy backtesting and virtual trading features.
