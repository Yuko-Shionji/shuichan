import { afterEach, beforeEach, vi } from 'vitest'
import localforage from 'localforage'

// 清理函数 - 适配不同版本的@vue/test-utils
const cleanup = () => {
  // 手动清理组件实例
  const app = document.querySelector('#app')
  if (app) {
    app.innerHTML = ''
  }
}

// 清理Vue组件
afterEach(() => {
  cleanup()
})

// 模拟localStorage和sessionStorage
beforeEach(() => {
  // 清除localStorage和sessionStorage
  window.localStorage.clear()
  window.sessionStorage.clear()
  
  // 重置localforage模拟
  setupLocalForageMock()
})

// 模拟网络状态
Object.defineProperty(navigator, 'onLine', {
  writable: true,
  value: true
})

// 模拟网络状态变化事件
const onlineEvent = new Event('online')
const offlineEvent = new Event('offline')

Object.defineProperty(window, 'dispatchEvent', {
  writable: true,
  value: vi.fn((event) => {
    if (event.type === 'online') {
      navigator.onLine = true
    } else if (event.type === 'offline') {
      navigator.onLine = false
    }
  })
})

// 模拟localforage的函数
function setupLocalForageMock() {
  // 为不同的存储实例创建存储
  const stores = new Map()
  
  // 创建默认存储
  stores.set('default', new Map())
  
  // 模拟localforage的基本方法
  localforage.config = vi.fn()
  localforage.setItem = vi.fn((key, value) => {
    const store = stores.get('default')
    store.set(key, value)
    return Promise.resolve()
  })
  localforage.getItem = vi.fn((key) => {
    const store = stores.get('default')
    return Promise.resolve(store.get(key))
  })
  localforage.removeItem = vi.fn((key) => {
    const store = stores.get('default')
    store.delete(key)
    return Promise.resolve()
  })
  localforage.clear = vi.fn(() => {
    const store = stores.get('default')
    store.clear()
    return Promise.resolve()
  })
  localforage.iterate = vi.fn((callback) => {
    const store = stores.get('default')
    for (const [key, value] of store.entries()) {
      callback(value, key)
    }
    return Promise.resolve()
  })
  
  // 模拟createInstance方法
  localforage.createInstance = vi.fn((config) => {
    const storeName = config.storeName || 'default'
    
    // 如果不存在，创建新的存储
    if (!stores.has(storeName)) {
      stores.set(storeName, new Map())
    }
    
    const store = stores.get(storeName)
    
    // 返回实例方法
    return {
      setItem: vi.fn((key, value) => {
        store.set(key, value)
        return Promise.resolve()
      }),
      getItem: vi.fn((key) => {
        return Promise.resolve(store.get(key))
      }),
      removeItem: vi.fn((key) => {
        store.delete(key)
        return Promise.resolve()
      }),
      clear: vi.fn(() => {
        store.clear()
        return Promise.resolve()
      }),
      iterate: vi.fn((callback) => {
        for (const [key, value] of store.entries()) {
          callback(value, key)
        }
        return Promise.resolve()
      })
    }
  })
}

// 导出模拟函数
export { setupLocalForageMock }