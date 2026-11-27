# DerivaX Frontend

**Historical Forex Market Visualization and Replay Dashboard**

The DerivaX frontend is a React and TypeScript application for exploring historical foreign-exchange data through interactive candlestick charts, market replay, and market statistics.

It is the user-interface layer of **DerivaX**, an educational quantitative finance research and virtual trading simulation project.


## Working Application Screenshots

The screenshots below show the current DerivaX React dashboard
running with historical Forex market data.

### Historical Market Replay Dashboard

![DerivaX historical market replay dashboard](docs/screenshots/market-replay-dashboard.png)

### Candlestick Chart and Replay Controls

![DerivaX candlestick chart and replay controls](docs/screenshots/market-replay-controls.png)

> These are screenshots of the implemented application.
> Strategy backtesting, risk analytics, and virtual trading
> remain planned features.



## Current Features

### Historical Market Visualization

- Interactive Forex candlestick charts using Lightweight Charts.
- Historical OHLC (Open, High, Low, Close) price visualization.
- Market statistics and candle inspection.
- Historical market data loaded from the Spring Boot backend.

### Historical Market Replay

- Controls for navigating historical price data.
- Replay functionality for examining historical market movements.
- A dedicated replay sidebar and chart interface.

### Backend Integration

The frontend communicates with the Java Spring Boot backend through a REST API.

**Historical market-data endpoint:** `GET /api/market/candles`

The frontend API integration is located in `src/services/marketApi.ts`.

> **Development status:** Historical visualization and replay are implemented. Strategy backtesting, risk analytics, and virtual trading are planned, not yet implemented.

## Technology Stack

| Technology | Purpose |
| --- | --- |
| React | Component-based user interface |
| TypeScript | Type-safe frontend development |
| Vite | Development server and build tooling |
| Lightweight Charts | Interactive financial charts |
| CSS | Dashboard styling and layout |
| REST API | Communication with the Spring Boot backend |

## Getting Started

### Prerequisites

- Node.js and npm compatible with `package.json`.
- JDK 21 and Maven to run the backend.

### 1. Start the Backend

From the **repository root**:

```powershell
mvn spring-boot:run
```

Spring Boot normally uses port `8080` unless overridden. During development, DerivaX has also been run on port `8090`. Check the frontend API configuration if the backend port differs.

### 2. Install Frontend Dependencies

Open a **second terminal** at the repository root:

```powershell
cd frontend
npm install
```

### 3. Start the Frontend

From the `frontend` directory:

```powershell
npm run dev
```

Open the local URL printed by Vite.

## Project Structure

```text
frontend/
├── public/
│   ├── favicon.svg
│   └── icons.svg
├── src/
│   ├── assets/
│   ├── components/
│   │   ├── CandlestickChart.tsx
│   │   ├── MarketReplay.tsx
│   │   └── ReplaySidebar.tsx
│   ├── services/
│   │   └── marketApi.ts
│   ├── App.tsx
│   ├── App.css
│   ├── index.css
│   └── main.tsx
├── package.json
├── tsconfig.json
└── vite.config.ts
```

### Key Components

- **`CandlestickChart.tsx`** renders historical Forex candlestick data.
- **`MarketReplay.tsx`** implements historical replay functionality.
- **`ReplaySidebar.tsx`** provides the replay sidebar interface.
- **`marketApi.ts`** handles requests to the Spring Boot market-data API.
- **`App.tsx`** assembles the dashboard interface.

## Development Checks

From the `frontend` directory:

```powershell
npm run lint
npm run build
```

The production build output is generated in `dist/`. Run these checks before committing significant frontend changes.

## Architecture

```mermaid
flowchart TD
    User["Researcher"] --> Dashboard["React / TypeScript Dashboard"]
    Dashboard --> Chart["Candlestick Chart"]
    Dashboard --> Replay["Historical Market Replay"]
    Dashboard --> API["Frontend API Service"]
    API --> Backend["Spring Boot REST API"]
    Backend --> Data["Historical Forex Market Data"]
```

The Python Research Lab operates separately for historical data preparation, validation, and statistical analysis.

## Planned Enhancements

The following capabilities are planned and are **not currently implemented**:

- Strategy backtesting and performance visualization.
- Quantitative risk analytics and drawdown analysis.
- Virtual trading and simulated order management.
- Portfolio performance dashboards.
- Research experiment visualization.
- Improved historical data-gap indicators.
- Integration with validated research datasets.

## Data Quality Considerations

The dashboard uses historical Forex demonstration datasets. These may contain missing observations, irregular time intervals, or other quality limitations.

Historical data must be audited and validated before use in quantitative backtesting or performance evaluation. The Python Research Lab provides tools to support this work.

## Project Scope

DerivaX is an educational software engineering and quantitative research project. It is not a brokerage platform, does not execute live trades, and does not provide investment recommendations.

## Main Repository

For the backend, Python Research Lab, architecture diagrams, and project roadmap, see the [DerivaX GitHub repository](https://github.com/Khetha0121/DerivaX).
