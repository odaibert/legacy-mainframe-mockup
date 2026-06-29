#!/usr/bin/env bash
# Stop and remove the GreenMail mailhub satellite container.
docker rm -f legacy-mailhub >/dev/null 2>&1 && echo "stopped legacy-mailhub" || echo "legacy-mailhub not running"
