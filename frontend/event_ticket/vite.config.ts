import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [
    react()
  ],
  server: {
    port: 3000,
    proxy: {
      '/user/v1': {
        target: 'http://localhost:8888',
        changeOrigin: true,
      },
      '/event/v1': {
        target: 'http://localhost:8888',
        changeOrigin: true,
      },
      '/booking/v1': {
        target: 'http://localhost:8888',
        changeOrigin: true,
      },
    },
  },
})