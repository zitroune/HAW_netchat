#!/bin/bash

# Anzahl der Container
num_containers=${1:-5}  # Standardmäßig 5 Container, falls keine Zahl angegeben wird

# Container-Präfix
container_prefix="netchat-chat-node"

# Betriebssystem erkennen
os_type=$(uname -s)

# Liste der Prozess-IDs (PIDs) der geöffneten Terminals
pids=()

# Funktion: Terminal für macOS (iTerm2 oder Terminal)
open_terminal_mac() {
  local container_name=$1

  if command -v osascript &>/dev/null; then
    # iTerm2 verwenden, wenn verfügbar
    osascript <<EOF &
tell application "iTerm2"
    create window with default profile
    tell current session of current window
        write text "docker attach $container_name"
    end tell
end tell
EOF
  else
    # Standard-Terminal verwenden
    osascript <<EOF &
tell application "Terminal"
    do script "docker attach $container_name"
end tell
EOF
  fi

  # Speichere die PID des zuletzt gestarteten Prozesses
  pids+=($!)
}

# Funktion: Terminal für Windows (Bash)
open_terminal_windows() {
  local container_name=$1
  start bash -c "docker attach $container_name" &
  pids+=($!)
}

echo "Starting $num_containers containers..."
docker-compose up --scale chat-node=$num_containers -d || { echo "Failed to start containers"; exit 1; }

echo "All $num_containers containers are up and running!"

# Container attach in Terminals öffnen
for ((i = 1; i <= num_containers; i++)); do
  container_name="${container_prefix}-${i}"
  echo "Öffne Terminal für Container: $container_name"

  if [[ "$os_type" == "Darwin" ]]; then
    open_terminal_mac "$container_name"
  elif [[ "$os_type" == "Linux" && "$OSTYPE" == "msys"* ]]; then
    open_terminal_windows "$container_name"
  else
    echo "Fehler: Automatische Terminalöffnung wird auf diesem System nicht unterstützt."
    exit 1
  fi
done

# Warten auf Benutzereingabe
echo "Drücke Enter, um alle Container-Terminals zu schließen..."
read -r

# Schließen der geöffneten Terminal-Fenster
if [[ "$os_type" == "Darwin" ]]; then
  echo "Schließe macOS-Terminals..."
  for pid in "${pids[@]}"; do
    kill "$pid" 2>/dev/null
  done
elif [[ "$os_type" == "Linux" && "$OSTYPE" == "msys"* ]]; then
  echo "Schließe Windows-Bash-Terminals..."
  for pid in "${pids[@]}"; do
    taskkill //PID "$pid" //F 2>/dev/null
  done
else
  echo "Schließen von Terminals auf diesem Betriebssystem wird nicht unterstützt."
fi

echo "Alle Container-Terminals wurden geschlossen."