import { describe, it, expect, beforeEach, afterEach, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import OfflineMode from '@/views/OfflineMode.vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 模拟Element Plus组件和方法
vi.mock('element-plus', () => ({
  ElMessage: {
    success: vi.fn(),
    warning: vi.fn(),
    info: vi.fn(),
    error: vi.fn()
  },
  ElMessageBox: {
    confirm: vi.fn()
  }
}))

// 模拟图标
vi.mock('@element-plus/icons-vue', () => ({
  Cloud: vi.fn(),
  Download: vi.fn(),
  Setting: vi.fn(),
  CloudUpload: vi.fn(),
  CloudDownload: vi.fn(),
  RefreshLeft: vi.fn(),
  Delete: vi.fn(),
  DocumentCopy: vi.fn(),
  DocumentRestore: vi.fn(),
  Save: vi.fn()
}))

describe('OfflineMode Component', () => {
  let wrapper

  beforeEach(() => {
    wrapper = mount(OfflineMode)
  })

  describe('组件初始化', () => {
    it('应该正确初始化组件', () => {
      expect(wrapper.exists()).toBe(true)
      expect(wrapper.find('.offline-mode-container').exists()).toBe(true)
    })

    it('应该正确显示页面标题', () => {
      expect(wrapper.find('.page-title').text()).toBe('离线功能')
      expect(wrapper.find('.page-subtitle').text()).toBe('在无网络环境下依然可以使用核心功能')
    })

    it('应该初始化为在线状态', () => {
      expect(wrapper.vm.isOnline).toBe(true)
      expect(wrapper.find('.network-status').classes()).not.toContain('offline')
    })

    it('应该默认选择投喂记录功能', () => {
      expect(wrapper.vm.selectedFeature).toBe('feed')
    })
  })

  describe('网络模式切换功能', () => {
    it('应该能够切换到离线模式', async () => {
      // 点击切换到离线模式按钮
      await wrapper.find('.network-status .el-button').trigger('click')
      
      // 验证网络状态变为离线
      expect(wrapper.vm.isOnline).toBe(false)
      expect(wrapper.find('.network-status').classes()).toContain('offline')
      expect(ElMessage.success).toHaveBeenCalledWith('已切换到离线模式')
    })

    it('应该能够切换到在线模式', async () => {
      // 先切换到离线模式
      wrapper.vm.isOnline = false
      await wrapper.vm.$nextTick()
      
      // 点击切换到在线模式按钮
      await wrapper.find('.network-status.offline .el-button').trigger('click')
      
      // 验证网络状态变为在线
      expect(wrapper.vm.isOnline).toBe(true)
      expect(wrapper.find('.network-status').classes()).not.toContain('offline')
      expect(ElMessage.success).toHaveBeenCalledWith('已切换到在线模式')
    })
  })

  describe('功能选择', () => {
    it('应该能够选择不同的离线功能', async () => {
      // 选择用药记录功能
      await wrapper.vm.selectFeature('medication')
      
      // 验证功能已切换
      expect(wrapper.vm.selectedFeature).toBe('medication')
      expect(ElMessage.success).toHaveBeenCalledWith('已选择用药记录功能')
    })

    it('应该能够选择网箱管理功能', async () => {
      // 选择网箱管理功能
      await wrapper.vm.selectFeature('cages')
      
      // 验证功能已切换
      expect(wrapper.vm.selectedFeature).toBe('cages')
      expect(ElMessage.success).toHaveBeenCalledWith('已选择网箱管理功能')
    })

    it('应该能够选择环境数据功能', async () => {
      // 选择环境数据功能
      await wrapper.vm.selectFeature('environment')
      
      // 验证功能已切换
      expect(wrapper.vm.selectedFeature).toBe('environment')
      expect(ElMessage.success).toHaveBeenCalledWith('已选择环境数据功能')
    })
  })

  describe('数据同步功能', () => {
    beforeEach(() => {
      // 模拟ElMessageBox.confirm的成功回调
      ElMessageBox.confirm.mockResolvedValue()
      // 模拟setTimeout
      vi.useFakeTimers()
    })

    afterEach(() => {
      vi.restoreAllMocks()
    })

    it('应该能够同步数据', async () => {
      // 点击同步数据按钮
      await wrapper.find('[data-test="syncData"]').trigger('click')
      
      // 验证ElMessageBox.confirm被调用
      expect(ElMessageBox.confirm).toHaveBeenCalled()
      
      // 验证同步状态
      expect(wrapper.vm.syncStatus).toBe('同步中')
      expect(ElMessage.success).toHaveBeenCalledWith('开始同步数据')
      
      // 快进计时器
      vi.advanceTimersByTime(2000)
      
      // 验证同步完成
      expect(wrapper.vm.syncStatus).toBe('已完成')
      expect(wrapper.vm.pendingSyncCount).toBe('0')
      expect(ElMessage.success).toHaveBeenCalledWith('数据同步成功')
      expect(wrapper.vm.offlineHistory.length).toBeGreaterThan(0)
    })

    it('应该能够上传数据', async () => {
      // 点击上传数据按钮
      await wrapper.vm.uploadData()
      
      // 验证消息提示
      expect(ElMessage.success).toHaveBeenCalledWith('开始上传数据')
      
      // 快进计时器
      vi.advanceTimersByTime(1500)
      
      // 验证上传完成
      expect(ElMessage.success).toHaveBeenCalledWith('数据上传成功')
      expect(wrapper.vm.offlineHistory.length).toBeGreaterThan(0)
    })

    it('应该能够下载数据', async () => {
      // 点击下载数据按钮
      await wrapper.vm.downloadData()
      
      // 验证消息提示
      expect(ElMessage.success).toHaveBeenCalledWith('开始下载数据')
      
      // 快进计时器
      vi.advanceTimersByTime(1500)
      
      // 验证下载完成
      expect(ElMessage.success).toHaveBeenCalledWith('数据下载成功')
      expect(wrapper.vm.offlineHistory.length).toBeGreaterThan(0)
    })

    it('应该能够全部同步', async () => {
      // 点击全部同步按钮
      await wrapper.vm.syncAllData()
      
      // 验证消息提示
      expect(ElMessage.success).toHaveBeenCalledWith('开始全部同步')
      
      // 快进计时器
      vi.advanceTimersByTime(2000)
      
      // 验证同步完成
      expect(ElMessage.success).toHaveBeenCalledWith('全部同步完成')
      expect(wrapper.vm.offlineHistory.length).toBeGreaterThan(0)
    })
  })

  describe('数据清理功能', () => {
    beforeEach(() => {
      // 模拟ElMessageBox.confirm
      ElMessageBox.confirm.mockResolvedValue()
    })

    it('应该能够清理旧数据', async () => {
      // 点击清理旧数据按钮
      await wrapper.vm.clearOldData()
      
      // 验证ElMessageBox.confirm被调用
      expect(ElMessageBox.confirm).toHaveBeenCalledWith(
        '确定要清理30天前的旧数据吗？',
        '警告',
        expect.objectContaining({ type: 'warning' })
      )
      
      // 验证消息提示
      expect(ElMessage.success).toHaveBeenCalledWith('旧数据已清理')
    })

    it('应该能够清空所有数据', async () => {
      // 点击清空所有数据按钮
      await wrapper.vm.clearAllData()
      
      // 验证ElMessageBox.confirm被调用
      expect(ElMessageBox.confirm).toHaveBeenCalledWith(
        '确定要清空所有离线数据吗？此操作不可恢复！',
        '危险',
        expect.objectContaining({ type: 'danger' })
      )
      
      // 验证消息提示
      expect(ElMessage.success).toHaveBeenCalledWith('所有离线数据已清空')
    })
  })

  describe('数据备份功能', () => {
    beforeEach(() => {
      // 模拟setTimeout
      vi.useFakeTimers()
    })

    afterEach(() => {
      vi.restoreAllMocks()
    })

    it('应该能够备份数据', async () => {
      // 点击备份数据按钮
      await wrapper.vm.backupData()
      
      // 验证消息提示
      expect(ElMessage.success).toHaveBeenCalledWith('开始备份数据')
      
      // 快进计时器
      vi.advanceTimersByTime(1500)
      
      // 验证备份完成
      expect(ElMessage.success).toHaveBeenCalledWith('数据备份成功')
      expect(wrapper.vm.offlineHistory.length).toBeGreaterThan(0)
    })

    it('应该能够恢复数据', async () => {
      // 模拟ElMessageBox.confirm的成功回调
      ElMessageBox.confirm.mockResolvedValue()
      
      // 点击恢复数据按钮
      await wrapper.vm.restoreData()
      
      // 验证ElMessageBox.confirm被调用
      expect(ElMessageBox.confirm).toHaveBeenCalledWith(
        '是否恢复最近的备份数据？',
        '提示',
        expect.objectContaining({ type: 'info' })
      )
      
      // 验证消息提示
      expect(ElMessage.success).toHaveBeenCalledWith('数据恢复成功')
    })
  })

  describe('设置功能', () => {
    it('应该能够保存离线设置', async () => {
      // 调用保存设置方法
      await wrapper.vm.saveSettings()
      
      // 验证消息提示
      expect(ElMessage.success).toHaveBeenCalledWith('离线设置已保存')
    })

    it('应该显示设置功能开发中提示', async () => {
      // 点击设置按钮
      await wrapper.vm.showSettings()
      
      // 验证消息提示
      expect(ElMessage.info).toHaveBeenCalledWith('离线设置功能开发中...')
    })
  })

  describe('功能状态检查', () => {
    it('应该能够获取功能状态', () => {
      expect(wrapper.vm.getFeatureStatus('feed')).toBe('available')
      expect(wrapper.vm.getFeatureStatus('medication')).toBe('available')
      expect(wrapper.vm.getFeatureStatus('cages')).toBe('available')
      expect(wrapper.vm.getFeatureStatus('environment')).toBe('available')
    })

    it('应该能够获取功能状态文本', () => {
      expect(wrapper.vm.getFeatureStatusText('feed')).toBe('可用')
      expect(wrapper.vm.getFeatureStatusText('medication')).toBe('可用')
      expect(wrapper.vm.getFeatureStatusText('cages')).toBe('可用')
      expect(wrapper.vm.getFeatureStatusText('environment')).toBe('可用')
    })
  })

  describe('历史记录功能', () => {
    it('应该能够获取历史记录类型文本', () => {
      expect(wrapper.vm.getHistoryTypeText('sync')).toBe('同步')
      expect(wrapper.vm.getHistoryTypeText('backup')).toBe('备份')
      expect(wrapper.vm.getHistoryTypeText('offline')).toBe('离线操作')
      expect(wrapper.vm.getHistoryTypeText('unknown')).toBe('unknown')
    })
  })

  describe('生命周期钩子', () => {
    it('应该在组件挂载时检查网络状态', () => {
      // 模拟navigator.onLine
      navigator.onLine = true
      
      // 重新挂载组件
      wrapper = mount(OfflineMode)
      
      // 验证网络状态是否被检查
      expect(wrapper.vm.isOnline).toBe(true)
    })

    it('应该在网络状态变化时更新状态', () => {
      // 模拟网络状态变化
      const handleNetworkChange = vi.spyOn(wrapper.vm, 'handleNetworkChange')
      
      // 触发online事件
      window.dispatchEvent(new Event('online'))
      expect(wrapper.vm.isOnline).toBe(true)
      
      // 触发offline事件
      window.dispatchEvent(new Event('offline'))
      expect(wrapper.vm.isOnline).toBe(false)
    })

    it('应该在组件卸载时移除网络状态监听器', () => {
      // 模拟removeEventListener
      const removeEventListener = vi.spyOn(window, 'removeEventListener')
      
      // 卸载组件
      wrapper.unmount()
      
      // 验证监听器是否被移除
      expect(removeEventListener).toHaveBeenCalledWith('online', expect.any(Function))
      expect(removeEventListener).toHaveBeenCalledWith('offline', expect.any(Function))
    })
  })
})
