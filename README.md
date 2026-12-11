# DevConnect — Spring Boot Lab 01

Group A (inferred from the starter's `devconnecta` database configuration).

Developer and Project REST APIs backed by PostgreSQL and Spring Data JPA. Existing packages and entity relationships are retained.

## Setup

- Java 17+, PostgreSQL and the included Maven wrapper.
- Create a local database (for example, `devconnecta`) and a PostgreSQL user with permission to create/update its tables.
- Set environment variables before running the application (or in the IDE run configuration):

```bash
export DB_URL=jdbc:postgresql://localhost:5434/devconnecta
export DB_USERNAME=devconnect_a
export DB_PASSWORD='<your local password>'
./mvnw spring-boot:run
```

Windows PowerShell: use `$env:DB_URL = "jdbc:postgresql://localhost:5434/devconnecta"`, `$env:DB_USERNAME = "devconnect_a"`, `$env:DB_PASSWORD = "<your local password>"`, then `.\mvnw.cmd spring-boot:run`.
Change the port and database name to match your installation. Never commit credentials. Hibernate updates the local schema on startup.

Base URL: `http://localhost:8080`. Health: GET `/health`.

## Endpoints

| Method | Developer | Project |
|---|---|---|
| POST | /api/v1/developers | /api/v1/projects |
| GET | /api/v1/developers | /api/v1/projects |
| GET | /api/v1/developers/{id} | /api/v1/projects/{id} |
| PUT | /api/v1/developers/{id} | /api/v1/projects/{id} |
| PATCH | /api/v1/developers/{id} | /api/v1/projects/{id} |
| GET | /api/v1/developers/search?skill=Java | /api/v1/projects/search?skill=Java |
| GET | — | /api/v1/projects/developers/{id} |

Create returns 201; successful reads and updates return 200; missing IDs (including owner/skill IDs) return 404; duplicate developer email or phone returns 409; a missing required field returns 400. Empty lists/searches return 200 with an empty array. Search is case-insensitive exact skill-name matching. Projects by developer returns both owned and enrolled projects, without duplicates.

## DTO contracts

Developer POST/PUT example:
```json
{"name":"Ada Lovelace","email":"ada@example.com","phoneNumber":"+919876543210","bio":"Backend developer","githubUrl":"https://github.com/example","linkedInUrl":null,"skillIds":[1]}
```

Required: name, email, phoneNumber, bio. Optional: githubUrl, linkedInUrl, skillIds.
Developer response includes developerId, name, email, phoneNumber, bio, linkedInURL, gitHubURL, skillIds, createdAt, updatedAt. The starter's yearsOfExperience request field has no matching entity field, so it is not part of the persisted contract.

Project POST/PUT example:
```json
{"projectTitle":"DevConnect API","description":"A developer collaboration API","ownerId":1,"githubUrl":"https://github.com/example","skillIds":[1]}
```

Required: projectTitle, description, ownerId. Optional: githubUrl, skillIds.
Project response includes projectId, projectTitle, description, ownerId, githubUrl, skillIds, createdAt.

Skill IDs must already exist in the skills table. No new Skill or membership endpoints are required for this lab. Related records are represented by IDs, not entity graphs. IDs and timestamps cannot be assigned through request DTOs.

PUT replaces all editable fields: missing optional URLs become null and missing skillIds become an empty list. PATCH only changes non-null fields; explicit JSON null is treated the same as omission (leave unchanged). Send an empty array to clear skills; use PUT to clear an optional URL. All IDs and creation timestamps are preserved on update.

## API verification checklist

After starting the app, seed test skills in a disposable local database, for example:
```sql
INSERT INTO skills (name, category) VALUES ('Java','Programming'), ('Go','Programming') RETURNING skill_id, name;
```

Use the returned IDs in requests and the IDs returned by create endpoints in subsequent requests. Use Postman or curl with Content-Type: application/json.

1. POST a developer with Java in skillIds; record developerId. Expect 201 and DTO fields.
2. GET list and GET by that ID; verify the record and no nested entity graph.
3. PUT developer with new name, unchanged email/phone and Go skill; verify original ID and createdAt.
4. PATCH developer with only bio; confirm all other editable fields remain unchanged.
5. GET developer search with Go and a nonexistent skill; expect the developer and an empty array respectively.
6. POST a duplicate developer email or phone; expect 409. GET an unknown developer ID; expect 404.
7. POST a project with the developer as owner and Java skill; record projectId. Expect 201.
8. GET projects list and by ID. Verify ownerId and skillIds only, not nested entities.
9. PUT the project with a different description and Go skill; verify ID and createdAt.
10. PATCH only projectTitle; verify all other fields remain unchanged.
11. GET project search using Go and a nonexistent skill; expect matching results and an empty array.
12. GET projects/developers/{developerId}; expect the owned project. For an existing membership fixture, also verify enrolled projects appear once.
13. GET an unknown project ID or unknown developer's projects; expect 404. POST a project with unknown owner/skill ID; expect 404.
14. Restart the application using the same database then repeat GET by IDs to confirm persisted results.
15. Verify PATCH with null leaves data unchanged; PATCH with skillIds [] clears the association.

## Verification status

Source changes and route/DTO/repository mappings reviewed. Maven test was attempted, but this environment could not resolve Maven Central to download the Spring Boot parent POM. Therefore compilation, application startup, HTTP/PostgreSQL integration and restart persistence are not yet verified. Run the checklist above locally before submission. No placeholder returns remain in the required services.
