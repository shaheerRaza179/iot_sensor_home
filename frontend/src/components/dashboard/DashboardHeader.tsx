import { useState } from 'react';
import { Home, LogOut, Moon, Sun, Volume2, VolumeX } from 'lucide-react';
import { Switch } from '@/components/ui/switch';
import { Button } from '@/components/ui/button';
import type { HomeMode } from '@/types/iot';

interface DashboardHeaderProps {
  homeMode: HomeMode;
  onHomeModeChange: (mode: HomeMode) => void;
  lastUpdated: Date;
}

export function DashboardHeader({ homeMode, onHomeModeChange, lastUpdated }: DashboardHeaderProps) {
  const [soundEnabled, setSoundEnabled] = useState(true);
  const [darkMode, setDarkMode] = useState(true);

  const formatLastUpdated = (date: Date) => {
    const now = new Date();
    const isToday = date.toDateString() === now.toDateString();
    
    if (isToday) {
      return date.toLocaleTimeString();
    } else {
      return `${date.toLocaleDateString()} ${date.toLocaleTimeString()}`;
    }
  };

  return (
    <header className="bg-card/80 backdrop-blur-sm border-b border-border px-6 py-4">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-4">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-xl bg-primary/20 flex items-center justify-center">
              <Home className="w-5 h-5 text-primary" />
            </div>
            <div>
              <h1 className="text-xl font-bold text-foreground">IoT Home Automation Hub</h1>
              <div className="flex items-center gap-2 text-sm text-muted-foreground">
                <span className="flex items-center gap-1.5">
                  <span className="w-2 h-2 rounded-full bg-status-normal animate-pulse glow-green" />
                  LIVE
                </span>
                <span className="text-border">•</span>
                <span>Last updated: {formatLastUpdated(lastUpdated)}</span>
              </div>
            </div>
          </div>
        </div>

        <div className="flex items-center gap-6">
          {/* Home/Away Mode Toggle */}
          <div className="flex items-center gap-3 bg-secondary/50 rounded-lg px-4 py-2">
            <Home className="w-4 h-4 text-muted-foreground" />
            <span className="text-sm font-medium">
              {homeMode === 'HOME' ? 'Home' : 'Away'}
            </span>
            <Switch
              checked={homeMode === 'AWAY'}
              onCheckedChange={(checked) => onHomeModeChange(checked ? 'AWAY' : 'HOME')}
            />
            <LogOut className="w-4 h-4 text-muted-foreground" />
          </div>

          {/* Sound Toggle */}
          <Button
            variant="ghost"
            size="icon"
            onClick={() => setSoundEnabled(!soundEnabled)}
            className="text-muted-foreground hover:text-foreground"
          >
            {soundEnabled ? <Volume2 className="w-5 h-5" /> : <VolumeX className="w-5 h-5" />}
          </Button>

          {/* Dark Mode Toggle */}
          <Button
            variant="ghost"
            size="icon"
            onClick={() => setDarkMode(!darkMode)}
            className="text-muted-foreground hover:text-foreground"
          >
            {darkMode ? <Moon className="w-5 h-5" /> : <Sun className="w-5 h-5" />}
          </Button>
        </div>
      </div>
    </header>
  );
}
