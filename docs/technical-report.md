# Tourism Management System — Java Conversion Technical Report

**Version:** 1.0.0  
**Target stack:** Java 21, Swing, JDBC, MySQL 8.0, Maven  
**Source artifacts reviewed:** `Tourism Management.py`, `file.sql`, `file2.sql`, and `Tourism_document_final.pdf` supplied with the project.

## 1. Executive summary

This project converts the supplied Python Tkinter tourism application into a Java desktop application using Swing. The original Python source opens a sign-in screen, displays destination information from two MySQL databases, offers regional travel-package pages, and includes map, currency conversion, language translation, and time-zone utilities. The Java version keeps the desktop application model and implements corresponding screens for these functions, while preserving the supplied database dumps as the data source for destination and seasonal information.

The conversion has been compiled using OpenJDK 21. Four dependency-free smoke tests passed for currency conversion, time-zone conversion, and input validation. Database integration was not run because a MySQL server was not available in the build environment. Maven was also not installed in the environment, so the Maven package step remains to be run on a Maven-enabled machine.

## 2. Source review and scope

The source Python file imports Tkinter, `mysql.connector`, `tkintermapview`, `pytz`, `googletrans`, and Pillow. It connects to two separate schemas on localhost: `places` and `seasons`. It defines country/destination views, regional package views, a map function, a currency converter, a translator, a world time-zone converter, a contents screen, and a sign-in handler. The original sign-in credentials are hard-coded as `praya` / `maya`.

The accompanying SQL dumps are MySQL 8.0 dumps. Each contains 73 destination-named tables:

- `places`: columns `Place` and `Fee` (place name and admission fee).
- `seasons`: columns `season` and `timing` (season label and description).

The table names contain some nonstandard spellings used by the source, including `bahamanas`, `moroco`, `nether`, `skorea`, and `newzeland`. The Java version deliberately preserves these names in its mapping rather than silently renaming the database tables.

The project report describes a wider proposed tourism platform, including personalized packages, navigation, currency conversion, time-zone conversion, translation, sustainability, and future enhancements. The Java implementation does not claim to implement future features such as ticket booking, payments, chat-box assistance, voice search, or weather forecasting because these are not demonstrated as working functionality in the supplied Python source.

## 3. Goals and requirements

### 3.1 Functional requirements

1. Provide a desktop sign-in screen.
2. Let a user select a destination and display its places/admission fees.
3. Display seasonal labels and timings for the selected destination.
4. Provide access to regional package categories represented in the original source.
5. Open a map search for a user-entered place.
6. Convert an amount between supported currencies.
7. Convert a date/time interpreted as India Standard Time to another time zone.
8. Provide a translation workflow for text and a selected language pair.
9. Give clear feedback when MySQL is unavailable or input is invalid.

### 3.2 Non-functional requirements

- Java 21-compatible source.
- Maintainable desktop UI built with Swing.
- JDBC resource handling through try-with-resources.
- UTF-8 handling for multilingual destination names and fee strings.
- SQL table identifiers restricted to an allowlist.
- Configuration of DB host and credentials through environment variables.
- No claim of live exchange rates or internal translation when those services are not provided.

## 4. Architecture

The application is organized around a tabbed Swing dashboard. The destination explorer calls a small JDBC service, which queries one table in the `places` schema and the corresponding table in the `seasons` schema. Utility panels perform local currency arithmetic and Java time-zone conversions. Map and translation actions open external websites using the system browser.

See `architecture.md` for component and sequence diagrams.

### 4.1 Main components

| Component | Responsibility |
|---|---|
| `TourismApp` | Login, dashboard, tab panels, UI event handlers, helper methods |
| `DatabaseService` (nested class) | Connects with JDBC and reads the two destination tables |
| `convertCurrency` | Validates and computes currency conversions from static rates |
| `convertFromIndia` | Converts a local date/time in `Asia/Kolkata` to a target `ZoneId` |
| MySQL `places` schema | Place names and admission-fee values |
| MySQL `seasons` schema | Seasonal labels and timing descriptions |

## 5. Technology choices

- **Java 21:** selected for a current LTS JDK and a supported toolchain.
- **Swing:** chosen as a practical desktop GUI counterpart to Tkinter, avoiding a separate UI toolkit runtime.
- **JDBC:** provides standard Java database access.
- **MySQL Connector/J:** Maven dependency used at runtime for MySQL connectivity.
- **Maven:** standard project build and dependency declaration.

## 6. Database design and migration

The two source dumps are copied unchanged into `database/places.sql` and `database/seasons.sql`. Each dump contains 73 destination tables. The application expects two databases named exactly `places` and `seasons` and reads columns by their supplied names.

To import the data, create the two schemas first, then execute each dump against its matching schema. Full steps are documented in the root README.

The UI uses a fixed destination-to-table mapping, and the table name must match a simple lowercase identifier before a query is issued. This prevents arbitrary table identifiers from being injected through the UI. The values are read-only; the Java application does not modify the supplied database.

## 7. User interface and feature behavior

### 7.1 Sign in

The login retains the demo credentials found in the original source so the demonstration flow remains familiar. This is not secure authentication: credentials are hard-coded and should be replaced with a proper account system and hashed passwords before deployment beyond a classroom/demo environment.

### 7.2 Destination explorer

A combo box lists the destination labels. Selecting one triggers a read from `places.<table>` and `seasons.<table>`. Two read-only tables display place/fee rows and season/timing rows. When MySQL is unavailable, the UI shows a status message rather than silently failing.

### 7.3 Travel packages

The package tab preserves the original regional categories at a high level. In the supplied Python source, itinerary details and costs are static text in region-specific functions. This version makes the category list navigable and explicitly warns that prices are not live offers. Exact verbatim porting of every static itinerary is a possible follow-up task if line-by-line content parity is required.

### 7.4 Map integration

The map panel opens an OpenStreetMap search in the default browser. This avoids a proprietary map API key and external Java map component, but requires internet access. It is a browser hand-off rather than an embedded map widget.

### 7.5 Currency converter

The converter uses static conversion factors, including values present in the source project. Rates are illustrative and may be outdated. The app converts through INR as a base: `target amount = amount × INR-per-base-unit ÷ INR-per-target-unit`. Invalid and negative amounts are rejected.

### 7.6 World time converter

The converter parses `dd-MM-yyyy HH:mm:ss`, interprets the input as India Standard Time (`Asia/Kolkata`), and converts the same instant to the selected Java time zone. Java's time-zone database handles target-zone offsets and daylight-saving transitions.

### 7.7 Translator

The translator screen accepts text and a language pair, then opens Google Translate in the system browser. Translation is provided by the external website, not by a Java translation engine. Internet access is required, and text is sent to that external service when the user proceeds.

## 8. Security, privacy, and reliability

- Demo credentials from the original project are retained solely for compatibility; they are not safe for production.
- Database credentials are configurable through environment variables rather than embedded in the source.
- The default database username/password values mirror the original local setup and must be changed on a real system.
- A dedicated least-privilege database user is recommended.
- Table names come from an allowlist; query data is read-only.
- Browser hand-offs disclose user-entered text/place searches to the selected external service when the user invokes them.
- Static currency rates must not be used for financial decisions.
- DB errors are surfaced in the UI, but a full operational logging framework and automatic retry logic are not included in this version.

## 9. Verification and test results

The Java source compiled with OpenJDK 21. The dependency-free smoke test class ran successfully:

| Test | Result |
|---|---|
| USD-to-INR arithmetic | PASS |
| INR-to-USD arithmetic | PASS |
| India-to-London time-zone conversion | PASS |
| Reject negative currency amount | PASS |

The raw observed output is recorded in `test-results.txt`. Genuine Swing runtime captures are included in `screenshots/`: the login window and the dashboard. The dashboard capture was made without MySQL Connector/J on the runtime classpath, so its database error row demonstrates the UI error state only; it is not evidence of a successful database connection.

Not completed in this environment:

- MySQL integration test against a running server and imported schemas.
- Maven packaging, because Maven is not installed in the environment.
- End-to-end GUI test against a real configured database.

These are listed as remaining verification steps, not claimed as passed tests.

## 10. Build and deployment

1. Install JDK 21, Maven 3.9+, and MySQL 8.0.
2. Create schemas `places` and `seasons`.
3. Import the supplied dumps.
4. Set `TOURISM_DB_HOST`, `TOURISM_DB_USER`, and `TOURISM_DB_PASSWORD` as appropriate.
5. Run `mvn clean package`.
6. Launch with `java -jar target/tourism-management-1.0.0.jar`.

The root README includes shell and PowerShell examples.

## 11. Limitations and future improvements

1. Replace the demo login with a secure user/account model.
2. Add a configuration UI or encrypted secrets mechanism for database settings.
3. Add integration tests using a disposable MySQL instance.
4. Port all hard-coded itineraries into structured JSON/database records for easier maintenance.
5. Integrate a licensed currency-rate provider and show the timestamp/source of rates.
6. If translation must be embedded, integrate a supported translation API with explicit consent and secret management.
7. Add an embedded map only if required; otherwise the browser hand-off keeps setup simpler.
8. Add automated GUI tests and capture screenshots from a configured live run.
9. Add structured logging and more detailed recovery behavior for database/network errors.

## 12. Conclusion

The supplied tourism application has been reorganized into a Java Swing project with a Maven build definition, MySQL JDBC access, destination/season views, regional package categories, and utility workflows for mapping, currency conversion, time zones, and translation. The source compiles and its four local logic smoke tests pass. Database and Maven package verification remain pending in an environment with MySQL and Maven installed. The project documentation clearly distinguishes implemented behavior from proposed or externally dependent functionality.
