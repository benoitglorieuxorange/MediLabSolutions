#!/usr/bin/env bash
# Lance tous les back-ends puis la gateway avec ./mvnw spring-boot:run
# Usage : ./start-all.sh        (Ctrl+C pour tout arrêter)
# Les logs sont écrits dans ./logs/<module>.log
# Un module situé ailleurs peut être indiqué via une variable d'environnement,
# ex : BACK_CASE_DIR=/mnt/c/PROJETS/OpenClassRooms/MediLabSolution/back-case ./start-all.sh

set -u

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LOG_DIR="$ROOT/logs"
mkdir -p "$LOG_DIR"

# Ordre de démarrage : back-ends d'abord, gateway en dernier
MODULES=(back-user back-note back-case gateway)
# Délai (s) entre chaque démarrage pour laisser le module précédent s'initialiser
DELAY="${START_DELAY:-10}"

PIDS=()

resolve_dir() {
  local module="$1"
  local var="$(echo "$module" | tr '[:lower:]-' '[:upper:]_')_DIR"
  echo "${!var:-$ROOT/$module}"
}

stop_all() {
  echo
  echo ">>> Arrêt de tous les services..."
  for pid in "${PIDS[@]}"; do
    # Tue tout le groupe de processus (mvnw + JVM Spring Boot)
    kill -TERM -- "-$pid" 2>/dev/null || kill -TERM "$pid" 2>/dev/null
  done
  wait 2>/dev/null
  echo ">>> Terminé."
  exit 0
}
trap stop_all INT TERM

for module in "${MODULES[@]}"; do
  dir="$(resolve_dir "$module")"

  if [[ ! -d "$dir" ]]; then
    echo "[SKIP] $module : dossier introuvable ($dir)"
    continue
  fi
  if [[ ! -f "$dir/mvnw" ]]; then
    echo "[SKIP] $module : mvnw introuvable dans $dir"
    continue
  fi
  [[ -x "$dir/mvnw" ]] || chmod +x "$dir/mvnw"

  echo "[START] $module  (logs : $LOG_DIR/$module.log)"
  # setsid : nouveau groupe de processus pour pouvoir tout arrêter proprement
  (cd "$dir" && exec setsid ./mvnw spring-boot:run) >"$LOG_DIR/$module.log" 2>&1 &
  PIDS+=("$!")

  sleep "$DELAY"
done

if [[ ${#PIDS[@]} -eq 0 ]]; then
  echo "Aucun service démarré."
  exit 1
fi

echo
echo ">>> ${#PIDS[@]} service(s) lancé(s). Ctrl+C pour tout arrêter."
echo ">>> Suivre les logs : tail -f $LOG_DIR/<module>.log"
wait
