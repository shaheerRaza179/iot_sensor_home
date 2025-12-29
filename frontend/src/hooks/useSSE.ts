import { useState, useEffect, useCallback, useRef } from 'react';
import type { SensorReading, Alert, RoomName, ConnectionStatus } from '@/types/iot';

// API URL - browser always connects to localhost, not container names
const API_BASE = import.meta.env.VITE_API_URL || 'http://localhost:8080';

interface UseSSEResult {
  sensors: Map<string, SensorReading>;
  alerts: Alert[];
  connectionStatus: ConnectionStatus;
  clearAlerts: () => void;
}

export function useSSE(): UseSSEResult {
  const [sensors, setSensors] = useState<Map<string, SensorReading>>(new Map());
  const [alerts, setAlerts] = useState<Alert[]>([]);
  const [connectionStatus, setConnectionStatus] = useState<ConnectionStatus>({
    backend: 'connecting',
    sensors: 'connecting',
    alerts: 'connecting',
    activeSensorConnections: 0,
    activeAlertConnections: 0,
  });

  const sensorEventSourceRef = useRef<EventSource | null>(null);
  const alertEventSourceRef = useRef<EventSource | null>(null);
  const reconnectTimeoutRef = useRef<NodeJS.Timeout | null>(null);

  const connectToSensorStream = useCallback(() => {
    if (sensorEventSourceRef.current?.readyState === EventSource.OPEN) {
      console.log('Sensor stream already connected');
      return;
    }

    try {
      console.log('Connecting to sensor stream at:', `${API_BASE}/stream/sensors`);
      const sensorEventSource = new EventSource(`${API_BASE}/stream/sensors`);
      sensorEventSourceRef.current = sensorEventSource;

      sensorEventSource.onopen = () => {
        console.log('✅ Sensor SSE connection opened');
        setConnectionStatus(prev => ({
          ...prev,
          sensors: 'connected',
          activeSensorConnections: 1,
        }));
      };

      sensorEventSource.onmessage = (event) => {
        try {
          console.log('📡 Raw sensor event data:', event.data);
          const reading = JSON.parse(event.data);
          
          // Handle connection/heartbeat messages
          if (reading.status === 'connected' || reading.type === 'heartbeat') {
            console.log('📡 Received connection/heartbeat message:', reading);
            return;
          }
          
          console.log('📡 Processing sensor reading:', reading);
          
          const sensorReading: SensorReading = {
            id: reading.id,
            room: reading.room as RoomName,
            type: reading.type,
            value: reading.value,
            status: reading.status || (reading.value > 30 && reading.type === 'temperature' ? 'warning' : 'normal'),
            lastUpdated: parseTimestamp(reading.lastUpdated, 'sensor reading'),
            unit: reading.unit || getUnit(reading.type),
          };

          console.log('📡 Created sensor reading object:', sensorReading);

          setSensors(prev => {
            const newSensors = new Map(prev);
            newSensors.set(sensorReading.id, sensorReading);
            console.log('📡 Updated sensors map, total sensors:', newSensors.size);
            return newSensors;
          });
        } catch (error) {
          console.error('❌ Error parsing sensor data:', error, 'Raw data:', event.data);
        }
      };

      sensorEventSource.onerror = (error) => {
        console.error('❌ Sensor SSE error:', error);
        setConnectionStatus(prev => ({
          ...prev,
          sensors: 'disconnected',
          activeSensorConnections: 0,
        }));
        
        sensorEventSource.close();
        
        // Reconnect after 3 seconds
        if (reconnectTimeoutRef.current) {
          clearTimeout(reconnectTimeoutRef.current);
        }
        reconnectTimeoutRef.current = setTimeout(() => {
          console.log('🔄 Attempting to reconnect sensor stream...');
          connectToSensorStream();
        }, 3000);
      };

    } catch (error) {
      console.error('❌ Failed to connect to sensor stream:', error);
      setConnectionStatus(prev => ({
        ...prev,
        sensors: 'disconnected',
      }));
    }
  }, []);

  const connectToAlertStream = useCallback(() => {
    if (alertEventSourceRef.current?.readyState === EventSource.OPEN) {
      console.log('Alert stream already connected');
      return;
    }

    try {
      console.log('Connecting to alert stream at:', `${API_BASE}/stream/alerts`);
      const alertEventSource = new EventSource(`${API_BASE}/stream/alerts`);
      alertEventSourceRef.current = alertEventSource;

      alertEventSource.onopen = () => {
        console.log('✅ Alert SSE connection opened');
        setConnectionStatus(prev => ({
          ...prev,
          alerts: 'connected',
          activeAlertConnections: 1,
        }));
      };

      alertEventSource.onmessage = (event) => {
        try {
          const alertData = JSON.parse(event.data);
          console.log('🚨 Received alert data:', alertData);
          
          // Handle connection/heartbeat messages
          if (alertData.status === 'connected' || alertData.type === 'heartbeat') {
            console.log('🚨 Received connection/heartbeat message:', alertData);
            return;
          }
          
          console.log('🚨 Processing alert:', alertData);
          
          const alert: Alert = {
            id: alertData.id || `alert-${Date.now()}`,
            type: alertData.alertType || alertData.type,
            message: alertData.description || alertData.message,
            severity: alertData.severity || 'WARNING',
            timestamp: parseTimestamp(alertData.detectedAt || alertData.timestamp, 'alert'),
            room: alertData.room as RoomName,
            sensorId: alertData.sensorId,
            value: alertData.value,
          };

          console.log('🚨 Created alert object:', alert);
          setAlerts(prev => [alert, ...prev.slice(0, 49)]); // Keep last 50 alerts
        } catch (error) {
          console.error('❌ Error parsing alert data:', error);
        }
      };

      alertEventSource.onerror = (error) => {
        console.error('❌ Alert SSE error:', error);
        setConnectionStatus(prev => ({
          ...prev,
          alerts: 'disconnected',
          activeAlertConnections: 0,
        }));
        
        alertEventSource.close();
        
        // Reconnect after 3 seconds
        if (reconnectTimeoutRef.current) {
          clearTimeout(reconnectTimeoutRef.current);
        }
        reconnectTimeoutRef.current = setTimeout(() => {
          console.log('🔄 Attempting to reconnect alert stream...');
          connectToAlertStream();
        }, 3000);
      };

    } catch (error) {
      console.error('❌ Failed to connect to alert stream:', error);
      setConnectionStatus(prev => ({
        ...prev,
        alerts: 'disconnected',
      }));
    }
  }, []);

  useEffect(() => {
    console.log('🔌 Starting SSE connections to:', API_BASE);
    console.log('🔌 Window hostname:', window.location.hostname);
    console.log('🔌 Environment VITE_API_URL:', import.meta.env.VITE_API_URL);
    
    // Check backend connectivity first
    const controller = new AbortController();
    const timeoutId = setTimeout(() => controller.abort(), 5000); // 5 second timeout
    
    fetch(`${API_BASE}/actuator/health`, { 
      signal: controller.signal,
      mode: 'cors'
    })
      .then(response => {
        clearTimeout(timeoutId);
        if (response.ok) {
          console.log('✅ Backend health check passed');
          setConnectionStatus(prev => ({ ...prev, backend: 'connected' }));
          return response.json();
        } else {
          throw new Error(`Health check failed: ${response.status}`);
        }
      })
      .then(healthData => {
        console.log('✅ Backend health data:', healthData);
      })
      .catch(error => {
        clearTimeout(timeoutId);
        console.error('❌ Backend health check failed:', error.message);
        // Don't set backend as disconnected if SSE connections work
        // The health endpoint might have CORS issues but SSE still works
        console.log('⚠️ Health check failed but will check SSE connections...');
      })
      .finally(() => {
        // Connect to SSE streams regardless of health check result
        setTimeout(() => {
          connectToSensorStream();
          connectToAlertStream();
        }, 1000);
      });

    // Cleanup on unmount
    return () => {
      console.log('🔌 Cleaning up SSE connections...');
      if (reconnectTimeoutRef.current) {
        clearTimeout(reconnectTimeoutRef.current);
      }
      if (sensorEventSourceRef.current) {
        sensorEventSourceRef.current.close();
      }
      if (alertEventSourceRef.current) {
        alertEventSourceRef.current.close();
      }
    };
  }, [connectToSensorStream, connectToAlertStream]);

  const clearAlerts = useCallback(() => {
    setAlerts([]);
  }, []);

  return {
    sensors,
    alerts,
    connectionStatus,
    clearAlerts,
  };
}

function getUnit(type: string): string {
  switch (type) {
    case 'temperature': return '°C';
    case 'humidity': return '%';
    case 'gas': return 'ppm';
    case 'smoke': return '';
    case 'motion': return '';
    default: return '';
  }
}

function parseTimestamp(timestamp: any, context: string): Date {
  if (!timestamp) {
    console.warn(`⚠️ Missing timestamp for ${context}, using current time`);
    return new Date();
  }
  
  try {
    // Handle ISO-8601 string format from Java backend (with Z suffix for UTC)
    if (typeof timestamp === 'string') {
      // Java Instant format: "2024-01-15T14:30:45.123Z" (UTC)
      // Java LocalDateTime format: "2024-01-15T14:30:45.123" (no timezone)
      let dateStr = timestamp;
      
      // If no timezone info (Z or +/-), treat as UTC by appending Z
      // This ensures consistent handling regardless of server timezone
      if (!dateStr.endsWith('Z') && !dateStr.includes('+') && !dateStr.match(/[-+]\d{2}:\d{2}$/)) {
        dateStr = dateStr + 'Z';
      }
      
      const date = new Date(dateStr);
      if (isNaN(date.getTime())) {
        throw new Error(`Invalid date string: ${timestamp}`);
      }
      console.log(`✅ Parsed timestamp for ${context}: ${timestamp} -> ${date.toISOString()}`);
      return date;
    }
    
    // Handle milliseconds timestamp
    if (typeof timestamp === 'number') {
      return new Date(timestamp);
    }
    
    // Try to parse as Date object
    const date = new Date(timestamp);
    if (isNaN(date.getTime())) {
      throw new Error(`Cannot parse timestamp: ${timestamp}`);
    }
    return date;
  } catch (error) {
    console.error(`❌ Error parsing timestamp for ${context}:`, error, 'Raw timestamp:', timestamp);
    return new Date(); // Fallback to current time
  }
}