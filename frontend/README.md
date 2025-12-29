# IoT Sensor Hub - Frontend

A modern React-based dashboard for real-time IoT sensor monitoring and alerting system.

## 🚀 Features

- **Real-time Data Streaming**: Server-Sent Events (SSE) for live sensor updates
- **Interactive Dashboard**: Room-based sensor monitoring with visual indicators
- **Alert Management**: Real-time alerts with severity levels and notifications
- **Responsive Design**: Mobile-friendly interface using Tailwind CSS
- **Modern UI Components**: Built with Radix UI and shadcn/ui components
- **Type Safety**: Full TypeScript implementation

## 📁 Project Structure

```
frontend/
├── public/                 # Static assets
│   ├── favicon.ico
│   ├── placeholder.svg
│   └── robots.txt
├── src/
│   ├── components/         # Reusable UI components
│   │   ├── dashboard/      # Dashboard-specific components
│   │   │   ├── AlertsSidebar.tsx
│   │   │   ├── ConnectionStatusBar.tsx
│   │   │   ├── DashboardHeader.tsx
│   │   │   ├── RoomCard.tsx
│   │   │   ├── StatsCards.tsx
│   │   │   └── TrendCharts.tsx
│   │   ├── ui/            # Base UI components (shadcn/ui)
│   │   └── TestPanel.tsx  # Development testing component
│   ├── hooks/             # Custom React hooks
│   │   ├── useSSE.ts      # Server-Sent Events hook
│   │   └── use-toast.ts   # Toast notifications hook
│   ├── lib/               # Utility functions
│   │   └── utils.ts       # Common utilities
│   ├── pages/             # Page components
│   │   ├── Index.tsx      # Main dashboard page
│   │   └── NotFound.tsx   # 404 error page
│   ├── types/             # TypeScript type definitions
│   │   └── iot.ts         # IoT-specific types
│   ├── App.tsx            # Main application component
│   ├── index.css          # Global styles
│   ├── main.tsx           # Application entry point
│   └── vite-env.d.ts      # Vite type definitions
├── .env.docker            # Docker environment variables
├── .env.local             # Local development environment variables
├── .gitignore             # Git ignore rules
├── components.json        # shadcn/ui configuration
├── eslint.config.js       # ESLint configuration
├── index.html             # HTML template
├── package.json           # Dependencies and scripts
├── postcss.config.js      # PostCSS configuration
├── tailwind.config.ts     # Tailwind CSS configuration
├── tsconfig.json          # TypeScript configuration
├── tsconfig.app.json      # App-specific TypeScript config
├── tsconfig.node.json     # Node-specific TypeScript config
└── vite.config.ts         # Vite build configuration
```

## 🛠️ Technology Stack

- **Framework**: React 18 with TypeScript
- **Build Tool**: Vite
- **Styling**: Tailwind CSS
- **UI Components**: Radix UI + shadcn/ui
- **State Management**: React hooks (useState, useEffect)
- **Real-time Communication**: Server-Sent Events (SSE)
- **Routing**: React Router DOM
- **Data Fetching**: React Query (TanStack Query)
- **Charts**: Recharts
- **Icons**: Lucide React

## 🔧 Environment Configuration

### Local Development (.env.local)
```bash
VITE_API_URL=http://localhost:8080
```

### Docker Environment (.env.docker)
```bash
VITE_API_URL=http://backend:8080
```

## 🚀 Getting Started

### Prerequisites
- Node.js 18+ 
- npm or yarn

### Local Development
```bash
# Install dependencies
npm install

# Start development server
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview
```

### Docker Development
```bash
# Run with Docker Compose (from project root)
docker-compose up frontend
```

## 📊 Dashboard Components

### 1. **DashboardHeader**
- Home mode toggle (HOME/AWAY)
- Last updated timestamp
- System status indicators

### 2. **StatsCards**
- Total sensors count
- Active sensors count
- Total alerts count
- Critical alerts count
- Rooms with alerts count

### 3. **RoomCard**
- Room-specific sensor display
- Temperature, humidity, gas, smoke, motion sensors
- Visual status indicators (normal/warning/critical)
- Real-time value updates

### 4. **AlertsSidebar**
- Real-time alert notifications
- Severity-based color coding
- Alert timestamps and descriptions
- Clear all alerts functionality

### 5. **TrendCharts**
- Historical sensor data visualization
- Room-based temperature trends
- Interactive charts with Recharts

### 6. **ConnectionStatusBar**
- Backend connection status
- SSE stream status (sensors/alerts)
- Connection health indicators

## 🔌 Real-time Data Flow

### Server-Sent Events (SSE)
The frontend uses SSE to receive real-time updates from the backend:

```typescript
// useSSE.ts hook handles:
1. Connection to /stream/sensors endpoint
2. Connection to /stream/alerts endpoint
3. Automatic reconnection on failures
4. Data parsing and state management
```

### Data Types
```typescript
interface SensorReading {
  id: string;
  room: RoomName;
  type: SensorType;
  value: number | boolean;
  unit: string;
  status: 'normal' | 'warning' | 'critical';
  lastUpdated: Date;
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

## 🎨 UI/UX Features

### Responsive Design
- Mobile-first approach
- Adaptive layouts for different screen sizes
- Touch-friendly interactions

### Visual Indicators
- Color-coded sensor status (green/yellow/red)
- Real-time animations for data updates
- Loading states and error handling

### Accessibility
- ARIA labels and roles
- Keyboard navigation support
- Screen reader compatibility

## 🧪 Testing & Development

### Test Panel
Development testing component with manual triggers:
- **Test SSE**: Direct SSE data injection
- **Test Sensor**: Kafka pipeline testing
- **Test Alert**: Alert generation testing

### Debug Information
Debug bar showing:
- Active sensor count
- Alert count
- Connection status
- API endpoint being used

## 🔧 Configuration Files

### Vite Configuration (vite.config.ts)
```typescript
- React SWC plugin for fast refresh
- Path aliases (@/ for src/)
- Development server configuration
- Component tagging for development
```

### Tailwind Configuration (tailwind.config.ts)
```typescript
- Custom color scheme
- Component-specific styling
- Responsive breakpoints
- Animation utilities
```

### TypeScript Configuration
- Strict type checking
- Path mapping
- Modern ES features
- Build optimizations

## 🚀 Deployment

### Development
```bash
npm run dev
# Runs on http://localhost:5173
```

### Production Build
```bash
npm run build
npm run preview
```

### Docker Deployment
```bash
# Included in docker-compose.yml
docker-compose up frontend
```

## 🔍 Troubleshooting

### Common Issues

1. **SSE Connection Failed**
   - Check backend is running on correct port
   - Verify CORS configuration
   - Check network connectivity

2. **No Real-time Updates**
   - Verify SSE connections in browser dev tools
   - Check backend logs for data generation
   - Ensure correct API URL in environment

3. **Build Errors**
   - Clear node_modules and reinstall
   - Check TypeScript errors
   - Verify all dependencies are installed

### Debug Tools
- Browser Developer Tools (Network tab for SSE)
- React Developer Tools
- Console logs for connection status
- Test panel for manual data injection

## 📝 Development Guidelines

### Code Style
- Use TypeScript for all components
- Follow React hooks patterns
- Implement proper error boundaries
- Use semantic HTML elements

### Component Structure
- Keep components small and focused
- Use custom hooks for complex logic
- Implement proper prop types
- Follow naming conventions

### Performance
- Lazy load components when possible
- Optimize re-renders with useMemo/useCallback
- Implement proper loading states
- Handle large data sets efficiently

## 🤝 Contributing

1. Follow the existing code structure
2. Add proper TypeScript types
3. Include error handling
4. Test real-time functionality
5. Update documentation as needed

## 📄 License

This project is part of the IoT Sensor Hub system.