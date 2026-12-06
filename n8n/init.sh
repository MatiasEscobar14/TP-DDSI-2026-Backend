#!/bin/sh
# Entrypoint del contenedor n8n.
# La primera vez que arranca (volumen vacio) importa los workflows versionados
# en /workflows y los publica. En arranques siguientes no toca nada, para no
# pisar cambios hechos desde la UI del servidor.
set -e

MARKER=/home/node/.n8n/.workflows-importados

if [ ! -f "$MARKER" ]; then
  echo "[n8n-init] Primer arranque: importando workflows desde /workflows"
  n8n import:workflow --separate --input=/workflows

  for f in /workflows/*.json; do
    id=$(node -e "console.log(require(process.argv[1]).id)" "$f")
    echo "[n8n-init] Publicando workflow $id"
    n8n publish:workflow --id="$id" || echo "[n8n-init] No se pudo publicar $id (publicarlo desde la UI)"
  done

  touch "$MARKER"
fi

exec tini -- /docker-entrypoint.sh "$@"
