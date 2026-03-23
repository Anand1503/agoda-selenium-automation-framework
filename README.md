# Agoda Selenium Automation Framework

A production-grade Selenium WebDriver automation framework for [Agoda.com](https://www.agoda.com/) built with Java, TestNG, and Maven. Implements the Page Object Model with a component-based architecture, parallel execution, and comprehensive reporting.

---

## Project Overview

This framework automates core user flows on Agoda — search, filters, navigation, property details, and booking — using industry best practices for scalability, stability, and maintainability.

**Key Highlights:**
- 20 automated test scenarios across 4 test modules
- Thread-safe parallel execution with TestNG
- Automatic retry on failure with configurable retry count
- HTML reporting with ExtentReports
- Screenshot capture on test failure
- JSON-driven test data management

---

## Tech Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| Language | Java | 11+ |
| Build Tool | Maven | 3.9+ |
| Browser Automation | Selenium WebDriver | 4.18.1 |
| Test Framework | TestNG | 7.9.0 |
| Driver Management | WebDriverManager | 5.7.0 |
| Logging | Log4j2 | 2.23.0 |
| Reporting | ExtentReports | 5.1.1 |
| Test Data | org.json | 20240303 |

---

## Framework Architecture

```
┌─────────────────────────────────────────────────┐
│                   Test Layer                     │
│  SearchTest · NavigationTest · FilterAndSortTest │
│              PropertyDetailsTest                 │
├─────────────────────────────────────────────────┤
│                  Base Layer                      │
│         BaseTest (driver lifecycle)              │
├─────────────────────────────────────────────────┤
│              Page Object Layer                   │
│    HomePage · SearchResultsPage · Details Page   │
├─────────────────────────────────────────────────┤
│              Component Layer                     │
│     SearchComponent · PropertyCardComponent      │
├─────────────────────────────────────────────────┤
│              Utility Layer                       │
│  WaitUtils · LoggerUtils · ScreenshotUtils       │
│  TestDataReader · AssertionUtils                 │
├─────────────────────────────────────────────────┤
│             Infrastructure Layer                 │
│  DriverFactory · BrowserOptionsManager           │
│  ConfigReader · RetryAnalyzer · TestListener     │
└─────────────────────────────────────────────────┘
```

**Page Object Model (POM):** Each page of the application has a dedicated class encapsulating locators and interaction methods. Tests never reference raw selectors — they call page methods.

**Component Layer:** Reusable UI widgets (search bar, property cards) are modeled as components that can be shared across multiple page objects.

---

## Folder Structure

```
agoda-selenium-automation-framework/
├── pom.xml                          # Maven configuration
├── testng.xml                       # TestNG suite (parallel, groups, listeners)
├── config.properties                # Runtime configuration
├── src/
│   ├── main/java/com/agoda/automation/
│   │   ├── base/
│   │   │   └── BasePage.java                # Base page with safe methods
│   │   ├── components/
│   │   │   ├── SearchComponent.java         # Search widget component
│   │   │   └── PropertyCardComponent.java   # Hotel card component
│   │   ├── config/
│   │   │   └── ConfigReader.java            # Properties file reader
│   │   ├── factory/
│   │   │   ├── DriverFactory.java           # ThreadLocal WebDriver
│   │   │   └── BrowserOptionsManager.java   # Browser options
│   │   ├── pages/
│   │   │   ├── HomePage.java                # Homepage interactions
│   │   │   ├── SearchResultsPage.java       # Search results + filters
│   │   │   └── ProductDetailsPage.java      # Hotel details page
│   │   └── utils/
│   │       ├── WaitUtils.java               # Explicit waits + page load
│   │       ├── LoggerUtils.java             # Logging utility
│   │       ├── ScreenshotUtils.java         # Screenshot on failure
│   │       └── TestDataReader.java          # JSON test data reader
│   └── main/resources/
│       └── log4j2.xml                       # Log4j2 configuration
├── src/
│   ├── test/java/com/agoda/automation/
│   │   ├── base/
│   │   │   └── BaseTest.java                # Driver setup/teardown
│   │   ├── listeners/
│   │   │   ├── TestListener.java            # ExtentReports listener
│   │   │   ├── RetryAnalyzer.java           # Test retry logic
│   │   │   └── RetryListener.java           # Auto-attach retry
│   │   ├── tests/
│   │   │   ├── SearchTest.java              # Search & booking tests
│   │   │   ├── NavigationTest.java          # Homepage UI tests
│   │   │   ├── FilterAndSortTest.java       # Filter/sort tests
│   │   │   └── PropertyDetailsTest.java     # Details page tests
│   │   └── utils/
│   │       └── AssertionUtils.java          # Assertion wrappers
│   └── test/resources/testdata/
│       └── search_tests.json                # Test data (JSON)
├── reports/                                 # HTML test reports
├── screenshots/                             # Failure screenshots
└── logs/                                    # Application logs
```

---

## Test Coverage

| Module | Class | Tests | Focus |
|--------|-------|-------|-------|
| Search & Booking | `SearchTest` | 4 | Search flow, results validation, details navigation, booking |
| Navigation | `NavigationTest` | 6 | Search form, nav tabs, Hotels/Flights, occupancy, suggestions |
| Filters & Sorting | `FilterAndSortTest` | 5 | Filter sidebar, sort bar, result count, hotel names, URL |
| Property Details | `PropertyDetailsTest` | 5 | Hotel name, photo gallery, review scores, title, URL |
| **Total** | **4 classes** | **20** | |

---

## Test Scenarios Summary

| # | Scenario | Group | Type |
|---|----------|-------|------|
| 1 | Search for a destination | smoke | Functional |
| 2 | Validate search result count and hotel names | regression | Data Validation |
| 3 | Open hotel details from search results | smoke | E2E Flow |
| 4 | Click Book Now and verify booking page | regression | E2E Flow |
| 5 | Verify search form is present | smoke | UI Presence |
| 6 | Verify navigation tabs exist | regression | UI Presence |
| 7 | Verify Hotels tab visibility | smoke | UI Presence |
| 8 | Verify Flights tab visibility | regression | UI Presence |
| 9 | Verify occupancy selector | regression | UI Presence |
| 10 | Verify destination auto-suggestions | smoke | Functional |
| 11 | Verify filter sidebar on results page | regression | UI Presence |
| 12 | Verify sort bar on results page | regression | UI Presence |
| 13 | Verify multiple property cards displayed | smoke | Data Validation |
| 14 | Verify first hotel name is valid | smoke | Data Validation |
| 15 | Verify search URL contains destination | regression | Data Validation |
| 16 | Verify hotel name on details page | smoke | Data Validation |
| 17 | Verify photo gallery exists | regression | UI Presence |
| 18 | Verify review scores displayed | regression | Data Validation |
| 19 | Verify page title has hotel keywords | regression | Data Validation |
| 20 | Verify details page URL is valid | smoke | Data Validation |

---

## Execution Matrix

| Dimension | Options |
|-----------|---------|
| **Browser** | Chrome (default), Firefox, Edge |
| **Parallel** | `parallel="tests"` with `thread-count="2"` |
| **Groups** | `smoke` (10 tests), `regression` (20 tests) |
| **Retry** | Configurable via `retry.count` in `config.properties` |
| **Headless** | Toggle via `headless=true` in `config.properties` |

---

## How to Run Tests

### Prerequisites
- Java 11 or higher
- Maven 3.9 or higher
- Chrome browser installed

### Run All Tests
```bash
mvn clean test
```

### Run Smoke Tests Only
```bash
mvn test -Dgroups=smoke
```

### Run Regression Tests
```bash
mvn test -Dgroups=regression
```

### Run a Specific Test Class
```bash
mvn test -Dtest=SearchTest
mvn test -Dtest=NavigationTest
mvn test -Dtest=FilterAndSortTest
mvn test -Dtest=PropertyDetailsTest
```

### Run in Headless Mode
Edit `config.properties`:
```properties
headless=true
```

### Run with a Different Browser
Edit `config.properties`:
```properties
browser=firefox
```

---

## Test Groups

| Group | Count | Description | When to Use |
|-------|-------|-------------|-------------|
| `smoke` | 10 | Core functionality — search, details, key UI elements | Pre-deploy sanity check |
| `regression` | 20 | Full suite — all scenarios including edge cases | Full validation cycle |

---

## Reporting

### HTML Report
- **Path:** `reports/TestReport.html`
- **Generated by:** ExtentReports 5.1.1
- **Includes:** Test status, execution time, failure details, screenshot links

### Surefire Report
- **Path:** `target/surefire-reports/`
- **Generated by:** Maven Surefire Plugin

### View Report
Open `reports/TestReport.html` in any browser after test execution.

---

## Logging & Screenshot Handling

### Logging
- **Framework:** Log4j2
- **Log File:** `logs/automation.log`
- **Levels:** INFO (flow tracking), WARN (recoverable issues), ERROR (failures)
- **Thread ID:** Logged in parallel execution for debugging

### Screenshots
- **Trigger:** Automatic on test failure via `TestListener`
- **Location:** `screenshots/` directory
- **Naming:** `TestMethodName_timestamp.png`
- **Linked:** In ExtentReports HTML report

### Failure Diagnostics
On every test failure, the framework automatically logs:
- Current URL
- Page title
- Thread ID
- Full stack trace
- Screenshot path

---

## Stability Measures

| Feature | Implementation |
|---------|---------------|
| **Explicit Waits** | `WaitUtils` with configurable timeouts — no `Thread.sleep` |
| **Page Load Wait** | `waitForPageLoadComplete()` checks `document.readyState` |
| **AJAX Wait** | `waitForAjaxComplete()` monitors `jQuery.active` |
| **Safe Methods** | `safeClick()`, `safeSendKeys()`, `safeGetText()` with auto-retry |
| **Retry on Failure** | `RetryAnalyzer` with configurable retry count |
| **Thread Safety** | `ThreadLocal<WebDriver>` — each test gets its own browser |
| **Tab Cleanup** | Extra tabs closed in `@AfterMethod` before `driver.quit()` |
| **Parallel Isolation** | `parallel="tests"` — each `<test>` block runs in its own thread |
| **Multi-Strategy Locators** | Fallback locator strategies (CSS → XPath → JS) for dynamic UIs |

---

## Known Limitations

- Tests depend on Agoda's live website — UI changes may require locator updates
- Parallel execution launches multiple Chrome instances (requires sufficient system resources)
- Date picker interaction uses Escape-key workaround due to Agoda's dynamic overlay behavior
- Book Now flow validation checks booking page presence, not actual payment submission
- Network latency can occasionally affect test timing on slower connections

---

## Future Enhancements

- [ ] Cross-browser CI/CD pipeline (GitHub Actions / Jenkins)
- [ ] Data-driven test execution using TestNG `@DataProvider` with JSON
- [ ] API integration tests for Agoda search endpoints
- [ ] Visual regression testing with screenshot comparison
- [ ] Docker-based execution for consistent test environments
- [ ] Allure Reports integration for richer reporting
- [ ] Page factory pattern with `@FindBy` annotations
- [ ] BDD layer with Cucumber for business-readable scenarios

---

## Author

**Anand** — QA Automation Engineer

---

## License

This project is for educational and assessment purposes.
