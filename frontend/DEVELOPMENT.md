# Frontend Development Guide

## 🚀 Quick Start

### Local Development Setup
```bash
# 1. Install dependencies
npm install

# 2. Copy environment file
cp .env.local .env

# 3. Start development server
npm run dev

# 4. Open browser
# http://localhost:5173
```

### Docker Development Setup
```bash
# From project root directory
docker-compose up frontend

# Frontend will be available at:
# http://localhost:5173
```

## 🔧 Available Scripts

```bash
# Development
npm run dev          # Start dev server with hot reload
npm run build        # Build for production
npm run preview      # Preview production build
npm run lint         # Run ESLint

# Type checking
npx tsc --noEmit     # Check TypeScript types
```

## 🏗️ Architecture Overview

### Component Hierarchy
```
App.tsx
├── BrowserRouter
├── QueryClientProvider
├── TooltipProvider
└── Routes
    ├── Index.tsx (Main Dashboard)
    │   ├── DashboardHeader
    │   ├── TestPanel (dev only)
    │   ├── StatsCards
    │   ├── RoomCard[] (for each room)
    │   ├── TrendCharts
    │   ├── AlertsSidebar
    │   └── ConnectionStatusBar
    └── NotFound.tsx
```

### Data Flow
```
Backend SSE → useSSE Hook → React State → UI Components
```

## 🔌 Real-time Data Integration

### SSE Connection Management
```typescript
// useSSE.ts handles:
1. Connection establishment
2. Automatic reconnection
3. Data parsing and validation
4. State management
5. Error handling
```

### Connection States
- `connecting` - Initial connection attempt
- `connected` - Successfully connected and receiving data
- `disconnected` - Connection lost or failed

### Data Processing Pipeline
```typescript
SSE Event → JSON Parse → Type Validation → State Update → UI Render
```

## 🎨 Styling Guidelines

### Tailwind CSS Classes
```typescript
// Status Colors
'text-green-600'    // Normal status
'text-yellow-600'   // Warning status  
'text-red-600'      // Critical status

// Background Colors
'bg-green-50'       // Normal background
'bg-yellow-50'      // Warning background
'bg-red-50'         // Critical background

// Component Spacing
'p-4'               // Standard padding
'gap-4'             // Standard gap
'space-y-4'         // Vertical spacing
```

### Component Patterns
```typescript
// Standard component structure
export function ComponentName({ prop1, prop2 }: Props) {
  const [state, setState] = useState();
  
  return (
    <div className="container-classes">
      <h2 className="heading-classes">Title</h2>
      <div className="content-classes">
        {/* Content */}
      </div>
    </div>
  );
}
```

## 🔍 Debugging & Testing

### Debug Information
The debug bar shows:
- Sensor count
- Alert count  
- Connection status
- API URL being used

### Manual Testing
Use the Test Panel buttons:
```typescript
// Test SSE directly
POST /test/sse

// Test Kafka pipeline  
POST /test/sensor

// Test alert generation
POST /test/high-temp
```

### Browser DevTools
1. **Network Tab**: Monitor SSE connections
2. **Console**: View connection logs and errors
3. **React DevTools**: Inspect component state
4. **Application Tab**: Check local storage

### Common Debug Scenarios
```typescript
// Check SSE connection
console.log('SSE Status:', connectionStatus);

// Monitor incoming data
console.log('Sensor Data:', sensors);
console.log('Alert Data:', alerts);

// Verify API URL
console.log('API Base:', API_BASE);
```

## 📊 Component Development

### Creating New Components
```typescript
// 1. Create component file
// src/components/MyComponent.tsx

import { ComponentProps } from '@/types/iot';

interface MyComponentProps {
  data: ComponentProps;
  onAction: () => void;
}

export function MyComponent({ data, onAction }: MyComponentProps) {
  return (
    <div className="p-4 border rounded-lg">
      {/* Component content */}
    </div>
  );
}

// 2. Add to parent component
import { MyComponent } from '@/components/MyComponent';

// 3. Use in JSX
<MyComponent data={data} onAction={handleAction} />
```

### State Management Patterns
```typescript
// Local state for UI interactions
const [isOpen, setIsOpen] = useState(false);

// Derived state from props/context
const filteredData = useMemo(() => 
  data.filter(item => item.status === 'active'), [data]
);

// Effect for side effects
useEffect(() => {
  // Setup/cleanup logic
}, [dependencies]);
```

## 🔧 Configuration

### Environment Variables
```bash
# .env.local (development)
VITE_API_URL=http://localhost:8080

# .env.docker (container)  
VITE_API_URL=http://backend:8080
```

### TypeScript Configuration
```json
// tsconfig.json highlights
{
  "compilerOptions": {
    "strict": true,
    "baseUrl": ".",
    "paths": {
      "@/*": ["./src/*"]
    }
  }
}
```

### Vite Configuration
```typescript
// vite.config.ts highlights
export default defineConfig({
  plugins: [react(), componentTagger()],
  resolve: {
    alias: { "@": path.resolve(__dirname, "./src") }
  },
  server: {
    host: "0.0.0.0",
    port: 5173
  }
});
```

## 🚨 Error Handling

### SSE Error Recovery
```typescript
// Automatic reconnection on errors
sseEventSource.onerror = (error) => {
  console.error('SSE Error:', error);
  // Reconnect after 3 seconds
  setTimeout(reconnect, 3000);
};
```

### Component Error Boundaries
```typescript
// Wrap components in error boundaries
<ErrorBoundary fallback={<ErrorFallback />}>
  <MyComponent />
</ErrorBoundary>
```

### Network Error Handling
```typescript
// Fetch with timeout and retry
const fetchWithRetry = async (url: string, retries = 3) => {
  try {
    const response = await fetch(url, { 
      signal: AbortSignal.timeout(5000) 
    });
    return response;
  } catch (error) {
    if (retries > 0) {
      return fetchWithRetry(url, retries - 1);
    }
    throw error;
  }
};
```

## 📱 Responsive Design

### Breakpoint Strategy
```typescript
// Tailwind breakpoints
'sm:'   // 640px+  (mobile landscape)
'md:'   // 768px+  (tablet)  
'lg:'   // 1024px+ (desktop)
'xl:'   // 1280px+ (large desktop)
```

### Mobile-First Approach
```typescript
// Base styles for mobile, then enhance for larger screens
<div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3">
  {/* Responsive grid */}
</div>
```

## 🔄 Performance Optimization

### React Optimization
```typescript
// Memoize expensive calculations
const expensiveValue = useMemo(() => 
  heavyCalculation(data), [data]
);

// Memoize callbacks
const handleClick = useCallback(() => {
  // Handler logic
}, [dependencies]);

// Lazy load components
const LazyComponent = lazy(() => import('./LazyComponent'));
```

### Bundle Optimization
```typescript
// Code splitting by route
const Dashboard = lazy(() => import('./pages/Dashboard'));
const Settings = lazy(() => import('./pages/Settings'));
```

## 🧪 Testing Strategy

### Unit Testing Setup
```bash
# Install testing dependencies
npm install -D @testing-library/react @testing-library/jest-dom vitest
```

### Component Testing
```typescript
// Example test structure
import { render, screen } from '@testing-library/react';
import { MyComponent } from './MyComponent';

test('renders component correctly', () => {
  render(<MyComponent data={mockData} />);
  expect(screen.getByText('Expected Text')).toBeInTheDocument();
});
```

### Integration Testing
```typescript
// Test SSE integration
test('receives real-time updates', async () => {
  // Mock SSE connection
  // Trigger data update
  // Assert UI updates
});
```

## 📦 Build & Deployment

### Production Build
```bash
# Create optimized build
npm run build

# Output directory: dist/
# - Minified JavaScript
# - Optimized CSS  
# - Static assets
```

### Docker Build
```dockerfile
# Multi-stage build for production
FROM node:18-alpine as builder
WORKDIR /app
COPY package*.json ./
RUN npm ci --only=production

FROM nginx:alpine
COPY --from=builder /app/dist /usr/share/nginx/html
```

## 🔍 Monitoring & Analytics

### Performance Monitoring
```typescript
// Web Vitals tracking
import { getCLS, getFID, getFCP, getLCP, getTTFB } from 'web-vitals';

getCLS(console.log);
getFID(console.log);
getFCP(console.log);
getLCP(console.log);
getTTFB(console.log);
```

### Error Tracking
```typescript
// Global error handler
window.addEventListener('error', (event) => {
  console.error('Global Error:', event.error);
  // Send to monitoring service
});
```

## 🤝 Code Review Checklist

- [ ] TypeScript types are properly defined
- [ ] Components are properly memoized if needed
- [ ] Error handling is implemented
- [ ] Responsive design is tested
- [ ] Accessibility attributes are added
- [ ] Performance impact is considered
- [ ] Code follows project conventions
- [ ] Tests are written for new features