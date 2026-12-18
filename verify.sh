#!/bin/bash
# Lab 02 verification. Run with the app already started on port 8080.
BASE=http://localhost:8080
JSON='Content-Type: application/json'
STAMP=$(date +%s)
BODY=/tmp/ptx_body.txt

call() {
  local label="$1" method="$2" path="$3" data="$4" status
  if [ -n "$data" ]; then
    status=$(curl -s -o "$BODY" -w "%{http_code}" -X "$method" "$BASE$path" -H "$JSON" -d "$data")
  else
    status=$(curl -s -o "$BODY" -w "%{http_code}" -X "$method" "$BASE$path")
  fi
  echo "[$status] $label"
  echo "      $(cat "$BODY")"
}

id_of() { sed -n 's/^{"id":\([0-9]*\).*/\1/p' "$BODY"; }

EMAIL="verify-$STAMP@example.test"
TAG="Tag$STAMP"
TOPIC="Topic$STAMP"

echo "=== A. CREATE ==="
call "Create profile (expect 201)" POST /api/profiles "{\"name\":\"Verify Tutor\",\"email\":\"$EMAIL\",\"bio\":\"Original bio\",\"subjectTags\":[\"$TAG\",\"python\"]}"
PID=$(id_of)
call "Create listing (expect 201)" POST /api/listings "{\"title\":\"Verify offer\",\"description\":\"Original description\",\"topicTags\":[\"$TOPIC\"],\"ownerId\":$PID}"
OID=$(id_of)

echo; echo "=== B. READ ==="
call "List profiles (expect 200)" GET /api/profiles
call "Get profile by id (expect 200)" GET /api/profiles/$PID
call "List listings (expect 200)" GET /api/listings
call "Get listing by id (expect 200)" GET /api/listings/$OID

echo; echo "=== C. SEARCH ==="
call "Profile search, MIXED-CASE tag (expect 200, 1 match)" GET "/api/profiles/search?tag=tAG$STAMP"
call "Listing search, MIXED-CASE tag (expect 200, 1 match)" GET "/api/listings/search?tag=tOPIC$STAMP"
call "Profile search, no match (expect 200, empty [])" GET "/api/profiles/search?tag=no-such-tag-zzz"
call "Listing search, no match (expect 200, empty [])" GET "/api/listings/search?tag=no-such-tag-zzz"

echo; echo "=== D. PUT / PATCH ==="
call "PUT profile, full state (expect 200)" PUT /api/profiles/$PID "{\"name\":\"Replaced Tutor\",\"email\":\"$EMAIL\",\"bio\":\"Replaced bio\",\"subjectTags\":[\"java\"]}"
call "PATCH profile, ONLY bio (expect 200, name+email+tags unchanged)" PATCH /api/profiles/$PID '{"bio":"Patched bio"}'
call "PATCH profile, explicit null bio (expect 200, bio STILL Patched bio)" PATCH /api/profiles/$PID '{"bio":null}'
call "PUT listing, full state (expect 200)" PUT /api/listings/$OID "{\"title\":\"Replaced offer\",\"description\":\"Replaced description\",\"topicTags\":[\"collections\"],\"ownerId\":$PID}"
call "PATCH listing, ONLY title (expect 200, rest unchanged)" PATCH /api/listings/$OID '{"title":"Patched title"}'

echo; echo "=== E. OWNER LOOKUP ==="
call "Listings for EXISTING owner (expect 200)" GET /api/listings/by-owner/$PID
call "Listings for UNKNOWN owner (expect 404)" GET /api/listings/by-owner/999999

echo; echo "=== F. ERRORS ==="
call "Invalid: empty profile body (expect 400)" POST /api/profiles '{}'
call "Invalid: bad email (expect 400)" POST /api/profiles '{"name":"X","email":"not-an-email"}'
call "Invalid: listing without title (expect 400)" POST /api/listings "{\"ownerId\":$PID}"
call "Invalid: blank search tag (expect 400)" GET "/api/profiles/search?tag=%20"
call "Invalid: missing search tag (expect 400)" GET /api/listings/search
call "Missing profile (expect 404)" GET /api/profiles/999999
call "Missing listing (expect 404)" GET /api/listings/999999
call "PUT missing profile (expect 404)" PUT /api/profiles/999999 '{"name":"X","email":"x@example.test"}'
call "PATCH missing listing (expect 404)" PATCH /api/listings/999999 '{"title":"X"}'
call "Create listing, unknown owner (expect 404)" POST /api/listings '{"title":"Orphan","ownerId":999999}'
call "Duplicate email (expect 409)" POST /api/profiles "{\"name\":\"Dup\",\"email\":\"$EMAIL\"}"
call "Duplicate email, different case (expect 409)" POST /api/profiles "{\"name\":\"Dup\",\"email\":\"VERIFY-$STAMP@EXAMPLE.TEST\"}"

echo; echo "Done. Test profile id=$PID, listing id=$OID"