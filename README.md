# Run & Claim Mongolia

Run & Claim Mongolia is a full-stack GPS territory claiming game. Users register, log in, start a real-world walk or run, and the browser tracks GPS coordinates with the Geolocation API. When the run is finished, the backend saves the route, calculates distance, converts a closed route into a polygon when possible, calculates area, and adds that area to the user's owned territory.

## Project Structure

```text
.
├── pom.xml
├── README.md
├── src/main/java/mn/runclaim
│   ├── RunClaimMongoliaApplication.java
│   ├── config/WebConfig.java
│   ├── controller
│   ├── dto
│   ├── model
│   ├── repository
│   └── service
├── src/main/resources
│   ├── application.properties
│   ├── db/schema.sql
│   ├── db/sample-data.sql
│   └── static
│       ├── index.html
│       ├── style.css
│       └── scripte.js
└── index.html, style.css, scripte.js
```

The root HTML/CSS/JS files mirror the Spring Boot static frontend under `src/main/resources/static` so they are easy to inspect from the IDE.

## Database Setup

The app uses H2 file database by default. Data is saved locally in:

```text
./data/run_claim_mongolia.mv.db
```

Spring Boot creates and updates tables automatically when the app starts.

Open the H2 console here:

```text
http://localhost:5050/h2-console
```

Use:

```text
JDBC URL: jdbc:h2:file:./data/run_claim_mongolia
User: sa
Password:
```

Optional manual schema script:

```sql
SOURCE src/main/resources/db/schema.sql;
```

Optional sample data:

```sql
SOURCE src/main/resources/db/sample-data.sql;
```

## Run

```bash
mvn spring-boot:run
```

Open:

```text
http://localhost:5050
```

GPS works best on a phone or laptop with location enabled. Browsers usually require HTTPS for geolocation on deployed sites, but allow it on `localhost`.

## REST API

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `POST` | `/api/auth/register` | Create account |
| `POST` | `/api/auth/login` | Login and receive token |
| `POST` | `/api/auth/logout` | Logout current token |
| `GET` | `/api/auth/profile` | Current user profile |
| `GET` | `/api/dashboard` | User totals, runs, territories |
| `POST` | `/api/runs/complete` | Save run coordinates and claim area |
| `GET` | `/api/territories` | All claimed territories for map |
| `GET` | `/api/leaderboard` | Top 10 users by territory |
| `GET` | `/api/users/search?q=name` | Search users |

Authenticated endpoints use:

```text
Authorization: Bearer <token>
```

## Notes

- The map uses Leaflet.js and OpenStreetMap tiles.
- Mongolia is the default map view.
- Distance uses the Haversine formula.
- Territory area uses an equirectangular projection plus the shoelace formula, which is suitable for small route polygons.
- Duplicate territory prevention currently rejects identical saved polygon coordinate payloads.
- Demo auth uses an in-memory token map. User accounts, runs, coordinates, and territories persist in H2.
