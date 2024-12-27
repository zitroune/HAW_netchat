# Netchat

Dieses Projekt ermöglicht das Starten eines Chat-Programms entweder direkt oder in einer Docker-Testumgebung.

---

## Installation und Ausführung

### 1. Repository klonen
Klonen Sie das Repository mit folgendem Befehl:

```bash
git clone <repository-url>
```

### 2. In das Verzeichnis navigieren
Wechseln Sie in das geklonte Verzeichnis:

```bash
cd <repository-name>
```

### 3. Programm starten
Starten Sie das Programm mit folgendem Befehl:

```bash
./start-netchat.sh
```

---

## Docker-Testumgebung

### Voraussetzungen

- [Docker](https://www.docker.com/) und [Docker Compose](https://docs.docker.com/compose/) müssen installiert sein.
- Der Docker Daemon muss laufen, um die Docker-Testumgebung zu verwenden.
### Start der Docker-Testumgebung
Um eine Docker-Testumgebung zu verwenden, führen Sie das folgende Skript aus:

```bash
./start-docker-environment.sh
```

**Hinweise:**
- Das Skript führt `docker-compose build` aus und startet standardmäßig 5 Container im `10.8.0.0/24`-Netzwerk.
- Sie können die Anzahl der gewünschten Container beim Ausführen des Skripts übergeben. Beispiel für 10 Container:

```bash
./start-docker-environment.sh 10
```

### Start ohne erneuten Build
Wenn die Docker-Testumgebung bereits zuvor gestartet wurde, können Sie die Umgebung ohne erneuten Build starten:

```bash
./start-docker-environment-without-build.sh
```

**Hinweise:**
- Dieses Skript überspringt den `docker-compose build`-Schritt und startet nur die Container.
- Standardmäßig werden 5 Container gestartet, aber auch hier können Sie optional eine andere Anzahl angeben:

```bash
./start-docker-environment-without-build.sh 10
```
### Start mit Terminal Fenstern
```bash
./start-docker-environment-with-terminal-windows.sh
```
Startet die Docker-Testumgebung mit 5 Containern und für jeden Container wird ein Terminal Fenster aufgemacht, welches  
sich mit dem Programm automatisch verbindet.

**Hinweise:**
- Stelle sicher, dass auf Windows `Bash` installiert ist.
- Dieses Skript überspringt den `docker-compose build`-Schritt und startet nur die Container.
- Die Container Zahl ist anpassbar.

---

## Netchat in einem Docker-Container benutzen
Um das Programm innerhalb eines bestimmten Docker-Containers zu benutzen, verwenden Sie:

```bash
docker attach netchat-chat-node-<node_number>
```

Ersetzen Sie `<node_number>` durch die entsprechende Nummer des Containers, z. B.:

```bash
docker attach netchat-chat-node-1
```

---

## Hinweise
- Beenden Sie einen Docker-Container, indem Sie `Ctrl+p` + `Ctrl+q` verwenden oder den Container explizit stoppen.
- Nutzen Sie `docker ps`, um eine Liste der laufenden Container anzuzeigen.

```bash
docker ps
```