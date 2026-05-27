import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  resolve: {
    extensions: ['.jsx', '.js', '.json'],
  },
  server: {
    port: 3000,
    open: true,
    proxy: {
      '/auth':        { target: 'http://localhost:8080', changeOrigin: true },
      '/mood':        { target: 'http://localhost:8080', changeOrigin: true },
      '/assessment':  { target: 'http://localhost:8080', changeOrigin: true },
      '/appointment': { target: 'http://localhost:8080', changeOrigin: true },
      '/counselor':   { target: 'http://localhost:8080', changeOrigin: true },
      '/community':   { target: 'http://localhost:8080', changeOrigin: true },
      '/wellness':    { target: 'http://localhost:8080', changeOrigin: true },
      '/admin':       { target: 'http://localhost:8080', changeOrigin: true },
      '/sentiment':   { target: 'http://localhost:8080', changeOrigin: true },
      '/user':        { target: 'http://localhost:8080', changeOrigin: true },
      '/actuator':    { target: 'http://localhost:8080', changeOrigin: true },
    },
  },
});
