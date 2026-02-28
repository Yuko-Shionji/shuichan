/**
 * 海漂垃圾分布图 - 天地图集成
 * 专门用于TrashManagement.vue的海漂垃圾分布图显示
 * 复用现有的tianditu.js中的API加载逻辑
 */

import { TiandituMap } from './tianditu.js'

class FenbuMap {
  constructor(config = {}) {
    // 复用TiandituMap的配置
    this.tiandituMap = new TiandituMap({
      containerId: config.containerId || 'trash-tianditu-map',
      center: config.center || { lon: 113.3, lat: 22.6 },
      zoom: config.zoom || 10,
      tk: config.tk || ''
    })
    
    this.map = null
    this.config = config
  }

  /**
   * 初始化天地图
   */
  async init() {
    try {
      console.log('开始初始化海漂垃圾分布图天地图...')
      
      // 检查地图容器是否存在
      const container = document.getElementById(this.config.containerId)
      if (!container) {
        throw new Error(`地图容器 #${this.config.containerId} 不存在`)
      }
      
      // 复用现有的TiandituMap初始化逻辑
      await this.tiandituMap.init()
      
      // 获取地图实例
      this.map = this.tiandituMap.map
      
      if (!this.map) {
        console.warn('天地图实例创建失败，尝试使用Leaflet作为备选方案')
        // 尝试使用Leaflet作为备选方案
        await this.initLeafletFallback()
        
        if (!this.map) {
          throw new Error('地图实例创建失败，包括备选方案')
        }
      }
      
      // 设置地图固定属性
      this.setFixedMapProperties()
      
      console.log('海漂垃圾分布图天地图初始化完成')
      return this.map
    } catch (error) {
      console.error('海漂垃圾分布图天地图初始化失败:', error)
      throw error
    }
  }
  
  /**
   * Leaflet备选方案初始化
   */
  async initLeafletFallback() {
    try {
      console.log('尝试使用Leaflet作为备选方案...')
      
      // 加载Leaflet库
      await this.loadLeaflet()
      
      // 创建Leaflet地图实例
      this.map = L.map(this.config.containerId, {
        center: [this.config.center.lat, this.config.center.lon],
        zoom: this.config.zoom,
        minZoom: this.config.minZoom,
        maxZoom: this.config.maxZoom,
        dragging: this.config.draggable,
        scrollWheelZoom: this.config.scrollWheelZoom,
        doubleClickZoom: this.config.doubleClickZoom,
        keyboard: this.config.keyboard
      })
      
      // 添加OpenStreetMap图层
      L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '© OpenStreetMap contributors'
      }).addTo(this.map)
      
      console.log('Leaflet备选方案初始化成功')
    } catch (error) {
      console.error('Leaflet备选方案初始化失败:', error)
    }
  }
  
  /**
   * 加载Leaflet库
   */
  async loadLeaflet() {
    return new Promise((resolve, reject) => {
      // 如果已加载，直接返回
      if (window.L && window.L.map) {
        resolve()
        return
      }
      
      // 加载Leaflet CSS
      const leafletCss = document.createElement('link')
      leafletCss.rel = 'stylesheet'
      leafletCss.href = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'
      leafletCss.onload = () => {
        // 加载Leaflet JS
        const leafletScript = document.createElement('script')
        leafletScript.src = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'
        leafletScript.onload = () => resolve()
        leafletScript.onerror = () => reject(new Error('Leaflet.js加载失败'))
        document.head.appendChild(leafletScript)
      }
      leafletCss.onerror = () => reject(new Error('Leaflet.css加载失败'))
      document.head.appendChild(leafletCss)
    })
  }
  
  /**
   * 设置地图固定属性
   */
  setFixedMapProperties() {
    if (!this.map) return
    
    try {
      // 检查地图类型（天地图或Leaflet）
      if (this.map.disableDragging) {
        // 天地图：禁用所有交互功能
        this.map.disableDragging()        // 禁止拖动
        this.map.disableScrollWheelZoom() // 禁止滚轮缩放
        this.map.disableDoubleClickZoom() // 禁止双击缩放
        this.map.disableKeyboard()        // 禁止键盘操作
        
        // 设置固定缩放级别（确保无法缩放）
        if (this.map.setMinZoom && this.map.setMaxZoom) {
          this.map.setMinZoom(10)
          this.map.setMaxZoom(10)
        }
        
        // 设置固定中心点（确保无法移动）
        if (this.map.setCenter && this.config.center) {
          this.map.setCenter(new window.T.LngLat(this.config.center.lon, this.config.center.lat))
        }
        
        console.log('天地图固定属性设置完成')
      } else if (this.map.dragging && this.map.dragging.disable) {
        // Leaflet：禁用所有交互功能
        this.map.dragging.disable()       // 禁止拖动
        this.map.scrollWheelZoom.disable() // 禁止滚轮缩放
        this.map.doubleClickZoom.disable() // 禁止双击缩放
        this.map.keyboard.disable()       // 禁止键盘操作
        
        // 设置固定缩放级别
        this.map.setMinZoom(10)
        this.map.setMaxZoom(10)
        
        // 设置固定中心点
        if (this.config.center) {
          this.map.setView([this.config.center.lat, this.config.center.lon], 10)
        }
        
        console.log('Leaflet地图固定属性设置完成')
      } else {
        console.warn('未知的地图类型，无法设置固定属性')
      }
      
      // 添加CSS样式，防止用户通过鼠标操作
      const mapContainer = document.getElementById(this.config.containerId)
      if (mapContainer) {
        mapContainer.style.pointerEvents = 'none' // 禁止所有鼠标事件
        mapContainer.style.userSelect = 'none'    // 禁止文本选择
      }
    } catch (error) {
      console.warn('设置地图固定属性失败:', error)
    }
  }

  /**
   * 添加垃圾分布热力图
   * @param {Array} trashData 垃圾数据
   */
  addTrashHeatmap(trashData) {
    if (!this.tiandituMap) return null
    
    try {
      // 复用TiandituMap的热力图功能
      const heatmapPoints = trashData.map(item => ({
        lng: item.lon || item.lng,
        lat: item.lat,
        count: item.density || item.count
      }))
      
      // 调用TiandituMap的热力图方法
      return this.tiandituMap.addHeatmap(heatmapPoints, {
        radius: 40,
        maxOpacity: 0.8,
        scaleRadius: true
      })
    } catch (error) {
      console.warn('垃圾分布热力图创建失败:', error)
      return null
    }
  }

  /**
   * 销毁地图
   */
  destroy() {
    if (this.tiandituMap) {
      this.tiandituMap.destroy()
      this.tiandituMap = null
    }
    this.map = null
  }
}

export { FenbuMap }