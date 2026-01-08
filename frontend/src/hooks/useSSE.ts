import { useState, useEffect, useCallback, useRef } from 'react';
import type { SensorReading, Alert, RoomName, ConnectionStatus } from '@/types/iot';
import { generateMockSensorUpdate, generateMockAlert } from '@/lib/mockData';

// Use relative URL in production (nginx proxy), absolute URL in development
const API_BASE = import.meta.env.DEV ? 'http://localhost:8080' : '';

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

  const mockIntervalRef = useRef<NodeJS.Timeout | null>(null);
  const alertIntervalRef = useRef<NodeJS.Timeout | null>(null);
  const retryTimeoutRef = useRef<NodeJS.Timeout | null>(null);

  const clearAlerts = useCallback(() => {
    setAlerts([]);
  }, []);

  const startMockData = useCallback(() => {
    console.log('⚠️ Starting mock data fallback');
    
    // Generate initial sensor data
    const initialSensors = new Map<string, SensorReading>();
    const rooms: RoomName[] = ['Living Room', 'Kitchen', 'Bedroom 1', 'Bedroom 2', 'Bathroom'];
    const sensorTypes = ['temperature', 'humidity', 'gas', 'motion', 'smoke', 'power'] as const;

    rooms.forEach(room => {
      sensorTypes.forEach(type => {
        const sensor = generateMockSensorUpdate(room, type);
        initialSensors.set(sensor.id, sensor);
      });
    });

    setSensors(initialSensors);
    setConnectionStatus(prev => ({
      ...prev,
      backend: 'connected',
      sensors: 'connected',
      alerts: 'connected',
      activeSensorConnections: 30,
      activeAlertConnections: 1,
    }));

    // Update sensors periodically
    mockIntervalRef.current = setInterval(() => {
      setSensors(prev => {
        const newSensors = new Map(prev);
        // Update 2-3 random sensors
        const updates = Math.floor(Math.random() * 2) + 2;
        for (let i = 0; i < updates; i++) {
          const room = rooms[Math.floor(Math.random() * rooms.length)];
          const type = sensorTypes[Math.floor(Math.random() * sensorTypes.length)];
          const sensor = generateMockSensorUpdate(room, type);
          newSensors.set(sensor.id, sensor);
        }
        return newSensors;
      });
    }, 2000);

    // Generate alerts periodically
    alertIntervalRef.current = setInterval(() => {
      if (Math.random() > 0.6) {
        const alert = generateMockAlert();
        setAlerts(prev => [alert, ...prev].slice(0, 50));
      }
    }, 5000);
  }, []);

  const trySSEConnection = useCallback(() => {
    let sensorSource: EventSource | null = null;
    let alertSource: EventSource | null = null;
    let sensorConnected = false;
    let alertConnected = false;
    let connectionAttempts = 0;
    const maxRetries = 3;

    const connectSensors = () => {
      try {
        console.log('🔌 Attempting to connect to sensor stream...');
        sensorSource = new EventSource(`${API_BASE}/stream/sensors`);
        
        sensorSource.onopen = () => {
          console.log('✅ Sensor stream connected');
          sensorConnected = true;
          connectionAttempts = 0;
          setConnectionStatus(prev => ({
            ...prev,
            sensors: 'connected',
            backend: 'connected',
            activeSensorConnections: prev.activeSensorConnections + 1,
          }));
        };

        sensorSource.onmessage = (event) => {
          try {
            // Skip heartbeat messages - check for heartbeat in JSON
            if (event.data.includes('"id":"heartbeat"') || event.data.includes('heartbeat')) {
              return;
            }

            const sensorData: SensorReading = JSON.parse(event.data);
            console.log('📊 Received sensor data:', sensorData);
            
            setSensors(prev => {
              const newSensors = new Map(prev);
              newSensors.set(sensorData.id, {
                ...sensorData,
                lastUpdated: new Date(sensorData.lastUpdated),
              });
              return newSensors;
            });
          } catch (error) {
            console.error('❌ Error parsing sensor data:', error);
          }
        };

        sensorSource.onerror = (error) => {
          console.error('❌ Sensor stream error:', error);
          setConnectionStatus(prev => ({
            ...prev,
            sensors: 'error',
          }));
          sensorSource?.close();
          
          // Retry connection
          if (connectionAttempts < maxRetries) {
            connectionAttempts++;
            console.log(`🔄 Retrying sensor connection (${connectionAttempts}/${maxRetries})...`);
            retryTimeoutRef.current = setTimeout(connectSensors, 2000 * connectionAttempts);
          }
        };
      } catch (error) {
        console.error('❌ Failed to create sensor EventSource:', error);
      }
    };

    const connectAlerts = () => {
      try {
        console.log('🚨 Attempting to connect to alert stream...');
        alertSource = new EventSource(`${API_BASE}/stream/alerts`);
        
        alertSource.onopen = () => {
          console.log('✅ Alert stream connected');
          alertConnected = true;
          setConnectionStatus(prev => ({
            ...prev,
            alerts: 'connected',
            backend: 'connected',
            activeAlertConnections: prev.activeAlertConnections + 1,
          }));
        };

        alertSource.onmessage = (event) => {
          try {
            // Skip heartbeat messages - check for heartbeat in JSON
            if (event.data.includes('"id":"heartbeat"') || event.data.includes('heartbeat')) {
              return;
            }

            const alertData: Alert = JSON.parse(event.data);
            console.log('🚨 Received alert:', alertData);
            
            setAlerts(prev => [{
              ...alertData,
              timestamp: new Date(alertData.timestamp),
            }, ...prev].slice(0, 50));
          } catch (error) {
            console.error('❌ Error parsing alert data:', error);
          }
        };

        alertSource.onerror = (error) => {
          console.error('❌ Alert stream error:', error);
          setConnectionStatus(prev => ({
            ...prev,
            alerts: 'error',
          }));
          alertSource?.close();
          
          // Retry connection
          if (connectionAttempts < maxRetries) {
            connectionAttempts++;
            console.log(`🔄 Retrying alert connection (${connectionAttempts}/${maxRetries})...`);
            retryTimeoutRef.current = setTimeout(connectAlerts, 2000 * connectionAttempts);
          }
        };
      } catch (error) {
        console.error('❌ Failed to create alert EventSource:', error);
      }
    };

    // Start connections
    connectSensors();
    connectAlerts();

    // Fallback to mock data after timeout
    const fallbackTimeout = setTimeout(() => {
      if (!sensorConnected || !alertConnected) {
        console.warn('⚠️ SSE connection timeout, falling back to mock data');
        sensorSource?.close();
        alertSource?.close();
        startMockData();
      }
    }, 5000); // Reduced timeout to 5 seconds

    return () => {
      clearTimeout(fallbackTimeout);
      if (retryTimeoutRef.current) {
        clearTimeout(retryTimeoutRef.current);
      }
      sensorSource?.close();
      alertSource?.close();
    };
  }, [startMockData]);

  useEffect(() => {
    const cleanup = trySSEConnection();
    
    return () => {
      cleanup();
      if (mockIntervalRef.current) {
        clearInterval(mockIntervalRef.current);
      }
      if (alertIntervalRef.current) {
        clearInterval(alertIntervalRef.current);
      }
      if (retryTimeoutRef.current) {
        clearTimeout(retryTimeoutRef.current);
      }
    };
  }, [trySSEConnection]);

  return {
    sensors,
    alerts,
    connectionStatus,
    clearAlerts,
  };
}