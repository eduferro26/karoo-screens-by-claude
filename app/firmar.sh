#!/usr/bin/env bash
# Firma la APK con la clave nueva, que no está en el repositorio. firma-traspaso demuestra al Karoo que
# sustituye a la antigua (sideload.keystore), así se instala encima sin perder los ajustes.
# Uso: FIRMA_ALMACEN=ruta FIRMA_CLAVE=clave bash app/firmar.sh entrada.apk salida.apk
set -euo pipefail
: "${FIRMA_ALMACEN:?}" "${FIRMA_CLAVE:?Falta la clave de la firma}"
app="$(dirname "$0")"
apksigner="${APKSIGNER:-$ANDROID_HOME/build-tools/36.0.0/apksigner}"
huella=df9d731add6d9729d9949416eeef18d911af52f18df4f225be073233ef47663d
export FIRMA_CLAVE FIRMA_ANTIGUA
FIRMA_ANTIGUA="$(sed -n 's/.*storePassword = "\(.*\)".*/\1/p' "$app/build.gradle.kts")"

# 28: el Karoo lleva Android 12 y, sin esto, el cambio solo valdría desde Android 13.
"$apksigner" sign \
    --ks "$app/sideload.keystore" --ks-key-alias sideload --ks-pass env:FIRMA_ANTIGUA \
    --next-signer --ks "$FIRMA_ALMACEN" --ks-key-alias karoo --ks-pass env:FIRMA_CLAVE \
    --lineage "$app/firma-traspaso" --rotation-min-sdk-version 28 \
    --out "$2" "$1"

# Si la firma no es la esperada, no se publica.
"$apksigner" verify --print-certs --min-sdk-version 28 "$2" | grep "$huella" > /dev/null
