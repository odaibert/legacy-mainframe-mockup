#!/usr/bin/env bash
# Stop and remove the Db2 satellite container.
docker rm -f legacy-db2 >/dev/null 2>&1 && echo "stopped legacy-db2" || echo "legacy-db2 not running"
# To also wipe the database volume:
#   docker volume rm legacy-db2-data
