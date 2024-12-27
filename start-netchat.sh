#!/bin/bash
echo "Building netchat jar ..."
./gradlew build
echo "Building done"
echo "Starting netchat..."
java -jar build/libs/netchat-1.0-SNAPSHOT-all.jar
