# Peer Tutoring Exchange (Spring Boot Lab 03)

A Spring Boot REST API where tutors publish profiles and tutoring offers.
Base package: `edu.sst.peertutoringexchange`. Database: PostgreSQL.

## Setup

Requirements: Java 17+, PostgreSQL 16 (Homebrew on macOS).

```bash
brew install postgresql@16
brew services start postgresql@16
/opt/homebrew/opt/postgresql@16/bin/createdb peertutoring
```

`src/main/resources/application.properties` connects to
`jdbc:postgresql://localhost:5432/peertutoring` with your local macOS username
and an empty password (Homebrew's default). If your username is different, change
`spring.datasource.username`. No passwords or credentials are committed.
Tables are created automatically (`ddl-auto=update`).

Run the app (port 8080):

```bash
./mvnw spring-boot:run
```

## Structure

| Package | Contents |
|---|---|
| `entity` | `TutorProfile`, `TutoringOffer` |
| `repository` | `TutorProfileRepository`, `TutoringOfferRepository` |
| `service` | `TutorProfileService`, `TutoringOfferService` |
| `controller` | `TutorProfileController` (`/api/profiles`), `TutoringOfferController` (`/api/listings`) |
| `dto` | `CreateRequest`, `ReplaceRequest`, `PatchRequest`, `Response` for each entity |

## Endpoints

| Method | Path | Controller method | Success |
|---|---|---|---|
| POST | `/api/profiles` | `create` | 201 |
| GET | `/api/profiles` | `findAll` | 200 |
| GET | `/api/profiles/{id}` | `findById` | 200 |
| PUT | `/api/profiles/{id}` | `replace` | 200 |
| PATCH | `/api/profiles/{id}` | `patch` | 200 |
| GET | `/api/profiles/search?tag=` | `searchByTag` | 200 |
| POST | `/api/listings` | `create` | 201 |
| GET | `/api/listings` | `findAll` | 200 |
| GET | `/api/listings/{id}` | `findById` | 200 |
| PUT | `/api/listings/{id}` | `replace` | 200 |
| PATCH | `/api/listings/{id}` | `patch` | 200 |
| GET | `/api/listings/search?tag=` | `searchByTag` | 200 |
| GET | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | 200 |

Errors: 400 invalid input, 404 missing record or owner, 409 duplicate contact email.
A search with no match returns 200 and `[]`.

## Request examples

```bash
# create profile
curl -i -X POST http://localhost:8080/api/profiles -H "Content-Type: application/json" \
  -d '{"name":"Asha Rao","email":"asha@example.test","bio":"Teaches Java","subjectTags":["java"]}'

# create listing (ownerId must be an existing profile)
curl -i -X POST http://localhost:8080/api/listings -H "Content-Type: application/json" \
  -d '{"title":"Java collections practice","description":"Lists and maps","topicTags":["collections"],"ownerId":1}'

# search (case-insensitive, whole tag)
curl -i "http://localhost:8080/api/profiles/search?tag=JAVA"

# patch only the bio
curl -i -X PATCH http://localhost:8080/api/profiles/1 -H "Content-Type: application/json" -d '{"bio":"New bio"}'

# listings of one owner
curl -i http://localhost:8080/api/listings/by-owner/1
```

## DTO and design decisions

- Separate `CreateRequest`, `ReplaceRequest`, `PatchRequest` and `Response` records per entity. Entities are never returned directly.
- **Email**: trimmed and stored in lowercase. Duplicates are found with `findByEmailIgnoreCase` and return 409 (`Dup@X.com` and `dup@x.com` are the same). A unique DB constraint is a backup.
- **PUT** replaces every editable field, including the tag set.
- **PATCH** changes only the fields that are supplied. **A missing field and an explicit `null` are both treated as "unchanged"**, because Jackson maps both to `null` in the DTO. To clear a field, use PUT.
- A listing must reference an existing profile. The owner is checked on create, replace, patch and `by-owner`; an unknown owner returns 404.
- Tags are trimmed. A blank tag returns 400. Tag search uses bound-parameter JPQL, matches the whole tag, ignores case, and returns distinct rows.
- `spring.jpa.open-in-view=false`; service methods are transactional.

## Verification results

Run with the app started: `bash verify.sh | tee verification-results.txt`.
The full output is in `verification-results.txt`. Every status matched its expected value:

| Check | Result |
|---|---|
| Create profile / listing | 201 / 201 |
| List and get by id (both modules) | 200 |
| Mixed-case tag search (both modules) | 200, 1 match |
| Search with no match (both modules) | 200, `[]` |
| PUT profile / listing | 200 |
| PATCH only `bio` | 200, name, email, tags unchanged |
| PATCH explicit `null` bio | 200, bio unchanged |
| PATCH only `title` | 200, rest unchanged |
| Listings for existing owner / unknown owner | 200 / 404 |
| Invalid input (empty body, bad email, missing title, blank tag, missing tag) | 400 |
| Missing profile / listing, PUT or PATCH on missing, unknown owner on create | 404 |
| Duplicate email, same case and different case | 409 |
| Restart the app, then list profiles | Records still present |

## Request checklist (Postman equivalent)

Replace `{id}` with real ids. Create the profile first.

1. POST `/api/profiles` (201), then POST `/api/listings` with its id (201)
2. GET `/api/profiles`, `/api/profiles/{id}`, `/api/listings`, `/api/listings/{id}` (200)
3. GET `/api/profiles/search?tag=<TAG in odd case>` and the same for listings (200); then a tag with no match (200, `[]`)
4. PUT and PATCH both modules (200); PATCH one field and check the others are unchanged
5. GET `/api/listings/by-owner/{id}` (200) and `/api/listings/by-owner/999999` (404)
6. POST `/api/profiles` with `{}`, a bad email, then listing without title (400)
7. GET `/api/profiles/999999`, `/api/listings/999999` (404)
8. POST `/api/profiles` with an existing email, also in a different case (409)
9. Restart the app and GET `/api/profiles` (records still there)
## Lab 03: validation, pagination and errors

- Request DTOs use Jakarta Bean Validation; strings and tags are trimmed first.
- PATCH: omitted fields are unchanged, explicit null is rejected, [] clears tags.
- All five collection routes take page (default 0) and size (default 10, 1 to 100).
- Errors return status, message, path and errors.
- Listing "description" carries the listing text rules (5 to 1000 characters).

Checks: start the app, then run `bash lab3-check.sh`. Unit tests: `./mvnw test`.
The Lab 02 notes above that describe list responses and null handling are superseded by this section.
