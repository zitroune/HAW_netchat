#!/bin/bash

NUM_CONTAINERS=${1:-5} # Standard: 5 Container

docker-compose build || { echo "Build failed"; exit 1; }

echo "Starting $NUM_CONTAINERS containers..."
docker-compose up --scale chat-node=$NUM_CONTAINERS -d || { echo "Failed to start containers"; exit 1; }

echo "All $NUM_CONTAINERS containers are up and running!"
