/**
 * WebSocket 实时通知工具类
 * 用于接收服务器推送的实时消息
 */

class NotificationWebSocket {
  constructor() {
    this.ws = null
    this.reconnectTimer = null
    this.reconnectInterval = 5000 // 重连间隔 5秒
    this.maxReconnectTimes = 5 // 最大重连次数
    this.reconnectTimes = 0
    this.listeners = new Map() // 事件监听器
    this.isConnected = false
    this.heartbeatTimer = null
    this.heartbeatInterval = 30000 // 心跳间隔 30秒
  }

  /**
   * 连接 WebSocket
   * @param {string} token - 用户认证 token
   */
  connect(token) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      console.log('WebSocket 已连接')
      return
    }

    try {
      // 构建 WebSocket URL
      const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
      const host = window.location.host
      const wsUrl = `${protocol}//${host}/api/ws/notification?token=${token}`
      
      console.log('正在连接 WebSocket:', wsUrl)
      this.ws = new WebSocket(wsUrl)

      // 连接成功
      this.ws.onopen = () => {
        console.log('WebSocket 连接成功')
        this.isConnected = true
        this.reconnectTimes = 0
        this.startHeartbeat()
        this.emit('connected')
      }

      // 接收消息
      this.ws.onmessage = (event) => {
        try {
          const message = JSON.parse(event.data)
          console.log('收到 WebSocket 消息:', message)
          this.handleMessage(message)
        } catch (error) {
          console.error('解析 WebSocket 消息失败:', error)
        }
      }

      // 连接关闭
      this.ws.onclose = (event) => {
        console.log('WebSocket 连接关闭:', event.code, event.reason)
        this.isConnected = false
        this.stopHeartbeat()
        this.emit('disconnected')
        
        // 非正常关闭，尝试重连
        if (event.code !== 1000 && this.reconnectTimes < this.maxReconnectTimes) {
          this.reconnect(token)
        }
      }

      // 连接错误
      this.ws.onerror = (error) => {
        console.error('WebSocket 连接错误:', error)
        this.emit('error', error)
      }
    } catch (error) {
      console.error('创建 WebSocket 连接失败:', error)
    }
  }

  /**
   * 重连 WebSocket
   */
  reconnect(token) {
    if (this.reconnectTimer) return

    this.reconnectTimes++
    console.log(`尝试第 ${this.reconnectTimes} 次重连...`)

    this.reconnectTimer = setTimeout(() => {
      this.reconnectTimer = null
      this.connect(token)
    }, this.reconnectInterval)
  }

  /**
   * 关闭 WebSocket 连接
   */
  close() {
    this.stopHeartbeat()
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
      this.reconnectTimer = null
    }
    if (this.ws) {
      this.ws.close(1000, '主动关闭')
      this.ws = null
    }
    this.isConnected = false
  }

  /**
   * 发送消息
   * @param {object} message - 消息内容
   */
  send(message) {
    if (!this.ws || this.ws.readyState !== WebSocket.OPEN) {
      console.error('WebSocket 未连接')
      return false
    }

    try {
      this.ws.send(JSON.stringify(message))
      return true
    } catch (error) {
      console.error('发送 WebSocket 消息失败:', error)
      return false
    }
  }

  /**
   * 启动心跳
   */
  startHeartbeat() {
    this.stopHeartbeat()
    this.heartbeatTimer = setInterval(() => {
      if (this.ws && this.ws.readyState === WebSocket.OPEN) {
        this.send({ type: 'heartbeat', data: 'ping' })
      }
    }, this.heartbeatInterval)
  }

  /**
   * 停止心跳
   */
  stopHeartbeat() {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer)
      this.heartbeatTimer = null
    }
  }

  /**
   * 处理接收到的消息
   * @param {object} message - 消息对象
   */
  handleMessage(message) {
    const { type, data } = message

    // 触发对应类型的事件监听器
    this.emit(type, data)

    // 触发全局消息监听器
    this.emit('message', message)
  }

  /**
   * 添加事件监听器
   * @param {string} event - 事件名称
   * @param {function} callback - 回调函数
   */
  on(event, callback) {
    if (!this.listeners.has(event)) {
      this.listeners.set(event, [])
    }
    this.listeners.get(event).push(callback)
  }

  /**
   * 移除事件监听器
   * @param {string} event - 事件名称
   * @param {function} callback - 回调函数
   */
  off(event, callback) {
    if (!this.listeners.has(event)) return

    if (callback) {
      const callbacks = this.listeners.get(event)
      const index = callbacks.indexOf(callback)
      if (index > -1) {
        callbacks.splice(index, 1)
      }
    } else {
      this.listeners.delete(event)
    }
  }

  /**
   * 触发事件
   * @param {string} event - 事件名称
   * @param {any} data - 数据
   */
  emit(event, data) {
    if (!this.listeners.has(event)) return

    this.listeners.get(event).forEach(callback => {
      try {
        callback(data)
      } catch (error) {
        console.error(`执行事件监听器失败 [${event}]:`, error)
      }
    })
  }

  /**
   * 获取连接状态
   */
  getConnectionStatus() {
    return this.isConnected
  }
}

// 创建单例
const notificationWS = new NotificationWebSocket()

export default notificationWS
