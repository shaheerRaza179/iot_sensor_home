import type { 
  SensorReading, 
  Alert, 
  RoomName, 
  SensorType, 
  AlertType, 
  AlertSeverity,
  TrendDataPoint 
} from '@/types/iot';

export function generateMockSensorUpdate(room: RoomName, type: SensorType): SensorReading {
  const id = `${room}-${type}`;
  
  let value: number | boolean;
  let unit: string;
  let status: 'normal' | 'warning' | 'critical';

  switch (type) {
    case 'temperature':
      value = 18 + Math.random() * 15;
      unit = '°C';
      status = value > 30 ? 'critical' : value > 27 ? 'warning' : 'normal';
      break;
    case 'humidity':
      value = 30 + Math.random() * 50;
      unit = '%';
      status = value > 70 ? 'critical' : value > 60 ? 'warning' : 'normal';
      break;
    case 'gas':
      value = Math.random() * 500;
      unit = 'ppm';
      status = value > 400 ? 'critical' : value > 300 ? 'warning' : 'normal';
      break;
    case 'motion':
      value = Math.random() > 0.7;
      unit = '';
      status = 'normal';
      break;
    case 'smoke':
      value = Math.random() > 0.95;
      unit = '';
      status = value ? 'critical' : 'normal';
      break;
    case 'power':
      value = 50 + Math.random() * 2000;
      unit = 'W';
      status = value > 1800 ? 'critical' : value > 1500 ? 'warning' : 'normal';
      break;
    case 'door':
      value = Math.random() > 0.8;
      unit = '';
      status = 'normal';
      break;
    case 'vibration':
      value = Math.random() > 0.9;
      unit = '';
      status = 'normal';
      break;
  }

  return {
    id,
    room,
    type,
    value,
    unit,
    status,
    lastUpdated: new Date(),
  };
}

export function generateMockAlert(): Alert {
  const rooms: RoomName[] = ['Living Room', 'Kitchen', 'Bedroom 1', 'Bedroom 2', 'Bathroom'];
  const alertTypes: { type: AlertType; severity: AlertSeverity; description: string }[] = [
    { type: 'HIGH_TEMPERATURE', severity: 'WARNING', description: 'Temperature exceeds normal range' },
    { type: 'GAS_LEAKAGE', severity: 'CRITICAL', description: 'Gas levels dangerously high' },
    { type: 'HIGH_HUMIDITY', severity: 'INFO', description: 'Humidity above optimal levels' },
    { type: 'SMOKE_DETECTED', severity: 'CRITICAL', description: 'Smoke detected in room' },
    { type: 'MOTION_DETECTED_AWAY_MODE', severity: 'CRITICAL', description: 'Motion detected while away' },
    { type: 'MOTION_DETECTED', severity: 'INFO', description: 'Motion detected' },
    { type: 'DOOR_OPENED_AWAY_MODE', severity: 'CRITICAL', description: 'Door opened while away' },
    { type: 'DOOR_OPENED', severity: 'INFO', description: 'Door opened' },
    { type: 'VIBRATION_DETECTED_AWAY_MODE', severity: 'WARNING', description: 'Vibration detected while away' },
    { type: 'VIBRATION_DETECTED', severity: 'INFO', description: 'Vibration detected' },
    { type: 'POWER_SPIKE', severity: 'WARNING', description: 'Power consumption spike detected' },
  ];

  const room = rooms[Math.floor(Math.random() * rooms.length)];
  const alertInfo = alertTypes[Math.floor(Math.random() * alertTypes.length)];

  return {
    id: `alert-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`,
    type: alertInfo.type,
    description: alertInfo.description,
    room,
    timestamp: new Date(),
    severity: alertInfo.severity,
  };
}

export function generateTrendData(hours: number): TrendDataPoint[] {
  const data: TrendDataPoint[] = [];
  const now = new Date();
  const rooms: RoomName[] = ['Living Room', 'Kitchen', 'Bedroom 1', 'Bedroom 2', 'Bathroom'];

  for (let i = hours; i >= 0; i--) {
    const timestamp = new Date(now.getTime() - i * 60 * 60 * 1000);
    const roomData: Record<RoomName, number> = {} as Record<RoomName, number>;

    rooms.forEach(room => {
      // Generate realistic temperature variations
      const baseTemp = room === 'Kitchen' ? 24 : room === 'Bathroom' ? 22 : 21;
      const hourVariation = Math.sin((24 - i) / 24 * Math.PI * 2) * 3;
      roomData[room] = baseTemp + hourVariation + (Math.random() - 0.5) * 2;
    });

    data.push({ timestamp, rooms: roomData });
  }

  return data;
}

export function generateHumidityTrendData(hours: number): TrendDataPoint[] {
  const data: TrendDataPoint[] = [];
  const now = new Date();
  const rooms: RoomName[] = ['Living Room', 'Kitchen', 'Bedroom 1', 'Bedroom 2', 'Bathroom'];

  for (let i = hours; i >= 0; i--) {
    const timestamp = new Date(now.getTime() - i * 60 * 60 * 1000);
    const roomData: Record<RoomName, number> = {} as Record<RoomName, number>;

    rooms.forEach(room => {
      const baseHumidity = room === 'Bathroom' ? 65 : room === 'Kitchen' ? 55 : 45;
      roomData[room] = baseHumidity + (Math.random() - 0.5) * 20;
    });

    data.push({ timestamp, rooms: roomData });
  }

  return data;
}

export function generateGasTrendData(hours: number): TrendDataPoint[] {
  const data: TrendDataPoint[] = [];
  const now = new Date();
  const rooms: RoomName[] = ['Living Room', 'Kitchen', 'Bedroom 1', 'Bedroom 2', 'Bathroom'];

  for (let i = hours; i >= 0; i--) {
    const timestamp = new Date(now.getTime() - i * 60 * 60 * 1000);
    const roomData: Record<RoomName, number> = {} as Record<RoomName, number>;

    rooms.forEach(room => {
      const baseGas = room === 'Kitchen' ? 150 : 50;
      roomData[room] = Math.max(0, baseGas + (Math.random() - 0.5) * 100);
    });

    data.push({ timestamp, rooms: roomData });
  }

  return data;
}

export function generatePowerTrendData(hours: number): TrendDataPoint[] {
  const data: TrendDataPoint[] = [];
  const now = new Date();
  const rooms: RoomName[] = ['Living Room', 'Kitchen', 'Bedroom 1', 'Bedroom 2', 'Bathroom'];

  for (let i = hours; i >= 0; i--) {
    const timestamp = new Date(now.getTime() - i * 60 * 60 * 1000);
    const roomData: Record<RoomName, number> = {} as Record<RoomName, number>;

    rooms.forEach(room => {
      const basePower = room === 'Kitchen' ? 800 : room === 'Living Room' ? 400 : 150;
      const hourVariation = Math.sin((24 - i) / 24 * Math.PI * 2) * 200;
      roomData[room] = Math.max(50, basePower + hourVariation + (Math.random() - 0.5) * 100);
    });

    data.push({ timestamp, rooms: roomData });
  }

  return data;
}
