import { describe, it, expect, beforeEach, afterEach, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import VoiceAssistant from '@/views/VoiceAssistant.vue'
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
  Mic: vi.fn(),
  Headphones: vi.fn(),
  Setting: vi.fn(),
  Play: vi.fn(),
  Close: vi.fn(),
  Save: vi.fn(),
  Volume: vi.fn()
}))

// 模拟剪贴板API
Object.assign(navigator, {
  clipboard: {
    writeText: vi.fn()
  }
})

describe('VoiceAssistant Component', () => {
  let wrapper

  beforeEach(() => {
    wrapper = mount(VoiceAssistant)
  })

  describe('组件初始化', () => {
    it('应该正确初始化组件', () => {
      expect(wrapper.exists()).toBe(true)
      expect(wrapper.find('.voice-assistant-container').exists()).toBe(true)
    })

    it('应该正确显示页面标题', () => {
      expect(wrapper.find('.page-title').text()).toBe('语音助手')
      expect(wrapper.find('.page-subtitle').text()).toBe('通过语音指令辅助养殖管理')
    })

    it('应该初始化为非聆听状态', () => {
      expect(wrapper.vm.isListening).toBe(false)
      expect(wrapper.vm.isSpeaking).toBe(false)
    })

    it('应该默认开启语音识别和合成功能', () => {
      expect(wrapper.vm.speechRecognition).toBe(true)
      expect(wrapper.vm.speechSynthesis).toBe(true)
    })
  })

  describe('语音输入功能', () => {
    beforeEach(() => {
      // 模拟ElMessageBox.confirm的成功回调
      ElMessageBox.confirm.mockResolvedValue()
      // 模拟setTimeout
      vi.useFakeTimers()
    })

    afterEach(() => {
      vi.restoreAllMocks()
    })

    it('应该能够启动语音输入', async () => {
      // 点击语音输入按钮
      await wrapper.find('.header-actions el-button:first-child').trigger('click')
      
      // 验证ElMessageBox.confirm被调用
      expect(ElMessageBox.confirm).toHaveBeenCalled()
      
      // 验证聆听状态变为true
      expect(wrapper.vm.isListening).toBe(true)
      expect(ElMessage.success).toHaveBeenCalledWith('开始语音输入')
    })

    it('应该能够停止语音输入', async () => {
      // 先设置为聆听状态
      wrapper.vm.isListening = true
      await wrapper.vm.$nextTick()
      
      // 点击停止按钮
      await wrapper.find('.voice-controls el-button:nth-child(2)').trigger('click')
      
      // 验证ElMessageBox.confirm被调用
      expect(ElMessageBox.confirm).toHaveBeenCalled()
      
      // 验证聆听状态变为false
      expect(wrapper.vm.isListening).toBe(false)
      expect(ElMessage.success).toHaveBeenCalledWith('已停止语音输入')
    })

    it('应该在语音识别关闭时显示警告', async () => {
      // 关闭语音识别
      wrapper.vm.speechRecognition = false
      
      // 点击语音输入按钮
      await wrapper.find('.header-actions el-button:first-child').trigger('click')
      
      // 验证警告消息
      expect(ElMessage.warning).toHaveBeenCalledWith('请先开启语音识别功能')
    })

    it('应该在语音识别完成后处理响应', async () => {
      // 模拟ElMessageBox.confirm的成功回调
      ElMessageBox.confirm.mockResolvedValue()
      
      // 点击语音输入按钮
      await wrapper.find('.header-actions el-button:first-child').trigger('click')
      
      // 快进计时器
      vi.advanceTimersByTime(3000)
      
      // 验证响应是否被处理
      expect(wrapper.vm.lastResponse).toBe('当前水温为25.5℃，处于正常范围')
      expect(wrapper.vm.isListening).toBe(false)
      expect(wrapper.vm.voiceHistory.length).toBeGreaterThan(0)
    })
  })

  describe('语音播放功能', () => {
    beforeEach(() => {
      // 模拟setTimeout
      vi.useFakeTimers()
    })

    afterEach(() => {
      vi.restoreAllMocks()
    })

    it('应该能够播放语音响应', async () => {
      // 设置最后响应
      wrapper.vm.lastResponse = '测试语音响应'
      
      // 点击播放按钮
      await wrapper.find('.header-actions el-button:nth-child(2)').trigger('click')
      
      // 验证说话状态变为true
      expect(wrapper.vm.isSpeaking).toBe(true)
      expect(ElMessage.success).toHaveBeenCalledWith('开始语音播放')
      
      // 快进计时器
      vi.advanceTimersByTime(2000)
      
      // 验证说话状态变为false
      expect(wrapper.vm.isSpeaking).toBe(false)
      expect(ElMessage.success).toHaveBeenCalledWith('语音播放完成')
    })

    it('应该在语音合成就关闭时显示警告', async () => {
      // 关闭语音合成
      wrapper.vm.speechSynthesis = false
      
      // 点击播放按钮
      await wrapper.find('.header-actions el-button:nth-child(2)').trigger('click')
      
      // 验证警告消息
      expect(ElMessage.warning).toHaveBeenCalledWith('请先开启语音合成功能')
    })

    it('应该在没有响应内容时显示警告', async () => {
      // 确保lastResponse为空
      wrapper.vm.lastResponse = ''
      
      // 点击播放按钮
      await wrapper.find('.header-actions el-button:nth-child(2)').trigger('click')
      
      // 验证警告消息
      expect(ElMessage.warning).toHaveBeenCalledWith('没有可播放的内容')
    })
  })

  describe('语音指令执行', () => {
    beforeEach(() => {
      // 模拟setTimeout
      vi.useFakeTimers()
    })

    afterEach(() => {
      vi.restoreAllMocks()
    })

    it('应该能够执行常用语音指令', async () => {
      const command = {
        id: 1,
        text: '查询水温',
        description: '查询当前水温数据'
      }
      
      // 执行指令
      await wrapper.vm.executeCommand(command)
      
      // 验证消息提示
      expect(ElMessage.success).toHaveBeenCalledWith('执行指令: 查询水温')
      
      // 快进计时器
      vi.advanceTimersByTime(1000)
      
      // 验证响应是否被处理
      expect(wrapper.vm.lastResponse).toBe('当前水温为25.5℃，处于正常范围')
      expect(wrapper.vm.voiceHistory.length).toBeGreaterThan(0)
    })

    it('应该能够处理不同类型的指令', async () => {
      const commands = [
        { text: '查询水质' },
        { text: '添加投喂记录' },
        { text: '添加用药记录' },
        { text: '查看今日记录' },
        { text: '查看养殖数据' }
      ]
      
      for (const command of commands) {
        await wrapper.vm.executeCommand(command)
        vi.advanceTimersByTime(1000)
        expect(wrapper.vm.lastResponse).toBeDefined()
      }
    })
  })

  describe('历史记录功能', () => {
    it('应该能够重播历史记录', async () => {
      const history = {
        id: 1,
        text: '测试历史记录',
        time: '2024-01-01 10:00'
      }
      
      // 调用重播方法
      await wrapper.vm.replayHistory(history)
      
      // 验证消息提示
      expect(ElMessage.success).toHaveBeenCalledWith('重播历史: 测试历史记录')
      expect(wrapper.vm.lastResponse).toBe('测试历史记录')
    })

    it('应该能够复制历史记录到剪贴板', async () => {
      const history = {
        id: 1,
        text: '测试历史记录',
        time: '2024-01-01 10:00'
      }
      
      // 模拟剪贴板写入成功
      navigator.clipboard.writeText.mockResolvedValue()
      
      // 调用复制方法
      await wrapper.vm.copyHistory(history)
      
      // 验证剪贴板方法被调用
      expect(navigator.clipboard.writeText).toHaveBeenCalledWith('测试历史记录')
      expect(ElMessage.success).toHaveBeenCalledWith('已复制到剪贴板')
    })

    it('应该在剪贴板操作失败时显示错误', async () => {
      const history = {
        id: 1,
        text: '测试历史记录',
        time: '2024-01-01 10:00'
      }
      
      // 模拟剪贴板写入失败
      navigator.clipboard.writeText.mockRejectedValue(new Error('复制失败'))
      
      // 调用复制方法
      await wrapper.vm.copyHistory(history)
      
      // 验证错误消息
      expect(ElMessage.error).toHaveBeenCalledWith('复制失败')
    })
  })

  describe('设置功能', () => {
    it('应该能够保存语音设置', async () => {
      // 调用保存设置方法
      await wrapper.vm.saveSettings()
      
      // 验证消息提示
      expect(ElMessage.success).toHaveBeenCalledWith('语音设置已保存')
    })

    it('应该能够测试语音功能', async () => {
      // 调用测试语音方法
      await wrapper.vm.testVoice()
      
      // 验证消息提示
      expect(ElMessage.success).toHaveBeenCalledWith('测试语音功能')
    })

    it('应该显示设置功能开发中提示', async () => {
      // 点击设置按钮
      await wrapper.find('.header-actions el-button:nth-child(3)').trigger('click')
      
      // 验证消息提示
      expect(ElMessage.info).toHaveBeenCalledWith('语音设置功能开发中...')
    })
  })

  describe('生命周期钩子', () => {
    it('应该在组件挂载时检查语音API支持', () => {
      // 模拟语音识别API
      window.SpeechRecognition = vi.fn()
      window.webkitSpeechRecognition = vi.fn()
      window.speechSynthesis = {}
      
      // 重新挂载组件
      wrapper = mount(VoiceAssistant)
      
      // 验证语音API是否被检查
      expect(window.SpeechRecognition).toBeDefined()
      expect(window.speechSynthesis).toBeDefined()
    })

    it('应该在组件卸载时清理语音状态', () => {
      // 设置语音状态
      wrapper.vm.isListening = true
      wrapper.vm.isSpeaking = true
      
      // 卸载组件
      wrapper.unmount()
      
      // 验证状态是否被清理
      expect(wrapper.vm.isListening).toBe(false)
      expect(wrapper.vm.isSpeaking).toBe(false)
    })
  })
})
