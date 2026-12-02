#!/usr/bin/env bash
# Compila el proyecto y ejecuta las pruebas propias (sin JUnit ni otros frameworks).
set -euo pipefail
cd "$(dirname "$0")/.."

rm -rf out-test
mkdir out-test
javac --release 17 -encoding UTF-8 -d out-test $(find src test -name '*.java')

java --enable-native-access=ALL-UNNAMED -cp "out-test:lib/*" co.edu.iudigital.tienda.PruebasDescuento
