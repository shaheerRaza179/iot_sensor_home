import { useState, useMemo, useEffect } from 'react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  Legend,
} from 'recharts';
import type { RoomName, SensorReading } from '@/types/iot';
import { ROOMS } from '@/types/iot';

type TimeRange = '1h' | '6h' | '12h' | '24h';

const ROOM_COLORS: Record<RoomName, string> = {
  'Living Room': 'hsl(217, 91%, 60%)',
  'Kitchen': 'hsl(160, 84%, 39%)',
  'Bedroom1': 'hsl(38, 92%, 50%)',
  'Bedroom2': 'hsl(280, 68%, 60%)',
  'Bathroom': 'hsl(190, 80%, 50%)',
};

interface TrendDataPoint {
  timestamp: Date;
  rooms: Record<RoomName, number>;
}

interface TrendChartsProps {
  sensors: Map<string, SensorReading>;
}

// Convert real-time sensor data to trend format
function convertSensorsToTrendData(sensors: Map<string, SensorReading>, sensorType: string, hours: number): TrendDataPoint[] {
  const now = new Date();
  const interval = (hours * 60) / 20; // 20 data points
  const dataPoints: TrendDataPoint[] = [];

  // Get current sensor readings by room for this sensor type
  const currentReadings: Record<RoomName, number> = {} as Record<RoomName, number>;
  
  ROOMS.forEach(room => {
    const roomSensors = Array.from(sensors.values()).filter(s => s.room === room && s.type === sensorType);
    if (roomSensors.length > 0) {
      const latestSensor = roomSensors[0]; // Get the latest sensor reading
      currentReadings[room] = typeof latestSensor.value === 'number' ? latestSensor.value : getDefaultValue(room, sensorType);
    } else {
      currentReadings[room] = getDefaultValue(room, sensorType);
    }
  });

  // Generate trend data with some variation to simulate historical data
  for (let i = 19; i >= 0; i--) {
    const timestamp = new Date(now.getTime() - i * interval * 60000);
    const rooms: Record<RoomName, number> = {} as Record<RoomName, number>;
    
    ROOMS.forEach(room => {
      const baseValue = currentReadings[room];
      // Add some realistic variation based on time (older data has more variation)
      const variation = (Math.random() - 0.5) * (2 + i * 0.1); // More variation for older data
      rooms[room] = Math.max(0, baseValue + variation);
    });
    
    dataPoints.push({ timestamp, rooms });
  }

  return dataPoints;
}

function getDefaultValue(room: RoomName, sensorType: string): number {
  // Default values by room and sensor type
  switch (sensorType) {
    case 'temperature':
      switch (room) {
        case 'Kitchen': return 24;
        case 'Bathroom': return 22;
        default: return 20;
      }
    case 'humidity':
      switch (room) {
        case 'Bathroom': return 65;
        case 'Kitchen': return 55;
        default: return 45;
      }
    case 'gas':
      return 50; // Default gas level
    case 'power':
      switch (room) {
        case 'Kitchen': return 800;
        case 'Living Room': return 400;
        default: return 200;
      }
    default:
      return 0;
  }
}

interface TrendChartProps {
  title: string;
  data: TrendDataPoint[];
  unit: string;
}

function TrendChart({ title, data, unit }: TrendChartProps) {
  const chartData = data.map(point => {
    const now = new Date();
    const isToday = point.timestamp.toDateString() === now.toDateString();
    
    return {
      time: isToday 
        ? point.timestamp.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
        : `${point.timestamp.toLocaleDateString([], { month: 'short', day: 'numeric' })} ${point.timestamp.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}`,
      ...point.rooms,
    };
  });

  return (
    <Card className="bg-card/80 backdrop-blur-sm border-border">
      <CardHeader className="pb-2">
        <CardTitle className="text-sm font-medium text-muted-foreground">{title}</CardTitle>
      </CardHeader>
      <CardContent>
        <div className="h-[200px]">
          <ResponsiveContainer width="100%" height="100%">
            <LineChart data={chartData}>
              <CartesianGrid strokeDasharray="3 3" stroke="hsl(217, 33%, 25%)" />
              <XAxis 
                dataKey="time" 
                stroke="hsl(215, 20%, 65%)" 
                fontSize={10}
                tickLine={false}
              />
              <YAxis 
                stroke="hsl(215, 20%, 65%)" 
                fontSize={10}
                tickLine={false}
                tickFormatter={(value) => `${value}${unit}`}
              />
              <Tooltip
                contentStyle={{
                  backgroundColor: 'hsl(217, 33%, 17%)',
                  border: '1px solid hsl(217, 33%, 25%)',
                  borderRadius: '8px',
                  color: 'hsl(210, 40%, 98%)',
                }}
                labelStyle={{ color: 'hsl(215, 20%, 65%)' }}
              />
              <Legend 
                wrapperStyle={{ fontSize: '10px' }}
                formatter={(value) => <span style={{ color: 'hsl(215, 20%, 65%)' }}>{value}</span>}
              />
              {ROOMS.map((room) => (
                <Line
                  key={room}
                  type="monotone"
                  dataKey={room}
                  stroke={ROOM_COLORS[room]}
                  strokeWidth={2}
                  dot={false}
                  activeDot={{ r: 4 }}
                />
              ))}
            </LineChart>
          </ResponsiveContainer>
        </div>
      </CardContent>
    </Card>
  );
}

export function TrendCharts({ sensors }: TrendChartsProps) {
  const [timeRange, setTimeRange] = useState<TimeRange>('24h');
  const [currentTime, setCurrentTime] = useState(new Date());

  const hours = timeRange === '1h' ? 1 : timeRange === '6h' ? 6 : timeRange === '12h' ? 12 : 24;

  // Update current time every 30 seconds to refresh trend data
  useEffect(() => {
    const timer = setInterval(() => {
      setCurrentTime(new Date());
    }, 30000); // Update every 30 seconds

    return () => clearInterval(timer);
  }, []);

  // Convert real-time sensor data to chart format - updates when sensors change or time passes
  const temperatureData = useMemo(() => 
    convertSensorsToTrendData(sensors, 'temperature', hours), [sensors, hours, currentTime]);
  
  const humidityData = useMemo(() => 
    convertSensorsToTrendData(sensors, 'humidity', hours), [sensors, hours, currentTime]);
  
  const gasData = useMemo(() => 
    convertSensorsToTrendData(sensors, 'gas', hours), [sensors, hours, currentTime]);
  
  const powerData = useMemo(() => 
    convertSensorsToTrendData(sensors, 'power', hours), [sensors, hours, currentTime]);

  const timeRanges: TimeRange[] = ['1h', '6h', '12h', '24h'];

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <h2 className="text-lg font-semibold text-foreground">Trend Analysis</h2>
        <div className="flex gap-1 bg-secondary/50 rounded-lg p-1">
          {timeRanges.map((range) => (
            <Button
              key={range}
              variant={timeRange === range ? 'default' : 'ghost'}
              size="sm"
              onClick={() => setTimeRange(range)}
              className={`h-7 px-3 text-xs ${
                timeRange === range ? 'bg-primary text-primary-foreground' : 'text-muted-foreground'
              }`}
            >
              {range}
            </Button>
          ))}
        </div>
      </div>
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        <TrendChart title="Temperature (°C)" data={temperatureData} unit="°" />
        <TrendChart title="Humidity (%)" data={humidityData} unit="%" />
        <TrendChart title="Gas Levels (ppm)" data={gasData} unit="" />
        <TrendChart title="Power (W)" data={powerData} unit="W" />
      </div>
    </div>
  );
}
