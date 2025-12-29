# 🏠 IoT Sensor Home Monitoring System

A comprehensive real-time IoT sensor monitoring and alerting system built with Spring Boot, React, Kafka, and PostgreSQL. Monitor temperature, humidity, gas levels, smoke detection, and motion sensors across multiple rooms with real-time alerts and beautiful dashboards.

![System Architecture](docs/architecture-diagram.png)

## 🌟 Features

### 🔥 Real-Time Monitoring
- **Live Sensor Data**: Real-time streaming of sensor readings via Server-Sent Events (SSE)
- **Multi-Room Support**: Monitor 5 rooms (Living Room, Kitchen, Bedroom1, Bedroom2, Bathroom)
- **5 Sensor Types**: Temperature, Humidity, Gas, Smoke, Motion detection
- **Instant Alerts**: Real-time notifications for anomalous readings

### 📊 Advanced Dashboard
- **Interactive UI**: Modern React dashboard with Tailwind CSS and shadcn/ui
- **Room Cards**: Visual representation of each room's sensor status
- **Trend Charts**: Historical data visualization with Recharts
- **Alert Panel**: Categorized alerts with severity levels (Critical, Warning, Info)
- **Connection Status**: Real-time connection monitoring

### 🚨 Smart Alerting
- **Intelligent Thresholds**: Automatic anomaly detection
- **Multiple Alert Types**: High temperature, gas leakage, smoke detection, motion (away mode)
- **Severity Classification**: Critical, Warning, and Info levels
- **Real-Time Notifications**: Instant alerts via SSE streams

### 🏗️ Robust Architecture
- **Microservices**: Decoupled backend and frontend services
- **Event-Driven**: Kafka-based message streaming
- **Scalable Database**: PostgreSQL with JPA/Hibernate
- **Containerized**: Full Docker Compose setup
- **Health Monitoring**: Built-in health checks and monitoring

## 🛠️ Technology Stack

### Backend
- **Framework**: Spring Boot 3.2.1
- **Language**: Java 17
- **Database**: PostgreSQL 15.5
- **Message Broker**: Apache Kafka 7.5.0
- **Real-Time**: Server-Sent Events (SSE)
- **Build Tool**: Maven
- **Containerization**: Docker

### Frontend
- **Framework**: React 18 + TypeScript
- **Build Tool**: Vite
- **UI Library**: shadcn/ui + Tailwind CSS
- **Charts**: Recharts
- **State Management**: React Hooks
- **Real-Time**: EventSource (SSE)
- **HTTP Client**: Fetch API

### Infrastructure
- **Orchestration**: Docker Compose
- **Service Discovery**: Docker Networks
- **Load Balancing**: Built-in Docker networking
- **Health Checks**: Container health monitoring
- **Logging**: Structured logging with SLF4J

## 🚀 Quick Start

### Prerequisites
- Docker & Docker Compose
- Git
- 8GB+ RAM recommended

### 1. Clone Repository
```bash
git clone <repository-url>
cd iot-sensor-home
```

### 2. Start All Services
```bash
# Start all services (PostgreSQL, Kafka, Backend, Frontend)
docker-compose up -d

# View logs
docker-compose logs -f
```

### 3. Access Applications
- **Frontend Dashboard**: http://localhost:5173
- **Health Check**: http://localhost:8080/actuator/health

### 4. Verify Setup
1. Open frontend dashboard
2. Check connection status in debug bar
3. Use test buttons to verify data flow
4. Monitor real-time sensor updates

## 📁 Project Structure

```
iot-sensor-home/
├── 📁 backend/                 # Spring Boot Backend
│   ├── 📁 src/main/java/       # Java source code
│   ├── 📁 src/main/resources/  # Configuration files
│   ├── 📄 pom.xml              # Maven dependencies
│   ├── 📄 Dockerfile           # Backend container
│   └── 📄 README.md            # Backend documentation
├── 📁 frontend/                # React Frontend
│   ├── 📁 src/                 # TypeScript/React source
│   ├── 📁 public/              # Static assets
│   ├── 📄 package.json         # NPM dependencies
│   ├── 📄 vite.config.ts       # Vite configuration
│   └── 📄 README.md            # Frontend documentation
├── 📄 docker-compose.yml       # Service orchestration
├── 📄 README.md                # This file
└── 📁 docs/                    # Additional documentation
```

## 🔧 Configuration

### Environment Variables
```bash
# Backend
SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/iot_sensor_db
SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:29092
LOGGING_LEVEL_IOT_SENSOR_HOME=DEBUG

# Frontend
VITE_API_URL=http://localhost:8080
NODE_ENV=development
```

### Port Configuration
- **Frontend**: 5173
- **Backend**: 8080
- **PostgreSQL**: 5433 (external), 5432 (internal)
- **Kafka**: 9092 (external), 29092 (internal)
- **Zookeeper**: 2181

## 📊 Data Flow Architecture

```mermaid
graph TD
    A[Sensor Simulator] --> B[Kafka Producer]
    B --> C[Kafka Topic: iot-sensor-readings]
    C --> D[Kafka Consumer]
    D --> E[Sensor Service]
    E --> F[PostgreSQL Database]
    E --> G[SSE Service]
    G --> H[Frontend Dashboard]
    E --> I[Alert Service]
    I --> J[Kafka Topic: iot-sensor-alerts]
    J --> K[Alert Consumer]
    K --> G
```

## 🧪 Testing

### Manual Testing
1. **Test SSE**: Direct SSE connection test
2. **Test Sensor**: Kafka pipeline test
3. **Test Alert**: High temperature alert test

### API Endpoints
```bash
# Health Check
GET http://localhost:8080/actuator/health

# Test Endpoints
POST http://localhost:8080/test/sse
POST http://localhost:8080/test/sensor
POST http://localhost:8080/test/high-temp

# SSE Streams
GET http://localhost:8080/stream/sensors
GET http://localhost:8080/stream/alerts
```

## 🔍 Monitoring & Debugging

### Backend Logs
```bash
# View all backend logs
docker logs iot-backend -f

# Filter simulator logs
docker logs iot-backend 2>&1 | grep "SIMULATOR"

# Filter SSE logs
docker logs iot-backend 2>&1 | grep "SSE"
```

### Frontend Debugging
- Open browser console (F12)
- Look for SSE connection logs
- Check debug bar for connection status
- Monitor network tab for API calls

### Health Checks
```bash
# Check all container health
docker ps

# Individual service health
curl http://localhost:8080/actuator/health
```

## 🚨 Troubleshooting

### Common Issues

#### 1. Frontend Not Receiving Data
- Check SSE connections in browser console
- Verify backend is sending data: `docker logs iot-backend | grep SSE`
- Test with manual buttons in test panel

#### 2. Backend Connection Issues
- Verify all containers are running: `docker ps`
- Check Kafka connectivity: `docker logs iot-kafka`
- Restart services: `docker-compose restart`

#### 3. Database Issues
- Check PostgreSQL logs: `docker logs iot-postgres`
- Verify database connection in backend logs
- Reset database: `docker-compose down -v && docker-compose up`

#### 4. CORS Issues
- Verify frontend URL in CORS configuration
- Check browser network tab for CORS errors
- Ensure proper headers in API responses

### Performance Optimization
- **Memory**: Increase Docker memory allocation
- **Connections**: Monitor SSE connection count
- **Database**: Add indexes for frequently queried data
- **Kafka**: Adjust partition count for higher throughput

## 🤝 Contributing

1. Fork the repository
2. Create feature branch: `git checkout -b feature/amazing-feature`
3. Commit changes: `git commit -m 'Add amazing feature'`
4. Push to branch: `git push origin feature/amazing-feature`
5. Open Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- Spring Boot team for excellent framework
- React team for powerful frontend library
- Apache Kafka for reliable message streaming
- shadcn/ui for beautiful UI components
- Docker team for containerization platform

## 📞 Support

For support and questions:
- Create an issue in the repository
- Check existing documentation
- Review troubleshooting section

---

**Built with ❤️ for IoT monitoring and home automation**