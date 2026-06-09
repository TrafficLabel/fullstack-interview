#!/usr/bin/env bash
echo "Stopping affiliate demo..."
pkill -f "spring-boot:run" 2>/dev/null || true
pkill -f "vite" 2>/dev/null || true
docker rm -f affiliate-demo-postgres 2>/dev/null || true
echo "Done."
