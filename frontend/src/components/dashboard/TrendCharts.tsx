import { useState, useMemo } from 'react';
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
import { generateTrendData, generateHumidityTrendData, generateGasTrendData, generatePowerTrendData } from '@/lib/mockData';
import type { RoomName } from '@/types/iot';
import { ROOMS } from '@/types/iot';

type TimeRange = '1h' | '6h' | '12h' | '24h';

const ROOM_COLORS: Record<RoomName, string> = {
  'Living Room': 'hsl(217, 91%, 60%)',
  'Kitchen': 'hsl(160, 84%, 39%)',
  'Bedroom 1': 'hsl(38, 92%, 50%)',
  'Bedroom 2': 'hsl(280, 68%, 60%)',
  'Bathroom': 'hsl(190, 80%, 50%)',
};

interface TrendChartProps {
  title: string;
  data: { timestamp: Date; rooms: Record<RoomName, number> }[];
  unit: string;
}

function TrendChart({ title, data, unit }: TrendChartProps) {
  const chartData = data.map(point => ({
    time: point.timestamp.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
    ...point.rooms,
  }));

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

export function TrendCharts() {
  const [timeRange, setTimeRange] = useState<TimeRange>('24h');

  const hours = timeRange === '1h' ? 1 : timeRange === '6h' ? 6 : timeRange === '12h' ? 12 : 24;

  const temperatureData = useMemo(() => generateTrendData(hours), [hours]);
  const humidityData = useMemo(() => generateHumidityTrendData(hours), [hours]);
  const gasData = useMemo(() => generateGasTrendData(Math.min(hours, 12)), [hours]);
  const powerData = useMemo(() => generatePowerTrendData(hours), [hours]);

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
