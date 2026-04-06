#!/bin/bash

# Career Command Center - Quick Start Script

set -e

echo "======================================"
echo "Career Command Center - Setup & Start"
echo "======================================"
echo ""

# Check prerequisites
echo "Checking prerequisites..."

if ! command -v java &> /dev/null; then
    echo "❌ Java not found. Please install Java 17+"
    exit 1
fi

if ! command -v npm &> /dev/null; then
    echo "❌ Node.js/npm not found. Please install Node.js 16+"
    exit 1
fi

if ! command -v psql &> /dev/null; then
    echo "⚠️  PostgreSQL client not found. Make sure PostgreSQL is running:"
    echo "   - Via Docker: docker run --name career-db -e POSTGRES_DB=career_db -e POSTGRES_USER=career_user -e POSTGRES_PASSWORD=career_pass -p 5432:5432 -d postgres:15"
    echo "   - Or install PostgreSQL locally"
fi

echo "✅ Prerequisites check complete"
echo ""

# Create necessary directories
mkdir -p logs

# Start backend if not already running
echo "Starting Spring Boot Backend..."
cd "$(dirname "$0")"

# Check if backend is already running
if lsof -Pi :8080 -sTCP:LISTEN -t &> /dev/null ; then
    echo "⚠️  Backend already running on port 8080"
else
    echo "Building and starting backend..."
    ./mvnw clean package -q -DskipTests 2>/dev/null || ./mvnw clean package -DskipTests
    ./mvnw spring-boot:run > logs/backend.log 2>&1 &
    BACKEND_PID=$!
    echo "✅ Backend started (PID: $BACKEND_PID)"
    echo "   Logs: tail -f logs/backend.log"
    
    # Wait for backend to be ready
    echo "Waiting for backend to start..."
    for i in {1..30}; do
        if curl -s http://localhost:8080/api/v1/health &> /dev/null; then
            echo "✅ Backend ready!"
            break
        fi
        sleep 1
    done
fi

echo ""

# Start frontend
echo "Starting React Frontend..."
cd frontend

if ! [ -d node_modules ]; then
    echo "Installing dependencies..."
    npm install
fi

npm run dev > ../logs/frontend.log 2>&1 &
FRONTEND_PID=$!
echo "✅ Frontend started (PID: $FRONTEND_PID)"
echo "   Logs: tail -f logs/frontend.log"

echo ""
echo "======================================"
echo "🚀 Career Command Center Started!"
echo "======================================"
echo ""
echo "Frontend:  http://localhost:3000"
echo "Backend:   http://localhost:8080"
echo ""
echo "API Docs:  http://localhost:8080/swagger-ui.html"
echo ""
echo "Logs:"
echo "  Backend:  tail -f logs/backend.log"
echo "  Frontend: tail -f logs/frontend.log"
echo ""
echo "To stop both services:"
echo "  kill $BACKEND_PID $FRONTEND_PID"
echo ""
echo "======================================"
