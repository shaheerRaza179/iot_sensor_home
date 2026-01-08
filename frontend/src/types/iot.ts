export type RoomName = 'Living Room' | 'Kitchen' | 'Bedroom 1' | 'Bedroom 2' | 'Bathroom';

export type SensorType = 'temperature' | 'humidity' | 'gas' | 'motion' | 'smoke' | 'power' | 'door' | 'vibration';

export type AlertType = 
  | 'HIGH_TEMPERATURE' 
  | 'GAS_LEAKAGE' 
  | 'HIGH_HUMIDITY' 
  | 'SMOKE_DETECTED' 
  | 'MOTION_DETECTED_AWAY_MODE'
  | 'MOTION_DETECTED'
  | 'DOOR_OPENED_AWAY_MODE'
  | 'DOOR_OPENED'
  | 'VIBRATION_DETECTED_AWAY_MODE'
  | 'VIBRATION_DETECTED'
  | 'POWER_SPIKE';

export type AlertSeverity = 'CRITICAL' | 'WARNING' | 'INFO';

export type HomeMode = 'HOME' | 'AWAY';

export interface SensorReading {
  id: string;
  room: RoomName;
  type: SensorType;
  value: number | boolean;
  unit: string;
  status: 'normal' | 'warning' | 'critical';
  homeMode: HomeMode;
  lastUpdated: Date;
}

export interface Alert {
  id: string;
  type: AlertType;
  description: string;
  room: RoomName;
  timestamp: Date;
  severity: AlertSeverity;
  homeMode: HomeMode;
}

export interface RoomData {
  name: RoomName;
  sensors: SensorReading[];
  averageTemp: number;
  activeSensors: number;
}

export interface DashboardOverview {
  totalSensors: number;
  activeSensors: number;
  totalAlerts: number;
  criticalAlerts: number;
  homeMode: HomeMode;
  roomsWithAlerts: number;
}

export interface TrendDataPoint {
  timestamp: Date;
  rooms: Record<RoomName, number>;
}

export interface ConnectionStatus {
  backend: 'connected' | 'disconnected' | 'connecting';
  sensors: 'connected' | 'disconnected' | 'connecting';
  alerts: 'connected' | 'disconnected' | 'connecting';
  activeSensorConnections: number;
  activeAlertConnections: number;
}

export const ROOMS: RoomName[] = ['Living Room', 'Kitchen', 'Bedroom 1', 'Bedroom 2', 'Bathroom'];

export const SENSOR_ICONS: Record<SensorType, string> = {
  temperature: '🌡️',
  humidity: '💧',
  gas: '⚗️',
  motion: '🚶',
  smoke: '🔥',
  power: '⚡',
  door: '🚪',
  vibration: '📳',
};

export const ALERT_ICONS: Record<AlertType, string> = {
  HIGH_TEMPERATURE: '🔥',
  GAS_LEAKAGE: '⚠️',
  HIGH_HUMIDITY: '💧',
  SMOKE_DETECTED: '🚨',
  MOTION_DETECTED_AWAY_MODE: '🚨',
  MOTION_DETECTED: '🚶',
  DOOR_OPENED_AWAY_MODE: '🚨',
  DOOR_OPENED: '🚪',
  VIBRATION_DETECTED_AWAY_MODE: '🚨',
  VIBRATION_DETECTED: '📳',
  POWER_SPIKE: '⚡',
};
