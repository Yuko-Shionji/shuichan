// 安全工具函数

// XSS 防护 - 转义HTML特殊字符
export function escapeHtml(str) {
  if (!str || typeof str !== 'string') return str
  const div = document.createElement('div')
  div.appendChild(document.createTextNode(str))
  return div.innerHTML
}

// XSS 防护 - 反转义HTML特殊字符
export function unescapeHtml(str) {
  if (!str || typeof str !== 'string') return str
  const div = document.createElement('div')
  div.innerHTML = str
  return div.textContent || div.innerText
}

// 输入验证 - 邮箱验证
export function isValidEmail(email) {
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  return emailRegex.test(email)
}

// 输入验证 - 手机号验证
export function isValidPhone(phone) {
  const phoneRegex = /^1[3-9]\d{9}$/
  return phoneRegex.test(phone)
}

// 输入验证 - 密码强度验证
export function validatePasswordStrength(password) {
  if (!password) return { valid: false, strength: 0, message: '密码不能为空' }
  
  let strength = 0
  if (password.length >= 8) strength += 1
  if (/[A-Z]/.test(password)) strength += 1
  if (/[a-z]/.test(password)) strength += 1
  if (/[0-9]/.test(password)) strength += 1
  if (/[!@#$%^&*(),.?":{}|<>]/.test(password)) strength += 1
  
  const messages = [
    '密码强度：弱',
    '密码强度：弱',
    '密码强度：中等',
    '密码强度：中等',
    '密码强度：强',
    '密码强度：很强'
  ]
  
  return {
    valid: strength >= 3,
    strength,
    message: messages[strength]
  }
}

// 输入验证 - 身份证号验证
export function isValidIdCard(idCard) {
  const idCardRegex = /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/
  return idCardRegex.test(idCard)
}

// 输入验证 - URL验证
export function isValidUrl(url) {
  try {
    new URL(url)
    return true
  } catch {
    return false
  }
}

// 敏感信息脱敏
export function maskSensitiveInfo(str, type = 'phone') {
  if (!str || typeof str !== 'string') return str
  
  switch (type) {
    case 'phone':
      return str.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
    case 'email':
      return str.replace(/(^[^@]+)@/, '$1****@')
    case 'idCard':
      return str.replace(/(\d{6})\d{8}(\d{4})/, '$1********$2')
    case 'bankCard':
      return str.replace(/(\d{4})\d{8,12}(\d{4})/, '$1****$2')
    default:
      return str
  }
}

// 生成随机 token
export function generateToken(length = 32) {
  const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789'
  let token = ''
  for (let i = 0; i < length; i++) {
    token += chars.charAt(Math.floor(Math.random() * chars.length))
  }
  return token
}

// 密码加密（前端简单加密，实际加密应在后端）
export function hashPassword(password) {
  if (!password) return ''
  // 这里仅做简单演示，实际应使用后端加密
  let hash = 0
  for (let i = 0; i < password.length; i++) {
    const char = password.charCodeAt(i)
    hash = ((hash << 5) - hash) + char
    hash = hash & hash
  }
  return hash.toString(16)
}

// 检测是否为敏感操作
export function isSensitiveOperation(operation, data) {
  const sensitiveOperations = ['delete', 'update', 'create', 'transfer']
  const sensitiveFields = ['password', 'creditCard', 'ssn', 'bankAccount']
  
  if (sensitiveOperations.includes(operation.toLowerCase())) {
    return true
  }
  
  if (data && typeof data === 'object') {
    for (const field of sensitiveFields) {
      if (data[field]) {
        return true
      }
    }
  }
  
  return false
}

// 安全的 JSON 解析
export function safeJsonParse(str, defaultValue = null) {
  try {
    return JSON.parse(str)
  } catch (error) {
    console.error('JSON parse error:', error)
    return defaultValue
  }
}

// 安全的本地存储操作
export const safeStorage = {
  set: (key, value) => {
    try {
      localStorage.setItem(key, JSON.stringify(value))
      return true
    } catch (error) {
      console.error('Storage set error:', error)
      return false
    }
  },
  get: (key, defaultValue = null) => {
    try {
      const item = localStorage.getItem(key)
      return item ? JSON.parse(item) : defaultValue
    } catch (error) {
      console.error('Storage get error:', error)
      return defaultValue
    }
  },
  remove: (key) => {
    try {
      localStorage.removeItem(key)
      return true
    } catch (error) {
      console.error('Storage remove error:', error)
      return false
    }
  }
}
