# Architecture and Data Flow

## Component overview

```mermaid
flowchart TD
    User[User] --> Login[Sign-in dialog]
    Login --> UI[Java Swing application / tabbed dashboard]
    UI --> Dest[Destination explorer]
    UI --> Packages[Regional package categories]
    UI --> Currency[Currency converter]
    UI --> Time[World time converter]
    UI --> Map[Map browser hand-off]
    UI --> Translate[Translation browser hand-off]
    Dest --> JDBC[JDBC DatabaseService]
    JDBC --> Places[(MySQL schema: places)]
    JDBC --> Seasons[(MySQL schema: seasons)]
    Map --> OSM[OpenStreetMap website]
    Translate --> Google[Google Translate website]
```

## Destination data flow

```mermaid
sequenceDiagram
    actor User
    participant Swing as Destination panel
    participant DB as JDBC DatabaseService
    participant P as MySQL places schema
    participant S as MySQL seasons schema
    User->>Swing: Select destination
    Swing->>DB: readRows(places, table, Place, Fee)
    DB->>P: SELECT Place, Fee FROM destination_table
    P-->>DB: Place rows
    DB-->>Swing: Place/admission-fee records
    Swing->>DB: readRows(seasons, table, season, timing)
    DB->>S: SELECT season, timing FROM destination_table
    S-->>DB: Seasonal records
    DB-->>Swing: Season/timing records
    Swing-->>User: Display two read-only tables
```

## Design notes

- UI is implemented with Swing and Swing's event-dispatch thread.
- JDBC uses try-with-resources to close connections, statements, and result sets.
- SQL table identifiers are drawn from a fixed allowlist mapping matching the supplied dump table names; they are not accepted as arbitrary user input.
- Database host/user/password can be configured through environment variables.
- Currency and time conversion logic is separated into package-visible static methods so it can be tested without a GUI or database.
- Browser integrations are external hand-offs. The application does not embed a web map or implement a translation engine itself.
