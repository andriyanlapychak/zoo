# Zoo-Verwaltung

Kleine Lern-Anwendung zur Verwaltung von Tieren in einem Zoo. Schwerpunkt: Wie wandern Daten von der Eingabe im Browser bis in die Datenbank und zurück?

## Technik

| Schicht | Technik |
|---|---|
| Frontend | Angular (Port 4200) |
| Backend | Java 21, Spring Boot, Maven (Port 8080) |
| Datenbank | PostgreSQL 18 (Port 5433) |
| Schnittstelle | REST mit JSON |
| Automatisierung | GitHub Actions (Tests und Frontend-Build) |

## Ablauf eines Aufrufs

```
Browser (Angular) → HTTP/JSON → Controller → Service → Repository → PostgreSQL
                                                                    und zurück
```

## Projektstruktur

- `zoo-backend/zoo-backend`: Spring-Boot-Projekt (`pom.xml`, `schema.sql`)
- `zoo-frontend`: Angular-Projekt
- `requests.http`: Beispielaufrufe der API
- `.github/workflows/ci.yml`: Workflow mit Tests und Frontend-Build

## Voraussetzungen

Java 21, Node.js und npm, PostgreSQL (Port 5433), VS Code.

## Einrichtung (einmalig)

1. Zwei Datenbanken anlegen: `zoo` (die App) und `zoo_test` (die Tests).
2. In beiden Datenbanken die Tabellen mit `zoo-backend/zoo-backend/schema.sql` anlegen.
3. Die Datei `application-local.properties.example` im Ordner `src/main/resources` kopieren nach `application-local.properties` und dort das eigene Datenbankpasswort eintragen. Die Datei steht in `.gitignore` und wird nie committet.

## Starten

1. Backend (Ordner `zoo-backend/zoo-backend`): `.\mvnw.cmd spring-boot:run`
2. Frontend (Ordner `zoo-frontend`): `npm start`
3. Im Browser öffnen: http://localhost:4200

## Tests

- Backend (Ordner `zoo-backend/zoo-backend`): `.\mvnw.cmd test`. Nutzt die Datenbank `zoo_test`.
- Frontend (Ordner `zoo-frontend`): `npm test -- --watch=false`

Bei jedem Push auf `master` und bei Pull Requests führt GitHub Actions das Backend-Test-Set und den Frontend-Build aus.

## Bewusste Vereinfachungen

Keine Authentifizierung, kein Docker, Backend-Adresse fest im Code, das Testpasswort im Workflow steht im Klartext (Wegwerf-Datenbank). In einem echten Projekt kämen dazu: Login und Rollen, Docker, Konfiguration per Umgebung, GitHub Secrets.