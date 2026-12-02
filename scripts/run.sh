#!/usr/bin/env bash
# Compila y ejecuta la aplicación usando solo el JDK.
#
# Uso:
#   ./scripts/run.sh
#   ./scripts/run.sh "jdbc:sqlite:/carpeta/inexistente/x.db"   # probar error de conexión
#   SIN_DRIVER=1 ./scripts/run.sh                              # probar ClassNotFoundException
set -euo pipefail
cd "$(dirname "$0")/.."

rm -rf out
mkdir out
javac --release 17 -encoding UTF-8 -d out $(find src -name '*.java')

if [ "${SIN_DRIVER:-}" = "1" ]; then CP="out"; else CP="out:lib/*"; fi

java --enable-native-access=ALL-UNNAMED -cp "$CP" co.edu.iudigital.tienda.Main "$@"
