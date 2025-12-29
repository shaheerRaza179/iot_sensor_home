import type { RoomName } from '@/types/iot';
import { ROOMS } from '@/types/iot';

export interface TrendDataPoint {
  timestamp: Date;
  rooms: Record<RoomName, number>;
}

// Generate temperature trend data
export function generateTrendData(hours: number): TrendDataPoint[] {
  const data: TrendDataPoint[] = [];
  const now = new Date();
  const interval = (hours * 60) / 50; // 50 data points

  for (let i = 0; i < 50; i++) {
    const timestamp = new Date(now.getTime() - (49 - i) * interval * 60 * 1000);
    const rooms: Record<RoomName, number> = {} as Record<RoomName, number>;

    ROOMS.forEach(room => {
      // Base temperature with room-specific variations
      let baseTemp = 22;
      if (room === 'Kitchen') baseTemp = 24;
      if (room === 'Bathroom') baseTemp = 23;
      if (room === 'Living Room') baseTemp = 21;
      
      // Add time-based variation (warmer during day)
      const hour = timestamp.getHours();
      const timeVariation = Math.sin((hour - 6) * Math.PI / 12) * 3;
      
      // Add random variation
      const randomVariation = (Math.random() - 0.5) * 2;
      
      rooms[room] = Math.round((baseTemp + timeVariation + randomVariation) * 10) / 10;
    });

    data.push({ timestamp, rooms });
  }

  return data;
}

// Generate humidity trend data
export function generateHumidityTrendData(hours: number): TrendDataPoint[] {
  const data: TrendDataPoint[] = [];
  const now = new Date();
  const interval = (hours * 60) / 50;

  for (let i = 0; i < 50; i++) {
    const timestamp = new Date(now.getTime() - (49 - i) * interval * 60 * 1000);
    const rooms: Record<RoomName, number> = {} as Record<RoomName, number>;

    ROOMS.forEach(room => {
      // Base humidity with room-specific variations
      let baseHumidity = 45;
      if (room === 'Bathroom') baseHumidity = 65;
      if (room === 'Kitchen') baseHumidity = 55;
      
      // Add time-based variation
      const hour = timestamp.getHours();
      const timeVariation = Math.sin((hour - 3) * Math.PI / 12) * 10;
      
      // Add random variation
      const randomVariation = (Math.random() - 0.5) * 8;
      
      rooms[room] = Math.max(20, Math.min(80, Math.round(baseHumidity + timeVariation + randomVariation)));
    });

    data.push({ timestamp, rooms });
  }

  return data;
}

// Generate gas levels trend data
export function generateGasTrendData(hours: number): TrendDataPoint[] {
  const data: TrendDataPoint[] = [];
  const now = new Date();
  const interval = (hours * 60) / 50;

  for (let i = 0; i < 50; i++) {
    const timestamp = new Date(now.getTime() - (49 - i) * interval * 60 * 1000);
    const rooms: Record<RoomName, number> = {} as Record<RoomName, number>;

    ROOMS.forEach(room => {
      // Base gas levels (normally very low)
      let baseGas = 50;
      if (room === 'Kitchen') baseGas = 80; // Slightly higher in kitchen
      
      // Add random spikes occasionally
      const spike = Math.random() < 0.05 ? Math.random() * 200 : 0;
      
      // Add small random variation
      const randomVariation = Math.random() * 30;
      
      rooms[room] = Math.round(baseGas + randomVariation + spike);
    });

    data.push({ timestamp, rooms });
  }

  return data;
}

// Generate power consumption trend data
export function generatePowerTrendData(hours: number): TrendDataPoint[] {
  const data: TrendDataPoint[] = [];
  const now = new Date();
  const interval = (hours * 60) / 50;

  for (let i = 0; i < 50; i++) {
    const timestamp = new Date(now.getTime() - (49 - i) * interval * 60 * 1000);
    const rooms: Record<RoomName, number> = {} as Record<RoomName, number>;

    ROOMS.forEach(room => {
      // Base power consumption
      let basePower = 100;
      if (room === 'Kitchen') basePower = 300; // Higher due to appliances
      if (room === 'Living Room') basePower = 200; // TV, electronics
      if (room === 'Bathroom') basePower = 50; // Lower consumption
      
      // Add time-based variation (higher during active hours)
      const hour = timestamp.getHours();
      let timeMultiplier = 1;
      if (hour >= 6 && hour <= 9) timeMultiplier = 1.5; // Morning
      if (hour >= 18 && hour <= 22) timeMultiplier = 1.8; // Evening
      if (hour >= 23 || hour <= 5) timeMultiplier = 0.3; // Night
      
      // Add random variation
      const randomVariation = (Math.random() - 0.5) * 0.4;
      
      rooms[room] = Math.round(basePower * timeMultiplier * (1 + randomVariation));
    });

    data.push({ timestamp, rooms });
  }

  return data;
}