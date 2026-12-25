import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  base: './',
  build: {
    outDir: '../target/frontend',
    emptyOutDir: true
  },
  server: {
    proxy: {
      '/api': 'http://localhost:8080/lr1',
      '/ws': { target: 'ws://localhost:8080/lr1', ws: true }
    }
  }
})
