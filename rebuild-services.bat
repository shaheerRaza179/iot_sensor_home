@echo off
echo 🔥 Rebuilding services with away mode implementation...

echo.
echo 📦 Building sensor-readings-service...
docker-compose build sensor-readings-service

echo.
echo 📦 Building sensor-alerts-service...
docker-compose build sensor-alerts-service

echo.
echo 🔄 Recreating databases to apply schema changes...
docker-compose down postgres-readings postgres-alerts
docker volume rm microservices_postgres-readings-data microservices_postgres-alerts-data 2>nul

echo.
echo 🚀 Starting all services...
docker-compose up -d

echo.
echo ✅ Done! Services are being rebuilt and started.
echo.
echo 📋 Check status with:
echo docker-compose ps
echo.
echo 📋 Check logs with:
echo docker-compose logs -f sensor-readings-service
echo docker-compose logs -f sensor-alerts-service