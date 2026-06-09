#!/usr/bin/env bash
set -e

CONTAINER_NAME="affiliate-demo-postgres"
BACKEND_PID=""
FRONTEND_PID=""

cleanup() {
  echo "Shutting down..."
  [ -n "$FRONTEND_PID" ] && kill "$FRONTEND_PID" 2>/dev/null || true
  [ -n "$BACKEND_PID" ] && kill "$BACKEND_PID" 2>/dev/null || true
  docker rm -f "$CONTAINER_NAME" 2>/dev/null || true
  exit 0
}
trap cleanup EXIT INT TERM

# 1. Remove existing container
docker rm -f "$CONTAINER_NAME" 2>/dev/null || true

# 2. Start PostgreSQL
echo "Starting PostgreSQL..."
docker run -d --name "$CONTAINER_NAME" \
  -e POSTGRES_DB=affiliate_demo \
  -e POSTGRES_USER=demo \
  -e POSTGRES_PASSWORD=demo \
  -p 5432:5432 \
  postgres:16

# 3. Wait for PostgreSQL
echo "Waiting for PostgreSQL..."
until docker exec "$CONTAINER_NAME" pg_isready -U demo -d affiliate_demo > /dev/null 2>&1; do
  sleep 1
done
echo "PostgreSQL ready."

# 4. Start backend
echo "Starting backend..."
cd "$(dirname "$0")/backend"
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev &
BACKEND_PID=$!
cd ..

# 5. Wait for backend
echo "Waiting for backend..."
until curl -s http://localhost:8080/api/auth/me > /dev/null 2>&1; do
  sleep 2
done
echo "Backend ready."

# 6. Start frontend
echo "Starting frontend..."
cd "$(dirname "$0")/frontend"
npm install
npm run dev &
FRONTEND_PID=$!
cd ..

echo ""
echo "========================================="
echo " Affiliate Demo Running"
echo "========================================="
echo " Frontend: http://localhost:5173"
echo " Backend:  http://localhost:8080"
echo " Login:    admin@demo.com / password123"
echo "========================================="
echo ""

wait
