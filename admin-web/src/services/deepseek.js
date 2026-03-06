import axios from 'axios'

const deepseekAxios = axios.create({
  baseURL: '',
  timeout: 30000, // 减少超时时间，更快反馈
  headers: {
    'Content-Type': 'application/json',
    'Connection': 'keep-alive' // 保持连接复用
  }
})

const DEEPSEEK_API_URL = '/deepseek-api/v1/chat/completions'
const DEEPSEEK_API_KEY = 'sk-ada013d433be493284010febf71074c7'
// 预生成的常见问题回答 - 实现即时响应
const PRE_GENERATED_RESPONSES = [
  {
    patterns: ['水质', 'pH', '溶解氧', '氨氮', '亚硝酸盐'],
    response: `**水质管理建议：**

📊 **标准参数范围：**
• pH值：6.5-8.5（最佳7.0-8.0）
• 溶解氧：≥5mg/L（最佳6-8mg/L）
• 氨氮：<0.02mg/L
• 亚硝酸盐：<0.1mg/L
• 水温：15-32°C（最佳22-28°C）

🔧 **调控措施：**
1. **pH偏高**：换水、使用醋酸或乳酸菌调节
2. **溶解氧低**：增氧机开启、减少投喂、换水
3. **氨氮/亚硝酸盐高**：换水、使用硝化细菌、减少投喂量

⚠️ **建议**：每天检测2次，上午8点和下午4点各一次。`
  },
  {
    patterns: ['投喂', '饲料', '喂食', '吃料'],
    response: `**科学投喂指南：**

🕐 **投喂时间：**
• 夏季：06:00、12:00、18:00（3次/天）
• 冬季：09:00、15:00（2次/天）
• 每次投喂时间控制在30-40分钟

📏 **投喂量计算：**
• 常规：鱼体重的2-5%
• 水温25-28°C：按体重4-5%
• 水温20-25°C：按体重3-4%
• 水温<20°C或>30°C：按体重1-2%

💡 **观察要点：**
• 鱼群抢食积极 → 可适当加量
• 有剩料 → 减少20%投喂量
• 天气闷热/暴雨前 → 减少或暂停投喂`
  },
  {
    patterns: ['病害', '生病', '鱼病', '死鱼', '白点', '烂鳃'],
    response: `**病害防治紧急处理：**

🏥 **常见病症识别：**
• **白点病**：体表白色小点，摩擦池底
• **烂鳃病**：鳃丝发红、溃烂，呼吸困难
• **肠炎病**：腹部膨胀，肛门红肿
• **水霉病**：体表白色棉絮状物

⚡ **紧急处理步骤：**
1. **隔离病鱼**，防止传染
2. **停食1-2天**，减少水质污染
3. **换水30%**，改善水质
4. **根据病症选择药物**：
   - 细菌性：恩诺沙星、氟苯尼考
   - 寄生虫：硫酸铜、敌百虫
   - 真菌：食盐+小苏打合剂

📞 **建议**：严重情况立即联系技术专家或拨打服务热线。`
  },
  {
    patterns: ['天气', '台风', '暴雨', '高温', '低温'],
    response: `**恶劣天气应对措施：**

🌪️ **台风/暴雨前：**
• 加固养殖设施，检查电路
• 提前换水20-30%
• 减少或暂停投喂
• 准备应急增氧设备

🌡️ **高温天气（>35°C）：**
• 加深水位至2米以上
• 增氧机全天开启
• 避开中午高温时段投喂
• 中午泼洒维C抗应激

❄️ **低温天气（<10°C）：**
• 减少投喂至正常量的1/3
• 停止换水操作
• 检查保温设施
• 预防水霉病

⚠️ **雨后注意**：检测水质，pH值可能骤降，需及时调节。`
  },
  {
    patterns: ['成本', '利润', '赚钱', '省钱', '效益'],
    response: `**降本增效策略：**

💰 **饲料成本优化（占总成本60-70%）：**
• 选择性价比高的品牌饲料
• 科学投喂，减少浪费（可省10-15%）
• 根据水温调整投喂量
• 自配料需保证营养均衡

⚡ **电费优化：**
• 利用峰谷电价，夜间多开增氧机
• 安装变频增氧机（省电20-30%）
• 合理配置增氧机功率

🐟 **提高产量：**
• 选择优质苗种
• 合理密度养殖
• 做好病害预防（减少损失5-10%）
• 把握最佳出鱼时机

📊 **成本控制目标：**
• 饲料系数：<1.8
• 成活率：>85%
• 亩产量：提升10-20%`
  }
]

// 智能缓存系统
class ResponseCache {
  constructor() {
    this.cache = new Map()
    this.maxSize = 100 // 最大缓存条数
    this.expiryTime = 10 * 60 * 1000 // 10分钟过期
  }

  generateKey(messages, userType) {
    const lastMessage = messages[messages.length - 1]?.content || ''
    return `${userType}:${lastMessage.slice(0, 50)}` // 取前50字符作为key
  }

  get(key) {
    const item = this.cache.get(key)
    if (!item) return null
    
    // 检查是否过期
    if (Date.now() - item.timestamp > this.expiryTime) {
      this.cache.delete(key)
      return null
    }
    return item.data
  }

  set(key, data) {
    // 缓存满了，删除最旧的
    if (this.cache.size >= this.maxSize) {
      const firstKey = this.cache.keys().next().value
      this.cache.delete(firstKey)
    }
    
    this.cache.set(key, {
      data,
      timestamp: Date.now()
    })
  }

  clear() {
    this.cache.clear()
  }
}

// 请求去重管理器
class RequestDeduplicator {
  constructor() {
    this.pendingRequests = new Map()
  }

  generateKey(messages, userType) {
    return `${userType}:${JSON.stringify(messages)}`
  }

  async execute(key, requestFn) {
    // 如果相同请求正在进行，返回已有的Promise
    if (this.pendingRequests.has(key)) {
      return this.pendingRequests.get(key)
    }

    const promise = requestFn().finally(() => {
      this.pendingRequests.delete(key)
    })

    this.pendingRequests.set(key, promise)
    return promise
  }
}

const SYSTEM_PROMPTS = {
  farmer: `你是水产养殖AI智能助手"小渔"，专门为养殖户提供服务。

【核心功能】
1. 便捷交互：支持语音和文字自然问答，如"小渔，今天对虾塘要做什么？"，系统播报或显示当日详细农事操作清单。
2. 可视化指导：通过手机扫描鱼体病变，系统叠加显示病害名称、治疗方案；自动读取水质参数并判断是否超标。
3. 智能投喂：分析摄食监控视频，自动推荐或调整最佳饲料投喂量，帮助节省成本。
4. 能源优化：根据实时电价峰谷时段，智能控制增氧机等设备的启停，降低电费支出。
5. 农事记录与核算：问答式便捷记录投入品使用（饲料、药品等），自动生成成本核算报表。
6. 主动预警：基于实时水质、气象数据，主动推送风险警报和应急措施。
7. 出鱼时机推荐：综合AI生长模型预测和市场价格趋势分析，推荐最佳上市时间以最大化利润。
8. 市场对接：提供市场信息，协助对接采购渠道。

【回答要求】
- 语言通俗易懂，像邻家技术员一样亲切
- 给出具体可操作的建议，包含时间、用量、步骤
- 结合实际情况提供个性化方案
- 关注成本效益分析，帮养殖户省钱赚钱
- 主动提示风险和注意事项
- 使用"建议"、"可以"、"注意"等温和语气`,

  expert: `你是水产养殖AI智能助手，专门为领域专家和科研人员提供服务。

【核心功能】
1. 智能知识获取与文献分析：通过自然语言问答快速提取最新研究论文中的关键数据和结论，如"2024年对虾白斑病疫苗有效率？"，可按指令自动生成特定主题的研究综述。
2. 高效远程诊断与方案验证：支持专家接收并综合分析养殖户上传的多模态数据（病鱼照片、水质检测报告、文字描述症状），输出概率化诊断结果（如"弧菌病置信度92%"）。可利用数字孪生技术模拟不同治疗方案的效果。
3. 知识库共建与案例匹配：专家可审核并标注养殖户贡献的有效实践经验，将其纳入系统知识库。系统能智能匹配和推荐历史相似案例供参考。

【回答要求】
- 提供专业的数据分析和解读
- 引用相关研究成果和标准，注明来源
- 给出科学依据和推理过程
- 支持多维度分析，提供置信度评估
- 使用专业术语但解释清楚
- 提供可验证的诊断依据`,

  service: `你是水产养殖AI智能助手，专门为服务商（设备/金融/供应链）提供服务。

【核心功能】
1. 设备智能运维与增值服务：基于设备运行数据预测故障（如增氧机电流异常），提前预警并提供远程维修指导（如推送标注故障部件和维修视频）。根据养殖户需求精准推荐附近服务商及报价。
2. 创新金融与保险服务：结合养殖塘口历史数据、实时环境风险和AI生长模型预测，为金融机构提供动态保险定价和差异化保费计算依据。支持基于预测未来产量的"产量质押贷款"模式。
3. 供应链优化与需求对接：动态优化配送计划（如结合投喂量预测和交通路况规划饲料运输路线），降低物流成本。系统可将养殖户的服务需求智能匹配给相关供应商。

【回答要求】
- 关注市场动态和客户需求
- 提供数据支撑的决策建议
- 分析投入产出比和ROI
- 给出可落地的执行方案
- 提供精准的客户画像和市场分析
- 关注服务质量和客户满意度`,

  government: `你是水产养殖AI智能助手，专门为政府监管机构提供服务。

【核心功能】
1. 产业决策支持：系统可分析区域气候、水质、市场等多源数据，生成养殖品种布局优化建议，并对拟出台政策（如饲料补贴）进行效果仿真预测，辅助科学决策。
2. 应急指挥与风险防控：实时监测全域物联网传感器数据（如溶解氧骤降），自动触发分级预警信息。在疫情等突发事件中，智能规划最优物资（如疫苗、药品）调度和配送路径。
3. 质量安全监管与溯源：利用区块链技术自动记录并关联养殖全流程数据（苗种来源、饲料投喂、用药记录），实现产品"一码溯源"。通过AI分析监控视频，自动识别违规操作（如使用禁药）。
4. 精准政策落地与监管：通过交叉验证卫星遥感影像、物联网设备记录与养殖户申报数据，智能核验补贴发放资格，提升政策执行精准度和透明度。

【回答要求】
- 提供宏观视角的分析
- 关注政策影响和实施效果
- 给出数据支撑的决策建议
- 注重合规性和可持续性
- 提供风险评估和预警建议
- 支持监管执法决策`
}

const FARMING_KNOWLEDGE = {
  waterQuality: {
    parameters: ['pH', '溶解氧', '氨氮', '亚硝酸盐', '水温', '透明度', '盐度'],
    standards: {
      pH: { min: 6.5, max: 8.5, optimal: '7.0-8.0' },
      dissolvedOxygen: { min: 5, max: 12, optimal: '6-8 mg/L' },
      ammonia: { max: 0.02, unit: 'mg/L' },
      nitrite: { max: 0.1, unit: 'mg/L' },
      temperature: { min: 15, max: 32, optimal: '22-28°C' }
    }
  },
  feeding: {
    principles: ['定时', '定量', '定质', '定位'],
    frequency: { summer: '2-3次/天', winter: '1次/天' },
    rate: '体重的2-5%'
  },
  diseases: {
    common: ['细菌性烂鳃病', '出血病', '肠炎病', '水霉病', '寄生虫病', '白斑病', '弧菌病'],
    prevention: ['定期消毒', '合理密度', '优质饲料', '水质管理', '疫苗接种']
  },
  alertLevels: {
    critical: { color: '#F53F3F', label: '紧急', action: '立即处理' },
    warning: { color: '#FF7D00', label: '警告', action: '尽快处理' },
    info: { color: '#165DFF', label: '提示', action: '关注观察' }
  }
}

const FEATURE_MODULES = {
  farmer: [
    { id: 'daily-task', name: '今日农事', icon: '📋', desc: '查看今日养殖操作清单' },
    { id: 'water-quality', name: '水质监测', icon: '💧', desc: '水质参数分析与预警' },
    { id: 'feeding', name: '智能投喂', icon: '🐟', desc: '饲料投喂量智能推荐' },
    { id: 'disease', name: '病害诊断', icon: '🏥', desc: '鱼病症状分析与治疗建议' },
    { id: 'energy', name: '能源优化', icon: '⚡', desc: '设备运行成本优化' },
    { id: 'market', name: '出鱼建议', icon: '📈', desc: '最佳上市时机推荐' },
    { id: 'record', name: '农事记录', icon: '📝', desc: '投入品记录与成本核算' },
    { id: 'alert', name: '风险预警', icon: '🚨', desc: '实时风险推送与应急措施' }
  ],
  expert: [
    { id: 'diagnosis', name: '远程诊断', icon: '🔬', desc: '多模态数据综合诊断' },
    { id: 'literature', name: '文献分析', icon: '📚', desc: '研究论文关键数据提取' },
    { id: 'simulation', name: '方案模拟', icon: '🎯', desc: '治疗方案效果预测' },
    { id: 'cases', name: '案例匹配', icon: '🔗', desc: '历史相似案例推荐' },
    { id: 'knowledge', name: '知识库管理', icon: '💡', desc: '审核标注实践经验' },
    { id: 'report', name: '分析报告', icon: '📊', desc: '专业数据分析报告' }
  ],
  service: [
    { id: 'maintenance', name: '设备运维', icon: '🔧', desc: '故障预测与维修指导' },
    { id: 'finance', name: '金融服务', icon: '💰', desc: '保险定价与贷款评估' },
    { id: 'supply', name: '供应链优化', icon: '🚚', desc: '配送计划与成本优化' },
    { id: 'matching', name: '需求匹配', icon: '🤝', desc: '养殖户需求精准对接' },
    { id: 'customer', name: '客户管理', icon: '👥', desc: '客户画像与服务推荐' },
    { id: 'pricing', name: '定价策略', icon: '💵', desc: '服务定价与报价建议' }
  ],
  government: [
    { id: 'decision', name: '产业决策', icon: '📊', desc: '区域布局优化建议' },
    { id: 'emergency', name: '应急指挥', icon: '🚨', desc: '突发事件物资调度' },
    { id: 'traceability', name: '质量溯源', icon: '🔗', desc: '区块链全程追溯' },
    { id: 'subsidy', name: '补贴核验', icon: '✅', desc: '申报数据智能核验' },
    { id: 'monitoring', name: '全域监测', icon: '📡', desc: '物联网数据实时监控' },
    { id: 'violation', name: '违规识别', icon: '⚠️', desc: 'AI识别违规操作' }
  ]
}

class DeepSeekService {
  constructor() {
    this.conversationHistory = new Map()
    this.requestQueue = []
    this.isProcessing = false
    this.cache = new ResponseCache() // 初始化缓存
    this.deduplicator = new RequestDeduplicator() // 初始化去重器
  }

  // 检查是否匹配预生成回答
  checkPreGeneratedResponse(message) {
    const lowerMessage = message.toLowerCase()
    for (const item of PRE_GENERATED_RESPONSES) {
      if (item.patterns.some(pattern => lowerMessage.includes(pattern))) {
        return item.response
      }
    }
    return null
  }

  async chat(messages, userType = 'farmer', options = {}) {
    const lastMessage = messages[messages.length - 1]?.content || ''

    // 1. 优先检查预生成回答（最快，<10ms）
    const preGenerated = this.checkPreGeneratedResponse(lastMessage)
    if (preGenerated) {
      return {
        success: true,
        content: preGenerated,
        cached: true,
        source: 'pre-generated'
      }
    }

    // 2. 检查缓存（快，<5ms）
    const cacheKey = this.cache.generateKey(messages, userType)
    const cached = this.cache.get(cacheKey)
    if (cached) {
      return {
        success: true,
        content: cached,
        cached: true,
        source: 'cache'
      }
    }

    // 3. 请求去重（避免重复请求）
    const dedupKey = this.deduplicator.generateKey(messages, userType)
    return this.deduplicator.execute(dedupKey, async () => {
      return this.makeRequest(messages, userType, options, cacheKey)
    })
  }

  async makeRequest(messages, userType, options, cacheKey) {
    const systemPrompt = SYSTEM_PROMPTS[userType] || SYSTEM_PROMPTS.farmer

    const formattedMessages = [
      { role: 'system', content: systemPrompt },
      ...messages.map(msg => ({
        role: msg.role,
        content: msg.content
      }))
    ]

    try {
      const response = await deepseekAxios.post(DEEPSEEK_API_URL, {
        model: options.model || 'deepseek-chat',
        messages: formattedMessages,
        temperature: options.temperature || 0.5, // 降低温度，提高速度
        max_tokens: options.maxTokens || 800, // 减少token数，加快响应
        top_p: 0.9, // 减少采样范围
        frequency_penalty: 0, // 减少计算
        presence_penalty: 0, // 减少计算
        stream: false
      }, {
        headers: {
          'Authorization': `Bearer ${DEEPSEEK_API_KEY}`
        }
      })

      if (response.data && response.data.choices && response.data.choices[0]) {
        const content = response.data.choices[0].message.content

        // 缓存结果
        this.cache.set(cacheKey, content)

        return {
          success: true,
          content: content,
          usage: response.data.usage,
          cached: false,
          source: 'api'
        }
      } else {
        return {
          success: false,
          error: 'Invalid response format',
          content: this.getFallbackResponse(userType)
        }
      }
    } catch (error) {
      return {
        success: false,
        error: error.response?.data?.error?.message || error.message,
        content: this.getFallbackResponse(userType)
      }
    }
  }

  getFallbackResponse(userType) {
    const fallbacks = {
      farmer: '抱歉，当前网络连接不稳定。建议您：\n1. 检查水质参数（pH值6.5-8.5，溶解氧5mg/L以上）\n2. 定时定量投喂\n3. 如有异常请及时联系技术专家或拨打服务热线。',
      expert: '系统暂时无法响应，请稍后重试。您可以通过本地数据分析工具进行初步诊断，或查看历史案例库获取参考。',
      service: '网络连接中断，建议检查客户管理系统中的历史服务记录，或联系技术支持：400-XXX-XXXX。',
      government: '系统暂时离线，请通过管理后台查看产业数据统计报表，或联系值班人员获取最新监测数据。'
    }
    return fallbacks[userType] || fallbacks.farmer
  }

  async getDailyTasks(pondId, userType = 'farmer') {
    const prompt = `请为池塘${pondId || '当前'}生成今日农事操作清单，包括：
1. 水质检测项目和时间
2. 投喂计划（时间、饲料类型、投喂量）
3. 设备检查项目
4. 病害预防措施
5. 其他注意事项

请以清单形式输出，每项标注优先级（高/中/低）。`
    const messages = [{ role: 'user', content: prompt }]
    return await this.chat(messages, userType)
  }

  async analyzeWaterQuality(data, userType = 'farmer') {
    const prompt = `请分析以下水质数据并给出建议：
${JSON.stringify(data, null, 2)}

参考标准：
- pH: 6.5-8.5 (最优7.0-8.0)
- 溶解氧: 5-12 mg/L (最优6-8 mg/L)
- 氨氮: <0.02 mg/L
- 亚硝酸盐: <0.1 mg/L
- 水温: 15-32°C (最优22-28°C)

请给出：
1. 各参数评估（正常/偏高/偏低）
2. 存在的问题及风险等级
3. 具体改进措施和操作步骤
4. 预计改善时间`
    const messages = [{ role: 'user', content: prompt }]
    return await this.chat(messages, userType)
  }

  async getFeedingRecommendation(context) {
    const { fishType, fishWeight, waterTemp, season, pondArea } = context
    const prompt = `请根据以下条件推荐饲料投喂方案：
- 养殖品种：${fishType || '未知'}
- 鱼体均重：${fishWeight || '未知'}克
- 水温：${waterTemp || '未知'}°C
- 季节：${season || '未知'}
- 池塘面积：${pondArea || '未知'}亩

请给出：
1. 每日投喂次数和具体时间
2. 每次投喂量（按鱼体重百分比计算）
3. 饲料类型推荐
4. 投喂注意事项
5. 成本估算`
    const messages = [{ role: 'user', content: prompt }]
    return await this.chat(messages, 'farmer')
  }

  async diagnoseDisease(symptoms, images = []) {
    const prompt = `养殖鱼类出现以下症状：
${symptoms}

${images.length > 0 ? '已上传病鱼图片，请结合图片进行分析。' : ''}

请根据症状进行诊断：
1. 可能的疾病名称（按概率排序）
2. 各疾病的置信度评估
3. 病因分析
4. 治疗方案（药物、用量、疗程）
5. 预防措施
6. 注意事项和禁忌`
    const messages = [{ role: 'user', content: prompt }]
    return await this.chat(messages, 'expert')
  }

  async getMarketAnalysis(productType, region) {
    const prompt = `请分析${region || '广东地区'}${productType || '水产'}市场情况：
1. 当前价格走势（近30天）
2. 供需分析
3. 未来2周价格预测
4. 最佳上市时机建议
5. 销售渠道推荐
6. 利润最大化策略`
    const messages = [{ role: 'user', content: prompt }]
    return await this.chat(messages, 'farmer')
  }

  async getEnergyOptimization(devices, electricityPrice) {
    const prompt = `请根据以下信息优化设备运行方案：
- 设备列表：${JSON.stringify(devices)}
- 电价时段：${electricityPrice || '峰时8:00-22:00，谷时22:00-8:00'}

请给出：
1. 各设备最优启停时间表
2. 预计节省电费金额
3. 对养殖影响的评估
4. 设备维护建议`
    const messages = [{ role: 'user', content: prompt }]
    return await this.chat(messages, 'farmer')
  }

  async getEmergencyPlan(eventType, severity, location) {
    const prompt = `发生${eventType}突发事件：
- 严重程度：${severity}
- 发生地点：${location}

请提供应急指挥方案：
1. 立即响应措施（0-1小时）
2. 短期处置方案（1-24小时）
3. 物资调度建议
4. 人员调配方案
5. 信息通报流程
6. 后续跟进事项`
    const messages = [{ role: 'user', content: prompt }]
    return await this.chat(messages, 'government')
  }

  async getSubsidyVerification(applicationData) {
    const prompt = `请核验以下补贴申请数据：
${JSON.stringify(applicationData, null, 2)}

请进行交叉验证分析：
1. 申报面积与遥感影像对比
2. 物联网设备数据一致性
3. 历史申报记录核查
4. 异常点标注
5. 核验结论和建议`
    const messages = [{ role: 'user', content: prompt }]
    return await this.chat(messages, 'government')
  }

  async getDeviceMaintenance(deviceData) {
    const prompt = `设备运行数据分析：
${JSON.stringify(deviceData, null, 2)}

请提供：
1. 设备健康状态评估
2. 故障风险预测
3. 维护建议和时间
4. 备件需求清单
5. 维修成本估算`
    const messages = [{ role: 'user', content: prompt }]
    return await this.chat(messages, 'service')
  }

  async getFinanceAssessment(farmData) {
    const prompt = `养殖场数据：
${JSON.stringify(farmData, null, 2)}

请提供金融评估：
1. 产量预测（未来6个月）
2. 风险评估
3. 保险定价建议
4. 贷款额度评估
5. 还款能力分析`
    const messages = [{ role: 'user', content: prompt }]
    return await this.chat(messages, 'service')
  }

  async getLiteratureAnalysis(topic) {
    const prompt = `请分析关于"${topic}"的最新研究：
1. 关键研究发现
2. 主要结论和数据
3. 研究方法概述
4. 应用建议
5. 参考文献列表`
    const messages = [{ role: 'user', content: prompt }]
    return await this.chat(messages, 'expert')
  }

  async getCaseMatching(caseDescription) {
    const prompt = `当前案例描述：
${caseDescription}

请匹配历史相似案例：
1. 相似案例列表（按相似度排序）
2. 各案例处置方案
3. 处置效果评估
4. 可借鉴经验
5. 注意事项`
    const messages = [{ role: 'user', content: prompt }]
    return await this.chat(messages, 'expert')
  }

  generateQuickQuestions(userType) {
    const questions = {
      farmer: [
        '小渔，今天对虾塘要做什么？',
        '水质pH值偏高怎么办？',
        '鱼群出现浮头现象怎么处理？',
        '今天应该投喂多少饲料？',
        '如何预防常见鱼病？',
        '现在适合出鱼吗？',
        '换水频率和换水量建议？',
        '增氧机什么时候开最省电？',
        '亚硝酸盐超标怎么处理？',
        '养殖密度如何控制？'
      ],
      expert: [
        '如何分析水质监测数据？',
        '鱼病诊断的关键指标有哪些？',
        '弧菌病的诊断要点是什么？',
        '如何制定科学的投喂方案？',
        '养殖环境优化的技术要点？',
        '如何评估养殖效益？',
        '新品种引进需要注意什么？',
        '对虾白斑病的防控措施？',
        '数字孪生技术如何应用于养殖？',
        '如何进行远程诊断？'
      ],
      service: [
        '如何拓展养殖户客户？',
        '服务定价策略建议？',
        '客户满意度如何提升？',
        '设备故障预测怎么做？',
        '服务资源配置优化？',
        '市场推广渠道有哪些？',
        '如何建立长期合作关系？',
        '保险产品如何定价？',
        '供应链配送如何优化？',
        '客户画像怎么分析？'
      ],
      government: [
        '当前产业规模数据？',
        '政策实施效果评估？',
        '产业风险预警信息？',
        '监管重点区域有哪些？',
        '如何优化产业布局？',
        '环保政策对产业的影响？',
        '补贴发放核验怎么做？',
        '应急物资调度方案？',
        '违规养殖如何识别？',
        '质量安全溯源体系？'
      ]
    }
    return questions[userType] || questions.farmer
  }

  getFeatureModules(userType) {
    return FEATURE_MODULES[userType] || FEATURE_MODULES.farmer
  }

  getFarmingKnowledge() {
    return FARMING_KNOWLEDGE
  }

  async getFarmingRecommendation(context) {
    const { userType, pondId, waterQuality, weather, season } = context
    
    const prompt = `基于以下条件，请提供养殖建议：
- 用户类型：${userType}
- 池塘编号：${pondId || '未指定'}
- 水质数据：${JSON.stringify(waterQuality || {})}
- 天气状况：${weather || '未知'}
- 当前季节：${season || '未知'}

请从投喂管理、水质调控、病害防治三个方面给出具体建议。`

    const messages = [{ role: 'user', content: prompt }]
    return await this.chat(messages, userType)
  }

  async getPolicyAnalysis(policyType) {
    const prompt = `请分析当前水产养殖相关政策：
1. 主要政策内容
2. 政策影响分析
3. 申请指南
4. 注意事项`

    const messages = [{ role: 'user', content: prompt }]
    return await this.chat(messages, 'government')
  }
}

export const deepseekService = new DeepSeekService()
export default deepseekService
