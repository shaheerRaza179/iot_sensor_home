# Frontend Components Documentation

## 📋 Component Overview

This document provides detailed information about all React components in the IoT Sensor Hub frontend.

## 🏠 Dashboard Components

### DashboardHeader
**Location**: `src/components/dashboard/DashboardHeader.tsx`

**Purpose**: Main header with home mode toggle and system status

**Props**:
```typescript
interface DashboardHeaderProps {
  homeMode: HomeMode;
  onHomeModeChange: (mode: HomeMode) => void;
  lastUpdated: Date;
}
```

**Features**:
- Home/Away mode toggle
- Last updated timestamp
- System status indicator
- Responsive design

**Usage**:
```tsx
<DashboardHeader 
  homeMode={homeMode}
  onHomeModeChange={setHomeMode}
  lastUpdated={lastUpdated}
/>
```

---

### StatsCards
**Location**: `src/components/dashboard/StatsCards.tsx`

**Purpose**: Display system overview statistics

**Props**:
```typescript
interface StatsCardsProps {
  overview: DashboardOverview;
}

interface DashboardOverview {
  totalSensors: number;
  activeSensors: number;
  totalAlerts: number;
  criticalAlerts: number;
  homeMode: HomeMode;
  roomsWithAlerts: number;
}
```

**Features**:
- Total sensors count
- Active sensors count
- Alert statistics
- Visual indicators
- Responsive grid layout

**Usage**:
```tsx
<StatsCards overview={overview} />
```

---

### RoomCard
**Location**: `src/components/dashboard/RoomCard.tsx`

**Purpose**: Display sensors for a specific room

**Props**:
```typescript
interface RoomCardProps {
  room: RoomData;
}

interface RoomData {
  name: RoomName;
  sensors: SensorReading[];
  averageTemp: number;
  activeSensors: number;
}
```

**Features**:
- Room name and temperature
- Sensor list with values
- Status indicators (normal/warning/critical)
- Real-time updates
- Sensor type icons

**Usage**:
```tsx
{roomsData.map((room) => (
  <RoomCard key={room.name} room={room} />
))}
```

---

### AlertsSidebar
**Location**: `src/components/dashboard/AlertsSidebar.tsx`

**Purpose**: Display real-time alerts and notifications

**Props**:
```typescript
interface AlertsSidebarProps {
  alerts: Alert[];
  onClearAll: () => void;
}

interface Alert {
  id: string;
  type: AlertType;
  message: string;
  room: RoomName;
  timestamp: Date;
  severity: AlertSeverity;
  sensorId: string;
  value: number;
}
```

**Features**:
- Real-time alert display
- Severity-based color coding
- Timestamp formatting
- Clear all functionality
- Scrollable list

**Usage**:
```tsx
<AlertsSidebar alerts={alerts} onClearAll={clearAlerts} />
```

---

### TrendCharts
**Location**: `src/components/dashboard/TrendCharts.tsx`

**Purpose**: Display historical sensor data trends

**Features**:
- Temperature trend charts
- Room-based data visualization
- Interactive charts with Recharts
- Responsive design
- Time-based data points

**Usage**:
```tsx
<TrendCharts />
```

---

### ConnectionStatusBar
**Location**: `src/components/dashboard/ConnectionStatusBar.tsx`

**Purpose**: Show real-time connection status

**Props**:
```typescript
interface ConnectionStatusBarProps {
  status: ConnectionStatus;
}

interface ConnectionStatus {
  backend: 'connected' | 'disconnected' | 'connecting';
  sensors: 'connected' | 'disconnected' | 'connecting';
  alerts: 'connected' | 'disconnected' | 'connecting';
  activeSensorConnections: number;
  activeAlertConnections: number;
}
```

**Features**:
- Backend connection status
- SSE stream status
- Connection count display
- Color-coded indicators
- Real-time updates

**Usage**:
```tsx
<ConnectionStatusBar status={connectionStatus} />
```

## 🧪 Development Components

### TestPanel
**Location**: `src/components/TestPanel.tsx`

**Purpose**: Manual testing interface for development

**Features**:
- Test SSE connection directly
- Test Kafka sensor pipeline
- Test alert generation
- Result display
- Loading states

**API Endpoints**:
- `POST /test/sse` - Direct SSE test
- `POST /test/sensor` - Kafka pipeline test
- `POST /test/high-temp` - Alert generation test

**Usage**:
```tsx
<TestPanel />
```

## 📄 Page Components

### Index (Dashboard)
**Location**: `src/pages/Index.tsx`

**Purpose**: Main dashboard page layout

**Features**:
- Complete dashboard layout
- Real-time data integration
- Responsive design
- Debug information (development)
- Test panel (development)

**State Management**:
```typescript
const { sensors, alerts, connectionStatus, clearAlerts } = useSSE();
const [homeMode, setHomeMode] = useState<HomeMode>('HOME');
```

**Data Processing**:
```typescript
// Computed values
const lastUpdated = useMemo(() => { /* ... */ }, [sensors]);
const roomsData = useMemo(() => { /* ... */ }, [sensors]);
const overview = useMemo(() => { /* ... */ }, [sensors, alerts, homeMode]);
```

---

### NotFound
**Location**: `src/pages/NotFound.tsx`

**Purpose**: 404 error page

**Features**:
- User-friendly error message
- Navigation back to dashboard
- Consistent styling

## 🎣 Custom Hooks

### useSSE
**Location**: `src/hooks/useSSE.ts`

**Purpose**: Manage Server-Sent Events connections

**Return Type**:
```typescript
interface UseSSEResult {
  sensors: Map<string, SensorReading>;
  alerts: Alert[];
  connectionStatus: ConnectionStatus;
  clearAlerts: () => void;
}
```

**Features**:
- Automatic connection management
- Reconnection on failures
- Data parsing and validation
- State management
- Error handling

**Connection Management**:
```typescript
// Connects to two SSE endpoints
/stream/sensors  // Sensor data stream
/stream/alerts   // Alert data stream
```

**Usage**:
```tsx
const { sensors, alerts, connectionStatus, clearAlerts } = useSSE();
```

---

### use-toast
**Location**: `src/hooks/use-toast.ts`

**Purpose**: Toast notification management

**Features**:
- Toast creation and management
- Multiple toast types
- Auto-dismiss functionality
- Queue management

## 🎨 UI Components (shadcn/ui)

### Base Components
**Location**: `src/components/ui/`

These are pre-built components from shadcn/ui:

- **Button**: Various button styles and sizes
- **Card**: Container component with header/content/footer
- **Badge**: Status and category indicators
- **Separator**: Visual dividers
- **Toaster**: Toast notification container
- **Sonner**: Alternative toast system
- **Tooltip**: Hover information displays

### Component Variants
```typescript
// Button variants
<Button variant="default">Primary</Button>
<Button variant="secondary">Secondary</Button>
<Button variant="outline">Outline</Button>
<Button variant="ghost">Ghost</Button>

// Badge variants  
<Badge variant="default">Default</Badge>
<Badge variant="secondary">Secondary</Badge>
<Badge variant="destructive">Error</Badge>
<Badge variant="outline">Outline</Badge>
```

## 🔧 Component Patterns

### Standard Component Structure
```typescript
import { ComponentProps } from '@/types/iot';

interface MyComponentProps {
  data: ComponentProps;
  onAction?: () => void;
  className?: string;
}

export function MyComponent({ 
  data, 
  onAction, 
  className 
}: MyComponentProps) {
  // Hooks
  const [state, setState] = useState();
  
  // Computed values
  const computedValue = useMemo(() => {
    return processData(data);
  }, [data]);
  
  // Event handlers
  const handleClick = useCallback(() => {
    onAction?.();
  }, [onAction]);
  
  // Render
  return (
    <div className={cn("base-classes", className)}>
      <h2>Component Title</h2>
      <div>
        {/* Component content */}
      </div>
    </div>
  );
}
```

### Error Boundary Pattern
```typescript
import { ErrorBoundary } from 'react-error-boundary';

function ErrorFallback({ error, resetErrorBoundary }) {
  return (
    <div className="error-container">
      <h2>Something went wrong:</h2>
      <pre>{error.message}</pre>
      <button onClick={resetErrorBoundary}>Try again</button>
    </div>
  );
}

// Usage
<ErrorBoundary FallbackComponent={ErrorFallback}>
  <MyComponent />
</ErrorBoundary>
```

### Loading State Pattern
```typescript
function MyComponent({ data }: Props) {
  const [loading, setLoading] = useState(true);
  
  if (loading) {
    return <div className="animate-pulse">Loading...</div>;
  }
  
  return <div>{/* Component content */}</div>;
}
```

## 📊 Data Flow Patterns

### Props Down, Events Up
```typescript
// Parent component
function Parent() {
  const [data, setData] = useState();
  
  const handleUpdate = (newData) => {
    setData(newData);
  };
  
  return (
    <Child 
      data={data} 
      onUpdate={handleUpdate} 
    />
  );
}

// Child component
function Child({ data, onUpdate }) {
  const handleClick = () => {
    onUpdate(newData);
  };
  
  return <button onClick={handleClick}>Update</button>;
}
```

### Context Pattern (if needed)
```typescript
// Create context
const DataContext = createContext();

// Provider component
function DataProvider({ children }) {
  const [data, setData] = useState();
  
  return (
    <DataContext.Provider value={{ data, setData }}>
      {children}
    </DataContext.Provider>
  );
}

// Consumer hook
function useData() {
  const context = useContext(DataContext);
  if (!context) {
    throw new Error('useData must be used within DataProvider');
  }
  return context;
}
```

## 🎯 Performance Considerations

### Memoization
```typescript
// Expensive calculations
const expensiveValue = useMemo(() => {
  return heavyCalculation(data);
}, [data]);

// Event handlers
const handleClick = useCallback(() => {
  // Handler logic
}, [dependencies]);

// Component memoization
const MemoizedComponent = memo(MyComponent);
```

### Virtual Scrolling (for large lists)
```typescript
import { FixedSizeList as List } from 'react-window';

function VirtualizedList({ items }) {
  const Row = ({ index, style }) => (
    <div style={style}>
      {items[index]}
    </div>
  );
  
  return (
    <List
      height={600}
      itemCount={items.length}
      itemSize={50}
    >
      {Row}
    </List>
  );
}
```

## 🔍 Testing Components

### Component Testing
```typescript
import { render, screen, fireEvent } from '@testing-library/react';
import { MyComponent } from './MyComponent';

describe('MyComponent', () => {
  test('renders correctly', () => {
    render(<MyComponent data={mockData} />);
    expect(screen.getByText('Expected Text')).toBeInTheDocument();
  });
  
  test('handles click events', () => {
    const handleClick = jest.fn();
    render(<MyComponent onAction={handleClick} />);
    
    fireEvent.click(screen.getByRole('button'));
    expect(handleClick).toHaveBeenCalled();
  });
});
```

### Integration Testing
```typescript
test('dashboard integration', async () => {
  render(<Dashboard />);
  
  // Wait for data to load
  await waitFor(() => {
    expect(screen.getByText('Sensors: 25')).toBeInTheDocument();
  });
  
  // Test interactions
  fireEvent.click(screen.getByText('Test SSE'));
  
  // Assert results
  await waitFor(() => {
    expect(screen.getByText('SSE Test: success')).toBeInTheDocument();
  });
});
```

## 📱 Responsive Design Guidelines

### Breakpoint Usage
```typescript
// Mobile first approach
<div className="
  grid grid-cols-1          // Mobile: 1 column
  sm:grid-cols-2           // Small: 2 columns  
  md:grid-cols-3           // Medium: 3 columns
  lg:grid-cols-4           // Large: 4 columns
  xl:grid-cols-5           // XL: 5 columns
">
```

### Component Responsiveness
```typescript
// Hide/show based on screen size
<div className="hidden lg:block">Desktop only</div>
<div className="block lg:hidden">Mobile only</div>

// Responsive spacing
<div className="p-2 md:p-4 lg:p-6">Responsive padding</div>

// Responsive text
<h1 className="text-lg md:text-xl lg:text-2xl">Responsive heading</h1>
```

This documentation covers all major components in the frontend application. Each component is designed to be reusable, maintainable, and follows React best practices.