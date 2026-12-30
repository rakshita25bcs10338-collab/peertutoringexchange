#!/bin/bash
# Lab 03 checks. Start the app first, then run: bash lab3-check.sh
BASE=http://localhost:8080
STAMP=$(date +%s)
EMAIL="lab3-$STAMP@example.test"
BODY=/tmp/lab3_body.txt

check() {
  local want="$1" method="$2" path="$3" data="$4" type="${5:-application/json}" got
  if [ -n "$data" ]; then
    got=$(curl -s -o "$BODY" -w "%{http_code}" -X "$method" "$BASE$path" -H "Content-Type: $type" -d "$data")
  else
    got=$(curl -s -o "$BODY" -w "%{http_code}" -X "$method" "$BASE$path")
  fi
  local mark=PASS
  [ "$got" = "$want" ] || mark=FAIL
  echo "$mark [$got, want $want] $method $path $data"
  echo "     $(head -c 300 "$BODY")"
}
id_of() { sed -n 's/^{"id":\([0-9]*\).*/\1/p' "$BODY"; }

PROFILE="{\"name\":\"Check Tutor\",\"email\":\"$EMAIL\",\"bio\":\"Teaches Java\",\"subjectTags\":[\"java\"]}"
check 201 POST /api/profiles "$PROFILE"
PID=$(id_of)
LISTING="{\"title\":\"Java help\",\"description\":\"Collections for beginners\",\"topicTags\":[\"java\"],\"ownerId\":$PID}"
check 201 POST /api/listings "$LISTING"
OID=$(id_of)

check 200 PUT /api/profiles/$PID "$PROFILE"
check 200 PATCH /api/profiles/$PID '{}'
check 200 PATCH /api/listings/$OID '{"topicTags":[]}'
check 200 PATCH /api/listings/$OID '{"topicTags":["java"]}'

check 200 GET "/api/profiles"
check 200 GET "/api/listings?page=0&size=5"
check 200 GET "/api/profiles/search?tag=JAVA"
check 200 GET "/api/listings/search?tag=java"
check 200 GET "/api/listings/by-owner/$PID"
check 200 GET "/api/profiles/search?tag=no-such-tag"
check 200 GET "/api/listings?page=999999999&size=100"

check 400 POST /api/profiles '{}'
check 400 PUT /api/profiles/$PID '{"name":"A"}'
check 400 PATCH /api/profiles/$PID '{"bio":null}'
check 400 PATCH /api/listings/$OID '{"title":" x "}'
check 400 POST /api/profiles '{bad json'
check 400 GET /api/profiles/0
check 400 GET /api/profiles/abc
check 400 GET "/api/profiles?page=-1"
check 400 GET "/api/listings?size=101"
check 400 GET "/api/profiles/search?tag=%20"
check 400 GET "/api/listings/search"

check 404 GET /api/profiles/999999
check 404 GET /api/listings/999999
check 404 GET /api/listings/by-owner/999999
check 409 POST /api/profiles "$PROFILE"
check 405 DELETE /api/profiles
check 415 POST /api/profiles 'hello' text/plain
