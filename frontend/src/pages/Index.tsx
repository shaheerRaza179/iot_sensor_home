import { useState, useMemo } from 'react';
import { DashboardHeader } from '@/components/dashboard/DashboardHeader';
import { StatsCards } from '@/components/dashboard/StatsCards';
import { RoomCard } from '@/components/dashboard/RoomCard';
import { AlertsSidebar } from '@/components/dashboard/AlertsSidebar';
import { TrendCharts } from '@/components/dashboard/TrendCharts';
import { ConnectionStatusBar } from '@/components/dashboard/ConnectionStatusBar';
import { useSSE } from '@/hooks/useSSE';
import type { HomeMode, RoomData, DashboardOverview } from '@/types/iot';
import { ROOMS } from '@/types/iot';

const Index = () => {
  const [homeMode, setHomeMode] = useState<HomeMode>('HOME');
  const { sensors, alerts, connectionStatus, clearAlerts } = useSSE();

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
        onHomeModeChange={setHomeMode}
        lastUpdated={lastUpdated}
      />
      
      {/* Temporary Debug Info */}
      <div className="bg-blue-100 p-2 text-xs text-black border-b">
        <div className="flex gap-4">
          <span>Sensors: {sensors.size}</span>
          <span>Alerts: {alerts.length}</span>
          <span>Backend: {connectionStatus.backend}</span>
          <span>Sensor Stream: {connectionStatus.sensors}</span>
          <span>Alert Stream: {connectionStatus.alerts}</span>
          <span>API URL: {import.meta.env.VITE_API_URL || 'http://localhost:8080'}</span>
        </div>
        {sensors.size > 0 && (
          <div className="mt-1">
            Latest sensors: {Array.from(sensors.values()).slice(0, 3).map(s => `${s.room}-${s.type}:${s.value}`).join(', ')}
          </div>
        )}
      </div>
      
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
          <TrendCharts sensors={sensors} />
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
