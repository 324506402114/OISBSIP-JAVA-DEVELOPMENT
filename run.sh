#!/bin/bash
# Runs the app. reservation.db is created in the current directory on first run.
set -e
java -cp "out:lib/sqlite-jdbc.jar:lib/slf4j-api.jar" com.reservation.Main
