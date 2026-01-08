import { Database, Radio, Bell, Wifi, Server } from 'lucide-react';
import type { ConnectionStatus } from '@/types/iot';

interface ConnectionStatusBarProps {
  status: ConnectionStatus;
}

function StatusIndicator({ 
  label, 
  status, 
  icon: Icon 
}: { 
  label: string; 
  status: 'connected' | 'disconnected' | 'connecting'; 
  icon: React.ElementType;
}) {
  const statusColors = {
    connected: 'bg-status-normal',
    disconnected: 'bg-status-critical',
    connecting: 'bg-status-warning animate-pulse',
  };

  const statusLabels = {
    connected: 'Connected',
    disconnected: 'Disconnected',
    connecting: 'Connecting...',
  };

  return (
    <div className="flex items-center gap-2">
      <Icon className="w-4 h-4 text-muted-foreground" />
      <span className="text-xs text-muted-foreground">{label}:</span>
      <span className={`w-2 h-2 rounded-full ${statusColors[status]}`} />
      <span className="text-xs text-foreground">{statusLabels[status]}</span>
    </div>
  );
}

export function ConnectionStatusBar({ status }: ConnectionStatusBarProps) {
  return (
    <footer className="bg-card/80 backdrop-blur-sm border-t border-border px-6 py-3">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-6">
          <StatusIndicator label="Backend" status={status.backend} icon={Server} />
          <StatusIndicator label="Sensors SSE" status={status.sensors} icon={Radio} />
          <StatusIndicator label="Alerts SSE" status={status.alerts} icon={Bell} />
        </div>
        <div className="flex items-center gap-6 text-xs">
          <div className="flex items-center gap-2">
            <Radio className="w-4 h-4 text-primary" />
            <span className="text-muted-foreground">Active Sensors:</span>
            <span className="text-foreground font-medium">{status.activeSensorConnections}</span>
          </div>
          <div className="flex items-center gap-2">
            <Bell className="w-4 h-4 text-status-warning" />
            <span className="text-muted-foreground">Alert Streams:</span>
            <span className="text-foreground font-medium">{status.activeAlertConnections}</span>
          </div>
        </div>
      </div>
    </footer>
  );
}
