#!/usr/bin/env bash
# Compila o plugin NextGISOverpass e gera dist/NextGISOverpass.jar
# Requisitos: JDK 11 ou mais novo (javac e jar) e curl.
# Uso: ./build.sh            (versão padrão)
#      VERSION=1.0.1 ./build.sh
set -euo pipefail
cd "$(dirname "$0")"

VERSION="${VERSION:-1.1.3}"
JOSM_JAR="lib/josm-tested.jar"

mkdir -p lib
if [ ! -f "$JOSM_JAR" ]; then
    echo ">> Baixando o JOSM (só para compilar)..."
    curl -fL -o "$JOSM_JAR" https://josm.openstreetmap.de/josm-tested.jar
fi

rm -rf build dist
mkdir -p build/classes dist

echo ">> Compilando..."
javac --release 11 -encoding UTF-8 -nowarn \
    -cp "$JOSM_JAR" \
    -d build/classes \
    $(find src -name '*.java')

cp -r images build/classes/
cp LICENSE build/classes/

cat > build/MANIFEST.MF <<EOF
Manifest-Version: 1.0
Plugin-Class: org.mapaslivre.josm.nextgisoverpass.NextGISOverpassPlugin
Plugin-Version: ${VERSION}
Plugin-Mainversion: 19000
Plugin-Description: Consultas Overpass no servidor da NextGIS (overpass.nextgis.com) com a sua chave de API
Plugin-Icon: images/nextgisoverpass.png
Plugin-Link: https://github.com/mapaslivre/NextGISOverpass
Plugin-Canloadatruntime: true
Plugin-Date: $(date -u +%Y-%m-%dT%H:%M:%SZ)
Author: Raphael de Assis (raphaelmirc) <raphael@umbraosm.com.br>
EOF

jar cfm dist/NextGISOverpass.jar build/MANIFEST.MF -C build/classes .
echo ">> Pronto: dist/NextGISOverpass.jar (versão ${VERSION})"
