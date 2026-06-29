#!/usr/bin/env bash
#
# Source this file to use the native Java 8 (Zulu, arm64) installed for this
# project and to put the Docker CLI on PATH:
#
#   source ./set-env.sh
#
JH="$(echo "$HOME"/tools/zulu8*-macosx_aarch64/Contents/Home 2>/dev/null)"
if [ -d "$JH" ]; then
  export JAVA_HOME="$JH"
fi
export PATH="$JAVA_HOME/bin:/Applications/Docker.app/Contents/Resources/bin:$PATH"

echo "JAVA_HOME=$JAVA_HOME"
java -version
