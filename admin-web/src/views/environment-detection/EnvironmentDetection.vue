<template>
  <div class="environment-detection-container">
    <el-card shadow="hover" class="main-card">
      <template #header>
        <div class="card-header">
          <span>环境检测</span>
          <div class="header-actions">
            <el-button type="primary" size="small" @click="runAllTests">重新检测</el-button>
            <el-dropdown trigger="click">
              <el-button type="success" size="small">
                导出结果 <el-icon class="el-icon--right"><arrow-down /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="exportAsText">文本格式</el-dropdown-item>
                  <el-dropdown-item @click="exportAsJSON">JSON格式</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </template>

      <!-- 检测结果展示区域 -->
      <div class="detection-results">
        <!-- 浏览器信息 -->
        <el-card shadow="hover" class="result-card">
          <template #header>
            <div class="card-title">
              <el-icon><browser /></el-icon>
              <span>浏览器信息</span>
            </div>
          </template>
          <el-descriptions border :column="2" size="small">
            <el-descriptions-item label="浏览器类型">{{ browserInfo.name }}</el-descriptions-item>
            <el-descriptions-item label="浏览器版本">{{ browserInfo.version }}</el-descriptions-item>
            <el-descriptions-item label="用户代理">{{ browserInfo.userAgent }}</el-descriptions-item>
            <el-descriptions-item label="引擎">{{ browserInfo.engine }}</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- 操作系统信息 -->
        <el-card shadow="hover" class="result-card">
          <template #header>
            <div class="card-title">
              <el-icon><monitor /></el-icon>
              <span>操作系统信息</span>
            </div>
          </template>
          <el-descriptions border :column="2" size="small">
            <el-descriptions-item label="操作系统">{{ osInfo.name }}</el-descriptions-item>
            <el-descriptions-item label="版本">{{ osInfo.version }}</el-descriptions-item>
            <el-descriptions-item label="平台">{{ osInfo.platform }}</el-descriptions-item>
            <el-descriptions-item label="架构">{{ osInfo.architecture }}</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- 网络信息 -->
        <el-card shadow="hover" class="result-card">
          <template #header>
            <div class="card-title">
              <el-icon><connection /></el-icon>
              <span>网络信息</span>
            </div>
          </template>
          <el-descriptions border :column="2" size="small">
            <el-descriptions-item label="连接状态">{{ networkInfo.status }}</el-descriptions-item>
            <el-descriptions-item label="连接类型">{{ networkInfo.type }}</el-descriptions-item>
            <el-descriptions-item label="有效带宽">{{ networkInfo.speed }}</el-descriptions-item>
            <el-descriptions-item label="IP地址">{{ networkInfo.ip }}</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- 屏幕信息 -->
        <el-card shadow="hover" class="result-card">
          <template #header>
            <div class="card-title">
              <el-icon><full-screen /></el-icon>
              <span>屏幕信息</span>
            </div>
          </template>
          <el-descriptions border :column="2" size="small">
            <el-descriptions-item label="分辨率">{{ screenInfo.resolution }}</el-descriptions-item>
            <el-descriptions-item label="可用分辨率">{{ screenInfo.availableResolution }}</el-descriptions-item>
            <el-descriptions-item label="像素密度">{{ screenInfo.pixelDensity }}</el-descriptions-item>
            <el-descriptions-item label="方向">{{ screenInfo.orientation }}</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- JavaScript信息 -->
        <el-card shadow="hover" class="result-card">
          <template #header>
            <div class="card-title">
              <el-icon><cpu /></el-icon>
              <span>JavaScript信息</span>
            </div>
          </template>
          <el-descriptions border :column="2" size="small">
            <el-descriptions-item label="版本">{{ jsInfo.version }}</el-descriptions-item>
            <el-descriptions-item label="启用状态">{{ jsInfo.enabled }}</el-descriptions-item>
            <el-descriptions-item label="时区">{{ jsInfo.timezone }}</el-descriptions-item>
            <el-descriptions-item label="语言">{{ jsInfo.language }}</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- 存储信息 -->
        <el-card shadow="hover" class="result-card">
          <template #header>
            <div class="card-title">
              <el-icon><data-analysis /></el-icon>
              <span>存储信息</span>
            </div>
          </template>
          <el-descriptions border :column="2" size="small">
            <el-descriptions-item label="Cookie">{{ storageInfo.cookie }}</el-descriptions-item>
            <el-descriptions-item label="LocalStorage">{{ storageInfo.localStorage }}</el-descriptions-item>
            <el-descriptions-item label="SessionStorage">{{ storageInfo.sessionStorage }}</el-descriptions-item>
            <el-descriptions-item label="IndexedDB">{{ storageInfo.indexedDB }}</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- WebGL信息 -->
        <el-card shadow="hover" class="result-card">
          <template #header>
            <div class="card-title">
              <el-icon><picture /></el-icon>
              <span>WebGL信息</span>
            </div>
          </template>
          <el-descriptions border :column="2" size="small">
            <el-descriptions-item label="支持状态">{{ webglInfo.supported }}</el-descriptions-item>
            <el-descriptions-item label="版本">{{ webglInfo.version }}</el-descriptions-item>
            <el-descriptions-item label="渲染器">{{ webglInfo.renderer }}</el-descriptions-item>
            <el-descriptions-item label="供应商">{{ webglInfo.vendor }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Browser, Monitor, Connection, FullScreen, Cpu, DataAnalysis, Picture, ArrowDown } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 检测结果数据
const browserInfo = ref({
  name: '检测中...',
  version: '检测中...',
  userAgent: '检测中...',
  engine: '检测中...'
})

const osInfo = ref({
  name: '检测中...',
  version: '检测中...',
  platform: '检测中...',
  architecture: '检测中...'
})

const networkInfo = ref({
  status: '检测中...',
  type: '检测中...',
  speed: '检测中...',
  ip: '检测中...'
})

const screenInfo = ref({
  resolution: '检测中...',
  availableResolution: '检测中...',
  pixelDensity: '检测中...',
  orientation: '检测中...'
})

const jsInfo = ref({
  version: '检测中...',
  enabled: '检测中...',
  timezone: '检测中...',
  language: '检测中...'
})

const storageInfo = ref({
  cookie: '检测中...',
  localStorage: '检测中...',
  sessionStorage: '检测中...',
  indexedDB: '检测中...'
})

const webglInfo = ref({
  supported: '检测中...',
  version: '检测中...',
  renderer: '检测中...',
  vendor: '检测中...'
})

// 页面加载时运行所有检测
onMounted(() => {
  runAllTests()
})

// 运行所有检测
const runAllTests = () => {
  detectBrowserInfo()
  detectOSInfo()
  detectNetworkInfo()
  detectScreenInfo()
  detectJSInfo()
  detectStorageInfo()
  detectWebGLInfo()
  ElMessage.success('检测完成')
}

// 浏览器信息检测
const detectBrowserInfo = () => {
  const userAgent = navigator.userAgent
  let name = '未知浏览器'
  let version = '未知版本'
  let engine = '未知引擎'

  // 检测浏览器类型和版本
  if (userAgent.indexOf('Chrome') > -1) {
    name = 'Chrome'
    version = userAgent.match(/Chrome\/(\d+\.\d+)/)[1]
  } else if (userAgent.indexOf('Firefox') > -1) {
    name = 'Firefox'
    version = userAgent.match(/Firefox\/(\d+\.\d+)/)[1]
  } else if (userAgent.indexOf('Safari') > -1 && userAgent.indexOf('Chrome') === -1) {
    name = 'Safari'
    version = userAgent.match(/Version\/(\d+\.\d+)/)[1]
  } else if (userAgent.indexOf('Edge') > -1) {
    name = 'Edge'
    version = userAgent.match(/Edge\/(\d+\.\d+)/)[1]
  } else if (userAgent.indexOf('MSIE') > -1 || userAgent.indexOf('Trident') > -1) {
    name = 'Internet Explorer'
    version = userAgent.match(/(MSIE\s|rv:)(\d+\.\d+)/)[2]
  }

  // 检测渲染引擎
  if (userAgent.indexOf('AppleWebKit') > -1) {
    engine = 'WebKit'
  } else if (userAgent.indexOf('Gecko') > -1) {
    engine = 'Gecko'
  } else if (userAgent.indexOf('Trident') > -1) {
    engine = 'Trident'
  } else if (userAgent.indexOf('Presto') > -1) {
    engine = 'Presto'
  }

  browserInfo.value = {
    name,
    version,
    userAgent,
    engine
  }
}

// 操作系统信息检测
const detectOSInfo = () => {
  const userAgent = navigator.userAgent
  const platform = navigator.platform
  let name = '未知操作系统'
  let version = '未知版本'
  let architecture = '未知架构'

  // 检测操作系统类型
  if (userAgent.indexOf('Win') > -1) {
    name = 'Windows'
    if (userAgent.indexOf('Windows NT 10.0') > -1) {
      version = '10/11'
    } else if (userAgent.indexOf('Windows NT 6.3') > -1) {
      version = '8.1'
    } else if (userAgent.indexOf('Windows NT 6.2') > -1) {
      version = '8'
    } else if (userAgent.indexOf('Windows NT 6.1') > -1) {
      version = '7'
    } else if (userAgent.indexOf('Windows NT 6.0') > -1) {
      version = 'Vista'
    } else if (userAgent.indexOf('Windows NT 5.1') > -1) {
      version = 'XP'
    }
  } else if (userAgent.indexOf('Mac') > -1) {
    name = 'macOS'
    version = userAgent.match(/Mac OS X (\d+_\d+)/) ? userAgent.match(/Mac OS X (\d+_\d+)/)[1].replace('_', '.') : '未知'
  } else if (userAgent.indexOf('Linux') > -1) {
    name = 'Linux'
  } else if (userAgent.indexOf('Android') > -1) {
    name = 'Android'
    version = userAgent.match(/Android (\d+\.\d+)/)[1]
  } else if (userAgent.indexOf('iOS') > -1) {
    name = 'iOS'
    version = userAgent.match(/OS (\d+_\d+)/)[1].replace('_', '.')
  }

  // 检测架构
  if (userAgent.indexOf('WOW64') > -1 || userAgent.indexOf('Win64') > -1) {
    architecture = '64位'
  } else if (userAgent.indexOf('x86_64') > -1) {
    architecture = '64位'
  } else {
    architecture = '32位'
  }

  osInfo.value = {
    name,
    version,
    platform,
    architecture
  }
}

// 网络信息检测
const detectNetworkInfo = () => {
  const connection = navigator.connection || navigator.mozConnection || navigator.webkitConnection
  let status = navigator.onLine ? '在线' : '离线'
  let type = '未知类型'
  let speed = '未知'
  let ip = '检测中...'

  if (connection) {
    type = connection.effectiveType || connection.type || '未知类型'
    speed = connection.downlink ? `${connection.downlink} Mbps` : '未知'
  }

  // 获取IP地址（模拟，实际项目中应从服务器获取）
  setTimeout(() => {
    networkInfo.value.ip = '192.168.1.100' // 模拟IP
  }, 1000)

  networkInfo.value = {
    status,
    type,
    speed,
    ip
  }
}

// 屏幕信息检测
const detectScreenInfo = () => {
  const resolution = `${screen.width} × ${screen.height}`
  const availableResolution = `${screen.availWidth} × ${screen.availHeight}`
  const pixelDensity = `${window.devicePixelRatio}x`
  const orientation = screen.orientation ? (screen.orientation.type || '未知') : '未知'

  screenInfo.value = {
    resolution,
    availableResolution,
    pixelDensity,
    orientation
  }
}

// JavaScript信息检测
const detectJSInfo = () => {
  const version = 'ES6+'
  const enabled = '已启用'
  const timezone = Intl.DateTimeFormat().resolvedOptions().timeZone
  const language = navigator.language || navigator.userLanguage

  jsInfo.value = {
    version,
    enabled,
    timezone,
    language
  }
}

// 存储信息检测
const detectStorageInfo = () => {
  let cookie = '已禁用'
  let localStorage = '已禁用'
  let sessionStorage = '已禁用'
  let indexedDB = '已禁用'

  // 检测Cookie
  try {
    document.cookie = 'test=1'
    cookie = document.cookie.indexOf('test=1') > -1 ? '已启用' : '已禁用'
    document.cookie = 'test=1; expires=Thu, 01 Jan 1970 00:00:00 UTC'
  } catch (e) {
    cookie = '已禁用'
  }

  // 检测LocalStorage
  try {
    localStorage.setItem('test', '1')
    localStorage.removeItem('test')
    localStorage = '已启用'
  } catch (e) {
    localStorage = '已禁用'
  }

  // 检测SessionStorage
  try {
    sessionStorage.setItem('test', '1')
    sessionStorage.removeItem('test')
    sessionStorage = '已启用'
  } catch (e) {
    sessionStorage = '已禁用'
  }

  // 检测IndexedDB
  try {
    const indexedDBTest = window.indexedDB || window.mozIndexedDB || window.webkitIndexedDB || window.msIndexedDB
    indexedDB = indexedDBTest ? '已启用' : '已禁用'
  } catch (e) {
    indexedDB = '已禁用'
  }

  storageInfo.value = {
    cookie,
    localStorage,
    sessionStorage,
    indexedDB
  }
}

// WebGL信息检测
const detectWebGLInfo = () => {
  let supported = '已禁用'
  let version = '未知'
  let renderer = '未知'
  let vendor = '未知'

  try {
    const canvas = document.createElement('canvas')
    const gl = canvas.getContext('webgl') || canvas.getContext('experimental-webgl')
    
    if (gl) {
      supported = '已启用'
      version = gl.getParameter(gl.VERSION)
      renderer = gl.getParameter(gl.RENDERER)
      vendor = gl.getParameter(gl.VENDOR)
    }
  } catch (e) {
    supported = '已禁用'
  }

  webglInfo.value = {
    supported,
    version,
    renderer,
    vendor
  }
}

// 导出为文本格式
const exportAsText = () => {
  const data = {
    浏览器信息: browserInfo.value,
    操作系统信息: osInfo.value,
    网络信息: networkInfo.value,
    屏幕信息: screenInfo.value,
    JavaScript信息: jsInfo.value,
    存储信息: storageInfo.value,
    WebGL信息: webglInfo.value
  }

  let text = '环境检测结果\n\n'
  Object.keys(data).forEach(category => {
    text += `${category}:\n`
    Object.entries(data[category]).forEach(([key, value]) => {
      text += `  ${key}: ${value}\n`
    })
    text += '\n'
  })

  const blob = new Blob([text], { type: 'text/plain;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `环境检测结果_${new Date().toISOString().slice(0, 19).replace(/[:-]/g, '')}.txt`
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
  URL.revokeObjectURL(url)
  ElMessage.success('导出成功')
}

// 导出为JSON格式
const exportAsJSON = () => {
  const data = {
    检测时间: new Date().toISOString(),
    浏览器信息: browserInfo.value,
    操作系统信息: osInfo.value,
    网络信息: networkInfo.value,
    屏幕信息: screenInfo.value,
    JavaScript信息: jsInfo.value,
    存储信息: storageInfo.value,
    WebGL信息: webglInfo.value
  }

  const json = JSON.stringify(data, null, 2)
  const blob = new Blob([json], { type: 'application/json;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `环境检测结果_${new Date().toISOString().slice(0, 19).replace(/[:-]/g, '')}.json`
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
  URL.revokeObjectURL(url)
  ElMessage.success('导出成功')
}
</script>

<style scoped>
.environment-detection-container {
  padding: 20px;
  min-height: 100vh;
  background-color: #f5f7fa;
}

.main-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.detection-results {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(500px, 1fr));
  gap: 20px;
}

.result-card {
  margin-bottom: 0;
}

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
}

.card-title .el-icon {
  font-size: 18px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .detection-results {
    grid-template-columns: 1fr;
  }

  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .header-actions {
    width: 100%;
    justify-content: space-between;
  }
}
</style>