#!/usr/bin/env bash
#
# Mail satellite — GreenMail standalone, acting as the "PSPC mailhub".
# SMTP on 3025, POP3 on 3110, IMAP on 3143, web UI/API on 8080.
#
set -euo pipefail

NAME=legacy-mailhub

docker rm -f "$NAME" >/dev/null 2>&1 || true

docker run -d --name "$NAME" \
  -p 3025:3025 -p 3110:3110 -p 3143:3143 -p 8080:8080 \
  -e GREENMAIL_OPTS='-Dgreenmail.setup.test.all -Dgreenmail.hostname=0.0.0.0 -Dgreenmail.auth.disabled -Dgreenmail.verbose' \
  greenmail/standalone:2.1.0

echo "legacy-mailhub up:  SMTP localhost:3025   web/API http://localhost:8080"
echo "List received mail: curl -s http://localhost:8080/api/messages | jq ."
