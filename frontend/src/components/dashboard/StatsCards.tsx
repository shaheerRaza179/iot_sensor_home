import { Activity, AlertTriangle, Bell, Home, Radio, ShieldAlert } from 'lucide-react';
import { Card, CardContent } from '@/components/ui/card';
import type { DashboardOverview } from '@/types/iot';

interface StatsCardsProps {
  overview: DashboardOverview;
}

export function StatsCards({ overview }: StatsCardsProps) {
  const stats = [
    {
      label: 'Total Sensors',
      value: overview.totalSensors,
      icon: Radio,
      color: 'text-primary',
      bgColor: 'bg-primary/20',
    },
    {
      label: 'Active Sensors',
      value: overview.activeSensors,
      icon: Activity,
      color: 'text-status-normal',
      bgColor: 'bg-status-normal/20',
    },
    {
      label: 'Total Alerts',
      value: overview.totalAlerts,
      icon: Bell,
      color: 'text-status-warning',
      bgColor: 'bg-status-warning/20',
    },
    {
      label: 'Critical Alerts',
      value: overview.criticalAlerts,
      icon: ShieldAlert,
      color: 'text-status-critical',
      bgColor: 'bg-status-critical/20',
    },
    {
      label: 'Mode',
      value: overview.homeMode,
      icon: Home,
      color: overview.homeMode === 'HOME' ? 'text-status-normal' : 'text-status-warning',
      bgColor: overview.homeMode === 'HOME' ? 'bg-status-normal/20' : 'bg-status-warning/20',
    },
    {
      label: 'Rooms w/ Alerts',
      value: `${overview.roomsWithAlerts}/5`,
      icon: AlertTriangle,
      color: overview.roomsWithAlerts > 0 ? 'text-status-warning' : 'text-status-normal',
      bgColor: overview.roomsWithAlerts > 0 ? 'bg-status-warning/20' : 'bg-status-normal/20',
    },
  ];

  return (
    <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-6 gap-4">
      {stats.map((stat) => (
        <Card key={stat.label} className="bg-card/80 backdrop-blur-sm border-border hover:glow-blue transition-all duration-300">
          <CardContent className="p-4">
            <div className="flex items-center gap-3">
              <div className={`w-10 h-10 rounded-lg ${stat.bgColor} flex items-center justify-center`}>
                <stat.icon className={`w-5 h-5 ${stat.color}`} />
              </div>
              <div>
                <p className="text-2xl font-bold text-foreground">{stat.value}</p>
                <p className="text-xs text-muted-foreground">{stat.label}</p>
              </div>
            </div>
          </CardContent>
        </Card>
      ))}
    </div>
  );
}
