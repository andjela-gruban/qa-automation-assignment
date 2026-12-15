# QA Automation Assignment

Automated UI and API tests for [demoqa.com](https://demoqa.com).

**Stack:** Java 17, Maven, TestNG, Selenium WebDriver, REST Assured, Allure, GitHub Actions

## What is covered

### UI (frontend) tests

| Page | Test | Type |
|---|---|---|
| Web Tables | `shouldAddValidRecord`: adds a record and checks every value in the new row | positive |
| Web Tables | `shouldNotAddInvalidRecord`: data-driven, 4 cases (invalid email, non-numeric age, non-numeric salary, empty first name). Checks that the form stays open, the field is marked invalid and no row is added | negative |
| Web Tables | `shouldNotEditRecordWithInvalidEmail`: edits a record with an invalid email. Checks that the form stays open, the field is invalid and the old email stays in the table | negative |
| Web Tables | `shouldNotAddRecordWhenFormIsClosed`: fills the form and closes it without saving. Checks that no row is added | negative |
| Upload and Download | `shouldUploadFile`: uploads a file and checks the uploaded file name shown on the page | positive |
| Upload and Download | `shouldDownloadFileWithCorrectContent`: downloads the file and compares its bytes with the content the page links to | positive |

### API (backend) tests

**Book Store flow** (`BookStoreFlowTest`): each step is a separate test, chained with `dependsOnMethods`:

1. Create user (`POST /Account/v1/User`)
2. Generate token (`POST /Account/v1/GenerateToken`)
3. Check that the user is authorized (`POST /Account/v1/Authorized`)
4. Get the list of books (`GET /BookStore/v1/Books`)
5. Add a book to the user (`POST /BookStore/v1/Books`)
6. Check that the user has the book (`GET /Account/v1/User/{userId}`)
7. Replace the book with another one (`PUT /BookStore/v1/Books/{isbn}`)
8. Remove the book (`DELETE /BookStore/v1/Book`)
9. Check that the user has no books

**Negative tests** (`AccountNegativeTest`): each test creates its own two users and deletes them afterwards:

- `shouldNotReadAnotherUsersData`: user A cannot read user B's data (401, code 1200)
- `shouldNotAddBookToAnotherUser`: user A cannot add a book to user B (401, code 1200), and user B's collection stays empty
- `shouldNotGenerateTokenWithWrongPassword`: a wrong password returns status `Failed` and no token

API tests check the status code and, where the response has one, the response body. `DELETE` requests return `204 No Content` without a body, so their result is verified in the next step by reading the user's books.

## Test analysis and findings

The Swagger page at https://demoqa.com/swagger/ did not render: the browser console showed `Uncaught ReferenceError: SwaggerUIBundle is not defined` in `swagger-ui-init.js`. That file still contains the full API definition (endpoints, request and response models), so the API was analyzed from it, and the actual behavior was then checked manually in Postman.

All identified scenarios, both automated and manual, are listed in [TEST_CASES.md](TEST_CASES.md).

Manual testing in Postman found API behavior that looks incorrect:

- Username has no validation: `*` or a single digit is accepted (expected 400, actual 201).
- `GenerateToken` returns 200 for a wrong password or a non-existing username, with `status: "Failed"` (expected 401).
- Deleting a user with a wrong ID returns 200 with error code 1207 (expected 4xx).
- The same wrong user ID gives different responses: GET returns 401 "User not found!", DELETE returns 200 "User Id not correct!".
- A non-existing username gives different responses on two endpoints: `GenerateToken` returns 200 "User authorization failed.", `Authorized` returns 404 "User not found!".
- An unknown API URL returns 200 with an HTML page (expected 404).
- **Security:** the JWT token returned by `GenerateToken` contains the username and the plain-text password in its payload. A JWT is only signed, not encrypted, so anyone who gets the token can read the password.

Automated tests check the current behavior of the API. For example, `shouldNotGenerateTokenWithWrongPassword` expects 200 with `status: "Failed"`, because that is what the API returns today.

For the negative API tests, authorization scenarios were chosen for automation (reading or changing another user's data, wrong password), because they cover the most important risk: one user accessing another user's data.

## Architecture

```
src/main/java/qa
├── Config                   reads config.properties, values can be overridden with -D
├── api                      API layer: talks to the service, has no assertions
│   ├── ApiSpecs             base URL and reusable request/response specifications
│   ├── AccountApi           user and token requests
│   ├── BookStoreApi         book requests
│   └── Credentials          user name and password
└── ui                       UI layer
    ├── DriverManager        creates and closes the browser (Chrome or Firefox), one per thread
    ├── UiConfig             UI settings: base URL, timeout, download folder
    ├── WebTableRecord       data for one table row
    └── pages                Page Object Model
        ├── BasePage         Selenium wrapper methods with explicit waits
        ├── WebTablesPage
        └── UploadDownloadPage

src/main/resources
└── config.properties        environment settings

src/test/java/qa
├── api                      API tests
│   ├── BaseApiTest          logs request and response when a check fails
│   ├── BookStoreFlowTest
│   ├── AccountNegativeTest
│   └── TestData             generates unique users
└── ui                       UI tests
    ├── BaseTest             screenshot on failure, closes the browser after each test
    ├── WebTablesTest
    ├── WebTablesData        data provider with invalid records
    └── UploadDownloadTest

src/test/resources/files     file used by the upload test
.github/workflows/tests.yml  CI pipeline
```

The framework (configuration, API clients, page objects, driver management) is in `src/main`. Tests and test data are in `src/test`.

### Design decisions

- **Separation of layers.** Tests only describe the scenario and the checks. API requests live in `AccountApi` and `BookStoreApi`, and page interactions live in page objects. Locators are private to their page class.
- **Centralized configuration.** Base URL, browser, headless mode and timeout are in `config.properties`. `Config` reads them, and any value can be overridden from the command line (`-Dbrowser=firefox`) without changing code.
- **Reusable API specifications.** `ApiSpecs` has a common request specification (base URL, JSON), an authorized one (Bearer token) and a reusable error response specification (status code + error `code`).
- **Selenium wrappers and waits.** `BasePage` wraps `click`, `type`, `getText`, `isDisplayed`, `waitForVisible` and `waitUntil`. Actions and reads use explicit waits (`WebDriverWait`); there are no `Thread.sleep` calls or implicit waits. `isDisplayed` is the exception: it checks the page immediately without waiting, because it is used for negative checks ("the row is not added"), where waiting would only add the full timeout to every passing test.
- **Stability.** Tests wait for real conditions instead of fixed delays: the form must close before a row is edited, and a downloaded file must be complete (not empty, no Firefox `.part` file) before it is read. In headless mode the window is fixed at 1920×1080, so elements are not hidden behind the page footer.
- **WebDriver management.** `DriverManager` keeps the driver in a `ThreadLocal`, so every thread has its own browser. Each UI test starts with a fresh browser, which is always closed afterwards, even if taking the screenshot fails.
- **Test data.** API tests create users with unique names (`System.nanoTime()`), so runs don't affect each other. Invalid Web Tables records come from a TestNG data provider.
- **Cleanup.** API tests delete the users they create (`@AfterMethod` / `@AfterClass` with `alwaysRun = true`), even when a test fails.

## Prerequisites

- Java 17 or newer (JDK)
- Maven 3.9 or newer
- Google Chrome and/or Mozilla Firefox. Selenium Manager downloads the matching driver automatically.
- Internet access to `https://demoqa.com`

## How to run

| Command | What it runs |
|---|---|
| `mvn test` | all tests |
| `mvn test -Papi` | only API (backend) tests |
| `mvn test -Pui` | only UI (frontend) tests |
| `mvn test -Dtest=WebTablesTest` | one test class (the name is case-sensitive) |

### Settings

Default values are in `src/main/resources/config.properties`. Any of them can be changed for one run with `-D`:

| Setting | Default | Example |
|---|---|---|
| `browser` | `chrome` | `mvn test -Pui -Dbrowser=firefox` |
| `headless` | `false` | `mvn test -Pui -Dheadless=true` |
| `timeout.seconds` | `10` | `mvn test -Pui -Dtimeout.seconds=20` |
| `base.url` | `https://demoqa.com` | `mvn test -Dbase.url=https://...` |
| `threads` (in `pom.xml`) | `2` | `mvn test -Dthreads=1` |

### Parallel execution

Test classes run in parallel (`parallel=classes`, 2 threads by default). Tests inside one class run in order, because the Book Store flow shares data between its steps. Use `-Dthreads=1` to run everything one by one.

## Reports

- **Allure report:**
  ```
  mvn clean test
  mvn allure:serve
  ```
  `allure:serve` builds the report from the last run and opens it in the browser (stop it with `Ctrl+C`). API tests include every request and response; failed UI tests include a screenshot. The first time, `allure:serve` downloads the Allure tool into the `.allure/` folder (ignored by git), so it takes a bit longer.
- **Surefire reports:** `target/surefire-reports`
- **Screenshots of failed UI tests:** `target/screenshots/<testName>.png`
- **Console:** API tests print the full request and response when a check fails.

## CI

GitHub Actions (`.github/workflows/tests.yml`) runs on every push and can be started manually. API and UI tests run as two separate jobs. UI tests run in headless Chrome, and their reports and screenshots are uploaded as a build artifact.

## Known limitations

- **Tests depend on a public demo site.** demoqa.com is sometimes slow, shows ads or changes its pages, which can make tests fail for reasons outside the project.
- **No negative upload scenario.** The upload page has no submit button and no validation: the file is accepted as soon as it is selected, so there is no failing case to test.
- **Parallel execution is per class.** Running methods in parallel would break the Book Store flow, which shares the user and token between steps.
- **The Book Store flow is one chain.** If one step fails, the following steps are skipped, not run.
- **Web Tables data is not saved.** The table lives only in the browser, so a refresh resets it. That is why there is no cleanup for added rows.
- **Fixed download file name.** The download test expects `sampleFile.jpeg`, which is the name the site uses today.
- **CI runs UI tests on Chrome only.** Firefox is supported but runs only locally.
- **Network restrictions.** On networks that inspect HTTPS traffic (corporate proxies), API calls may fail with `PKIX path building failed` until the proxy certificate is added to Java's trust store.

## Possible improvements

- JSON schema validation of API responses, to check the shape of each response (fields and types), not only selected values
- Response models (Java records) instead of JSON paths in assertions
- Running UI tests on both Chrome and Firefox in CI (matrix build)
- Publishing the Allure report to GitHub Pages
- A separate properties file per environment (for example `-Denv=staging`)
- A logging framework (SLF4J + Logback) for test logs
