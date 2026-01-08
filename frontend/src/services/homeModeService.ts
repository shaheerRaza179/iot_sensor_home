import type { HomeMode } from '@/types/iot';

const API_BASE_URL = 'http://localhost:8080/api';

export interface HomeModeResponse {
  id: number;
  mode: HomeMode;
  updatedAt: string;
}

export interface HomeModeRequest {
  mode: HomeMode;
}

export class HomeModeService {
  static async getCurrentMode(): Promise<HomeMode> {
    try {
      const response = await fetch(`${API_BASE_URL}/home-mode/current`);
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }
      const data: HomeModeResponse = await response.json();
      return data.mode;
    } catch (error) {
      console.error('Failed to fetch current home mode:', error);
      return 'HOME'; // Default fallback
    }
  }

  static async setMode(mode: HomeMode): Promise<boolean> {
    try {
      const response = await fetch(`${API_BASE_URL}/home-mode/change`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ mode } as HomeModeRequest),
      });
      
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }
      
      console.log(`🏠 Home mode changed to: ${mode}`);
      return true;
    } catch (error) {
      console.error('Failed to set home mode:', error);
      return false;
    }
  }
}