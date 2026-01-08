# IoT Sensor Monitoring System

A comprehensive real-time IoT sensor monitoring system built with microservices architecture, featuring anomaly detection, real-time alerts, and a modern React dashboard.

## 🏗️ System Architecture

### Microservices Overview

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│   Frontend      │    │   API Gateway    │    │  Sensor Sim.    │
│   (React)       │◄──►│   (Port 8080)    │    │  (Data Gen.)    │
│   Port 3000     │    │                  │    │                 │
└─────────────────┘    └──────────────────┘    └─────────────────┘
                                │                        │
                                ▼                        ▼
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│ Sensor Readings │    │ Sensor Alerts    │    │     Kafka       │
│   Service       │◄──►│    Service       │◄──►│   (Message      │
│   Port 8081     │    │   Port 8082      │    │    Broker)      │
└─────────────────┘    └──────────────────┘    └─────────────────┘
         │                       │                        │
         ▼                       ▼                        ▼
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│  PostgreSQL     │    │   PostgreSQL     │    │   DLQ Service   │
│  (Readings DB)  │    │   (Alerts DB)    │    │   Port 8083     │
│   Port 5432     │    │   Port 5433      │    │                 │
└─────────────────┘    └──────────────────┘    └─────────────────┘
```

## 🚀 Quick Start

### Prerequisites
- Docker & Docker Compose
- Git

### One-Command Setup
```bash
git clone <your-repo-url>
cd microservices
docker-compose up -d
```

**That's it!** The system will automatically:
- Build all services
- Install dependencies
- Set up databases
- Configure Kafka
- Start all containers

### Access Points
- **Frontend Dashboard**: http://localhost:3000
- **API Gateway**: http://localhost:8080
- **Health Check**: http://localhost:8080/health

## 📊 Services Details

### 1. Sensor Simulator
- **Purpose**: Generates realistic IoT sensor data
- **Data Types**: Temperature, Humidity, Gas, Smoke, Motion, Power
- **Frequency**: Every 2 seconds
- **Anomaly Rate**: 30% (configurable)
- **Rooms**: Living Room, Kitchen, Bedroom 1, Bedroom 2, Bathroom

### 2. Sensor Readings Service (Port 8081)
- **Purpose**: Processes and stores sensor data
- **Database**: PostgreSQL (Port 5432)
- **Features**: 
  - Real-time data ingestion from Kafka
  - Data validation and storage
  - RESTful API for data retrieval
  - SSE streaming for real-time updates

### 3. Sensor Alerts Service (Port 8082)
- **Purpose**: Anomaly detection and alert generation
- **Database**: PostgreSQL (Port 5433)
- **Features**:
  - Kafka Streams processing
  - Real-time anomaly detection
  - Alert severity classification
  - SSE streaming for real-time alerts

### 4. API Gateway (Port 8080)
- **Purpose**: Single entry point for frontend
- **Features**:
  - Request routing
  - CORS configuration
  - SSE proxy with proper headers
  - Health monitoring

### 5. Frontend (Port 3000)
- **Technology**: React + TypeScript + Vite
- **UI Library**: Shadcn/ui + Tailwind CSS
- **Features**:
  - Real-time sensor data dashboard
  - Live alerts panel
  - Room-wise sensor monitoring
  - Responsive design

### 6. DLQ Service (Port 8083)
- **Purpose**: Dead Letter Queue for failed messages
- **Database**: PostgreSQL (Port 5434)
- **Features**: Error handling and message recovery

## 🔧 Configuration

### Anomaly Detection Thresholds
```yaml
# Located in: backend/sensor-alerts-service/src/main/resources/application.yml
anomaly:
  thresholds:
    temperature-high: 25.0°C    # Critical alert
    temperature-warning: 22.0°C # Warning alert
    humidity-high: 60.0%        # Critical alert
    humidity-warning: 50.0%     # Warning alert
    gas-critical: 200.0 ppm     # Critical alert
    gas-warning: 100.0 ppm      # Warning alert
    power-critical: 1000.0W     # Critical alert
    power-warning: 800.0W       # Warning alert
```

### Database Ports
- **Sensor Readings**: localhost:5432
- **Sensor Alerts**: localhost:5433
- **DLQ Messages**: localhost:5434

### Kafka Configuration
- **Bootstrap Server**: localhost:9092
- **Topics**:
  - `iot-sensor-readings`: Raw sensor data
  - `iot-sensor-alerts`: Generated alerts
  - `iot-sensor-dlq`: Failed messages

## 📈 Data Flow

1. **Data Generation**: Sensor Simulator → Kafka (`iot-sensor-readings`)
2. **Data Processing**: Kafka → Sensor Readings Service → PostgreSQL
3. **Anomaly Detection**: Kafka Streams → Sensor Alerts Service → PostgreSQL
4. **Alert Distribution**: Alerts Service → Kafka (`iot-sensor-alerts`)
5. **Real-time Updates**: Services → API Gateway → Frontend (SSE)

## 🔍 Monitoring & Debugging

### Check System Status
```bash
# All containers status
docker-compose ps

# Service logs
docker-compose logs -f sensor-alerts-service
docker-compose logs -f sensor-readings-service
docker-compose logs -f api-gateway

# Database queries
docker exec -it postgres-readings psql -U iot_user -d sensor_readings -c "SELECT COUNT(*) FROM sensor_readings;"
docker exec -it postgres-alerts psql -U iot_user -d sensor_alerts -c "SELECT COUNT(*) FROM sensor_alerts;"
```

### API Testing
```bash
# Latest sensor readings
curl http://localhost:8080/api/readings/latest?limit=5

# Latest alerts
curl http://localhost:8080/api/alerts/latest?limit=5

# Real-time alerts stream
curl -N http://localhost:8080/api/alerts/stream
```

### Kafka Monitoring
```bash
# List topics
docker exec kafka kafka-topics --bootstrap-server localhost:29092 --list

# Monitor sensor readings
docker exec kafka kafka-console-consumer --bootstrap-server localhost:29092 --topic iot-sensor-readings --from-beginning --max-messages 5

# Monitor alerts
docker exec kafka kafka-console-consumer --bootstrap-server localhost:29092 --topic iot-sensor-alerts --from-beginning --max-messages 5
```

## 🛠️ Development

### Rebuild Specific Service
```bash
# Rebuild alerts service only
docker-compose stop sensor-alerts-service
docker rm sensor-alerts-service
docker rmi microservices-sensor-alerts-service
docker-compose up --build -d sensor-alerts-service
```

### Clean Rebuild (Full System)
```bash
# Stop and clean everything
docker-compose down
docker container prune -f
docker image prune -a -f
docker volume prune -f

# Rebuild everything
docker-compose up --build -d
```

## 🔒 Security Features

- **Database Isolation**: Separate databases for each service
- **CORS Configuration**: Restricted origins in API Gateway
- **Input Validation**: Data validation in all services
- **Health Checks**: Container health monitoring
- **Error Handling**: DLQ for failed message processing

## 📋 Environment Variables

All services use environment variables for configuration:
- `SPRING_KAFKA_BOOTSTRAP_SERVERS`: Kafka connection
- `SPRING_DATASOURCE_URL`: Database connection
- `SPRING_DATASOURCE_USERNAME/PASSWORD`: Database credentials

## 🚨 Alert Types

- **HIGH_TEMPERATURE**: Temperature exceeds thresholds
- **HIGH_HUMIDITY**: Humidity exceeds thresholds  
- **GAS_LEAKAGE**: Gas levels dangerous
- **SMOKE_DETECTED**: Fire hazard detection
- **MOTION_DETECTED_AWAY_MODE**: Security breach
- **POWER_SPIKE**: Electrical anomaly

## 📊 Performance

- **Data Processing**: ~1000 readings/minute
- **Alert Generation**: Real-time (< 1 second)
- **Database**: Indexed for optimal performance
- **Memory Usage**: Optimized for production
- **Scalability**: Horizontal scaling ready

## 🤝 Contributing

1. Fork the repository
2. Create feature branch
3. Make changes
4. Test with `docker-compose up --build -d`
5. Submit pull request

## 📄 License

This project is licensed under the MIT License.

---

**Built with ❤️ using Spring Boot, React, Kafka, and Docker**