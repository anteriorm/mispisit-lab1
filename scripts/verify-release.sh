#!/usr/bin/env bash
# Intended only for a fresh, disposable GitHub Actions runner.
set -Eeuo pipefail
[[ "${GITHUB_ACTIONS:-}" == "true" ]] || { echo "Run on an isolated GitHub Actions runner."; exit 2; }
: "${TAG:?}" "${IMAGE:?}" "${GITHUB_RUN_ID:?}" "${GITHUB_RUN_ATTEMPT:?}"
case "$TAG" in 0.0.6|0.0.7) ;; *) exit 2 ;; esac
export APP_IMAGE="$IMAGE:$TAG"
PROJECT="vrci-${GITHUB_RUN_ID}-${GITHUB_RUN_ATTEMPT}"
FRESH="$PROJECT-fresh"
BASE=http://127.0.0.1:8080
mkdir -p verification
dc(){ docker compose -p "$PROJECT" "$@"; }
sql(){ dc exec -T db psql -v ON_ERROR_STOP=1 -At -U app -d app -c "$1"; }
check(){ if [[ "$1" != "$2" ]]; then echo "FAIL: $3; expected [$2], got [$1]"; exit 1; fi; echo "PASS: $3"; }
contains(){ if ! grep -Fq -- "$2" "$1"; then echo "FAIL: $3; expected [$2] in $1"; exit 1; fi; echo "PASS: $3"; }
cleanup(){
  local outcome=$?
  trap - EXIT
  if (( outcome != 0 )); then dc logs --tail=100 || true; docker compose -p "$FRESH" logs --tail=100 || true; fi
  dc down -v || true
  docker compose -p "$FRESH" down -v || true
  exit "$outcome"
}
trap cleanup EXIT
ready(){
  local v="$1"
  for i in {1..90}; do
    if curl --max-time 5 -fsS "$BASE/" >verification/home-"$v".html && grep -Fq "$v" verification/home-"$v".html; then return; fi
    sleep 2
  done
  echo "App $v failed to start"; exit 1
}
start_app(){ dc up -d --no-deps --force-recreate --pull never app; ready "$1"; }

# Actual lab5 schema from repository history, not the new migration itself.
git show origin/lab5:src/main/resources/schema.sql >verification/lab5-schema.sql
dc up -d db
for i in {1..40}; do if dc exec -T db pg_isready -U app -d app; then break; fi; sleep 2; done
dc exec -T db psql -v ON_ERROR_STOP=1 -U app -d app <verification/lab5-schema.sql
sql "INSERT INTO tournaments(title,discipline,format,event_date) VALUES ('Legacy Cup','Beat Saber','1x1','2027-01-20'); INSERT INTO tournament_notifications(tournament_id,created_at,status) VALUES (1,NOW(),'NEW');"

if [[ "$TAG" == "0.0.7" ]]; then
  # The lab6 branch is the release predecessor, even if its publishing job runs concurrently.
  old_dir="$(mktemp -d)"
  git archive origin/lab6 | tar -xf - -C "$old_dir"
  docker build --platform linux/amd64 -t vr-tourney-ci-predecessor:0.0.6 "$old_dir"
  export APP_IMAGE=vr-tourney-ci-predecessor:0.0.6
  start_app 0.0.6
  check "$(sql "SELECT description FROM tournaments WHERE id=1")" "Не указано" "0.0.6 migrated legacy tournament"
  check "$(sql "SELECT count(*) FROM flyway_schema_history WHERE success AND version IN ('1','2')")" "2" "0.0.6 migrations"
  curl -fsS --data-urlencode 'title=Legacy News' --data-urlencode 'category=News' --data-urlencode 'source=CI' --data-urlencode 'body=Preserve through update' "$BASE/news/new" >/dev/null
  check "$(sql "SELECT count(*) FROM news WHERE title='Legacy News'")" 1 "0.0.6 news created"
  dc stop app
  dc run --rm backup
  test -s backup/app.sql
  export APP_IMAGE="$IMAGE:$TAG"
fi

start_app "$TAG"
check "$(sql "SELECT title FROM tournaments WHERE id=1")" "Legacy Cup" "legacy data preserved"
check "$(sql "SELECT description FROM tournaments WHERE id=1")" "Не указано" "default description"
check "$(sql "SELECT count(*) FROM tournament_notifications WHERE tournament_id=1")" 1 "legacy notification preserved"
expected=2
if [[ "$TAG" == "0.0.7" ]]; then expected=4; fi
check "$(sql "SELECT count(*) FROM flyway_schema_history WHERE success AND version IN ('1','2','3','4')")" "$expected" "Flyway migration history"
sql "SELECT version,description,success FROM flyway_schema_history ORDER BY installed_rank" >verification/flyway.txt
curl -fsS "$BASE/tournaments/1" >verification/tournament.html
grep -q 'Legacy Cup' verification/tournament.html
grep -q 'Не указано' verification/tournament.html
curl -fsS --data-urlencode 'title=Release News' --data-urlencode 'category=News' --data-urlencode 'source=CI' --data-urlencode 'body=Release verification' "$BASE/news/new" >/dev/null
check "$(sql "SELECT count(*) FROM news WHERE title='Release News'")" 1 "news created via HTTP"
curl -fsS "$BASE/notifications" >verification/manual-news-notification.html
contains verification/manual-news-notification.html "Release News" "manual news notification"
if [[ "$TAG" == "0.0.7" ]]; then
  check "$(sql "SELECT count(*) FROM news WHERE title='Legacy News'")" 1 "news survives lab6-to-lab7 upgrade"
  curl -fsS --data-urlencode 'title=CI Masters' --data-urlencode 'discipline=Eleven' --data-urlencode 'format=1x1' --data-urlencode 'date=2027-01-22' --data-urlencode 'description=Open event' --data-urlencode 'announce=true' --data-urlencode 'announcementTitle=CI Masters Announcement' --data-urlencode 'announcementText=Open championship' "$BASE/tournaments/new" >/dev/null
  check "$(sql "SELECT count(*) FROM news n JOIN tournaments t ON n.tournament_id=t.id WHERE n.title='CI Masters Announcement' AND t.title='CI Masters'")" 1 "announcement linked to tournament"
  curl -fsS "$BASE/news?q=Masters" >verification/news-search.html
  grep -q 'CI Masters Announcement' verification/news-search.html
  if grep -q 'Release News' verification/news-search.html; then echo 'FAIL: search filter'; exit 1; fi
  curl -fsS --data-urlencode $'participants=Alpha\nBeta\nGamma\nDelta' "$BASE/tournaments/1/bracket/create" >/dev/null
  check "$(sql "SELECT count(*) FROM bracket_matches WHERE tournament_id=1")" 3 "four-player bracket"
  first="$(sql "SELECT id FROM bracket_matches WHERE tournament_id=1 AND round_no=1 AND match_no=1")"
  second="$(sql "SELECT id FROM bracket_matches WHERE tournament_id=1 AND round_no=1 AND match_no=2")"
  final="$(sql "SELECT id FROM bracket_matches WHERE tournament_id=1 AND round_no=2 AND match_no=1")"
  curl -fsS --data 'side=2' "$BASE/tournaments/1/bracket/$first/winner" >/dev/null
  curl -fsS --data 'side=1' "$BASE/tournaments/1/bracket/$second/winner" >/dev/null
  curl -fsS --data 'side=2' "$BASE/tournaments/1/bracket/$final/winner" >/dev/null
  check "$(sql "SELECT winner FROM bracket_matches WHERE id=$final")" Gamma "final winner"
  curl -fsS "$BASE/tournaments/1/bracket" >verification/bracket.html
  contains verification/bracket.html "Победитель турнира: Gamma" "bracket winner rendered"
fi
curl -fsS "$BASE/news" >verification/news.html
contains verification/news.html "Release News" "manual news rendered"
curl -fsS "$BASE/notifications" >verification/notifications.html
if [[ "$TAG" == "0.0.7" ]]; then
  contains verification/news.html "CI Masters Announcement" "announcement rendered"
  contains verification/notifications.html "CI Masters Announcement" "latest news notification"
  contains verification/notifications.html "CI Masters" "latest tournament notification"
else
  contains verification/notifications.html "Release News" "latest news notification"
fi

# Backup and restore in a fresh disposable volume, never a user's production DB.
dc stop app
dc run --rm backup
test -s backup/app.sql
dc down -v
dc up -d db
dc run --rm restore
start_app "$TAG"
check "$(sql "SELECT title FROM tournaments WHERE id=1")" "Legacy Cup" "tournament restored"
check "$(sql "SELECT count(*) FROM news WHERE title='Release News'")" 1 "news restored"
check "$(sql "SELECT count(*) FROM flyway_schema_history WHERE success AND version IN ('1','2','3','4')")" "$expected" "migration history restored"
if [[ "$TAG" == "0.0.7" ]]; then
  check "$(sql "SELECT winner FROM bracket_matches WHERE tournament_id=1 AND round_no=2 AND match_no=1")" Gamma "final winner restored"
fi
curl -fsS "$BASE/tournaments/1" >verification/restored-tournament.html
grep -q 'Legacy Cup' verification/restored-tournament.html
curl -fsS "$BASE/news" >verification/restored-news.html
grep -q 'Release News' verification/restored-news.html
dc down -v

# Clean install on a separate empty volume.
docker compose -p "$FRESH" up -d db
docker compose -p "$FRESH" up -d --no-deps --pull never app
ready "$TAG"
check "$(docker compose -p "$FRESH" exec -T db psql -At -U app -d app -c 'SELECT count(*) FROM tournaments')" 0 "fresh empty database"
check "$(docker compose -p "$FRESH" exec -T db psql -At -U app -d app -c "SELECT count(*) FROM flyway_schema_history WHERE success AND version IN ('1','2','3','4')")" "$expected" "fresh install migrations"
echo "PASS: build verification completed for $TAG" | tee verification/RESULT.txt