#!/bin/sh
# Builds and launches Urbanis on Linux and macOS.
#
# Usage: sh run.sh [map]
#   map: path of a .tmx map, relative to the assets folder (for example maps/my_map.tmx).
#        Without it, the game opens its default map.

# Gradle must run from the project folder, wherever the script is called from.
cd "$(dirname "$0")" || exit 1

if [ -z "$JAVA_HOME" ] && ! command -v java > /dev/null 2>&1; then
    echo "Java was not found. Install a JDK 21 (for example from https://adoptium.net) and try again." >&2
    exit 1
fi

# "sh" is used because the executable bit of gradlew can be lost when the project is downloaded as a zip.
if [ $# -eq 0 ]; then
    echo "The first launch can take a few minutes: Gradle downloads what the game needs."
    exec sh ./gradlew lwjgl3:run
fi

# The game reads maps from the assets folder, so "assets/maps/x.tmx" is accepted as "maps/x.tmx".
map="${1#assets/}"
if [ ! -f "assets/$map" ]; then
    echo "Map not found: assets/$map" >&2
    echo "Available maps:" >&2
    ls assets/maps/*.tmx >&2
    exit 1
fi

echo "The first launch can take a few minutes: Gradle downloads what the game needs."
# The inner quotes keep a map name with spaces in one piece: Gradle splits --args on spaces.
exec sh ./gradlew lwjgl3:run --args="'$map'"
