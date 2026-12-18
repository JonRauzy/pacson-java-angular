#!/bin/sh
# Initial compilation, followed by a loop to monitor the sources.
# Polling (rather than inotify) because Windows bind mounts do not propagate filesystem events into the container.
set -e

mvn -B -q compile
touch /tmp/build-marker

# Recompiles in the background when a .java file or the POM changes.
# spring-boot-devtools detects changes to the target or classes and
# restarts the application in a few seconds.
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
