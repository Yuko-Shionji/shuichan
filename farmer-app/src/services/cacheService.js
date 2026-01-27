import localforage from 'localforage'
<<<<<<< HEAD
import dayjs from 'dayjs'
=======
import * as dayjs from 'dayjs'
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
import axios from 'axios'

// LocalForage配置
const CONFIG = {
  name: 'FarmerApp',
  storeName: 'farmer_data',
  description: '养殖户APP离线缓存数据'
}

// 初始化LocalForage
export function initLocalForage() {
  localforage.config(CONFIG)
  
  // 创建不同类型数据的存储实例
  window.feedCache = localforage.createInstance({
    storeName: 'feed_records'
  })
  
  window.medicationCache = localforage.createInstance({
    storeName: 'medication_records'
  })
  
  window.syncQueue = localforage.createInstance({
    storeName: 'sync_queue'
  })
  
  // 启动自动同步检查
  startAutoSync()
}

// 存储投喂记录
export async function saveFeedRecord(record) {
  const id = `feed_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`
  const recordWithId = {
    ...record,
    id,
    createdAt: dayjs().format('YYYY-MM-DD HH:mm:ss'),
    synced: false,
    syncAttempts: 0
  }
  
  await window.feedCache.setItem(id, recordWithId)
  await addToSyncQueue('feed', id)
  
  return recordWithId
}

// 存储用药记录
export async function saveMedicationRecord(record) {
  const id = `med_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`
  const recordWithId = {
    ...record,
    id,
    createdAt: dayjs().format('YYYY-MM-DD HH:mm:ss'),
    synced: false,
    syncAttempts: 0
  }
  
  await window.medicationCache.setItem(id, recordWithId)
  await addToSyncQueue('medication', id)
  
  return recordWithId
}

// 获取所有投喂记录
export async function getAllFeedRecords() {
  const records = []
  await window.feedCache.iterate((value) => {
    records.push(value)
  })
  return records.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
}

// 获取所有用药记录
export async function getAllMedicationRecords() {
  const records = []
  await window.medicationCache.iterate((value) => {
    records.push(value)
  })
  return records.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
}

// 添加到同步队列
export async function addToSyncQueue(type, id) {
  const queueItem = {
    type,
    id,
    addedAt: dayjs().format('YYYY-MM-DD HH:mm:ss'),
    syncStatus: 'pending'
  }
  await window.syncQueue.setItem(`${type}_${id}`, queueItem)
}

// 检查网络连接
export function checkNetwork() {
  return navigator.onLine
}

// 清除本地缓存
export async function clearLocalCache() {
  await window.feedCache.clear()
  await window.medicationCache.clear()
  await window.syncQueue.clear()
}

// 同步单个记录
export async function syncRecord(type, id) {
  try {
    let record
    if (type === 'feed') {
      record = await window.feedCache.getItem(id)
    } else if (type === 'medication') {
      record = await window.medicationCache.getItem(id)
    }
    
    if (!record || record.synced) return true
    
    // 模拟API请求
    await axios.post(`/api/${type}s`, record)
    
    // 更新记录状态
    record.synced = true
    record.syncedAt = dayjs().format('YYYY-MM-DD HH:mm:ss')
    
    if (type === 'feed') {
      await window.feedCache.setItem(id, record)
    } else if (type === 'medication') {
      await window.medicationCache.setItem(id, record)
    }
    
    // 从同步队列中移除
    await window.syncQueue.removeItem(`${type}_${id}`)
    
    return true
  } catch (error) {
    console.error('同步记录失败:', error)
    
    // 更新同步尝试次数
    let record
    if (type === 'feed') {
      record = await window.feedCache.getItem(id)
    } else if (type === 'medication') {
      record = await window.medicationCache.getItem(id)
    }
    
    if (record) {
      record.syncAttempts = (record.syncAttempts || 0) + 1
      if (type === 'feed') {
        await window.feedCache.setItem(id, record)
      } else if (type === 'medication') {
        await window.medicationCache.setItem(id, record)
      }
    }
    
    return false
  }
}

// 同步所有待同步记录
export async function syncAllRecords() {
  if (!checkNetwork()) return false
  
  const queueItems = []
  await window.syncQueue.iterate((value) => {
    queueItems.push(value)
  })
  
  const syncResults = []
  for (const item of queueItems) {
    const result = await syncRecord(item.type, item.id)
    syncResults.push(result)
  }
  
  return syncResults.every(r => r)
}

// 启动自动同步检查
function startAutoSync() {
  // 每5分钟检查一次网络状态并尝试同步
  setInterval(async () => {
    if (checkNetwork()) {
      console.log('网络已连接，尝试同步数据...')
      await syncAllRecords()
    }
  }, 5 * 60 * 1000)
  
  // 监听网络状态变化
  window.addEventListener('online', async () => {
    console.log('网络已连接，立即同步数据...')
    await syncAllRecords()
  })
}

// 获取同步状态
export async function getSyncStatus() {
  const queueItems = []
  await window.syncQueue.iterate((value) => {
    queueItems.push(value)
  })
  
  return {
    pendingCount: queueItems.length,
    lastSyncAttempt: localStorage.getItem('lastSyncAttempt'),
    lastSuccessfulSync: localStorage.getItem('lastSuccessfulSync')
  }
}

// 手动触发同步
export async function manualSync() {
  if (!checkNetwork()) {
    throw new Error('当前网络不可用，请检查网络连接后重试')
  }
  
  localStorage.setItem('lastSyncAttempt', dayjs().format('YYYY-MM-DD HH:mm:ss'))
  
  const success = await syncAllRecords()
  
  if (success) {
    localStorage.setItem('lastSuccessfulSync', dayjs().format('YYYY-MM-DD HH:mm:ss'))
  }
  
  return success
}