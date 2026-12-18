#!/bin/sh
# Compilation initiale puis boucle de surveillance des sources.
# Polling (et pas inotify) car les bind mounts Windows ne propagent
# pas les événements filesystem dans le conteneur.
set -e

mvn -B -q compile
touch /tmp/build-marker

# Recompile en tâche de fond quand un .java ou le pom change.
# spring-boot-devtools détecte le changement de target/classes et
# redémarre l'application en quelques secondes.
(
  while true; do
    sleep 2
    if [ -n "$(find /app/src /app/pom.xml -newer /tmp/build-marker -print -quit 2>/dev/null)" ]; then
      touch /tmp/build-marker
      mvn -B -q compile || echo "COMPILATION ERROR - app non redémarrée, corrige et sauvegarde à nouveau"
    fi
  done
) &

exec mvn -B spring-boot:run
