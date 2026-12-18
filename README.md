# Campus Equipment Lending

Lab 02 provides a REST API for lending desks and their equipment. Each desk can own multiple items. Each item references one existing desk. The application uses Spring Boot 4.1.4, Spring MVC, Bean Validation and Spring Data JPA.

## Run locally

Install JDK 21 and set `JAVA_HOME` to its directory. The included wrapper downloads Maven 3.9.12 on first use. Run from the repository root in PowerShell.

```powershell
.\mvnw.cmd clean verify
.\mvnw.cmd spring-boot:run
```

On macOS or Linux use `sh mvnw clean verify` and `sh mvnw spring-boot:run`. The default URL is `http://localhost:8080`. Stop with Ctrl+C.

## File-backed H2

The default JDBC URL is `jdbc:h2:file:./data/campus-lending`. H2 creates the database on first use and Hibernate updates the schema at startup. Start from the same directory to reuse the data. No database server or credentials are needed. Tests use a separate file under `target/test-db/`. Git ignores both locations.

## Example requests

Send JSON bodies with `Content-Type: application/json`. Use the generated desk ID for profile paths, `ownerId` and the by-owner path. Use the generated item ID for listing paths. The examples assume both IDs are 1. Use a fresh email for each new desk.

| HTTP | Example path | Java method | JSON body |
| --- | --- | --- | --- |
| POST | `/api/profiles` | create | `{"deskName":"Media Lab Lending Desk","email":"media@example.org","equipmentSummary":"Cameras and tripods","supportedCategories":["Photography","Video"]}` |
| GET | `/api/profiles` | findAll | — |
| GET | `/api/profiles/1` | findById | — |
| PUT | `/api/profiles/1` | replace | `{"deskName":"Media Lab Lending Desk","email":"media@example.org","equipmentSummary":"Video kits","supportedCategories":["Video"]}` |
| PATCH | `/api/profiles/1` | patch | `{"email":null,"equipmentSummary":"Video kits and lights"}` |
| GET | `/api/profiles/search?tag=vIdEo` | searchByTag | — |
| POST | `/api/listings` | create | `{"assetName":"Camera CAM-014","description":"Mirrorless camera","categories":["Photography"],"ownerId":1}` |
| GET | `/api/listings` | findAll | — |
| GET | `/api/listings/1` | findById | — |
| PUT | `/api/listings/1` | replace | `{"assetName":"Camera CAM-014","description":"4K camera","categories":["Video"],"ownerId":1}` |
| PATCH | `/api/listings/1` | patch | `{"ownerId":null,"description":"4K camera with tripod"}` |
| GET | `/api/listings/search?tag=VIDEO` | searchByTag | — |
| GET | `/api/listings/by-owner/1` | findByOwnerId | — |

Import the [Postman collection](postman/Campus-Equipment-Lending.postman_collection.json) and run it in order. It defaults to localhost, generates a unique email, captures both IDs and checks success and error responses. Each run saves a sample desk and camera in the selected database.

## DTOs and update rules

Each resource uses four separate Java records for creation, full replacement, partial updates and responses. Only responses include generated IDs. Listing DTOs use `ownerId` to avoid serializing a nested JPA entity. Categories are sets of nonblank strings. Searches match complete tags ignoring case and return each matching record once.

- POST creates a record (201). PUT replaces all editable fields (200). Both require every field shown, including a nonempty category set. Omitted or explicitly null required fields return 400.
- PATCH (200) preserves omitted and explicitly null fields. A supplied category set replaces the entire set. An empty object leaves the record unchanged. PUT and PATCH preserve the generated ID.
- GET returns 200. Empty lists, unmatched searches and existing desks without items return `[]`. Missing records and unknown owner IDs return 404. Blank search tags return 400. Desk emails are stored in lowercase and duplicates return 409.

## Verification

- Maven `clean verify` passed all 6 integration tests with zero failures, errors or skips.
- The packaged application started on file-backed H2. Spring registered both controllers and all 13 mappings.
- A local Node.js harness replayed the collection over HTTP. All 24 requests and 40 checks passed, including 200, 201, 400, 404 and 409 responses.
- An earlier restart check confirmed that the updated desk, camera and owner relationship survived a server restart using the same H2 file.
