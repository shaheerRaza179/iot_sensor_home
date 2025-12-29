import { Bell, Trash2, X } from 'lucide-react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Button } from '@/components/ui/button';
import { ScrollArea } from '@/components/ui/scroll-area';
import type { Alert } from '@/types/iot';
import { ALERT_ICONS } from '@/types/iot';
import { useState, useEffect } from 'react';

interface AlertsSidebarProps {
  alerts: Alert[];
  onClearAll: () => void;
}

function AlertItem({ alert, formatTime }: { alert: Alert; formatTime: (date: Date) => string }) {
  const severityColors = {
    CRITICAL: 'bg-status-critical/20 text-status-critical border-status-critical/50',
    WARNING: 'bg-status-warning/20 text-status-warning border-status-warning/50',
    INFO: 'bg-primary/20 text-primary border-primary/50',
  };

  return (
    <div className="p-3 bg-secondary/30 rounded-lg border border-border/50 mb-2 animate-fade-in">
      <div className="flex items-start gap-3">
        <span className="text-xl">{ALERT_ICONS[alert.type]}</span>
        <div className="flex-1 min-w-0">
          <div className="flex items-center gap-2 mb-1">
            <Badge variant="outline" className={severityColors[alert.severity]}>
              {alert.severity}
            </Badge>
          </div>
          <p className="text-sm text-foreground mb-1">{alert.message}</p>
          <div className="flex items-center justify-between text-xs text-muted-foreground">
            <span>{alert.room}</span>
            <span>{formatTime(alert.timestamp)}</span>
          </div>
        </div>
      </div>
    </div>
  );
}

export function AlertsSidebar({ alerts, onClearAll }: AlertsSidebarProps) {
  const [currentTime, setCurrentTime] = useState(new Date());
  const criticalCount = alerts.filter(a => a.severity === 'CRITICAL').length;

  // Global timer for all alerts - updates every minute
  useEffect(() => {
    const timer = setInterval(() => {
      setCurrentTime(new Date());
    }, 60000); // Update every minute

    return () => clearInterval(timer);
  }, []);

  const formatTime = (date: Date) => {
    const now = currentTime;
    const diff = now.getTime() - date.getTime();
    const minutes = Math.floor(diff / 60000);
    
    if (minutes < 1) return 'Just now';
    if (minutes < 60) return `${minutes}m ago`;
    const hours = Math.floor(minutes / 60);
    if (hours < 24) return `${hours}h ago`;
    const days = Math.floor(hours / 24);
    if (days < 7) return `${days}d ago`;
    return date.toLocaleDateString();
  };

  return (
    <Card className="bg-card/80 backdrop-blur-sm border-border h-full">
      <CardHeader className="pb-3">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <div className="w-8 h-8 rounded-lg bg-status-warning/20 flex items-center justify-center">
              <Bell className="w-4 h-4 text-status-warning" />
            </div>
            <CardTitle className="text-base">Alerts</CardTitle>
            {alerts.length > 0 && (
              <Badge variant="secondary" className="bg-status-critical/20 text-status-critical">
                {alerts.length}
              </Badge>
            )}
          </div>
          {alerts.length > 0 && (
            <Button
              variant="ghost"
              size="sm"
              onClick={onClearAll}
              className="text-muted-foreground hover:text-foreground h-8 px-2"
            >
              <Trash2 className="w-4 h-4" />
            </Button>
          )}
        </div>
        {criticalCount > 0 && (
          <div className="mt-2 p-2 bg-status-critical/10 rounded-lg border border-status-critical/30">
            <p className="text-xs text-status-critical font-medium">
              🚨 {criticalCount} critical alert{criticalCount > 1 ? 's' : ''} require attention
            </p>
          </div>
        )}
      </CardHeader>
      <CardContent className="pt-0">
        <ScrollArea className="h-[calc(100vh-320px)] pr-2">
          {alerts.length === 0 ? (
            <div className="text-center py-8 text-muted-foreground">
              <Bell className="w-12 h-12 mx-auto mb-3 opacity-20" />
              <p className="text-sm">No active alerts</p>
            </div>
          ) : (
            alerts.map((alert) => (
              <AlertItem key={alert.id} alert={alert} formatTime={formatTime} />
            ))
          )}
        </ScrollArea>
      </CardContent>
    </Card>
  );
}
