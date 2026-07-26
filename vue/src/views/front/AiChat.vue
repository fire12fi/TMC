<template>
  <div class="ai-chat-page">
    <div class="chat-panel">
      <div class="chat-header">
        <div class="header-left">
          <div class="assistant-mark">AI</div>
          <div>
            <div class="chat-title">中医药 AI 导购助手</div>
            <div class="chat-subtitle">药材功效、用药禁忌、购买建议与处方药提醒</div>
          </div>
        </div>
        <div class="header-actions">
          <span class="status-pill">
            <span class="status-dot"></span>
            在线导购
          </span>
          <el-button class="clear-button" size="small" plain icon="el-icon-delete" @click="clearChat">清空</el-button>
        </div>
      </div>

      <div class="chat-body" ref="chatBody">
        <div v-if="messages.length === 0" class="empty-state">
          <div class="empty-icon">药</div>
          <div class="empty-title">可以从一味药材或一个症状开始</div>
          <div class="empty-desc">例如：黄芪适合什么人？麻黄有哪些禁忌？睡眠不好可以了解哪些商品？</div>
        </div>
        <div
            v-for="msg in messages"
            :key="msg.id"
            class="chat-message"
            :class="msg.role"
        >
          <div class="avatar">
            {{ msg.role === 'user' ? '我' : '药' }}
          </div>

          <div class="bubble-wrap">
            <div
                class="bubble"
                v-html="renderMessage(msg)"
            ></div>
            <div class="time">{{ msg.time }}</div>
          </div>
        </div>
      </div>

      <div class="safety-tip">
        AI 回答仅用于商品导购和健康科普，不能替代医生诊断；处方药、孕妇儿童用药、慢性病用药请咨询医生或执业药师。
      </div>

      <div v-if="loading || aiStatus" class="ai-progress">
        <div class="ai-progress-text">{{ aiStatus || 'AI 正在回复...' }}</div>
        <el-progress :percentage="aiProgress" :show-text="true" :stroke-width="6"></el-progress>
      </div>

      <div class="chat-input">
        <div class="input-wrap">
          <el-input
              v-model="inputText"
              type="textarea"
              :rows="3"
              placeholder="输入你的问题，例如：我最近睡眠不好，商城里有哪些需要注意的中药商品？"
              :disabled="loading"
              @keydown.enter.native.prevent="sendMessage"
          />
        </div>
        <el-button
            class="send-button"
            type="primary"
            :loading="loading"
            :disabled="!inputText.trim()"
            @click="sendMessage"
        >
          发送
        </el-button>
      </div>
    </div>
  </div>
</template>

<script>
import request from '@/utils/request'
import { fetchEventSource } from '@microsoft/fetch-event-source'
import { marked } from 'marked'

marked.use({
  gfm: true,
  breaks: true
})

export default {
  name: 'AiChat',

  data() {
    return {
      inputText: '',
      loading: false,
      sessionId: '',
      messages: [],
      aiStatus: '',
      aiProgress: 0,
      progressTimer: null
    }
  },
  created() {
    this.loadLatestSession()
  },
  beforeDestroy() {
    this.stopFakeProgress()
  },

  methods: {
    getBaseUrl() {
      return process.env.VUE_APP_BASE_URL || '/api'
    },

    getToken() {
      const user = JSON.parse(localStorage.getItem('user') || '{}')
      return user.token || ''
    },

    renderMessage(msg) {
      if (msg.role === 'assistant') {
        return marked.parse(msg.content || '')
      }
      return this.escapeHtml(msg.content || '')
    },

    escapeHtml(text) {
      return text
          .replace(/&/g, '&amp;')
          .replace(/</g, '&lt;')
          .replace(/>/g, '&gt;')
    },

    scrollToBottom() {
      this.$nextTick(() => {
        const body = this.$refs.chatBody
        if (body) {
          body.scrollTop = body.scrollHeight
        }
      })
    },

    clearChat() {
      this.sessionId = ''
      this.messages = []
    },

    async loadLatestSession() {
      const res = await request.get('/ai/chat/sessions')
      if (res.code !== '200' || !res.data || res.data.length === 0) {
        return
      }

      const latestSession = res.data[0]
      this.sessionId = latestSession.sessionId
      await this.loadMessages(latestSession.sessionId)
    },

    async loadMessages(sessionId) {
      const res = await request.get('/ai/chat/messages/' + sessionId)
      if (res.code !== '200' || !res.data) {
        return
      }

      this.messages = res.data.map(item => {
        return {
          id: item.id,
          role: item.role,
          content: item.content,
          time: this.formatTime(item.createTime)
        }
      })

      this.scrollToBottom()
    },

    formatTime(time) {
      if (!time) {
        return ''
      }
      return new Date(time).toLocaleTimeString()
    },

    async sendMessage() {
      const message = this.inputText.trim()
      if (!message || this.loading) return

      const userMessage = {
        id: Date.now(),
        role: 'user',
        content: message,
        time: new Date().toLocaleTimeString()
      }

      const assistantMessage = {
        id: Date.now() + 1,
        role: 'assistant',
        content: '',
        time: new Date().toLocaleTimeString()
      }

      this.messages.push(userMessage)
      this.messages.push(assistantMessage)

      this.inputText = ''
      this.loading = true
      this.aiStatus = '正在准备回复...'
      this.aiProgress = 10
      this.startFakeProgress()
      this.scrollToBottom()

      const assistantIndex = this.messages.length - 1
      const token = this.getToken()

      try {
        await fetchEventSource(this.getBaseUrl() + '/ai/chat/stream', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            token: token
          },
          body: JSON.stringify({
            sessionId: this.sessionId,
            message: message
          }),
          openWhenHidden: true,

          onmessage: (event) => {
            if (event.event === 'session') {
              this.sessionId = event.data
              return
            }

            if (event.event === 'stage') {
              this.aiStatus = event.data
              return
            }

            if (event.event === 'progress') {
              this.aiProgress = Number(event.data) || this.aiProgress
              return
            }

            if (event.event === 'done') {
              this.stopFakeProgress()
              this.aiStatus = '回复完成'
              this.aiProgress = 100
              this.loading = false
              setTimeout(() => {
                this.aiStatus = ''
                this.aiProgress = 0
              }, 800)
              return
            }

            this.messages[assistantIndex].content += event.data
            this.scrollToBottom()
          },

          onerror: (error) => {
            this.stopFakeProgress()
            this.loading = false
            this.aiStatus = ''
            this.aiProgress = 0
            this.messages[assistantIndex].content += '\n\nAI助手暂时无法回复，请稍后再试。'
            throw error
          }
        })
      } catch (e) {
        this.stopFakeProgress()
        this.loading = false
        this.aiStatus = ''
        this.aiProgress = 0
        this.scrollToBottom()
      }
    },
    startFakeProgress() {
      this.stopFakeProgress()

      this.progressTimer = setInterval(() => {
        if (!this.loading) {
          this.stopFakeProgress()
          return
        }

        if (this.aiProgress < 30) {
          this.aiProgress += 2
          this.aiStatus = '正在理解你的问题...'
        } else if (this.aiProgress < 60) {
          this.aiProgress += 1
          this.aiStatus = '正在检索相关中药商品...'
        } else if (this.aiProgress < 85) {
          this.aiProgress += 1
          this.aiStatus = '正在生成回复...'
        } else {
          this.aiProgress = 90
          this.aiStatus = 'AI 正在整理最终回答...'
        }
      }, 800)
    },

    stopFakeProgress() {
      if (this.progressTimer) {
        clearInterval(this.progressTimer)
        this.progressTimer = null
      }
    },

  }
}
</script>

<style scoped>
.ai-chat-page {
  padding: 24px;
  background: linear-gradient(180deg, #f3f8f4 0%, #f7f8fa 42%, #f5f7fa 100%);
  min-height: calc(100vh - 80px);
}

.chat-panel {
  max-width: 1040px;
  height: calc(100vh - 130px);
  margin: 0 auto;
  background: #fff;
  border: 1px solid #dfe8e2;
  border-radius: 8px;
  box-shadow: 0 12px 36px rgba(31, 64, 47, 0.08);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.chat-header {
  padding: 18px 22px;
  border-bottom: 1px solid #e4ece7;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #ffffff;
}

.header-left {
  display: flex;
  align-items: center;
  min-width: 0;
}

.assistant-mark {
  width: 42px;
  height: 42px;
  margin-right: 12px;
  border-radius: 8px;
  background: #2f6b45;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 0;
  flex-shrink: 0;
}

.chat-title {
  font-size: 18px;
  font-weight: 600;
  color: #213b2c;
}

.chat-subtitle {
  margin-top: 4px;
  font-size: 13px;
  color: #6f7d73;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.status-pill {
  height: 30px;
  padding: 0 10px;
  border-radius: 15px;
  background: #eef7f1;
  color: #2f6b45;
  display: inline-flex;
  align-items: center;
  font-size: 12px;
  font-weight: 500;
}

.status-dot {
  width: 6px;
  height: 6px;
  margin-right: 6px;
  border-radius: 50%;
  background: #37a66b;
}

.clear-button {
  border-color: #d9e5dd;
  color: #476653;
}

.chat-body {
  flex: 1;
  padding: 24px 28px;
  overflow-y: auto;
  background: #f8faf8;
}

.ai-progress {
  padding: 10px 22px 0;
  background: #fff;
  border-top: 1px solid #eef2ef;
}

.ai-progress-text {
  margin-bottom: 8px;
  font-size: 12px;
  color: #5b6b61;
}

.empty-state {
  height: 100%;
  min-height: 260px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  color: #7a867d;
}

.empty-icon {
  width: 54px;
  height: 54px;
  margin-bottom: 14px;
  border-radius: 8px;
  background: #e3f1e8;
  color: #2f6b45;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 700;
}

.empty-title {
  font-size: 16px;
  color: #2f4f3e;
  font-weight: 600;
}

.empty-desc {
  max-width: 520px;
  margin-top: 8px;
  font-size: 13px;
  line-height: 1.7;
}

.chat-message {
  display: flex;
  margin-bottom: 20px;
}

.chat-message.user {
  flex-direction: row-reverse;
}

.avatar {
  width: 38px;
  height: 38px;
  border-radius: 8px;
  background: #e2f0e7;
  color: #2f6b45;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  flex-shrink: 0;
}

.chat-message.user .avatar {
  background: #eaf1ff;
  color: #315fc4;
}

.bubble-wrap {
  max-width: 74%;
  margin: 0 12px;
}

.bubble {
  padding: 13px 16px;
  border-radius: 8px;
  line-height: 1.7;
  font-size: 14px;
  background: #fff;
  color: #333;
  border: 1px solid #e4e8e5;
  box-shadow: 0 4px 14px rgba(32, 57, 42, 0.05);
  word-break: break-word;
}

.chat-message.user .bubble {
  background: #2f6b45;
  color: #fff;
  border-color: #2f6b45;
}

.time {
  font-size: 12px;
  color: #9aa39d;
  margin-top: 6px;
}

.chat-message.user .time {
  text-align: right;
}

.safety-tip {
  padding: 10px 22px;
  font-size: 12px;
  line-height: 1.6;
  color: #8a6400;
  background: #fff8e8;
  border-top: 1px solid #f0dfb7;
}

.chat-input {
  padding: 16px 22px;
  border-top: 1px solid #e4ece7;
  display: flex;
  gap: 12px;
  align-items: flex-end;
  background: #fff;
}

.input-wrap {
  flex: 1;
}

.send-button {
  width: 84px;
  height: 40px;
  border-radius: 8px;
  background: #2f6b45;
  border-color: #2f6b45;
}

.send-button:hover,
.send-button:focus {
  background: #265b3a;
  border-color: #265b3a;
}

.chat-input /deep/ .el-textarea__inner {
  border-radius: 8px;
  border-color: #dce6df;
  line-height: 1.7;
  resize: none;
}

.chat-input /deep/ .el-textarea__inner:focus {
  border-color: #2f6b45;
}

.bubble /deep/ p {
  margin: 0 0 8px;
}

.bubble /deep/ p:last-child {
  margin-bottom: 0;
}

.bubble /deep/ ul,
.bubble /deep/ ol {
  padding-left: 20px;
  margin: 8px 0;
}

@media (max-width: 768px) {
  .ai-chat-page {
    padding: 12px;
  }

  .chat-panel {
    height: calc(100vh - 104px);
  }

  .chat-header {
    align-items: flex-start;
    gap: 12px;
    flex-direction: column;
  }

  .header-actions {
    width: 100%;
    justify-content: space-between;
  }

  .chat-body {
    padding: 18px 14px;
  }

  .bubble-wrap {
    max-width: 82%;
  }

  .chat-input {
    padding: 12px;
    flex-direction: column;
    align-items: stretch;
  }

  .send-button {
    width: 100%;
  }
}
</style>
