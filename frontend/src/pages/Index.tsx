import { useState, useMemo, useEffect } from 'react';
import { DashboardHeader } from '@/components/dashboard/DashboardHeader';
import { StatsCards } from '@/components/dashboard/StatsCards';
import { RoomCard } from '@/components/dashboard/RoomCard';
import { AlertsSidebar } from '@/components/dashboard/AlertsSidebar';
import { TrendCharts } from '@/components/dashboard/TrendCharts';
import { ConnectionStatusBar } from '@/components/dashboard/ConnectionStatusBar';
import { useSSE } from '@/hooks/useSSE';
import { HomeModeService } from '@/services/homeModeService';
import { toast } from 'sonner';
import type { HomeMode, RoomData, DashboardOverview } from '@/types/iot';
import { ROOMS } from '@/types/iot';

const Index = () => {
  const [homeMode, setHomeMode] = useState<HomeMode>('HOME');
  const { sensors, alerts, connectionStatus, clearAlerts } = useSSE();

  // Fetch current home mode on mount
  useEffect(() => {
    const fetchHomeMode = async () => {
      const mode = await HomeModeService.getCurrentMode();
      setHomeMode(mode);
      console.log('🏠 Current home mode:', mode);
    };
    fetchHomeMode();
  }, []);

  // Handle home mode change with API call
  const handleHomeModeChange = async (newMode: HomeMode) => {
    const success = await HomeModeService.setMode(newMode);
    if (success) {
      setHomeMode(newMode);
      toast.success(`Home mode changed to ${newMode}`, {
        description: newMode === 'AWAY' 
          ? '🔒 Security mode activated - Motion alerts enabled' 
          : '🏠 Home mode - Motion alerts disabled',
      });
    } else {
      toast.error('Failed to change home mode');
    }
  };

  const lastUpdated = useMemo(() => {
    const latestSensor = Array.from(sensors.values()).reduce((latest, sensor) => {
      return sensor.lastUpdated > latest ? sensor.lastUpdated : latest;
    }, new Date(0));
    return latestSensor.getTime() > 0 ? latestSensor : new Date();
  }, [sensors]);

  const roomsData: RoomData[] = useMemo(() => {
    return ROOMS.map((roomName) => {
      const roomSensors = Array.from(sensors.values()).filter(s => s.room === roomName);
      const tempSensor = roomSensors.find(s => s.type === 'temperature');
      const averageTemp = tempSensor && typeof tempSensor.value === 'number' ? tempSensor.value : 22;
      
      return {
        name: roomName,
        sensors: roomSensors,
        averageTemp,
        activeSensors: roomSensors.length,
      };
    });
  }, [sensors]);

  const overview: DashboardOverview = useMemo(() => {
    const allSensors = Array.from(sensors.values());
    const roomsWithAlerts = new Set(
      allSensors.filter(s => s.status !== 'normal').map(s => s.room)
    ).size;

    return {
      totalSensors: 50,
      activeSensors: allSensors.length,
      totalAlerts: alerts.length,
      criticalAlerts: alerts.filter(a => a.severity === 'CRITICAL').length,
      homeMode,
      roomsWithAlerts,
    };
  }, [sensors, alerts, homeMode]);

  return (
    <div className="min-h-screen flex flex-col">
      <DashboardHeader 
        homeMode={homeMode} 
        onHomeModeChange={handleHomeModeChange}
        lastUpdated={lastUpdated}
      />
      
      <div className="flex-1 flex">
        {/* Main Content */}
        <main className="flex-1 p-6 space-y-6 overflow-auto">
          {/* Stats Overview */}
          <StatsCards overview={overview} />

          {/* Rooms Grid */}
          <section>
            <h2 className="text-lg font-semibold text-foreground mb-4">Room Sensors</h2>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-5 gap-4">
              {roomsData.map((room) => (
                <RoomCard key={room.name} room={room} />
              ))}
            </div>
          </section>

          {/* Trend Charts */}
          <TrendCharts />
        </main>

        {/* Alerts Sidebar */}
        <aside className="w-80 border-l border-border p-4 hidden lg:block">
          <AlertsSidebar alerts={alerts} onClearAll={clearAlerts} />
        </aside>
      </div>

      <ConnectionStatusBar status={connectionStatus} />
    </div>
  );
};

export default Index;
