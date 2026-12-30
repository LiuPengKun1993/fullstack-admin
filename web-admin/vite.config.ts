import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'

// 开发服务器与预览服务器共用同一套 API 代理，保证本地预览也走真实后端
const apiProxy = {
  '/api/auth': {
    target: 'http://127.0.0.1:8082',
    changeOrigin: true
  },
  '/api/users': {
    target: 'http://127.0.0.1:8082',
    changeOrigin: true
  },
  '/api/orders': {
    target: 'http://127.0.0.1:8081',
    changeOrigin: true
  }
}

export default defineConfig({
  plugins: [
    vue(),
    Components({
      resolvers: [ElementPlusResolver({ importStyle: 'css' })],
      dts: 'src/components.d.ts'
    })
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    host: '0.0.0.0',
    port: 5173,
    proxy: apiProxy
  },
  preview: {
    host: '127.0.0.1',
    port: 4173,
    proxy: apiProxy
  }
})
