# Tourism Management — Java Swing Edition

A Java 21 desktop conversion of the supplied Python Tkinter “Tourism Management” application. The implementation uses Swing for the GUI, JDBC for MySQL access, and Maven for dependency management.

## Implemented modules

- **Sign in** — retains the demo credentials from the supplied Python source (`praya` / `maya`). This is only a demonstration gate, not secure production authentication.
- **Destination information** — selects a destination and reads its places/admission fees from the `places` schema and seasonal records from the `seasons` schema.
- **Travel package categories** — presents the original regional package categories and explains that itineraries/prices are static source content.
- **Map integration** — opens OpenStreetMap search in the default browser for a place entered by the user.
- **Currency converter** — converts among a set of currencies using static illustrative rates carried over from the original project. These are **not live rates**.
- **World time converter** — converts a date/time interpreted as India Standard Time to a selected Java time zone.
- **Translator** — opens Google Translate in the browser with the entered text and selected language pair. Internet access is required; translation is handled by the external service.

The supplied project report describes a broad proposed platform. This conversion focuses on features evidenced in the Python source and SQL dumps; it does not add booking, ticket purchasing, payments, user management, weather forecasts, or a chat bot.

## Requirements

- JDK 21 (the source also uses standard Swing and JDBC APIs)
- MySQL 8.0 compatible server
- Maven 3.9+ to build the packaged application
- Internet connection and default browser for Map and Translator tabs

## Database setup

The provided SQL files are MySQL dumps for two separate schemas. Create the schemas, then import each dump:

```sql
CREATE DATABASE places CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE seasons CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

Then from a terminal in the repository root (adapt the username/host if needed):

```bash
mysql -u root -p places < database/places.sql
mysql -u root -p seasons < database/seasons.sql
```

The dumps contain 73 destination tables each and preserve the provided table names and data. For example, the original schema uses `bahamanas`, `moroco`, `nether`, `skorea`, and `newzeland`; these spellings are intentionally preserved for compatibility.

## Configure the database

The application reads these environment variables:

| Variable | Default | Purpose |
|---|---|---|
| `TOURISM_DB_HOST` | `localhost` | MySQL host |
| `TOURISM_DB_USER` | `root` | MySQL username |
| `TOURISM_DB_PASSWORD` | `root` | MySQL password |

Linux/macOS example:

```bash
export TOURISM_DB_HOST=localhost
export TOURISM_DB_USER=tourism_app
export TOURISM_DB_PASSWORD='change-me'
```

Windows PowerShell example:

```powershell
$env:TOURISM_DB_HOST = 'localhost'
$env:TOURISM_DB_USER = 'tourism_app'
$env:TOURISM_DB_PASSWORD = 'change-me'
```

For non-demo use, create a dedicated least-privilege MySQL account and change the demo login. The app currently uses the original hard-coded demo credentials for functional parity; do not expose it as a security boundary.

## Build and run

From the repository root:

```bash
mvn clean package
java -jar target/tourism-management-1.0.0.jar
```

Maven downloads MySQL Connector/J during the build. If you run directly from an IDE, import this folder as an existing Maven project and run `com.wanderlust.TourismApp`.

## Test

The repository includes dependency-free logic smoke tests. With JDK 21:

```bash
mkdir -p target/classes target/test-classes
javac -encoding UTF-8 -d target/classes src/main/java/com/wanderlust/TourismApp.java
javac -encoding UTF-8 -cp target/classes -d target/test-classes src/test/java/com/wanderlust/LogicSmokeTest.java
java -cp target/classes:target/test-classes com.wanderlust.LogicSmokeTest
```

The expected output ends with `PASS: 4 logic smoke tests`. This checks currency calculations, a time-zone conversion, and negative-amount validation. A live database integration test requires a running MySQL server with both schemas imported.

## Project structure

```text
src/main/java/com/wanderlust/TourismApp.java   Swing UI, JDBC access, conversion logic
src/test/java/com/wanderlust/LogicSmokeTest.java  dependency-free logic smoke tests
database/places.sql                            supplied places schema/data dump
database/seasons.sql                           supplied seasons schema/data dump
docs/technical-report.md                       technical report
docs/architecture.md                           architecture and data-flow diagrams
docs/test-results.txt                          recorded local compilation/smoke-test results
screenshots/                                   runtime captures, when available
pom.xml                                        Maven build and JDBC dependency
```

## Known limitations and next steps

1. A live MySQL instance was not available in the build environment, so database integration has not been verified here. The UI reports a readable status if the database is unreachable.
2. The original source relies on hard-coded credentials and a local image path. The Java version removes the machine-specific image path, but retains the original demo login to preserve expected demonstration flow.
3. Currency values are static estimates and may be stale; use a licensed/current rates provider for production.
4. Map and translation features require an internet connection and a default browser. The translation is performed externally, not locally in Java.
5. The original report describes other future/proposed capabilities; those are not represented as implemented functionality unless they exist in the Python source.
6. Package itinerary details in the Python source are hard-coded. The current package tab provides category-level guidance; a follow-up pass can port each itinerary verbatim into data files if exact content-by-content parity is required.
