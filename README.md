# Peer Tutoring Exchange

Spring Boot / Lab 02 implementation. Base package: `edu.sst.peertutoringexchange`.

## Requirements

- JDK 17+
- Maven 3.8+ (or use the Maven wrapper/distribution installed in the environment)

## Database setup

The default configuration uses a persistent H2 file database at `./data/peer-tutoring-exchange`
and Hibernate `ddl-auto=update`. Records survive application restarts. Run:

```sh
mvn spring-boot:run
```

For PostgreSQL, create a database and user, then uncomment/set the PostgreSQL properties in
`src/main/resources/application.properties`. Keep the H2 properties and the PostgreSQL properties
from conflicting: remove or comment the H2 `spring.datasource.*` properties when enabling PostgreSQL.

The application listens on `http://localhost:8080` by default.

## DTO decisions

Create, replace, patch, and response DTOs are separate records for both entities. Replace requests
represent the full editable state. Patch fields are optional: omitted or explicit `null` fields are
not changed. An empty list in a patch clears tags. Explicit `null` cannot distinguish omitted JSON
fields in the record DTO design, so both are treated as "not supplied" and preserve the value.
Create/replace require nonblank text, nonblank tags, and an existing owner for listings.

## Endpoint examples

Create a profile:

```sh
curl -i -X POST http://localhost:8080/api/profiles \
  -H 'Content-Type: application/json' \
  -d '{"name":"Asha Rao","email":"asha@example.test","bio":"Teaches Java to beginners","subjectTags":["java"]}'
```

Create a listing (use the returned profile `id`):

```sh
curl -i -X POST http://localhost:8080/api/listings \
  -H 'Content-Type: application/json' \
  -d '{"title":"Java collections practice","description":"Beginner exercises on lists and maps","topicTags":["collections"],"ownerId":1}'
```

Common lookups:

```sh
curl http://localhost:8080/api/profiles/search?tag=JAVA
curl http://localhost:8080/api/listings/search?tag=Collections
curl http://localhost:8080/api/listings/by-owner/1
curl http://localhost:8080/api/profiles
curl http://localhost:8080/api/listings
```

Replace:

```sh
curl -i -X PUT http://localhost:8080/api/profiles/1 \
  -H 'Content-Type: application/json' \
  -d '{"name":"Asha Rao","email":"asha@example.test","bio":"Updated bio","subjectTags":["java","spring"]}'
```

Patch one field (other fields remain unchanged):

```sh
curl -i -X PATCH http://localhost:8080/api/profiles/1 \
  -H 'Content-Type: application/json' \
  -d '{"bio":"Patching only this field"}'
```

## Verification checklist

- [ ] Create profile and listing; both return `201`.
- [ ] `GET /api/profiles`, `/api/listings`, and record-by-ID return DTO JSON.
- [ ] Mixed-case tag searches match complete tags.
- [ ] Unknown tags and owner-with-no-listings return `[]`.
- [ ] Missing profile/offer/owner returns `404`.
- [ ] Invalid or blank input returns `400`.
- [ ] Duplicate case-insensitive contact email returns `409`.
- [ ] PUT replaces full state; PATCH preserves fields not supplied.
- [ ] Restart the application and verify H2 records remain.

A Postman-compatible collection is provided in `postman_collection.json`.

## Final-project core API

Register and login:

```sh
curl -X POST http://localhost:8080/api/auth/register -H 'Content-Type: application/json' \
  -d '{"email":"tutor@example.test","password":"password","role":"TUTOR","name":"Asha","bio":"Java tutor"}'
curl -X POST http://localhost:8080/api/auth/register -H 'Content-Type: application/json' \
  -d '{"email":"learner@example.test","password":"password","role":"LEARNER"}'
curl -X POST http://localhost:8080/api/auth/login -H 'Content-Type: application/json' \
  -d '{"email":"tutor@example.test","password":"password"}'
```

Use the returned JWT as `Authorization: Bearer <token>`. Tutor slot creation:

```sh
curl -X POST http://localhost:8080/api/final/slots -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"startTime":"2030-01-01T10:00:00Z","endTime":"2030-01-01T11:00:00Z"}'
```

Learner request and tutor decision:

```sh
curl -X POST http://localhost:8080/api/final/requests -H "Authorization: Bearer $LEARNER_TOKEN" \
  -H 'Content-Type: application/json' -d '{"slotId":1,"topic":"Java collections"}'
curl -X POST http://localhost:8080/api/final/requests/1/decision -H "Authorization: Bearer $TUTOR_TOKEN" \
  -H 'Content-Type: application/json' -d '{"accept":true}'
```

Additional routes: `GET /api/final/tutors?subject=java`, `GET /api/final/tutors/{tutorId}/slots`,
`POST /api/final/requests/{id}/cancel`, `POST /api/final/requests/{id}/complete`,
`GET /api/final/history`, and `GET /api/final/notifications`.

### Conflict and ownership rules

A slot can have many pending requests, but confirmation creates a unique confirmed-session row for
the slot; concurrent confirmations are protected by this database constraint and transactional
processing. The learner account is pessimistically locked during confirmation and overlapping
confirmed sessions are checked. Only the owning tutor can decide or complete a request. Learner and
tutor participants may cancel future confirmed sessions.

### Docker

Build first, then package:

```sh
mvn package
docker build -t peer-tutoring-exchange .
docker run --rm -p 8080:8080 peer-tutoring-exchange
```

CI runs `mvn -B test` on pushes and pull requests.

Tutors can publish subjects with `POST /api/final/subjects/{name}` (subject names are trimmed,
case-insensitive, and added to the tutor profile). Learner directory searches accept the
`subject` parameter and tutor slot listings return only future, currently unconfirmed slots.

## Acceptance verification

The test suite includes:

- application context startup;
- learner/tutor registration and wrong-tutor decision rejection;
- database uniqueness for a confirmed slot;
- concurrent confirmation of two pending requests for one slot, asserting exactly one succeeds.

Run locally:

```sh
mvn test
mvn package
```

Docker execution and GitHub Actions must be performed where Docker/GitHub runners are available.

## Verification status

`mvn test` passes three tests: application context, HTTP workflow/ownership, and slot-confirmation
conflict protection. The final-project Postman collection is `final-project.postman_collection.json`.
Set `tutorToken` and `learnerToken` in Postman from the register/login responses.

Docker packaging is provided as `Dockerfile`. Docker was not installed in the development
environment used for validation, so the container image/runtime could not be executed here.
