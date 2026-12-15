# DevConnect Lab 01 · Group B

Based on [Group B](https://github.com/ayushsharmasst/DevConnectGroupB/tree/3039df879191faca7e376c8a4fbed388683a42df). Spring Boot 3.5.7, Maven 3.9.9 wrapper and Java 17+ (Java 21 recommended).

## Run locally

Run `sh mvnw spring-boot:run` from the repository root. First launch needs internet access. Open http://localhost:8080/health. H2 stores data in ./data/devconnect.mv.db. Restart from the same directory to reuse it. For PostgreSQL create an empty database, set DB_URL to jdbc:postgresql://localhost:5432/devconnectB and supply DB_USER and DB_PASSWORD through the environment. Hibernate updates the schema. Never commit credentials or database files.

## JSON API

Use /api/v1 as the prefix and application/json for request bodies.

| Method | Path | Result |
|---|---|---|
| POST | /developers or /projects | Created record (201) |
| GET | /developers or /projects | Array |
| GET | /developers/{id} or /projects/{id} | Single record |
| PUT | /developers/{id} or /projects/{id} | Full replacement |
| PATCH | /developers/{id} or /projects/{id} | Partial update |
| GET | /developers/search?skill=Java or /projects/search?skill=Java | Distinct matches |
| GET | /projects/developer/{id} | Projects owned or joined |
| GET | /skills | Seeded skill IDs and names |

Developer example (substitute IDs from GET /skills)

```json
{"name":"Asha","email":"asha@example.org","phoneNumber":"9000000001","bio":"Builder","yearsOfExperience":2,"city":"Goa","skillIds":[1]}
```

Name, email, phoneNumber, bio and yearsOfExperience (0–60) are required for POST and PUT. Optional fields are city, gitHubUrl, linkedInUrl and skillIds. Responses include skills as a list of names. Email, phone number and profile links must be unique.

Project example (use an existing developer ID)

```json
{"title":"Atlas","description":"Maps","status":"OPEN","ownerId":1,"memberIds":[]}
```

All except memberIds are required for POST and PUT. Status accepts OPEN, IN_PROGRESS, COMPLETED or CANCELLED. New members join as contributors. The starter has no separate project skills. Search uses exact case-insensitive skill names on the owner or any member.

Both responses include the writable fields plus server-managed id, createdAt and updatedAt. PUT resets omitted optional values. PATCH ignores null and omitted fields. Arrays replace the collection and [] clears it. Reads and updates return 200, empty searches return [], invalid input returns 400, missing IDs return 404, unique conflicts and repeated member IDs return 409.

## Review checklist

Run `sh mvnw clean package && python3 verify.py` with Python 3.9+. The script starts a separate server on a free port with a temporary file database, creates developers and a project, checks lists, IDs, PUT, PATCH preservation, JSON fields, matching and empty searches, ownership, membership, 404 and 409 responses and reads both records after restart.

Static checks covered the Maven XML, wrapper shell syntax and Python syntax. [GitHub Actions run 1](https://github.com/abhipranay31/DevConnect-Lab01/actions/runs/49578977351) passed the Java 21 Maven build, application context test, HTTP checks and restart checks on file-backed H2. Optional PostgreSQL configuration was not tested.
