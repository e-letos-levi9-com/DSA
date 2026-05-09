# Java4DI Movies — Multi-Source OLAP Analytics Platform

A **distributed data integration** and **OLAP analytics** platform built on **Spring Boot 3** and **Apache Spark SQL 4**. The system federates movie data from three heterogeneous sources (Oracle DB, MongoDB, CSV files), integrates them through SparkSQL, and exposes interactive analytical dashboards via a web UI.

---

## Table of Contents

1. [Architecture Overview](#-architecture-overview)
2. [Services Summary](#-services-summary)
3. [Technology Stack](#-technology-stack)
4. [Prerequisites](#-prerequisites)
5. [Service Details](#-service-details)
6. [SQL Scripts — Explained](#-sql-scripts--explained)
7. [OLAP Data Model](#-olap-data-model)
8. [Startup Order](#-startup-order)
9. [Build & Run](#-build--run)
10. [Web Dashboard](#-web-dashboard)
11. [Important Notes](#-important-notes)

---

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────────┐
│                         DATA SOURCES                                │
│  ┌──────────────┐  ┌──────────────┐  ┌────────────────┐             │
│  │  Oracle DB   │  │  MongoDB     │  │  CSV File      │             │
│  │  (Credits)   │  │  (Movies)    │  │  (Ratings)     │             │
│  └──────┬───────┘  └──────┬───────┘  └───────┬────────┘             │
│         │                 │                  │                      │
│  ┌──────┴───────┐  ┌──────┴───────┐  ┌───────┴────────┐             │
│  │ DSA-SQL-JPA  │  │ DSA-NoSQL-   │  │ DSA-DOC-XLS    │             │
│  │ Service      │  │ MongoDBSvc   │  │ Service        │             │
│  │ :8091        │  │ :8093        │  │ :8094          │             │
│  └──────┬───────┘  └──────┬───────┘  └───────┬────────┘             │
│         │  REST/JSON      │  REST/JSON       │  REST/JSON           │
│         └─────────────────┼──────────────────┘                      │
│                           ▼                                         │
│                ┌───────────────────────┐                            │
│                │  DSA-SparkSQL-Service │                            │
│                │  :9990 (REST API)     │                            │
│                │  :10000 (Thrift/JDBC) │                            │
│                │                       │                            │
│                │  ● JSON View Creation │                            │
│                │  ● SQL View Workflow  │                            │
│                │  ● OLAP Star Schema   │                            │
│                │  ● HiveThriftServer2  │                            │
│                └───────────┬───────────┘                            │
│                            │ JDBC (Hive)                            │
│                            ▼                                        │
│                ┌───────────────────────┐                            │
│                │  DSA-WEB-RESTService  │                            │
│                │  :8096                │                            │
│                │                       │                            │
│                │  ● OLAP REST API      │                            │
│                │  ● Web Dashboard UI   │                            │
│                │    (Chart.js)         │                            │
│                └───────────────────────┘                            │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Services Summary

| # | Service | Port | Context Path | Data Source | Purpose |
|---|---------|------|-------------|-------------|---------|
| 1 | **DSA-SQL-JPAService** | `8091` | `/DSA_SQL_JPAService/rest` | Oracle DB (CREDITS_USER) | Exposes credits data (movies, people, cast, crew) via JPA/REST |
| 2 | **DSA-NoSQL-MongoDBService** | `8093` | `/DSA-NoSQL-MongoDBService/rest` | MongoDB (`moviesdb`) | Exposes movie metadata, genres, companies, countries via REST |
| 3 | **DSA-DOC-XLSService** | `8094` | `/DSA-DOC-XLSService/rest` | CSV file (`ratings.csv`) | Exposes user ratings from CSV file via REST |
| 4 | **DSA-SparkSQL-Service** | `9990` (REST) / `10000` (JDBC) | `/DSA-SparkSQL-Service` | All of the above (via REST) | Data integration engine — creates federated SQL views from all sources |
| 5 | **DSA-WEB-RESTService** | `8096` | `/DSA-WEB-RESTService/rest` | SparkSQL (via Hive JDBC) | OLAP dashboard — queries SparkSQL analytical views and serves web UI |

---

## Technology Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| **Language** | Java | 21 (LTS) |
| **Framework** | Spring Boot | 3.3.5 |
| **Build Tool** | Apache Maven | 3.x |
| **SQL Engine** | Apache Spark SQL | 4.1.1 |
| **Scala Runtime** | Scala | 2.13 |
| **Relational DB** | Oracle Database XE | 21c |
| **NoSQL DB** | MongoDB | 7.x |
| **JDBC Bridge** | Apache Hive JDBC | 4.2.0 |
| **ORM** | Hibernate / JPA (Spring Data) | 6.x |
| **Web Charts** | Chart.js | 4.4.x |
| **Serialization** | Jackson (JSON + XML) | 2.17.x |
| **Security** | Spring Security (disabled for dev) | 6.x |

---

## Prerequisites

- **Java 21** (JDK)
- **Apache Maven 3.x**
- **Oracle Database** running on `localhost:1521` with schema `CREDITS_USER` (movies/credits tables)
- **MongoDB** running on `localhost:27017` with database `moviesdb` and collection `movies`
- **CSV file** `ratings.csv` (bundled at `classpath:datasource/ratings.csv` in DSA-DOC-XLSService)

---

## Service Details

### 1. DSA-SQL-JPAService — Oracle Credits Data

**Purpose:** Wraps an Oracle database containing **movie credits** (people, cast members, crew members) as REST/JSON endpoints consumable by SparkSQL.

**Configuration:**
```properties
server.port=8091
server.servlet.context-path=/DSA_SQL_JPAService/rest
spring.datasource.url=jdbc:oracle:thin:@//localhost:1521/XEPDB1
spring.datasource.username=CREDITS_USER
spring.datasource.password=credits_pass
```

**REST Endpoints:**

| Method | URL | Description |
|--------|-----|-------------|
| GET | `/movies/ping` | Health check |
| GET | `/movies/MoviesView` | All movies (basic: movieId only from Oracle) |
| GET | `/movies/PeopleView` | All people (personId, name, gender, profilePath) |
| GET | `/movies/CastMembersView` | Cast assignments (castId, movieId, personId, characterName, castOrder) |
| GET | `/movies/CrewMembersView` | Crew assignments (crewId, movieId, personId, department, job) |

---

### 2. DSA-NoSQL-MongoDBService — MongoDB Movies Data

**Purpose:** Wraps a MongoDB collection containing **movie metadata** (title, budget, revenue, genres, production companies/countries) as REST/JSON endpoints.

**Configuration:**
```properties
server.port=8093
server.servlet.context-path=/DSA-NoSQL-MongoDBService/rest
spring.data.mongodb.host=localhost
spring.data.mongodb.port=27017
spring.data.mongodb.database=moviesdb
spring.data.mongodb.username=admin
spring.data.mongodb.password=admin123
spring.data.mongodb.authentication-database=admin
```

**REST Endpoints:**

| Method | URL | Description |
|--------|-----|-------------|
| GET | `/movies/ping` | Health check |
| GET | `/movies/MoviesMongoView` | All movies with full metadata |
| GET | `/movies/MovieGenresView` | Flattened movie-genre pairs (movieId, genreId, genreName) |
| GET | `/movies/MovieProductionCompaniesView` | Flattened movie-company pairs |
| GET | `/movies/MovieProductionCountriesView` | Flattened movie-country pairs |

All endpoints support an optional `?limit=N` query parameter for sampling.

**MongoDB Document Model (`movies` collection):**
```json
{
  "_id": 862,
  "title": "Toy Story",
  "budget": 30000000,
  "revenue": 373554033,
  "runtime": 81,
  "vote_average": 7.7,
  "vote_count": 5415,
  "popularity": 21.946943,
  "release_date": "1995-10-30",
  "overview": "Led by Woody...",
  "genres": [{ "id": 16, "name": "Animation" }],
  "production_companies": [{ "id": 3, "name": "Pixar Animation Studios" }],
  "production_countries": [{ "iso_3166_1": "US", "name": "United States of America" }]
}
```

---

### 3. DSA-DOC-XLSService — CSV Ratings Data

**Purpose:** Reads a **CSV file** containing user movie ratings and exposes them as a REST/JSON endpoint.

**Configuration:**
```properties
server.port=8094
server.servlet.context-path=/DSA-DOC-XLSService/rest
ratings.csv.path=classpath:datasource/ratings.csv
```

**REST Endpoints:**

| Method | URL | Description |
|--------|-----|-------------|
| GET | `/ratings/ping` | Health check |
| GET | `/ratings/RatingsView` | All ratings (userId, movieId, rating, timestamp) |

---

### 4. DSA-SparkSQL-Service — Integration Engine

**Purpose:** The **core integration engine**. Runs an embedded Apache Spark SQL instance with HiveThriftServer2 (JDBC on port 10000). It:
- Fetches JSON data from the three data source services via REST
- Infers JSON schemas automatically using the Spark API
- Creates SparkSQL views from the remote JSON data
- Enables JDBC/SQL access to all integrated data via the Thrift server

**Configuration:**
```properties
server.port=9990
server.servlet.context-path=/DSA-SparkSQL-Service
sparksql.rest.enabled=true
sparksql.autorest.mode=restricted
spring.security.user.name=spark
spring.security.user.password=sql
```

**REST API Endpoints:**

| Method | URL | Description |
|--------|-----|-------------|
| POST | `/_sqlrest/query` | Execute any SQL query (body = SQL string) |
| GET | `/_sqlrest/query?sql=...` | Execute SQL query via GET |
| POST | `/_sqlrest/create-json-view-from-rest?view_name=X` | Create a JSON view from a REST endpoint (body = URL) |

**SQL Function (callable from JDBC clients):**
```sql
SELECT java_method('org.spark.service.rest.RESTEnabledSQLService',
  'createJSONViewFromREST', 'VIEW_NAME', 'http://...');
```

**Key Architecture Components:**
- `SparkSQLService` — Initializes SparkSession and starts HiveThriftServer2
- `RESTEnabledSQLService` — REST controller + static `java_method` bridge for creating views from SQL clients
- `SQLViewWorkflow` — Orchestrates the view creation pipeline (fetch data → infer schema → create SQL view → verify)
- `AutoRESTViewService` — Auto-generates REST endpoints for all SparkSQL views
- `QueryRESTDataService` — Generic HTTP client for fetching JSON from remote services

**JVM Arguments Required:**
```bash
--add-opens java.base/java.net=ALL-UNNAMED
--add-opens java.base/sun.util.calendar=ALL-UNNAMED
```

---

### 5. DSA-WEB-RESTService — OLAP Dashboard

**Purpose:** A presentation-layer service that connects to SparkSQL via **Hive JDBC**, queries the OLAP analytical views, and serves:
- **REST/JSON** endpoints for each OLAP view
- **Interactive Web Dashboard** with charts, KPIs, tables, and filtering

**Configuration:**
```properties
server.port=8096
server.servlet.context-path=/DSA-WEB-RESTService/rest
spring.datasource.url=jdbc:hive2://localhost:10000
spring.datasource.driver-class-name=org.apache.hive.jdbc.HiveDriver
spring.datasource.username=hive
spring.datasource.password=
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=none
```

**REST Endpoints:**

| Method | URL | Description |
|--------|-----|-------------|
| GET | `/OLAP/ping` | Health check |
| GET | `/OLAP/ratings-by-genre-year` | Ratings aggregated by genre and year (with ROLLUP) |
| GET | `/OLAP/finance-by-genre` | Budget/revenue/profit by genre |
| GET | `/OLAP/top-cast-by-rating` | Top actors ranked by average user rating |
| GET | `/OLAP/crew-department-revenue` | Revenue and ratings by crew department/job |
| GET | `/OLAP/ratings-calendar` | Monthly rating activity timeline |

**Web Dashboard URL:**
```
http://localhost:8096/DSA-WEB-RESTService/rest/dashboard
```

---

## SQL Scripts — Explained

All SQL scripts are located in the `sql/` folder and must be executed **one statement at a time** against the SparkSQL Thrift server (port 10000) via a JDBC client (DBeaver, IntelliJ, etc.).

> **SparkSQL Thrift Server does NOT support multi-statement batch execution.** Execute each statement individually.

---

### DS_SQL_ORACLE.sql

**Purpose:** Imports **credits data** from Oracle DB (via DSA-SQL-JPAService) into SparkSQL.

**Prerequisite:** DSA-SQL-JPAService running on port 8091.

| Step | Statement | What it does |
|------|-----------|-------------|
| 1 | `SELECT java_method(... 'ORACLE_MOVIES_JSON_VIEW', '.../MoviesView')` | Fetches all movies from Oracle, creates an internal JSON view |
| 2 | `SELECT java_method(... 'ORACLE_PEOPLE_JSON_VIEW', '.../PeopleView')` | Fetches all people (actors/crew) |
| 3 | `SELECT java_method(... 'ORACLE_CAST_JSON_VIEW', '.../CastMembersView')` | Fetches cast assignments |
| 4 | `SELECT java_method(... 'ORACLE_CREW_JSON_VIEW', '.../CrewMembersView')` | Fetches crew assignments |
| 5 | `CREATE VIEW MOVIES_ORACLE_VIEW` | Extracts `movie_id` from the JSON array |
| 6 | `CREATE VIEW PEOPLE_VIEW` | Extracts person_id, name, gender, profile_path |
| 7 | `CREATE VIEW CAST_MEMBERS_VIEW` | Extracts cast_id, movie_id, person_id, character_name, cast_order |
| 8 | `CREATE VIEW CREW_MEMBERS_VIEW` | Extracts crew_id, movie_id, person_id, department, job |

---

### DS_MongoDb.sql

**Purpose:** Imports **movie metadata** from MongoDB (via DSA-NoSQL-MongoDBService) into SparkSQL.

**Prerequisite:** DSA-NoSQL-MongoDBService running on port 8093.

| Step | Statement | What it does |
|------|-----------|-------------|
| 1 | `SELECT java_method(... 'MONGO_MOVIES_JSON_VIEW', '.../MoviesMongoView')` | Fetches all movies with full metadata |
| 2 | `SELECT java_method(... 'MONGO_GENRES_JSON_VIEW', '.../MovieGenresView')` | Fetches genre associations |
| 3 | `SELECT java_method(... 'MONGO_COMPANIES_JSON_VIEW', '.../MovieProductionCompaniesView')` | Fetches production companies |
| 4 | `SELECT java_method(... 'MONGO_COUNTRIES_JSON_VIEW', '.../MovieProductionCountriesView')` | Fetches production countries |
| 5 | `CREATE VIEW MOVIES_MONGO_VIEW` | Typed movie view (movie_id, title, budget, revenue, runtime, votes, popularity, release_date, overview) |
| 6 | `CREATE VIEW MOVIE_GENRES_VIEW` | movie_id → genre_id, genre_name |
| 7 | `CREATE VIEW MOVIE_PRODUCTION_COMPANIES_VIEW` | movie_id → company_id, company_name |
| 8 | `CREATE VIEW MOVIE_PRODUCTION_COUNTRIES_VIEW` | movie_id → country_code, country_name |

---

### DS_CSV_Ratings.sql

**Purpose:** Imports **user ratings** from CSV (via DSA-DOC-XLSService) into SparkSQL.

**Prerequisite:** DSA-DOC-XLSService running on port 8094.

| Step | Statement | What it does |
|------|-----------|-------------|
| 1 | `SELECT java_method(... 'RATINGS_JSON_VIEW', '.../RatingsView')` | Fetches all ratings from CSV service |
| 2 | `CREATE VIEW RATINGS_VIEW` | Typed view: user_id, movie_id, rating, rating_timestamp, rating_date (converted from UNIX timestamp) |

---

### SparkSQL_OLAP.sql

**Purpose:** Builds a **star-schema OLAP model** by integrating data from all three sources. Creates dimension views, bridge views, fact views, and analytical report views.

**Prerequisite:** All three DS scripts above must have been executed first.

#### Dimension Views

| View | Source | Description |
|------|--------|-------------|
| `OLAP_DIM_MOVIE` | MOVIES_MONGO_VIEW + MOVIES_ORACLE_VIEW | Master movie dimension — `FULL OUTER JOIN` merges MongoDB and Oracle. Columns: movie_id, title, release_date/year/month, runtime, budget, revenue, **profit** (computed), vote_average, vote_count, popularity, overview |
| `OLAP_DIM_PERSON` | PEOPLE_VIEW (Oracle) | Person dimension — person_id, name, gender, profile_path |
| `OLAP_DIM_GENRE` | MOVIE_GENRES_VIEW (MongoDB) | Genre dimension — distinct genre_id, genre_name |
| `OLAP_DIM_RATING_CALENDAR` | RATINGS_VIEW (CSV) | Calendar dimension — distinct rating dates with year, month, quarter |

#### Bridge Views (Many-to-Many)

| View | Description |
|------|-------------|
| `OLAP_BRIDGE_MOVIE_GENRE` | Links movies to genres (movie_id, genre_id, genre_name) |
| `OLAP_BRIDGE_MOVIE_CAST` | Links movies to cast with actor names (joins Cast + People) |
| `OLAP_BRIDGE_MOVIE_CREW` | Links movies to crew with names (joins Crew + People) |

#### Fact Views

| View | Description |
|------|-------------|
| `OLAP_FACT_RATINGS` | All user ratings — user_id, movie_id, rating, rating_timestamp, rating_date |
| `OLAP_FACT_MOVIE_FINANCE` | Financial facts per movie — budget, revenue, profit, vote_average, vote_count, popularity |

#### Analytical Report Views (consumed by the Web Dashboard)

| View | Description | Grouping |
|------|-------------|----------|
| `OLAP_VIEW_RATINGS_BY_GENRE_YEAR` | Average ratings by genre and year, with subtotals | `ROLLUP(genre, year)` |
| `OLAP_VIEW_FINANCE_BY_GENRE` | Total budget, revenue, profit, avg popularity per genre | `ROLLUP(genre)` |
| `OLAP_VIEW_TOP_CAST_BY_RATING` | Actors ranked by avg user rating (min 2 movies) | `GROUP BY actor` + `HAVING` |
| `OLAP_VIEW_CREW_DEPARTMENT_REVENUE` | Revenue and ratings by department and job | `ROLLUP(department, job)` |
| `OLAP_VIEW_RATINGS_CALENDAR` | Monthly rating activity — count, users, movies, avg rating | `ROLLUP(year, month)` |

All report views include an auto-generated `id` column (via `ROW_NUMBER()`) for JPA `@Id` compatibility.

---

## OLAP Data Model

```
                    ┌─────────────────────┐
                    │   OLAP_DIM_MOVIE    │
                    │ (budget, revenue,   │
                    │  profit, votes,     │
                    │  popularity, title) │
                    └──────────┬──────────┘
                               │
          ┌────────────────────┼────────────────────┐
          │                    │                    │
  ┌───────┴────────┐  ┌───────┴────────┐   ┌──────┴───────┐
  │ BRIDGE_GENRE   │  │  BRIDGE_CAST   │   │ BRIDGE_CREW  │
  │ movie↔genre    │  │  movie↔person  │   │ movie↔person │
  └───────┬────────┘  └───────┬────────┘   └──────┬───────┘
          │                    │                    │
  ┌───────┴────────┐  ┌───────┴────────┐   ┌──────┴───────┐
  │  DIM_GENRE     │  │  DIM_PERSON    │   │  DIM_PERSON  │
  └────────────────┘  └────────────────┘   └──────────────┘

  ┌─────────────────────┐     ┌───────────────────────────┐
  │  FACT_RATINGS       │     │  FACT_MOVIE_FINANCE       │
  │ user, movie, rating │     │  budget, revenue, profit  │
  └──────────┬──────────┘     └───────────────────────────┘
             │
  ┌──────────┴──────────┐
  │ DIM_RATING_CALENDAR │
  │ day, year, month, Q │
  └─────────────────────┘
```

---

## Startup Order

Services must be started in this order:

| Order | Service | Command | Notes |
|-------|---------|---------|-------|
| **1** | Oracle DB | — | Must be running with CREDITS_USER schema |
| **2** | MongoDB | — | Must be running with `moviesdb` database |
| **3** | DSA-SQL-JPAService | `java -jar DSA-SQL-JPAService-2026.1.jar` | Port 8091 |
| **4** | DSA-NoSQL-MongoDBService | `java -jar DSA-NoSQL-MongoDBService-2026.1.jar` | Port 8093 |
| **5** | DSA-DOC-XLSService | `java -jar DSA-DOC-XLSService-2026.1.jar` | Port 8094 |
| **6** | DSA-SparkSQL-Service | `java --add-opens java.base=ALL-UNNAMED -jar DSA-SparkSQL-Service-2026.2.jar` | Port 9990 + 10000 |
| **7** | Execute SQL scripts | Via JDBC client on `jdbc:hive2://localhost:10000` | Execute **one statement at a time** |
| | | 7a. `DS_SQL_ORACLE.sql` | |
| | | 7b. `DS_MongoDb.sql` | |
| | | 7c. `DS_CSV_Ratings.sql` | |
| | | 7d. `SparkSQL_OLAP.sql` | |
| **8** | DSA-WEB-RESTService | `java -jar DSA-WEB-RESTService-2026.1.jar` | Port 8096 |

---

## Build & Run

### Build all services
```bash
cd DSA-SQL-JPAService       && mvn clean package -DskipTests && cd ..
cd DSA-NoSQL-MongoDBService && mvn clean package -DskipTests && cd ..
cd DSA-DOC-XLSService       && mvn clean package -DskipTests && cd ..
cd DSA-SparkSQL-Service     && mvn clean package -DskipTests && cd ..
cd DSA-WEB-RESTService      && mvn clean package -DskipTests && cd ..
```

### Run each service
```bash
# Terminal 1 - Oracle data source adapter
cd DSA-SQL-JPAService/target && java -jar DSA-SQL-JPAService-2026.1.jar

# Terminal 2 - MongoDB data source adapter
cd DSA-NoSQL-MongoDBService/target && java -jar DSA-NoSQL-MongoDBService-2026.1.jar

# Terminal 3 - CSV/XLS data source adapter
cd DSA-DOC-XLSService/target && java -jar DSA-DOC-XLSService-2026.1.jar

# Terminal 4 - SparkSQL integration engine
cd DSA-SparkSQL-Service/target
java --add-opens java.base/java.net=ALL-UNNAMED \
     --add-opens java.base/sun.util.calendar=ALL-UNNAMED \
     -jar DSA-SparkSQL-Service-2026.2.jar

# Terminal 5 - Web dashboard
cd DSA-WEB-RESTService/target && java -jar DSA-WEB-RESTService-2026.1.jar
```

### JDBC Connection (for SQL scripts)
```
URL:      jdbc:hive2://localhost:10000
Driver:   org.apache.hive.jdbc.HiveDriver
Username: hive
Password: (empty)
```

---

## Web Dashboard

Once all services are running and the SQL scripts have been executed, access the interactive dashboard at:

```
http://localhost:8096/DSA-WEB-RESTService/rest/dashboard
```

### Dashboard Features

| Tab | Visualizations | Data Source |
|-----|---------------|-------------|
| **Overview** | KPI cards (revenue, profit, ratings, genres), Revenue vs Budget bar chart, Avg Ratings by Genre, Ratings timeline | All endpoints |
| **Ratings by Genre & Year** | Avg User Rating bar, Movies Count doughnut, Genre-Year bubble heatmap + searchable data table | `OLAP_VIEW_RATINGS_BY_GENRE_YEAR` |
| **Finance by Genre** | Budget/Revenue/Profit grouped bar, Profit distribution pie, Popularity vs Profit scatter + data table | `OLAP_VIEW_FINANCE_BY_GENRE` |
| **Top Cast** | Top 20 actors horizontal bar, User vs TMDB rating scatter + data table | `OLAP_VIEW_TOP_CAST_BY_RATING` |
| **Crew & Revenue** | Revenue by department bar, Avg Rating radar chart + data table | `OLAP_VIEW_CREW_DEPARTMENT_REVENUE` |
| **Ratings Calendar** | Ratings volume line, Active users area, Avg rating trend + data table | `OLAP_VIEW_RATINGS_CALENDAR` |

All tables support **search/filtering** and all charts are **interactive** with hover tooltips.

---

## Important Notes

1. **Single-statement execution:** SparkSQL Thrift Server does not support batch SQL execution. Run each statement individually in your SQL client.

2. **JVM compatibility:** SparkSQL 4 with Hive requires `--add-opens` JVM flags for Java 21 compatibility.

3. **Schema inference optimization:** The SparkSQL service fetches only a **sample of 10 records** (`?limit=10`) for JSON schema inference, avoiding performance bottlenecks with large datasets.

4. **Authentication:** The SparkSQL REST API uses Basic Auth (`spark:sql`). Data source services have security auto-configuration disabled for development.

5. **Hive JDBC + BigDecimal:** The Hive JDBC driver does not support `BigDecimal` type mapping. All decimal columns in the WEB service entity classes use `Double` instead.

6. **Data source configuration:** Update `application.properties` in each service to match your local database credentials and connection URLs.

---

## Project Structure

```
Java4DI_movies_adapted_projects/
├── sql/                              # SQL scripts for SparkSQL
│   ├── DS_SQL_ORACLE.sql             # Import Oracle credits data
│   ├── DS_MongoDb.sql                # Import MongoDB movie data
│   ├── DS_CSV_Ratings.sql            # Import CSV ratings data
│   └── SparkSQL_OLAP.sql            # Build OLAP star schema + analytical views
│
├── DSA-SQL-JPAService/              # Oracle → REST adapter (port 8091)
├── DSA-NoSQL-MongoDBService/        # MongoDB → REST adapter (port 8093)
├── DSA-DOC-XLSService/              # CSV → REST adapter (port 8094)
├── DSA-SparkSQL-Service/            # Spark SQL integration engine (port 9990/10000)
└── DSA-WEB-RESTService/             # OLAP dashboard + web UI (port 8096)
```

---

*Built with Java 21, Spring Boot 3.3.5, Apache Spark SQL 4.1.1, Chart.js 4.4*
