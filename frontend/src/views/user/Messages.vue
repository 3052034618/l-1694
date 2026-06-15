<template>
  <div class="messages-page">
    <div class="page-header">
      <h2 class="page-title">消息中心</h2>
      <el-button type="primary" plain @click="markAllRead" :disabled="unreadCount === 0">
        <el-icon><Check /></el-icon>
        全部已读
      </el-button>
    </div>

    <el-tabs v-model="activeTab" class="message-tabs" @tab-change="handleTabChange">
      <el-tab-pane label="全部" name="all">
        <span v-if="unreadCount > 0" class="tab-badge">{{ unreadCount }}</span>
      </el-tab-pane>
      <el-tab-pane label="订单通知" name="order" />
      <el-tab-pane label="行程通知" name="itinerary" />
      <el-tab-pane label="合同通知" name="contract" />
      <el-tab-pane label="投诉通知" name="complaint" />
      <el-tab-pane label="系统通知" name="system" />
    </el-tabs>

    <div v-loading="loading" class="message-list">
      <template v-if="messageList.length > 0">
        <div
          v-for="message in messageList"
          :key="message.id"
          class="message-item"
          :class="{ unread: !message.isRead }"
          @click="readMessage(message)"
        >
          <div class="message-icon" :class="getTypeClass(message.type)">
            <el-icon size="20">
              <component :is="getTypeIcon(message.type)" />
            </el-icon>
          </div>
          <div class="message-content">
            <div class="message-header">
              <h4 class="message-title">{{ message.title }}</h4>
              <span class="message-time">{{ message.createTime }}</span>
            </div>
            <p class="message-desc">{{ message.content }}</p>
          </div>
          <div v-if="!message.isRead" class="unread-dot"></div>
        </div>
      </template>
      <el-empty v-else description="暂无消息" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Check,
  Document,
  Location,
  Tickets,
  ChatDotRound,
  Bell
} from '@element-plus/icons-vue'
import { getMessageList, markAllAsRead, markAsRead } from '@/api/message'

const loading = ref(false)
const activeTab = ref('all')
const messageList = ref([])
const unreadCount = ref(3)

const mockMessages = [
  {
    id: 1,
    type: 'order',
    title: '订单支付成功',
    content: '您的订单 OD202401150001 支付成功，旅行社将尽快与您联系确认行程。',
    isRead: false,
    createTime: '2024-01-15 15:30'
  },
  {
    id: 2,
    type: 'itinerary',
    title: '行程即将开始',
    content: '您的杭州3日游行程将于明天出发，请提前做好准备，祝您旅途愉快！',
    isRead: false,
    createTime: '2024-01-19 09:00'
  },
  {
    id: 3,
    type: 'contract',
    title: '合同已生成',
    content: '您的三亚5日游旅游合同 HT202312250003 已生成，请及时查看并签署。',
    isRead: false,
    createTime: '2024-01-02 14:20'
  },
  {
    id: 4,
    type: 'complaint',
    title: '投诉已受理',
    content: '您的投诉（酒店卫生问题）已受理，我们将在1-3个工作日内给您答复。',
    isRead: true,
    createTime: '2024-01-02 16:00'
  },
  {
    id: 5,
    type: 'system',
    title: '系统升级通知',
    content: '系统将于本周日凌晨2:00-6:00进行升级维护，期间可能影响部分功能使用。',
    isRead: true,
    createTime: '2024-01-10 10:00'
  },
  {
    id: 6,
    type: 'order',
    title: '订单已确认',
    content: '您的订单 OD202311050004 已由旅行社确认，导游将在出发前一天联系您。',
    isRead: true,
    createTime: '2023-11-06 11:30'
  }
]

const getTypeClass = (type) => {
  const classMap = {
    order: 'order-type',
    itinerary: 'itinerary-type',
    contract: 'contract-type',
    complaint: 'complaint-type',
    system: 'system-type'
  }
  return classMap[type] || 'system-type'
}

const getTypeIcon = (type) => {
  const iconMap = {
    order: Document,
    itinerary: Location,
    contract: Tickets,
    complaint: ChatDotRound,
    system: Bell
  }
  return iconMap[type] || Bell
}

const loadMessages = async () => {
  loading.value = true
  try {
    const params = {
      type: activeTab.value === 'all' ? undefined : activeTab.value
    }
    const res = await getMessageList(params)
    messageList.value = res.list || res.data || []
    unreadCount.value = res.unreadCount || 0
  } catch (error) {
    const filtered = activeTab.value === 'all'
      ? mockMessages
      : mockMessages.filter(m => m.type === activeTab.value)
    messageList.value = filtered
    unreadCount.value = mockMessages.filter(m => !m.isRead).length
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  loadMessages()
}

const readMessage = async (message) => {
  if (!message.isRead) {
    try {
      await markAsRead(message.id)
      message.isRead = true
      unreadCount.value--
    } catch (e) {
      message.isRead = true
      unreadCount.value--
    }
  }
}

const markAllRead = async () => {
  try {
    await markAllAsRead()
    messageList.value.forEach(m => { m.isRead = true })
    unreadCount.value = 0
    ElMessage.success('已全部标记为已读')
  } catch (e) {
    messageList.value.forEach(m => { m.isRead = true })
    unreadCount.value = 0
    ElMessage.success('已全部标记为已读')
  }
}

onMounted(() => {
  loadMessages()
})
</script>

<style lang="scss" scoped>
.messages-page {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  min-height: 600px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-title {
  font-size: 22px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.message-tabs {
  margin-bottom: 24px;

  :deep(.el-tabs__header) {
    margin-bottom: 20px;
  }

  :deep(.el-tabs__item) {
    font-size: 15px;
    position: relative;
  }

  .tab-badge {
    position: absolute;
    top: 10px;
    right: -18px;
    min-width: 18px;
    height: 18px;
    padding: 0 5px;
    background: #f56c6c;
    color: #fff;
    font-size: 12px;
    line-height: 18px;
    text-align: center;
    border-radius: 9px;
  }
}

.message-list {
  min-height: 400px;
}

.message-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 20px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.3s;
  position: relative;

  &:hover {
    background: #f5f7fa;
  }

  &.unread {
    background: #f0f7ff;

    &:hover {
      background: #e6f0ff;
    }
  }
}

.message-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;

  &.order-type {
    background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  }

  &.itinerary-type {
    background: linear-gradient(135deg, #67c23a 0%, #95d475 100%);
  }

  &.contract-type {
    background: linear-gradient(135deg, #e6a23c 0%, #f0c78a 100%);
  }

  &.complaint-type {
    background: linear-gradient(135deg, #f56c6c 0%, #f89898 100%);
  }

  &.system-type {
    background: linear-gradient(135deg, #909399 0%, #c0c4cc 100%);
  }
}

.message-content {
  flex: 1;
  min-width: 0;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.message-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.message-time {
  font-size: 12px;
  color: #909399;
  flex-shrink: 0;
}

.message-desc {
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
  margin: 0;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

.unread-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #f56c6c;
  flex-shrink: 0;
  margin-top: 10px;
}
</style>
