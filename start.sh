#!/bin/bash

# Get the directory of this script
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# Function to kill all background processes on Ctrl+C or error
cleanup() {
  echo -e "\nStopping all services..."
  pkill -P $$   # Kill all child processes of this script
  exit 0
}

# Trap Ctrl+C and other termination signals
trap cleanup SIGINT SIGTERM

# Clean up any processes that may be running from previous session
echo "Killing any lingering services on port 8081..."
lsof -ti:8081 | xargs kill -9 2>/dev/null

echo "Killing frontend (port 3000+) if needed..."
lsof -ti:3000 | xargs kill -9 2>/dev/null

# frontend (runs in background)
echo "Starting frontend..."
(cd "$SCRIPT_DIR/frontend/src/app" && yarn run dev &)

# auth-service (runs in background)
echo "Starting auth-service..."
(cd "$SCRIPT_DIR/auth-service" && node index.js &)

# task-service (start FIRST, blocking until ready)
echo "Starting task-service..."
(cd "$SCRIPT_DIR/task-service" && mvn spring-boot:run)&

# Wait for server to be ready (port 8080 open)
echo "Waiting for server to be ready..."
while ! nc -z localhost 8080; do
  sleep 0.5
done
echo "server is up."

# Wait for all background processes
wait


# & runs each component in the background.
# wait makes the script wait until all background processes finish (which is probably never if they're servers).
# Making it executable:
# chmod +x start.sh
# Run with:
# ./start.sh