import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import SmartWarning from '@/views/service/SmartWarning.vue'
import { ElMessage } from 'element-plus'

vi.mock('element-plus', () => ({
  ElMessage: {
    success: vi.fn(),
    error: vi.fn()
  }
}))

describe('SmartWarning.vue', () => {
  let wrapper

  beforeEach(() => {
    wrapper = mount(SmartWarning)
  })

  it('renders correctly', () => {
    expect(wrapper.exists()).toBe(true)
    expect(wrapper.find('.stat-card').exists()).toBe(true)
    expect(wrapper.find('.warning-list').exists()).toBe(true)
  })

  it('filters warnings by type', async () => {
    const typeSelect = wrapper.find('el-select')
    await typeSelect.setValue('水质恶化')
    expect(wrapper.vm.filteredWarnings.length).toBeGreaterThan(0)
  })

  it('handles warning processing', async () => {
    const processBtn = wrapper.find('.el-button--primary')
    await processBtn.trigger('click')
    expect(ElMessage.success).toHaveBeenCalled()
  })

  it('calculates warning counts correctly', () => {
    expect(wrapper.vm.dangerCount).toBeGreaterThan(0)
    expect(wrapper.vm.warningCount).toBeGreaterThan(0)
    expect(wrapper.vm.infoCount).toBeGreaterThan(0)
  })
})
