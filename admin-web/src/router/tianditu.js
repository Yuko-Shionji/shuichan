/**
 * 天地图工具类 - 封装天地图的初始化、图层管理、标记管理等功能
 * 可被其他Vue组件或JS文件导入使用
 */
import { nextTick } from 'vue'
import { ElMessage } from 'element-plus'

class TiandituMap {
  /**
   * 构造函数
   * @param {Object} options 初始化配置
   * @param {string} options.containerId 地图容器ID
   * @param {string} options.tk 天地图密钥
   * @param {Object} options.center 地图中心点 {lon, lat}
   * @param {number} options.zoom 初始缩放级别
   * @param {Array} options.zones 养殖区域数据
   */
  constructor(options) {
    // 配置参数
    this.containerId = options.containerId || 'tianditu-map'
    this.tk = options.tk || ''
    this.center = options.center || { lon: 113.2644, lat: 23.1291 }
    this.zoom = options.zoom || 10
    this.zones = options.zones || []
    
    // 地图实例
    this.map = null
    // 图层管理
    this.layers = {
      imageLayer: null,    // 影像图层
      ciaLayer: null,      // 标注图层
      heatLayer: [],       // 热力图层
      farmBoundaries: [],  // 养殖区域边界
      farmBoundariesOverlay: null, // 边界覆盖层
      trajectoryLayer: []  // 轨迹图层
    }
    // 标记管理
  this.markers = []
  this.deviceMarkers = {
    air: [],    // 无人机标记
    water: [],  // 无人船标记
    shore: []   // 传感器图层可见
  }
  this.deviceLayerVisible = {
    air: true,    // 无人机图层可见
    water: true,  // 无人船图层可见
    shore: true   // 传感器图层可见
  }
  
  // 搜索相关
  this.searchMarkers = []
  this.searchResults = []
  
  // 预警点位模式
  this.warningOnlyMode = false  // 是否只显示预警和异常点位
    // D3相关
    this.d3Loaded = false
  }

  /**
   * 初始化地图
   * @returns {Promise} 初始化完成的Promise
   */
  async init() {
    try {
      // 检查容器是否存在
      const container = document.getElementById(this.containerId)
      if (!container) {
        throw new Error(`地图容器 #${this.containerId} 不存在`)
      }

      // 加载天地图API
      await this.loadTiandituAPI()
      
      // 加载D3库（用于边界渲染）
      await this.loadD3Libraries()
      
      // 创建地图实例
      await this.createMapInstance()
      
      // 初始化基础图层
      this.initBaseLayers()
      
      ElMessage.success('天地图初始化成功')
      return this.map
    } catch (error) {
      console.error('地图初始化失败:', error)
      ElMessage.error(`地图加载失败: ${error.message}`)
      throw error
    }
  }

  /**
   * 加载天地图API
   * @returns {Promise}
   */
  loadTiandituAPI() {
    return new Promise((resolve, reject) => {
      // 如果已加载，直接返回
      if (window.T && window.T.Map) {
        resolve()
        return
      }

      // 确保document.head存在
      if (!document.head) {
        reject(new Error('document.head不存在，无法加载天地图API'))
        return
      }

      // 使用更安全的方法创建script标签
      let script
      try {
        script = document.createElement('script')
        if (!script || typeof script.appendChild !== 'function') {
          throw new Error('创建的script标签不是有效的DOM节点')
        }
        
        script.src = `https://api.tianditu.gov.cn/api?v=4.0&tk=${this.tk}`
        script.onload = () => {
          // 天地图API加载完成后，加载HeatmapOverlay库
          this.loadHeatmapOverlay().then(resolve).catch(resolve) // 即使热力图库加载失败，也继续
        }
        script.onerror = () => reject(new Error('天地图API加载失败'))
        
        // 使用insertBefore方法，更稳定
        const firstScript = document.head.querySelector('script')
        if (firstScript) {
          document.head.insertBefore(script, firstScript)
        } else {
          document.head.appendChild(script)
        }
      } catch (error) {
        reject(new Error(`创建或添加脚本失败: ${error.message}`))
      }
    })
  }
  
  /**
   * 加载HeatmapOverlay库
   * @returns {Promise}
   */
  loadHeatmapOverlay() {
    return new Promise((resolve, reject) => {
      // 如果已加载，直接返回
      if (window.T && window.T.HeatmapOverlay) {
        resolve()
        return
      }

      // 创建script标签加载HeatmapOverlay库
      const script = document.createElement('script')
      script.src = 'https://lbs.tianditu.gov.cn/api/js4.0/opensource/openlibrary/HeatmapOverlay.js'
      script.type = 'text/javascript'
      script.onload = () => resolve()
      script.onerror = () => {
        console.warn('HeatmapOverlay库加载失败，将使用备用热力图方案')
        resolve() // 即使加载失败也继续，使用备用方案
      }
      
      document.head.appendChild(script)
    })
  }

  /**
   * 加载D3相关库
   * @returns {Promise}
   */
  loadD3Libraries() {
    return new Promise((resolve, reject) => {
      // 检查D3是否已加载
      if (window.d3 && window.T && window.T.D3Overlay) {
        this.d3Loaded = true
        resolve()
        return
      }

      // 确保document.head存在
      if (!document.head) {
        reject(new Error('document.head不存在，无法加载D3库'))
        return
      }

      // 加载D3.js
      const d3Script = document.createElement('script')
      d3Script.src = 'https://lbs.tianditu.gov.cn/js/lib/d3/d3.min.js'
      d3Script.onload = () => {
        // 加载D3SvgOverlay
        const overlayScript = document.createElement('script')
        overlayScript.src = 'https://lbs.tianditu.gov.cn/api/js4.0/opensource/openlibrary/D3SvgOverlay.js'
        overlayScript.onload = () => {
          this.d3Loaded = true
          resolve()
        }
        overlayScript.onerror = () => reject(new Error('D3SvgOverlay加载失败'))
        
        try {
          document.head.appendChild(overlayScript)
        } catch (error) {
          reject(new Error(`添加D3SvgOverlay脚本失败: ${error.message}`))
        }
      }
      d3Script.onerror = () => reject(new Error('D3.js加载失败'))
      
      try {
        document.head.appendChild(d3Script)
      } catch (error) {
        reject(new Error(`添加D3.js脚本失败: ${error.message}`))
      }
    })
  }

  /**
   * 创建地图实例
   * @returns {Promise}
   */
  async createMapInstance() {
    await nextTick()
    
    // 创建地图实例
    // 创建地图实例，使用矢量底图（无标注）
    const vectorURL = "https://t0.tianditu.gov.cn/vec_w/wmts?" +
      "SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=vec&STYLE=default&TILEMATRIXSET=w&FORMAT=tiles" +
      "&TILEMATRIX={z}&TILEROW={y}&TILECOL={x}&tk=" + this.tk
    // 创建矢量地图图层
    const vectorLayer = new window.T.TileLayer(vectorURL, {
      minZoom: 1,
      maxZoom: 18
    })
    
    // 创建地图实例，直接使用矢量底图
    this.map = new window.T.Map(this.containerId, {
      layers: [vectorLayer]
    })
    // 设置中心点和缩放级别
    const center = new window.T.LngLat(this.center.lon, this.center.lat)
    this.map.centerAndZoom(center, this.zoom)
    
    // 设置缩放限制
    this.map.setMinZoom(5)
    this.map.setMaxZoom(18)
    
    // 启用地图控件
    this.map.enableScrollWheelZoom(true) // 启用滚轮缩放
    this.map.enableKeyboard() // 启用键盘控制

    // 保存矢量图层
    this.layers.vectorLayer = vectorLayer
  }

  /**
   * 初始化基础图层（卫星影像+标注）
   */
  initBaseLayers() {
    if (!this.map) return

    // 卫星影像图层（遥感图）
    const satelliteURL = "https://t0.tianditu.gov.cn/img_w/wmts?" +
  "SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=img&STYLE=default&TILEMATRIXSET=w&FORMAT=tiles" +
  "&TILEMATRIX={z}&TILEROW={y}&TILECOL={x}&tk=" + this.tk
    
    this.layers.imageLayer = new window.T.TileLayer(satelliteURL, {
      minZoom: 1,
      maxZoom: 18
    })
    
    // 卫星影像标注图层
    const ciaURL = "https://t0.tianditu.gov.cn/cia_w/wmts?" +
  "SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=cia&STYLE=default&TILEMATRIXSET=w&FORMAT=tiles" +
  "&TILEMATRIX={z}&TILEROW={y}&TILECOL={x}&tk=" + this.tk
    
    this.layers.ciaLayer = new window.T.TileLayer(ciaURL, {
      minZoom: 1,
      maxZoom: 18
    })
    

// 添加到地图（同时显示卫星影像和标注）
this.map.addLayer(this.layers.imageLayer)  // 卫星影像
this.map.addLayer(this.layers.ciaLayer)     // 标注图层
    
    // 设置地图样式为更适合卫星影像的显示
    this.setSatelliteStyle()
  }

  /**
   * 设置卫星影像地图样式
   */
  setSatelliteStyle() {
    if (!this.map) return
    
    // 设置地图容器样式，增强卫星影像显示效果
    const mapContainer = document.getElementById(this.containerId)
    if (mapContainer) {
      mapContainer.style.filter = 'brightness(1.1) contrast(1.05) saturate(1.1)'
    }
  }

  /**
   * 切换卫星影像图层显示/隐藏
   * @param {boolean} show 是否显示卫星影像
   */
  toggleSatelliteLayer(show = true) {
    if (!this.map || !this.layers.imageLayer) return
    
    if (show) {
      this.map.addLayer(this.layers.imageLayer)
    } else {
      this.map.removeLayer(this.layers.imageLayer)
    }
  }

  /**
   * 切换标注图层显示/隐藏
   * @param {boolean} show 是否显示标注
   */
  toggleLabelLayer(show = true) {
    if (!this.map || !this.layers.ciaLayer) return
    
    if (show) {
      this.map.addLayer(this.layers.ciaLayer)
    } else {
      this.map.removeLayer(this.layers.ciaLayer)
    }
  }

  /**
   * 添加养殖区域标记
   * @param {Array} zones 养殖区域数据
   * @param {Function} onZoneClick 区域点击回调
   */
  addZoneMarkers(zones = [], onZoneClick) {
    if (!this.map) return
    
    // 清空现有标记
    this.clearMarkers()
    
    // 使用传入的zones或实例的zones
    const targetZones = zones.length > 0 ? zones : this.zones
    
    targetZones.forEach(zone => {
      if (!zone.lon || !zone.lat) return
      
      // 创建自定义标记图标
      const markerIcon = new window.T.Icon({
        iconUrl: this.getMarkerIconUrl(zone.status, zone.name),
        iconSize: new window.T.Point(48, 64),
        iconAnchor: new window.T.Point(24, 64)
      })
      
      // 创建标记
      const marker = new window.T.Marker(
        new window.T.LngLat(zone.lon, zone.lat),
        { icon: markerIcon }
      )
      
      // 绑定点击事件
      if (onZoneClick && typeof onZoneClick === 'function') {
        marker.addEventListener("click", () => onZoneClick(zone))
      }
      
      // 添加信息窗口
      this.bindInfoWindow(marker, zone)
      
      // 添加到地图和标记数组
      this.map.addOverLay(marker)
      this.markers.push(marker)
      
      // 添加文本标签
      this.addZoneLabel(zone)
    })
    
    // 调整地图视野
    this.adjustMapView(targetZones)
  }

  /**
   * 为标记绑定信息窗口
   * @param {Object} marker 标记实例
   * @param {Object} zone 区域数据
   */
  bindInfoWindow(marker, zone) {
    const properties = zone.properties || zone;
    const infoWindow = new window.T.InfoWindow({
      content: `
        <div style="padding: 16px; min-width: 280px; max-width: 350px; background: #f8f9fa; border-radius: 12px; box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1); border: 1px solid #e9ecef; transition: all 0.3s ease;">
          <!-- 标题区域 -->
          <div style="margin-bottom: 16px; border-bottom: 1px solid #e9ecef; padding-bottom: 12px;">
            <h3 style="margin: 0; color: #2c3e50; font-size: 16px; font-weight: 600;">${properties.name}</h3>
            <div style="margin-top: 4px; display: flex; align-items: center;">
              <span style="font-size: 12px; color: #6c757d; margin-right: 12px;">
                面积: ${properties.area || 0}km²
              </span>
              <span style="font-size: 12px; color: #6c757d;">
                类型: ${properties.type || '未知'}
              </span>
            </div>
          </div>
          
          <!-- 基本信息区域 -->
          <div style="margin-bottom: 16px;">
            <div style="display: flex; align-items: center; margin-bottom: 8px;">
              <div style="width: 10px; height: 10px; background: #3498db; border-radius: 50%; margin-right: 8px;"></div>
              <h4 style="margin: 0; color: #2c3e50; font-size: 14px; font-weight: 600;">基本信息</h4>
            </div>
            <div style="display: grid; grid-template-columns: repeat(2, 1fr); gap: 10px; margin-left: 18px;">
              <div style="display: flex; flex-direction: column;">
                <span style="font-size: 12px; color: #6c757d; margin-bottom: 2px;">地址</span>
                <span style="font-size: 12px; color: #343a40;">${properties.address || '未知'}</span>
              </div>
              <div style="display: flex; flex-direction: column;">
                <span style="font-size: 12px; color: #6c757d; margin-bottom: 2px;">规模</span>
                <span style="font-size: 12px; color: #343a40;">${properties.scale || '未知'}</span>
              </div>
              <div style="display: flex; flex-direction: column;">
                <span style="font-size: 12px; color: #6c757d; margin-bottom: 2px;">建立时间</span>
                <span style="font-size: 12px; color: #343a40;">${properties.established || '未知'}</span>
              </div>
              <div style="display: flex; flex-direction: column;">
                <span style="font-size: 12px; color: #6c757d; margin-bottom: 2px;">养殖品种</span>
                <span style="font-size: 12px; color: #343a40;">${properties.species || '未知'}</span>
              </div>
              <div style="display: flex; flex-direction: column;">
                <span style="font-size: 12px; color: #6c757d; margin-bottom: 2px;">水质状况</span>
                <span style="font-size: 12px; color: ${properties.waterQuality === '优秀' ? '#27ae60' : properties.waterQuality === '需关注' ? '#f39c12' : '#e74c3c'};">
                  ${properties.waterQuality || '未知'}
                </span>
              </div>
              <div style="display: flex; flex-direction: column;">
                <span style="font-size: 12px; color: #6c757d; margin-bottom: 2px;">水温</span>
                <span style="font-size: 12px; color: #343a40;">${properties.temperature || '未知'}℃</span>
              </div>
            </div>
          </div>
          
          <!-- 管理信息区域 -->
          <div style="margin-bottom: 16px;">
            <div style="display: flex; align-items: center; margin-bottom: 8px;">
              <div style="width: 10px; height: 10px; background: #27ae60; border-radius: 50%; margin-right: 8px;"></div>
              <h4 style="margin: 0; color: #2c3e50; font-size: 14px; font-weight: 600;">管理信息</h4>
            </div>
            <div style="display: grid; grid-template-columns: repeat(2, 1fr); gap: 10px; margin-left: 18px;">
              <div style="display: flex; flex-direction: column;">
                <span style="font-size: 12px; color: #6c757d; margin-bottom: 2px;">负责人</span>
                <span style="font-size: 12px; color: #343a40;">${properties.manager || '未知'}</span>
              </div>
              <div style="display: flex; flex-direction: column;">
                <span style="font-size: 12px; color: #6c757d; margin-bottom: 2px;">联系电话</span>
                <span style="font-size: 12px; color: #343a40;">${properties.phone || '未知'}</span>
              </div>
            </div>
            <div style="display: flex; flex-direction: column; margin-left: 18px; margin-top: 10px;">
              <span style="font-size: 12px; color: #6c757d; margin-bottom: 2px;">设施</span>
              <span style="font-size: 12px; color: #343a40;">${properties.facilities || '未知'}</span>
            </div>
            <div style="display: flex; flex-direction: column; margin-left: 18px; margin-top: 10px;">
              <span style="font-size: 12px; color: #6c757d; margin-bottom: 2px;">认证</span>
              <span style="font-size: 12px; color: #343a40;">${properties.certifications || '无'}</span>
            </div>
          </div>
          
          <!-- 备注信息区域 -->
          <div>
            <div style="display: flex; align-items: center; margin-bottom: 8px;">
              <div style="width: 10px; height: 10px; background: #f39c12; border-radius: 50%; margin-right: 8px;"></div>
              <h4 style="margin: 0; color: #2c3e50; font-size: 14px; font-weight: 600;">备注</h4>
            </div>
            <div style="margin-left: 18px;">
              <span style="font-size: 12px; color: #343a40; line-height: 1.5;">${properties.remark || '无'}</span>
            </div>
          </div>
        </div>
      `,
      offset: new window.T.Point(0, -32)
    })
    
    // 鼠标悬停显示信息窗口
    marker.addEventListener("mouseover", () => {
      // 添加显示动画效果
      const infoWindowElement = document.querySelector('.T-infoWindow');
      if (infoWindowElement) {
        infoWindowElement.style.opacity = '0';
        infoWindowElement.style.transform = 'translateY(10px)';
        setTimeout(() => {
          infoWindowElement.style.transition = 'all 0.3s ease';
          infoWindowElement.style.opacity = '1';
          infoWindowElement.style.transform = 'translateY(0)';
        }, 10);
      }
      this.map.openInfoWindow(infoWindow, new window.T.LngLat(zone.lon || zone.geometry.coordinates[0], zone.lat || zone.geometry.coordinates[1]))
    })
    
    marker.addEventListener("mouseout", () => {
      // 添加隐藏动画效果
      const infoWindowElement = document.querySelector('.T-infoWindow');
      if (infoWindowElement) {
        infoWindowElement.style.opacity = '0';
        infoWindowElement.style.transform = 'translateY(10px)';
        setTimeout(() => {
          this.map.closeInfoWindow();
        }, 300);
      } else {
        this.map.closeInfoWindow();
      }
    })
  }

  /**
   * 添加区域文本标签
   * @param {Object} zone 区域数据
   */
  addZoneLabel(zone) {
    // 创建SVG标签
    const labelSvgContent = `<svg xmlns="http://www.w3.org/2000/svg" width="60" height="30">
      <rect width="60" height="30" fill="rgba(0, 30, 60, 0.8)" rx="4"/>
      <text x="30" y="18" text-anchor="middle" fill="white" font-size="14" font-weight="bold">${zone.name.substring(0, 4)}</text>
    </svg>`
    
    const encodedLabelSvg = encodeURIComponent(labelSvgContent)
    const labelMarker = new window.T.Marker(
      new window.T.LngLat(zone.lon, zone.lat),
      {
        icon: new window.T.Icon({
          iconUrl: `data:image/svg+xml;charset=utf-8,${encodedLabelSvg}`,
          iconSize: new window.T.Point(60, 30),
          iconAnchor: new window.T.Point(30, 15)
        }),
        offset: new window.T.Point(0, -80)
      }
    )
    
    this.map.addOverLay(labelMarker)
    this.markers.push(labelMarker)
  }

  /**
   * 添加热力图层（兼容方法）
   * @param {Array} zones 养殖区域数据
   */
  addHeatLayer(zones = []) {
    return this.addHeatmapLayer(zones)
  }

  /**
   * 添加热力图层
   * @param {Array} zones 养殖区域数据
   */
  addHeatmapLayer(zones = []) {
    if (!this.map) return
    
    // 清空现有热力层
    this.clearHeatmap()
    
    const targetZones = zones.length > 0 ? zones : this.zones
    
    // 检查是否有足够的数据点
    if (targetZones.length === 0) {
      console.warn('没有可用的养殖区域数据用于热力图')
      return
    }
    
    // 检查浏览器是否支持canvas
    if (!this.isSupportCanvas()) {
      console.warn('浏览器不支持canvas，无法显示热力图')
      return
    }
    
    // 创建热力图数据点
    const heatmapPoints = []
    
    targetZones.forEach(zone => {
      // 处理GeoJSON格式的MultiPoint数据
      if (zone.geometry && zone.geometry.type === 'MultiPoint' && zone.geometry.coordinates) {
        // 解析MultiPoint坐标数组
        zone.geometry.coordinates.forEach(coords => {
          if (coords && coords.length >= 2) {
            const lng = coords[0]  // 经度
            const lat = coords[1]  // 纬度
            const density = coords[2] || 50  // 密度值，默认为50
            
            // 根据密度设置权重（转换为0-100的范围）
            let weight = density
            if (weight > 100) weight = 100
            if (weight < 0) weight = 0
            
            // 创建热力图数据点
            heatmapPoints.push({
              lng: lng,
              lat: lat,
              count: weight
            })
          }
        })
      } else if (zone.lon && zone.lat) {
        // 兼容旧格式：包含lon、lat字段的数据
        // 根据密度设置权重（转换为0-100的范围）
        let weight = zone.density || 50
        if (weight > 100) weight = 100
        if (weight < 0) weight = 0
        
        // 创建热力图数据点
        heatmapPoints.push({
          lng: zone.lon,
          lat: zone.lat,
          count: weight
        })
      }
    })
    
    // 使用天地图官方HeatmapOverlay
    this.createTiandituHeatmap(heatmapPoints)
  }
  
  /**
   * 检查浏览器是否支持canvas
   * @returns {boolean} 是否支持canvas
   */
  isSupportCanvas() {
    const elem = document.createElement('canvas')
    return !!(elem.getContext && elem.getContext('2d'))
  }
  
  /**
   * 使用天地图官方HeatmapOverlay创建热力图
   * @param {Array} points 热力图数据点
   */
  createTiandituHeatmap(points) {
    if (!this.map || !window.T.HeatmapOverlay) {
      console.warn('天地图HeatmapOverlay不可用，回退到D3热力图')
      this.createD3Heatmap(points)
      return
    }
    
    try {
      // 创建天地图热力图覆盖层（扩大影响范围）
      const heatmapOverlay = new window.T.HeatmapOverlay({
        "radius": 60  // 扩大影响范围到60
      })
      
      // 先添加到地图，再设置数据（与官方示例一致）
      this.map.addOverLay(heatmapOverlay)
      
      // 直接设置数据，与官方示例一致
      try {
        heatmapOverlay.setDataSet({
          data: points,
          max: 300  // 与官方示例一致，设置最大值为300
        })
        console.log('热力图数据设置成功，共', points.length, '个点')
      } catch (error) {
        console.warn('HeatmapOverlay设置数据失败:', error)
        // 使用备用方法设置数据
        this.setHeatmapDataFallback(heatmapOverlay, points)
      }
      
      this.layers.heatLayer.push(heatmapOverlay)
    } catch (error) {
      console.error('创建HeatmapOverlay失败:', error)
      // 回退到D3热力图
      this.createD3Heatmap(points)
    }
  }
  
  /**
   * 备用方法设置热力图数据
   * @param {Object} heatmapOverlay 热力图覆盖层
   * @param {Array} points 热力图数据点
   */
  setHeatmapDataFallback(heatmapOverlay, points) {
    try {
      // 尝试直接设置数据属性
      if (heatmapOverlay.heatmap) {
        heatmapOverlay.heatmap.setData({
          max: 100,
          data: points.map(point => ({
            x: point.lng,
            y: point.lat,
            value: point.count
          }))
        })
      }
    } catch (error) {
      console.warn('备用热力图数据设置也失败:', error)
    }
  }
  
  /**
   * 使用D3.js创建专业热力图（备用方案）
   * @param {Array} points 热力图数据点
   */
  createD3Heatmap(points) {
    if (!this.map || !window.d3) return
    
    // 创建热力图覆盖层
    const initOverlay = (sel, transform) => {
      // 创建热力图渐变
      const colorScale = window.d3.scaleLinear()
        .domain([0, 50, 70, 100])
        .range(['#00ff88', '#ffaa00', '#ff6b00', '#ff4d4f'])
      
      // 创建热力点
      sel.selectAll('circle.heat-point').data(points)
        .enter()
        .append('circle')
        .attr('class', 'heat-point')
        .attr('r', d => (d.count / 100) * 60)  // 扩大半径根据密度调整
        .attr('fill', d => colorScale(d.count))
        .attr('fill-opacity', 0.6)
        .attr('stroke', 'none')
        .attr('transform', d => {
          const point = transform.lngLatToContainer(new window.T.LngLat(d.lng, d.lat))
          return `translate(${point.x},${point.y})`
        })
    }
    
    const redrawOverlay = (sel, transform) => {
      sel.selectAll('circle.heat-point').each(function(d) {
        const point = transform.lngLatToContainer(new window.T.LngLat(d.lng, d.lat))
        window.d3.select(this).attr('transform', `translate(${point.x},${point.y})`)
      })
    }
    
    // 创建热力图覆盖层
    const heatmapOverlay = new window.T.D3Overlay(initOverlay, redrawOverlay)
    this.map.addOverLay(heatmapOverlay)
    this.layers.heatLayer.push(heatmapOverlay)
  }
  
  /**
   * 创建回退热力图（圆形覆盖层）
   * @param {Array} points 热力图数据点
   */
  createFallbackHeatmap(points) {
    points.forEach(point => {
      // 根据权重设置半径和颜色
      let radius = 15
      let color = '#00ff88'
      
      if (point.weight >= 3) {
        radius = 25
        color = '#ff4d4f'
      } else if (point.weight >= 2) {
        radius = 20
        color = '#ffaa00'
      }
      
      // 创建热力圆
      const circle = new window.T.Circle(
        new window.T.LngLat(point.lng, point.lat),
        {
          radius: radius,
          fillColor: color,
          fillOpacity: 0.4,
          strokeColor: color,
          strokeOpacity: 0.2,
          strokeWeight: 1
        }
      )
      
      this.map.addOverLay(circle)
      this.layers.heatLayer.push(circle)
    })
  }

  /**
   * 添加养殖区域边界（兼容方法）
   * @param {Array} boundaries 边界数据（GeoJSON格式）
   */
  async addFarmBoundaries(boundaries = []) {
    return this.renderFarmBoundaries(boundaries)
  }

  /**
   * 加载并渲染养殖区域边界
   * @param {Array} boundaries 边界数据（GeoJSON格式）
   */
  async renderFarmBoundaries(boundaries = []) {
    if (!this.map || !this.d3Loaded) return
    
    // 移除旧的边界覆盖层
    this.removeFarmBoundariesOverlay()
    
    // 更新边界数据
    this.layers.farmBoundaries = boundaries
    
    if (boundaries.length === 0) return
    
    // 创建D3覆盖层
    const initOverlay = (sel, transform) => {
      sel.selectAll('path.farm-boundary').data(boundaries)
        .enter()
        .append('path')
        .attr("class", "farm-boundary")
        .attr('stroke', d => d.properties?.strokeColor || '#00ffff')  // 亮青色边框
        .attr('stroke-width', d => d.properties?.strokeWidth || 3)     // 加粗边框
        .attr('fill', d => d.properties?.strokeColor || '#00ffff')  // 透明亮色填充
        .attr('stroke-opacity', d => d.properties?.strokeOpacity || 0.8)  // 边框透明度
        .attr('fill-opacity', d => d.properties?.fillOpacity || 0.2)      // 填充透明度
    }
    
    const redrawOverlay = (sel, transform) => {
      sel.selectAll('path.farm-boundary').each(function(d) {
        window.d3.select(this).attr('d', transform.pathFromGeojson)
      })
    }
    
    this.layers.farmBoundariesOverlay = new window.T.D3Overlay(initOverlay, redrawOverlay)
    this.map.addOverLay(this.layers.farmBoundariesOverlay)
    this.layers.farmBoundariesOverlay.bringToBack()
  }

  /**
   * 移除养殖区域边界覆盖层
   */
  removeFarmBoundariesOverlay() {
    if (this.map && this.layers.farmBoundariesOverlay) {
      try {
        this.map.removeOverLay(this.layers.farmBoundariesOverlay)
      } catch (e) {
        console.warn('移除边界覆盖层失败:', e)
      }
      this.layers.farmBoundariesOverlay = null
    }
  }

  /**
   * 切换地图中心点
   * @param {Object} position {lon, lat, zoom}
   */
  switchCenter(position) {
    if (!this.map) return
    
    const { lon, lat, zoom = 10 } = position
    const center = new window.T.LngLat(lon, lat)
    this.map.centerAndZoom(center, zoom)
  }

  /**
   * 调整地图视野以显示所有区域
   * @param {Array} zones 区域数据
   */
  adjustMapView(zones) {
    if (!this.map || zones.length === 0) return
    
    // 单个区域
    if (zones.length === 1) {
      const zone = zones[0]
      this.map.centerAndZoom(new window.T.LngLat(zone.lon, zone.lat), 12)
      return
    }
    
    // 多个区域，计算边界
    let [minLng, maxLng, minLat, maxLat] = [
      zones[0].lon, zones[0].lon,
      zones[0].lat, zones[0].lat
    ]
    
    zones.forEach(zone => {
      minLng = Math.min(minLng, zone.lon)
      maxLng = Math.max(maxLng, zone.lon)
      minLat = Math.min(minLat, zone.lat)
      maxLat = Math.max(maxLat, zone.lat)
    })
    
    // 计算中心点和缩放级别
    const centerLng = (minLng + maxLng) / 2
    const centerLat = (minLat + maxLat) / 2
    const center = new window.T.LngLat(centerLng, centerLat)
    
    const lngRange = maxLng - minLng
    const latRange = maxLat - minLat
    const maxRange = Math.max(lngRange, latRange)
    
    let zoom = 12
    if (maxRange > 1) zoom = 9
    else if (maxRange > 0.5) zoom = 10
    else if (maxRange > 0.2) zoom = 11
    
    this.map.centerAndZoom(center, zoom)
  }

  /**
   * 清空所有标记
   */
  clearMarkers() {
    if (!this.map) return
    
    this.markers.forEach(marker => {
      if (marker && typeof marker.remove === 'function') {
        try {
          this.map.removeOverLay(marker)
        } catch (e) {
          console.warn('移除标记失败:', e)
        }
      }
    })
    this.markers = []
  }

  /**
   * 清空热力图层
   */
  clearHeatmap() {
    if (!this.map) return
    
    // 移除热力图层数组中的覆盖层
    if (this.layers.heatLayer && this.layers.heatLayer.length) {
      this.layers.heatLayer.forEach(overlay => {
        try {
          this.map.removeOverLay(overlay)
        } catch (e) {
          console.warn('移除热力层失败:', e)
        }
      })
      this.layers.heatLayer = []
    }
    
    // 移除所有HeatmapOverlay类型的覆盖层
    const overlays = this.map.getOverlays()
    if (overlays && overlays.length) {
      for (let i = overlays.length - 1; i >= 0; i--) {
        const overlay = overlays[i]
        try {
          // 只移除HeatmapOverlay类型的覆盖层，保留其他覆盖层
          if (overlay.constructor && overlay.constructor.name === 'HeatmapOverlay') {
            this.map.removeOverLay(overlay)
          }
        } catch (e) {
          console.warn('移除热力层失败:', e)
        }
      }
    }
    
    console.log('热力图层已清空，其他覆盖层保持不变')
  }
  
  /**
   * 添加轨迹图层
   * @param {Array} routes 轨迹数据（GeoJSON格式的LineString）
   */
  addTrajectoryLayer(routes = []) {
    if (!this.map) return
    
    // 清空现有轨迹
    this.clearTrajectoryLayer()
    
    routes.forEach(route => {
      if (!route.geometry || route.geometry.type !== 'LineString' || !route.geometry.coordinates) return
      
      const coordinates = route.geometry.coordinates
      if (coordinates.length < 2) return
      
      // 创建折线点数组
      const points = coordinates.map(coord => {
        return new window.T.LngLat(coord[0], coord[1])
      })
      
      // 根据设备类型设置颜色
      let color = '#409EFF' // 默认蓝色
      if (route.properties && route.properties.type) {
        switch (route.properties.type) {
          case 'air': color = '#409EFF'; break; // 无人机 - 蓝色
          case 'water': color = '#67C23A'; break; // 无人船 - 绿色
          case 'shore': color = '#E6A23C'; break; // 岸基设备 - 橙色
        }
      }
      
      // 创建折线
      const polyline = new window.T.Polyline(points, {
        color: color,
        weight: 3,
        opacity: 0.8,
        lineStyle: 'solid'
      })
      
      // 添加到地图
      this.map.addOverLay(polyline)
      this.layers.trajectoryLayer.push(polyline)
    })
    
    console.log('轨迹图层添加成功，共', routes.length, '条轨迹')
  }
  
  /**
   * 清空轨迹图层
   */
  clearTrajectoryLayer() {
    if (!this.map) return
    
    // 移除轨迹图层数组中的覆盖层
    if (this.layers.trajectoryLayer && this.layers.trajectoryLayer.length) {
      this.layers.trajectoryLayer.forEach(overlay => {
        try {
          this.map.removeOverLay(overlay)
        } catch (e) {
          console.warn('移除轨迹失败:', e)
        }
      })
      this.layers.trajectoryLayer = []
    }
    
    console.log('轨迹图层已清空')
  }

  /**
   * 获取标记图标URL
   * @param {string} status 区域状态
   * @param {string} name 区域名称
   * @returns {string} SVG图标URL
   */
  getMarkerIconUrl(status, name) {
    const svgContent = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 48 64" width="48" height="64">
      <defs>
        <linearGradient id="hologramGradient" x1="0%" y1="0%" x2="100%" y2="100%">
          <stop offset="0%" stop-color="#00f3ff" stop-opacity="0.9"/>
          <stop offset="50%" stop-color="#0077ff" stop-opacity="0.8"/>
          <stop offset="100%" stop-color="#001aff" stop-opacity="0.9"/>
        </linearGradient>
        <linearGradient id="highlightGradient" x1="0%" y1="0%" x2="100%" y2="100%">
          <stop offset="0%" stop-color="#ffffff" stop-opacity="0.4"/>
          <stop offset="100%" stop-color="#ffffff" stop-opacity="0"/>
        </linearGradient>
        <filter id="hologramGlow" x="-50%" y="-50%" width="200%" height="200%">
          <feGaussianBlur in="SourceAlpha" stdDeviation="2" result="blur"/>
          <feColorMatrix in="blur" mode="matrix" values="1 0 0 0 0  0 1 1 0 0  0 0 1 0 0  0 0 0 18 -7" result="glow"/>
          <feComposite in="SourceGraphic" in2="glow" operator="over"/>
        </filter>
      </defs>
      <circle cx="24" cy="32" r="20" fill="none" stroke="url(#hologramGradient)" stroke-width="0.5" opacity="0.3"/>
      <path d="M24 10 C12 10, 8 25, 24 48 C40 25, 36 10, 24 10 Z" 
            fill="url(#hologramGradient)" 
            filter="url(#hologramGlow)" />
      <path d="M24 15 C16 15, 12 28, 24 42 C36 28, 32 15, 24 15 Z" 
            fill="none" 
            stroke="url(#hologramGradient)" 
            stroke-width="0.8" 
            opacity="0.6"/>
      <path d="M18 18 Q24 12, 30 18 L26 30 Q24 25, 22 30 Z" 
            fill="url(#highlightGradient)" />
      <circle cx="24" cy="28" r="3" fill="#ffffff" opacity="0.7"/>
      <ellipse cx="24" cy="44" rx="8" ry="2" fill="url(#highlightGradient)" opacity="0.5"/>
      <path d="M24 10 C12 10, 8 25, 24 48 C40 25, 36 10, 24 10 Z" 
            fill="none" 
            stroke="#00f3ff" 
            stroke-width="0.3" 
            opacity="0.8"/>
    </svg>`
    
    return `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svgContent)}`
  }

  /**
   * 获取状态文本
   * @param {string} status 状态码
   * @returns {string} 状态文本
   */
  getStatusText(status) {
    const statusMap = {
      normal: '正常运营',
      warning: '需关注',
      danger: '预警中'
    }
    return statusMap[status] || '未知状态'
  }

  /**
   * 获取模拟搜索结果
   * @param {string} keyword 搜索关键词
   * @returns {Array} 搜索结果
   */
  getMockSearchResults(keyword) {
    const allLocations = [
      { value: '广州', lon: 113.2644, lat: 23.1291, zoom: 10, type: 'city' },
      { value: '深圳', lon: 114.0579, lat: 22.5431, zoom: 11, type: 'city' },
      { value: '珠海', lon: 113.5767, lat: 22.2707, zoom: 12, type: 'city' },
      { value: '佛山', lon: 113.1214, lat: 23.0215, zoom: 11, type: 'city' },
      { value: '东莞', lon: 113.7518, lat: 23.0207, zoom: 11, type: 'city' },
      { value: '中山', lon: 113.3928, lat: 22.5176, zoom: 12, type: 'city' },
      { value: '惠州', lon: 114.4162, lat: 23.1118, zoom: 10, type: 'city' },
      { value: '江门', lon: 113.0819, lat: 22.5787, zoom: 11, type: 'city' },
      { value: '肇庆', lon: 112.4658, lat: 23.0472, zoom: 10, type: 'city' },
      { value: '番禺区', lon: 113.3841, lat: 22.9372, zoom: 12, type: 'district' },
      { value: '南沙区', lon: 113.5247, lat: 22.8016, zoom: 13, type: 'district' },
      { value: '顺德区', lon: 113.2934, lat: 22.8038, zoom: 13, type: 'district' },
      { value: '南海区', lon: 113.1458, lat: 23.0288, zoom: 12, type: 'district' },
      { value: '白云区', lon: 113.3313, lat: 23.2715, zoom: 12, type: 'district' },
      { value: '天河区', lon: 113.3612, lat: 23.1247, zoom: 13, type: 'district' }
    ]
    
    // 添加养殖基地搜索结果
    const farmResults = this.getFarmSearchResults(keyword)
    
    // 合并搜索结果，优先显示养殖基地
    const allResults = [...farmResults, ...allLocations]
    
    return allResults.filter(item => 
      item.value.toLowerCase().includes(keyword.toLowerCase())
    ).slice(0, 5) // 返回前5个结果
  }
  
  /**
   * 获取养殖基地搜索结果
   * @param {string} keyword 搜索关键词
   * @returns {Array} 养殖基地搜索结果
   */
  getFarmSearchResults(keyword) {
    if (!this.zones || this.zones.length === 0) return []
    
    return this.zones.map(zone => ({
      value: zone.properties.name,
      lon: zone.geometry.coordinates[0],
      lat: zone.geometry.coordinates[1],
      zoom: 14, // 养殖基地使用更大的缩放级别
      type: 'farm',
      farmData: zone.properties // 包含养殖基地详细信息
    })).filter(farm => 
      farm.value.toLowerCase().includes(keyword.toLowerCase())
    )
  }

  /**
   * 添加搜索标记
   * @param {number} lon 经度
   * @param {number} lat 纬度
   * @param {string} title 标记标题
   * @param {string} type 标记类型
   * @param {Object} farmData 养殖基地数据
   */
  addSearchMarker(lon, lat, title, type = 'city', farmData = null) {
    if (!this.map) return
    
    // 根据类型设置不同的标记图标
    let markerIconUrl
    if (type === 'farm') {
      markerIconUrl = this.getFarmSearchMarkerIcon()
    } else {
      markerIconUrl = this.getSearchMarkerIcon()
    }
    
    // 创建标记图标
    const markerIcon = new window.T.Icon({
      iconUrl: markerIconUrl,
      iconSize: new window.T.Point(32, 32),
      iconAnchor: new window.T.Point(16, 32)
    })
    
    // 创建标记
    const marker = new window.T.Marker(
      new window.T.LngLat(lon, lat),
      { icon: markerIcon }
    )
    
    // 添加到地图
    this.map.addOverLay(marker)
    this.searchMarkers.push(marker)
    
    // 根据类型设置不同的信息窗口内容
    let infoContent
    if (type === 'farm' && farmData) {
      infoContent = `
        <div style=\"padding: 10px; min-width: 200px;\">
          <h4 style=\"margin: 0 0 8px 0; color: #409EFF;\">${title}</h4>
          <p style=\"margin: 2px 0; font-size: 12px;\"><strong>类型:</strong> ${farmData.type || '养殖基地'}</p>
          <p style=\"margin: 2px 0; font-size: 12px;\"><strong>面积:</strong> ${farmData.area || 0}亩</p>
          <p style=\"margin: 2px 0; font-size: 12px;\"><strong>养殖品种:</strong> ${farmData.species || '未知'}</p>
          <p style=\"margin: 2px 0; font-size: 12px;\"><strong>水质:</strong> ${farmData.waterQuality || '未知'}</p>
          <p style=\"margin: 2px 0; font-size: 12px; color: #67C23A;\">养殖基地搜索结果</p>
        </div>
      `
    } else {
      infoContent = `<div style=\"padding: 10px;\"><h4>${title}</h4><p>搜索定位点</p></div>`
    }
    
    // 添加信息窗口
    const infoWindow = new window.T.InfoWindow({
      content: infoContent,
      offset: new window.T.Point(0, -32)
    })
    
    marker.addEventListener("click", () => {
      this.map.openInfoWindow(infoWindow, new window.T.LngLat(lon, lat))
    })
  }

  /**
   * 获取搜索标记图标
   * @returns {string} SVG图标URL
   */
  getSearchMarkerIcon() {
    const svgContent = `<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 32 32\" width=\"32\" height=\"32\">
      <circle cx=\"16\" cy=\"16\" r=\"14\" fill=\"#409EFF\" stroke=\"#fff\" stroke-width=\"2\"/>
      <circle cx=\"16\" cy=\"16\" r=\"6\" fill=\"#fff\"/>
      <circle cx=\"16\" cy=\"16\" r=\"2\" fill=\"#409EFF\"/>
    </svg>`
    
    return `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svgContent)}`
  }
  
  /**
   * 获取养殖基地搜索标记图标
   * @returns {string} SVG图标URL
   */
  getFarmSearchMarkerIcon() {
    const svgContent = `<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 32 32\" width=\"32\" height=\"32\">
      <circle cx=\"16\" cy=\"16\" r=\"14\" fill=\"#67C23A\" stroke=\"#fff\" stroke-width=\"2\"/>
      <circle cx=\"16\" cy=\"16\" r=\"6\" fill=\"#fff\"/>
      <circle cx=\"16\" cy=\"16\" r=\"2\" fill=\"#67C23A\"/>
      <text x=\"16\" y=\"20\" text-anchor=\"middle\" fill=\"#67C23A\" font-size=\"12\" font-weight=\"bold\">渔</text>
    </svg>`
    
    return `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svgContent)}`
  }

  /**
   * 搜索并定位
   * @param {string} keyword 搜索关键词
   * @param {number} lon 经度（可选）
   * @param {number} lat 纬度（可选）
   * @param {number} zoom 缩放级别（可选）
   * @param {string} type 搜索类型（可选）
   * @param {Object} farmData 养殖基地数据（可选）
   */
  searchAndLocate(keyword, lon, lat, zoom, type = 'city', farmData = null) {
    if (!this.map) return
    
    // 清空之前的搜索结果
    this.clearSearchResults()
    
    // 如果有精确坐标，直接定位
    if (lon && lat) {
      const center = new window.T.LngLat(lon, lat)
      this.map.centerAndZoom(center, zoom || (type === 'farm' ? 14 : 12))
      
      return
    }
    
    // 模拟搜索逻辑（实际项目中应该调用天地图搜索API）
    const mockResults = this.getMockSearchResults(keyword)
    this.searchResults = mockResults
    
    if (mockResults.length > 0) {
      // 定位到第一个结果
      const firstResult = mockResults[0]
      const center = new window.T.LngLat(firstResult.lon, firstResult.lat)
      this.map.centerAndZoom(center, firstResult.zoom || (firstResult.type === 'farm' ? 14 : 12))
           
      // 触发搜索完成事件
      this.triggerSearchComplete(mockResults)
    } else {
      ElMessage.warning(`未找到与\"${keyword}\"相关的结果`)
    }
  }

  /**
   * 清空搜索结果
   */
  clearSearchResults() {
    if (!this.map) return
    
    // 移除搜索标记
    this.searchMarkers.forEach(marker => {
      if (marker && typeof marker.remove === 'function') {
        try {
          this.map.removeOverLay(marker)
        } catch (e) {
          console.warn('移除搜索标记失败:', e)
        }
      }
    })
    this.searchMarkers = []
    this.searchResults = []
  }

  /**
   * 触发搜索完成事件
   * @param {Array} results 搜索结果
   */
  triggerSearchComplete(results) {
    const event = new CustomEvent('searchComplete', {
      detail: {
        results: results,
        timestamp: new Date().toISOString()
      }
    })
    window.dispatchEvent(event)
  }

  /**
   * 添加设备标记
   * @param {Array} devices 设备数据
   * @param {Function} onDeviceClick 设备点击回调函数
   */
  async addDeviceMarkers(devices = [], onDeviceClick = null) {
    if (!this.map) return
    
    // 清空现有设备标记
    this.clearDeviceMarkers()
    
    devices.forEach(device => {
      if (!device.lon || !device.lat) return
      
      // 根据设备类型设置图标
      const iconUrl = this.getDeviceIconUrl(device.type, device.status)
      const markerIcon = new window.T.Icon({
        iconUrl: iconUrl,
        iconSize: new window.T.Point(12, 12),
        iconAnchor: new window.T.Point(6, 6)
      })
      
      // 创建标记
      const marker = new window.T.Marker(
        new window.T.LngLat(device.lon, device.lat),
        { icon: markerIcon }
      )
      
      // 绑定点击事件
      marker.addEventListener("click", () => {
        console.log('设备点击:', device)
        
        // 调用点击回调函数
        if (onDeviceClick && typeof onDeviceClick === 'function') {
          console.log('调用设备点击回调函数')
          onDeviceClick(device)
        } else {
          console.log('没有提供回调函数，显示默认信息窗口')
          // 如果没有提供回调函数，显示默认信息窗口
          this.showDeviceInfoWindow(marker, device)
        }
      })
      
      // 添加到地图（根据图层可见性决定是否显示）
      if (this.deviceLayerVisible[device.type]) {
        this.map.addOverLay(marker)
      }
      
      // 保存到对应的设备类型数组（确保设备类型存在）
      if (this.deviceMarkers[device.type]) {
        this.deviceMarkers[device.type].push(marker)
      } else {
        console.warn(`未知的设备类型: ${device.type}，将添加到默认数组`)
        this.deviceMarkers.air.push(marker) // 默认添加到无人机数组
      }
      this.markers.push(marker)
    })
  }

  /**
   * 设置设备图层可见性
   * @param {string} deviceType 设备类型 (air/water/shore)
   * @param {boolean} visible 是否可见
   */
  setDeviceLayerVisible(deviceType, visible) {
    if (!this.deviceLayerVisible.hasOwnProperty(deviceType)) {
      console.warn(`未知的设备类型: ${deviceType}`)
      return
    }
    
    this.deviceLayerVisible[deviceType] = visible
    
    // 更新该类型所有标记的显示状态
    this.deviceMarkers[deviceType].forEach(marker => {
      if (visible) {
        this.map.addOverLay(marker)
      } else {
        this.map.removeOverLay(marker)
      }
    })
  }
  
  /**
   * 清空设备标记
   */
  clearDeviceMarkers() {
    Object.values(this.deviceMarkers).forEach(markerArray => {
      markerArray.forEach(marker => {
        if (marker && typeof marker.remove === 'function') {
          try {
            this.map.removeOverLay(marker)
          } catch (e) {
            console.warn('移除设备标记失败:', e)
          }
        }
      })
    })
    
    // 重置设备标记数组
    this.deviceMarkers = {
      air: [],
      water: [],
      shore: []
    }
  }

  /**
   * 获取设备图标URL
   * @param {string} type 设备类型
   * @param {string} status 设备状态
   * @returns {string} SVG图标URL
   */
/**
   * 获取设备图标URL
   * @param {string} type 设备类型
   * @param {string} status 设备状态
   * @returns {string} SVG图标URL
   */
  getDeviceIconUrl(type, status) {
  const getDeviceIcon = (deviceType) => { 
    const icons = { air: '🚁', water: '🚢', shore: '📡' } 
    return icons[deviceType] || '📍' 
  }
  
  // 与图例完全一致的图标设计
  const deviceIcons = {
    air: {
      // 无人机图标 - 蓝色圆点
      online: {
        color: '#409EFF',
        size: 24
      },
      offline: {
        color: '#999999',
        size: 24
      }
    },
    water: {
      // 无人船图标 - 绿色圆点
      online: {
        color: '#67C23A', 
        size: 24
      },
      offline: {
        color: '#999999',
        size: 24
      }
    },
    shore: {
      // 传感器图标 - 橙色圆点
      online: {
        color: '#E6A23C',
        size: 24
      },
      offline: {
        color: '#999999',
        size: 24
      }
    }
  }
  
  const iconConfig = deviceIcons[type]?.[status] || deviceIcons.shore.offline
  const scaledSize = iconConfig.size * 10
  
  // 创建包含emoji图标的SVG
  const emojiIcon = getDeviceIcon(type)
  
  const svgContent = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 48 48" width="${scaledSize}" height="${scaledSize}">
    <!-- 纯色圆点 -->
    <circle cx="24" cy="24" r="16" fill="${iconConfig.color}" fill-opacity="0.95"/>
    
    <!-- 白色边框 -->
    <circle cx="24" cy="24" r="23" fill="none" stroke="white" stroke-width="1"/>
    
    <!-- emoji图标文本 -->
    <text x="24" y="32" text-anchor="middle" fill="white" font-size="24" font-family="Arial, sans-serif">${emojiIcon}</text>
  </svg>`
  
  return `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svgContent)}`
}

/**
 * 添加养殖区域标记
 * @param {Array} farms 养殖区域数据
 */
async addFarmMarkers(farms = []) {
  if (!this.map) return
  
  // 清空现有养殖区域标记
  this.clearFarmMarkers()
  
  farms.forEach(farm => {
    if (!farm.geometry || !farm.geometry.coordinates) return
    
    const [lon, lat] = farm.geometry.coordinates
    const properties = farm.properties || {}
    
    // 预警点位模式：只显示预警和异常点位
    if (this.warningOnlyMode) {
      const status = properties.status || 'normal'
      if (status === 'normal') {
        return  // 跳过正常状态的点位
      }
    }
    
    // 创建养殖区域标记
    this.addFarmMarker(lon, lat, properties)
  })
}

/**
 * 添加养殖区域标记
 * @param {number} lon 经度
 * @param {number} lat 纬度  
 * @param {Object} properties 属性数据
 */
addFarmMarker(lon, lat, properties) {
  // 根据养殖状态设置图标颜色
  const statusColors = {
    normal: '#67C23A',    // 正常 - 绿色
    warning: '#E6A23C',   // 预警 - 橙色
    danger: '#F56C6C'     // 异常 - 红色
  }
  
  const status = properties.status || 'normal'
  const color = statusColors[status] || statusColors.normal
  
  // 创建养殖区域图标
  const iconUrl = this.createFarmIcon(color, status)
  const markerIcon = new window.T.Icon({
    iconUrl: iconUrl,
    iconSize: new window.T.Point(48, 48),
    iconAnchor: new window.T.Point(24, 24)
  })
  
  // 创建标记
  const marker = new window.T.Marker(
    new window.T.LngLat(lon, lat),
    { icon: markerIcon }
  )
  
  // 绑定点击事件
  marker.addEventListener("click", () => {
    this.showFarmInfo(properties, lon, lat)
  })
  
  // 添加到地图
  if (this.map.addOverlay) {
    this.map.addOverlay(marker)
  } else if (this.map.addOverLay) {
    this.map.addOverLay(marker)
  }
  
  // 保存标记引用
  if (!this.farmMarkers) this.farmMarkers = []
  this.farmMarkers.push(marker)
}

/**
 * 创建养殖区域图标
 * @param {string} color 图标颜色
 * @param {string} status 状态
 */
createFarmIcon(color, status) {
  const isWarning = status === 'warning'
  const isDanger = status === 'danger'
  
  // 根据状态调整颜色
  const statusColor = isDanger ? '#ff3366' : (isWarning ? '#ffaa33' : color)
  
  const svgContent = `<svg width="120" height="120" viewBox="0 0 120 120" xmlns="http://www.w3.org/2000/svg"> 
   <!-- 背景光晕（亮蓝氛围） --> 
   <circle cx="60" cy="60" r="45" fill="none" stroke="rgba(0, 191, 255, 0.4)" stroke-width="2"> 
     <animate attributeName="r" values="45;50;45" dur="3s" repeatCount="indefinite" /> 
     <animate attributeName="opacity" values="0.4;0.6;0.4" dur="3s" repeatCount="indefinite" /> 
   </circle> 
   
   <!-- 外层透明圆环（玻璃质感） --> 
   <circle cx="60" cy="60" r="40" fill="none" 
           stroke="url(#outerGradient)" stroke-width="4" 
           opacity="0.9" /> 
   
   <!-- 内层透明定位图标主体 --> 
   <path d="M60,25 L85,65 L60,95 L35,65 Z" fill="url(#innerGradient)" opacity="0.8"> 
     <animate attributeName="opacity" values="0.8;1;0.8" dur="4s" repeatCount="indefinite" /> 
   </path> 
   
   <!-- 中心科技点 --> 
   <circle cx="60" cy="65" r="8" fill="${statusColor}" opacity="0.9"> 
     <animate attributeName="r" values="8;10;8" dur="2s" repeatCount="indefinite" /> 
   </circle> 
   
   <!-- 渐变定义 --> 
   <defs> 
     <!-- 外层圆环渐变 --> 
     <linearGradient id="outerGradient" x1="0%" y1="0%" x2="100%" y2="100%"> 
       <stop offset="0%" stop-color="#00BFFF" stop-opacity="0.8" /> 
       <stop offset="50%" stop-color="#00FFFF" stop-opacity="1" /> 
       <stop offset="100%" stop-color="#1E90FF" stop-opacity="0.8" /> 
     </linearGradient> 
     
     <!-- 内层定位图标渐变 --> 
     <linearGradient id="innerGradient" x1="0%" y1="0%" x2="100%" y2="100%"> 
       <stop offset="0%" stop-color="#87CEEB" stop-opacity="0.7" /> 
       <stop offset="100%" stop-color="#4682B4" stop-opacity="0.9" /> 
     </linearGradient> 
   </defs> 
 </svg>`
  
  return `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svgContent)}`
}

/**
 * 切换养殖边界显示/隐藏
 * @param {boolean} show 是否显示养殖边界
 */
toggleFarmBoundaries(show = true) {
  if (!this.map || !this.layers.farmBoundariesOverlay) return
  
  if (show) {
    // 显示养殖边界
    this.map.addOverLay(this.layers.farmBoundariesOverlay)
  } else {
    // 隐藏养殖边界
    this.map.removeOverLay(this.layers.farmBoundariesOverlay)
  }
}

/**
 * 切换预警点位模式（只显示预警和异常点位）
 * @param {boolean} enable 是否启用预警点位模式
 */
toggleWarningOnlyMode(enable = true) {
  this.warningOnlyMode = enable
  
  // 重新加载养殖区域标记
  if (this.zones && this.zones.length > 0) {
    this.addFarmMarkers(this.zones)
  }
}

/**
 * 清除养殖区域标记（包括边界和图标）
 */
clearAllFarmLayers() {
  // 清空养殖区域标记
  this.clearFarmMarkers()
  
  // 清空养殖区域边界
  this.removeFarmBoundariesOverlay()
}

/**
 * 创建名称标签SVG
 * @param {string} text 显示文本
 * @param {string} status 状态
 */
createLabelSvg(text, status) {
  const statusColors = {
    normal: '#1E3A8A',
    warning: '#E6A23C', 
    danger: '#F56C6C'
  }
  
  const color = statusColors[status] || statusColors.normal
  
  const svgContent = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 80 32" width="80" height="32">
    <!-- 虚拟科技感方框背景 -->
    <rect x="4" y="4" width="72" height="24" rx="4" fill="rgba(30, 58, 138, 0.1)" stroke="url(#labelBorderGradient)" stroke-width="2"/>
    
    <!-- 内层发光边框 -->
    <rect x="6" y="6" width="68" height="20" rx="3" fill="none" stroke="url(#labelGlowGradient)" stroke-width="1" opacity="0.8">
      <animate attributeName="opacity" values="0.8;1;0.8" dur="2s" repeatCount="indefinite" />
    </rect>
    
    <!-- 数据流效果 -->
    <rect x="8" y="8" width="64" height="16" rx="2" fill="none" stroke="#00ffff" stroke-width="1" stroke-dasharray="3,2" opacity="0.6">
      <animate attributeName="stroke-dashoffset" values="0;8" dur="1s" repeatCount="indefinite" />
    </rect>
    
    <!-- 状态指示点 -->
    <circle cx="72" y="10" r="3" fill="${color}" opacity="0.9">
      <animate attributeName="r" values="3;4;3" dur="1.5s" repeatCount="indefinite" />
    </circle>
    
    <!-- 文本 -->
    <text x="40" y="20" text-anchor="middle" fill="#ffffff" font-size="14" font-weight="bold" font-family="Arial, sans-serif" opacity="0.9">
      ${text}
    </text>
    
    <!-- 渐变定义 -->
    <defs>
      <!-- 边框渐变 -->
      <linearGradient id="labelBorderGradient" x1="0%" y1="0%" x2="100%" y2="100%">
        <stop offset="0%" stop-color="#3B82F6" />
        <stop offset="50%" stop-color="#00ffff" />
        <stop offset="100%" stop-color="#3B82F6" />
      </linearGradient>
      
      <!-- 发光渐变 -->
      <linearGradient id="labelGlowGradient" x1="0%" y1="0%" x2="100%" y2="100%">
        <stop offset="0%" stop-color="#00ffff" stop-opacity="0.8" />
        <stop offset="100%" stop-color="#3B82F6" stop-opacity="0.8" />
      </linearGradient>
    </defs>
  </svg>`
  
  return `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svgContent)}`
}

/**
 * 显示养殖区域信息
 * @param {Object} properties 属性数据
 * @param {number} lon 经度
 * @param {number} lat 纬度
 */
showFarmInfo(properties, lon, lat) {
  // 触发自定义事件，让Dashboard.vue显示页面弹窗
  const event = new CustomEvent('farmInfoShow', {
    detail: {
      properties: properties,
      coordinates: { lon, lat },
      timestamp: new Date().toISOString()
    }
  })
  window.dispatchEvent(event)
}

/**
 * 清空养殖区域标记
 */
clearFarmMarkers() {
  if (!this.map) return
  
  // 清空标记
  if (this.farmMarkers) {
    this.farmMarkers.forEach(marker => {
      if (this.map.removeOverlay) {
        this.map.removeOverlay(marker)
      } else if (this.map.removeOverLay) {
        this.map.removeOverLay(marker)
      }
    })
    this.farmMarkers = []
  }
  

}
  /**
   * 销毁地图实例
   */
  destroy() {
    // 清空所有图层和标记
    this.clearMarkers()
    this.clearHeatmap()
    this.clearTrajectoryLayer()
    this.removeFarmBoundariesOverlay()
    this.clearSearchResults()
    
    // 销毁地图实例 - 天地图API可能没有destroy方法，使用安全的方式
    if (this.map) {
      try {
        // 尝试调用destroy方法，如果不存在则忽略
        if (typeof this.map.destroy === 'function') {
          this.map.destroy()
        } else {
          // 如果destroy方法不存在，直接移除地图容器内容
          const container = document.getElementById(this.containerId)
          if (container) {
            container.innerHTML = ''
          }
        }
      } catch (error) {
        console.warn('销毁地图实例时出错:', error)
        // 确保无论如何都清空地图容器
        const container = document.getElementById(this.containerId)
        if (container) {
          container.innerHTML = ''
        }
      }
      this.map = null
    }
    
    // 重置状态
    this.layers = {
      imageLayer: null,
      ciaLayer: null,
      heatLayer: [],
      farmBoundaries: [],
      farmBoundariesOverlay: null,
      trajectoryLayer: []
    }
  }
}

// 导出工具类
export { TiandituMap }

// 导出便捷创建函数
export const createTiandituMap = (options) => {
  const mapInstance = new TiandituMap(options)
  return mapInstance.init()
}

// 默认导出
export default TiandituMap