#!/bin/bash

# Stop all services
echo "Stopping Career Command Center services..."

# Kill any process on port 8080 (backend)
if lsof -Pi :8080 -sTCP:LISTEN -t &> /dev/null; then
    echo "Stopping backend on port 8080..."
    lsof -ti :8080 | xargs kill -9 || true
fi

# Kill any process on port 3000 (frontend)
if lsof -Pi :3000 -sTCP:LISTEN -t &> /dev/null; then
    echo "Stopping frontend on port 3000..."
    lsof -ti :3000 | xargs kill -9 || true
fi

echo "✅ All services stopped"
