#!/usr/bin/env bash
#
# DB2 satellite — IBM Db2 Community Edition container.
# Represents "Db2 on z/OS". The image is x86_64 only, so on Apple Silicon it
# runs under emulation (--platform linux/amd64). First boot takes several minutes.
#
set -euo pipefail

NAME=legacy-db2
IMAGE=icr.io/db2_community/db2:11.5.9.0

docker rm -f "$NAME" >/dev/null 2>&1 || true

docker run -d --name "$NAME" \
  --platform linux/amd64 \
  --privileged \
  -p 50000:50000 \
  -e LICENSE=accept \
  -e DB2INSTANCE=db2inst1 \
  -e DB2INST1_PASSWORD=db2password \
  -e DBNAME=TESTDB \
  -e PERSISTENT_HOME=true \
  -v legacy-db2-data:/database \
  "$IMAGE"

echo "legacy-db2 starting. Database: TESTDB  User: db2inst1  Port: 50000"
echo "Wait until ready:"
echo "  docker logs -f legacy-db2 | grep -m1 'Setup has completed'"
echo
echo "The ACCOUNTS table is auto-created by the app on startup."
echo "To pre-load it manually instead, after Db2 is ready run:"
echo "  docker cp \"\$(dirname "\$0")/init.sql\" legacy-db2:/tmp/init.sql"
echo "  docker exec legacy-db2 su - db2inst1 -c 'db2 connect to TESTDB && db2 -tvf /tmp/init.sql'"
