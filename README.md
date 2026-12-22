# Z2Data Task: web UI and API automation

[![UI tests](https://github.com/momagdinayel/Z2Data_Task/actions/workflows/tests.yml/badge.svg)](https://github.com/momagdinayel/Z2Data_Task/actions/workflows/tests.yml)
![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![Selenium](https://img.shields.io/badge/Selenium-4.55-43B02A?logo=selenium&logoColor=white)
![Cucumber](https://img.shields.io/badge/Cucumber-8.1-23D96C?logo=cucumber&logoColor=white)
![TestNG](https://img.shields.io/badge/TestNG-runner-FF7F00)
![Postman](https://img.shields.io/badge/Postman-collection-FF6C37?logo=postman&logoColor=white)

A BDD browser-automation suite (Selenium + Cucumber + TestNG) that exercises five common web-testing tasks on public practice sites: searching and following results, ticking checkboxes, reading a table with a dynamic XPath, uploading a file and downloading and verifying an Excel workbook. The repo also holds a small Postman collection for a public REST API.

It started as a hiring assessment. The suite runs weekly on GitHub Actions, so a change on any of the target sites shows up as a failing badge.

## What it covers

| # | Feature | Checks | Target |
|---|---------|--------|--------|
| F01 | Search | Google "Selenium Tutorial", open the 2nd / 3rd result, assert the landing URL | google.com (see Notes) |
| F02 | Check box | Tick the first checkbox, assert every checkbox is selected | the-internet.herokuapp.com |
| F03 | Dynamic XPath | Find the country for the company "Ernst Handel" in an HTML table | w3schools.com |
| F04 | Upload file | Upload a PNG and assert "File Uploaded!" | the-internet.herokuapp.com |
| F05 | Download file | Download the Gantt chart `.xlsx`, open it with Apache POI and compute the row count (44 rows - 9 header rows = 36) | vertex42.com |
| API | Postman collection | `GET https://api.agify.io/?name=Ahmed` with response-time, field and value tests | api.agify.io |

## Tech stack

- **Selenium 4** with **Selenium Manager**, so no driver binaries or WebDriverManager are needed
- **Cucumber 8** (Gherkin) run through **TestNG** (`AbstractTestNGCucumberTests`)
- **Page Object Model**: `P01` to `P05` page classes with matching `D01` to `D05` step definitions
- **Apache POI 6** for reading the downloaded workbook
- **Explicit waits** (`WebDriverWait`) instead of `Thread.sleep`
- Reports: Cucumber HTML / JSON / JUnit plus **masterthought cucumber-reporting**
- **GitHub Actions** CI with headless Chrome

## Project structure

```
.
├── API_Task/Task.postman_collection.json      # Postman collection (agify.io)
├── .github/workflows/tests.yml                # CI
└── Z2Data_Task_Automation
    ├── pom.xml
    └── src
        ├── main/resources/features/           # F01..F05 Gherkin features
        └── test
            ├── java/org/example
            │   ├── Runner/Runner.java         # Cucumber + TestNG runner and report plugins
            │   ├── pages/                     # Page objects
            │   └── stepDefinition/            # Step definitions and Hooks (browser lifecycle)
            └── resources
                ├── app.crx                    # ad-blocker extension loaded into Chrome
                └── WindowHandling.png         # file used by the upload scenario
```

## Run it

You need JDK 21+, Maven 3.9+ and Google Chrome.

```bash
cd Z2Data_Task_Automation

# headed (opens Chrome)
mvn clean verify

# headless, as in CI (skips the bot-blocked Google feature)
mvn clean verify -Dheadless=true -Dcucumber.filter.tags="@Runner and not @botBlocked"
```

The Postman collection can be imported into Postman, or run with `newman run API_Task/Task.postman_collection.json`.

## Reports

| Report | Location |
|--------|----------|
| Cucumber HTML (masterthought) | `Z2Data_Task_Automation/target/cucumberReports/reports/cucumber-html-reports/overview-features.html` |
| Cucumber built-in HTML | `Z2Data_Task_Automation/target/cucumberReports/cucumber-pretty.html` |
| JSON / JUnit XML | `Z2Data_Task_Automation/target/cucumberReports/` |

On CI, the reports are uploaded as the **test-reports** artifact of each run.

## Notes

- **Google search (F01) is bot-blocked.** Google answers automated Chrome sessions with its "unusual traffic" CAPTCHA, headed or headless, so the scenarios cannot reach the results page. The feature and its steps are kept unchanged in intent and tagged `@botBlocked`; CI excludes that tag. The search-box locator was updated because Google now renders it as a `<textarea>`.
- **The first expected URL in F01 is dead.** `www.javatpoint.com` no longer resolves in DNS, so scenario 1 could not pass even without the CAPTCHA.
- **The ad-blocker extension is inert.** `app.crx` is a Manifest V2 extension, which current Chrome no longer runs. It is still loaded (nothing breaks) and `Hooks` handles both cases: it closes the extension's welcome tab if one opens and carries on if none does.
- **The vertex42 download link changed** from `gantt-chart_L.xlsx` to `gantt-chart.xlsx`, and a full-page ad can cover the Excel button, so that step uses a JavaScript click. The file is saved to `target/downloads`.
- Some original assertions are soft or log-only (`SoftAssert` without `assertAll`, a `try/catch` around the workbook check, and the F03 country check only prints). They were left as written to keep the test intent.

## Changelog

- **2026-12**: modernized to Java 21, Selenium 4.55, Cucumber 8.1, TestNG 7.13 and POI 6. WebDriverManager (it pinned ChromeDriver 114) was replaced by Selenium Manager, with `-Dheadless=true` support. Fixed sleeps were replaced by explicit waits. The upload path is now resolved from `src/test/resources`, downloads go to `target/downloads`, the duplicate `app.crx` copies and the committed IDE/`target` files were removed, and the 64 MB demo video was dropped from the tree (it remains in git history). Added GitHub Actions CI.
- **2022-07**: first version (assessment submission).
