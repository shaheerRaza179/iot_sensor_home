import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import type { RoomData, SensorType } from '@/types/iot';
import { SENSOR_ICONS } from '@/types/iot';
import { Bed, ChefHat, Sofa, Bath, Home } from 'lucide-react';

interface RoomCardProps {
  room: RoomData;
}

const ROOM_ICONS: Record<string, React.ElementType> = {
  'Living Room': Sofa,
  'Kitchen': ChefHat,
  'Bedroom 1': Bed,
  'Bedroom 2': Bed,
  'Bathroom': Bath,
};

function SensorRow({ type, value, unit, status, lastUpdated }: {
  type: SensorType;
  value: number | boolean;
  unit: string;
  status: 'normal' | 'warning' | 'critical';
  lastUpdated: Date;
}) {
  const statusColors = {
    normal: 'bg-status-normal',
    warning: 'bg-status-warning',
    critical: 'bg-status-critical',
  };

  const formatValue = () => {
    if (typeof value === 'boolean') {
      return value ? 'Active' : 'Inactive';
    }
    return `${value.toFixed(1)}${unit}`;
  };

  const sensorLabels: Record<SensorType, string> = {
    temperature: 'Temperature',
    humidity: 'Humidity',
    gas: 'Gas Level',
    motion: 'Motion',
    smoke: 'Smoke',
    power: 'Power',
  };

  return (
    <div className="flex items-center justify-between py-2 border-b border-border/50 last:border-0">
      <div className="flex items-center gap-2">
        <span className="text-lg">{SENSOR_ICONS[type]}</span>
        <span className="text-sm text-muted-foreground">{sensorLabels[type]}</span>
      </div>
      <div className="flex items-center gap-2">
        <span className="text-sm font-medium text-foreground sensor-update">
          {formatValue()}
        </span>
        <span className={`w-2 h-2 rounded-full ${statusColors[status]}`} />
      </div>
    </div>
  );
}

export function RoomCard({ room }: RoomCardProps) {
  const RoomIcon = ROOM_ICONS[room.name] || Home;
  const hasAlerts = room.sensors.some(s => s.status !== 'normal');

  return (
    <Card className={`bg-card/80 backdrop-blur-sm border-border hover:glow-blue transition-all duration-300 ${hasAlerts ? 'border-status-warning/50' : ''}`}>
      <CardHeader className="pb-3">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-lg bg-primary/20 flex items-center justify-center">
              <RoomIcon className="w-5 h-5 text-primary" />
            </div>
            <CardTitle className="text-lg">{room.name}</CardTitle>
          </div>
          {hasAlerts && (
            <Badge variant="outline" className="bg-status-warning/20 text-status-warning border-status-warning/50">
              Alert
            </Badge>
          )}
        </div>
      </CardHeader>
      <CardContent className="pt-0">
        <div className="space-y-1">
          {room.sensors.map((sensor) => (
            <SensorRow
              key={sensor.id}
              type={sensor.type}
              value={sensor.value}
              unit={sensor.unit}
              status={sensor.status}
              lastUpdated={sensor.lastUpdated}
            />
          ))}
        </div>
        <div className="mt-4 pt-3 border-t border-border/50 flex items-center justify-between text-sm">
          <span className="text-muted-foreground">
            Avg Temp: <span className="text-foreground font-medium">{room.averageTemp.toFixed(1)}°C</span>
          </span>
          <span className="text-muted-foreground">
            Active: <span className="text-foreground font-medium">{room.activeSensors}/6</span>
          </span>
        </div>
      </CardContent>
    </Card>
  );
}
