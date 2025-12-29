# 🔧 IoT Sensor Backend

Spring Boot backend service for the IoT Sensor Home Monitoring System. Handles sensor data processing, real-time streaming, alert generation, and data persistence.

## 🏗️ Architecture Overview

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│  Sensor         │    │  Kafka          │    │  Database       │
│  Simulator      │───▶│  Message        │───▶│  PostgreSQL     │
│  Service        │    │  Broker         │    │  Storage        │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │       