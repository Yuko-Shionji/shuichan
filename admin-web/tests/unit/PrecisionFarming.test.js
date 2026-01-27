import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import PrecisionFarming from '@/views/service/PrecisionFarming.vue'
import { ElMessage } from 'element-plus'

vi.mock('element-plus', () => ({
  ElMessage: {
    success: vi.fn(),
    error: vi.fn()
  }
}))

describe('PrecisionFarming.vue', () => {
  let wrapper

  beforeEach(() => {
    wrapper = mount(PrecisionFarming)
  })

  it('renders correctly', () => {
    expect(wrapper.exists()).toBe(true)
    expect(wrapper.find('.pond-status').exists()).toBe(true)
    expect(wrapper.find('.suggestions').exists()).toBe(true)
  })

  it('executes feeding suggestion', async () => {
    const executeBtn = wrapper.find('.el-button--primary')
    await executeBtn.trigger('click')
    expect(ElMessage.success).toHaveBeenCalledWith('投喂任务已执行')
  })

  it('adds farming record', async () => {
    const addBtn = wrapper.find('.el-button--success')
    await addBtn.trigger('click')
    expect(wrapper.vm.showAddDialog).toBe(true)
  })

  it('calculates pond status correctly', () => {
    expect(wrapper.vm.ponds.length).toBeGreaterThan(0)
    expect(wrapper.vm.feedSuggestion.amount).toBeGreaterThan(0)
  })
})
