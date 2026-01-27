// 性能优化工具函数

// 防抖函数
export function debounce(func, wait) {
  let timeout
  return function executedFunction(...args) {
    const later = () => {
      clearTimeout(timeout)
      func(...args)
    }
    clearTimeout(timeout)
    timeout = setTimeout(later, wait)
  }
}

// 节流函数
export function throttle(func, limit) {
  let inThrottle
  return function executedFunction(...args) {
    if (!inThrottle) {
      func.apply(this, args)
      inThrottle = true
      setTimeout(() => inThrottle = false, limit)
    }
  }
}

// 本地存储缓存工具
export const storageCache = {
  get: (key, defaultValue = null) => {
    try {
      const item = localStorage.getItem(key)
      return item ? JSON.parse(item) : defaultValue
    } catch (error) {
      console.error('Storage get error:', error)
      return defaultValue
    }
  },
  set: (key, value, expiration = null) => {
    try {
      const item = {
        value,
        expiration: expiration ? Date.now() + expiration * 1000 : null
      }
      localStorage.setItem(key, JSON.stringify(item))
    } catch (error) {
      console.error('Storage set error:', error)
    }
  },
  remove: (key) => {
    try {
      localStorage.removeItem(key)
    } catch (error) {
      console.error('Storage remove error:', error)
    }
  },
  clear: () => {
    try {
      localStorage.clear()
    } catch (error) {
      console.error('Storage clear error:', error)
    }
  },
  getWithExpiry: (key, defaultValue = null) => {
    try {
      const item = localStorage.getItem(key)
      if (!item) return defaultValue
      
      const parsedItem = JSON.parse(item)
      if (parsedItem.expiration && Date.now() > parsedItem.expiration) {
        localStorage.removeItem(key)
        return defaultValue
      }
      
      return parsedItem.value
    } catch (error) {
      console.error('Storage getWithExpiry error:', error)
      return defaultValue
    }
  }
}

// 图片懒加载
export function lazyLoadImages() {
  const imageObserver = new IntersectionObserver((entries, observer) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        const img = entry.target
        img.src = img.dataset.src
        imageObserver.unobserve(img)
      }
    })
  })
  
  document.querySelectorAll('img[data-src]').forEach(img => {
    imageObserver.observe(img)
  })
}

// 计算函数执行时间
export function measurePerformance(label, callback) {
  const start = performance.now()
  const result = callback()
  const end = performance.now()
  console.log(`${label}: ${end - start}ms`)
  return result
}

// 批量更新DOM
export function batchUpdate(callback) {
  if (typeof window.requestAnimationFrame === 'function') {
    return new Promise(resolve => {
      window.requestAnimationFrame(() => {
        const result = callback()
        resolve(result)
      })
    })
  } else {
    return Promise.resolve(callback())
  }
}

// 内存使用监控
export function monitorMemory() {
  if (performance && performance.memory) {
    const memory = performance.memory
    console.log('Memory usage:', {
      used: (memory.usedJSHeapSize / 1024 / 1024).toFixed(2) + 'MB',
      total: (memory.totalJSHeapSize / 1024 / 1024).toFixed(2) + 'MB',
      limit: (memory.jsHeapSizeLimit / 1024 / 1024).toFixed(2) + 'MB'
    })
  }
}

// 网络状态监控
export function monitorNetwork() {
  return navigator.connection ? {
    type: navigator.connection.type,
    effectiveType: navigator.connection.effectiveType,
    downlink: navigator.connection.downlink,
    rtt: navigator.connection.rtt,
    saveData: navigator.connection.saveData
  } : null
}
