# Frontend Deployment Guide

## 🚀 Deployment Options

### 1. Docker Compose (Recommended)
```bash
# From project root
docker-compose up frontend

# With rebuild
docker-compose up --build frontend

# Production mode
docker-compose -f docker-compose.prod.yml up frontend
```

### 2. Local Development
```bash
# Install dependencies
npm install

# Start development server
npm run dev

# Available at: http://localhost:5173
```

### 3. Production Build
```bash
# Create production build
npm run build

# Preview production build
npm run preview

# Serve with static server
npx serve dist
```

## 🔧 Environment Configuration

### Development (.env.local)
```bash
VITE_API_URL=http://localhost:8080
NODE_ENV=development
```

### Docker (.env.docker)
```bash
VITE_API_URL=http://backend:8080
NODE_ENV=development
```

### Production (.env.production)
```bash
VITE_API_URL=https://your-api-domain.com
NODE_ENV=production
```

## 📦 Build Process

### Development Build
```bash
npm run build:dev
# - Source maps included
# - Development optimizations
# - Faster build time
```

### Production Build
```bash
npm run build
# - Minified code
# - Tree shaking
# - Optimized assets
# - No source maps
```

## 🐳 Docker Deployment

### Dockerfile (Multi-stage)
```dockerfile
# Build stage
FROM node:18-alpine as builder
WORKDIR /app
COPY package*.json ./
RUN npm ci --only=production
COPY . .
RUN npm run build

# Production stage
FROM nginx:alpine
COPY --from=builder /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/nginx.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

### Docker Commands
```bash
# Build image
docker build -t iot-frontend .

# Run container
docker run -p 5173:80 iot-frontend

# With environment variables
docker run -p 5173:80 -e VITE_API_URL=http://api.example.com iot-frontend
```

## ☁️ Cloud Deployment

### Vercel
```bash
# Install Vercel CLI
npm i -g vercel

# Deploy
vercel

# Production deployment
vercel --prod
```

### Netlify
```bash
# Install Netlify CLI
npm i -g netlify-cli

# Deploy
netlify deploy

# Production deployment
netlify deploy --prod
```

### AWS S3 + CloudFront
```bash
# Build for production
npm run build

# Upload to S3
aws s3 sync dist/ s3://your-bucket-name

# Invalidate CloudFront
aws cloudfront create-invalidation --distribution-id YOUR_ID --paths "/*"
```

## 🔍 Health Checks

### Application Health
```bash
# Check if app is running
curl http://localhost:5173

# Check API connectivity
curl http://localhost:5173/api/health
```

### Docker Health Check
```dockerfile
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
  CMD curl -f http://localhost:80 || exit 1
```

## 📊 Performance Optimization

### Build Optimization
```bash
# Analyze bundle size
npm run build
npx vite-bundle-analyzer dist

# Check for unused dependencies
npx depcheck
```

### Runtime Optimization
- Enable gzip compression
- Set proper cache headers
- Use CDN for static assets
- Implement service worker for caching

## 🔒 Security Configuration

### Content Security Policy
```html
<meta http-equiv="Content-Security-Policy" 
      content="default-src 'self'; 
               connect-src 'self' ws://localhost:* http://localhost:*; 
               script-src 'self' 'unsafe-inline';">
```

### Environment Variables Security
```bash
# Never commit sensitive data
# Use .env.example for documentation
# Validate environment variables at build time
```

## 🚨 Troubleshooting

### Common Issues

1. **Build Fails**
   ```bash
   # Clear cache and reinstall
   npm run clean
   rm -rf node_modules package-lock.json
   npm install
   ```

2. **SSE Connection Issues**
   ```bash
   # Check API URL
   echo $VITE_API_URL
   
   # Test backend connectivity
   curl http://localhost:8080/actuator/health
   ```

3. **Docker Issues**
   ```bash
   # Rebuild without cache
   docker-compose build --no-cache frontend
   
   # Check container logs
   docker logs iot-frontend
   ```

### Debug Mode
```bash
# Enable debug logging
DEBUG=* npm run dev

# Check environment variables
npm run dev -- --debug
```

## 📈 Monitoring

### Performance Monitoring
```javascript
// Web Vitals
import { getCLS, getFID, getFCP, getLCP, getTTFB } from 'web-vitals';

getCLS(console.log);
getFID(console.log);
getFCP(console.log);
getLCP(console.log);
getTTFB(console.log);
```

### Error Tracking
```javascript
// Global error handler
window.addEventListener('error', (event) => {
  console.error('Global Error:', event.error);
  // Send to monitoring service (Sentry, LogRocket, etc.)
});
```

## 🔄 CI/CD Pipeline

### GitHub Actions Example
```yaml
name: Deploy Frontend
on:
  push:
    branches: [main]
    paths: ['frontend/**']

jobs:
  deploy:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      
      - name: Setup Node.js
        uses: actions/setup-node@v3
        with:
          node-version: '18'
          cache: 'npm'
          cache-dependency-path: frontend/package-lock.json
      
      - name: Install dependencies
        run: cd frontend && npm ci
      
      - name: Run tests
        run: cd frontend && npm test
      
      - name: Build
        run: cd frontend && npm run build
        env:
          VITE_API_URL: ${{ secrets.API_URL }}
      
      - name: Deploy
        run: # Your deployment command
```

## 📋 Deployment Checklist

### Pre-deployment
- [ ] Environment variables configured
- [ ] Build completes successfully
- [ ] All tests pass
- [ ] Performance audit completed
- [ ] Security scan completed
- [ ] Dependencies updated

### Post-deployment
- [ ] Application loads correctly
- [ ] API connectivity verified
- [ ] SSE connections working
- [ ] All features functional
- [ ] Performance metrics acceptable
- [ ] Error monitoring active

## 🔧 Maintenance

### Regular Tasks
```bash
# Update dependencies
npm update

# Security audit
npm audit
npm audit fix

# Clean up
npm run clean
docker system prune
```

### Monitoring
- Check application logs
- Monitor performance metrics
- Review error reports
- Update dependencies regularly