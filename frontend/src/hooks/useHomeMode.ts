import { useState, useEffect } from 'react';
import type { HomeMode } from '@/types/iot';

const API_BASE_URL = 'http://localhost:8080';

interface HomeModeResponse {
  mode: string;
  updatedAt: string;
  status: string;
}

export function useHomeMode() {
  const [homeMode, setHomeMode] = useState<HomeMode>('HOME');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // Fetch current home mode on mount
  useEffect(() => {
    fetchCurrentMode();
  }, []);

  const fetchCurrentMode = async () => {
    try {
      setLoading(true);
      const response = await fetch(`${API_BASE_URL}/api/home-mode/current`);
      if (!response.ok) throw new Error('Failed to fetch home mode');
      
      const data: HomeModeResponse = await response.json();
      setHomeMode(data.mode as HomeMode);
      setError(null);
    } catch (err) {
      console.error('Error fetching home mode:', err);
      setError('Failed to fetch home mode');
    } finally {
      setLoading(false);
    }
  };

  const changeMode = async (newMode: HomeMode) => {
    try {
      setLoading(true);
      const response = await fetch(`${API_BASE_URL}/api/home-mode/change`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ mode: newMode }),
      });

      if (!response.ok) throw new Error('Failed to change home mode');
      
      const data: HomeModeResponse = await response.json();
      setHomeMode(data.mode as HomeMode);
      setError(null);
      
      console.log(`🏠 Home mode changed to: ${data.mode}`);
    } catch (err) {
      console.error('Error changing home mode:', err);
      setError('Failed to change home mode');
    } finally {
      setLoading(false);
    }
  };

  return {
    homeMode,
    loading,
    error,
    changeMode,
    refreshMode: fetchCurrentMode,
  };
}