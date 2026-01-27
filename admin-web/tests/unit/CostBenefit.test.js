import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import CostBenefit from '@/views/service/CostBenefit.vue'
import { ElMessage } from 'element-plus'

vi.mock('element-plus', () => ({
  ElMessage: {
    success: vi.fn(),
    error: vi.fn()
  }
}))

describe('CostBenefit.vue', () => {
  let wrapper

  beforeEach(() => {
    wrapper = mount(CostBenefit)
  })

  it('renders correctly', () => {
    expect(wrapper.exists()).toBe(true)
    expect(wrapper.find('.overview-card').exists()).toBe(true)
    expect(wrapper.find('.market-info').exists()).toBe(true)
  })

  it('confirms harvest plan', async () => {
    const confirmBtn = wrapper.find('.el-button--primary')
    await confirmBtn.trigger('click')
    expect(wrapper.vm.showHarvestDialog).toBe(true)
  })

  it('calculates overview data correctly', () => {
    expect(wrapper.vm.overview.income).toBeGreaterThan(0)
    expect(wrapper.vm.overview.cost).toBeGreaterThan(0)
    expect(wrapper.vm.overview.profit).toBeGreaterThan(0)
  })

  it('filters market data by product', async () => {
    const productSelect = wrapper.find('el-select')
    await productSelect.setValue('草鱼')
    expect(wrapper.vm.filteredMarketData.length).toBeGreaterThan(0)
  })
})
