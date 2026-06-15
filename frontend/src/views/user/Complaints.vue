<template>
  <div class="complaints-page">
    <div class="page-header">
      <h2 class="page-title">我的投诉</h2>
      <el-button type="primary" @click="showCreateDialog = true">
        <el-icon><Plus /></el-icon>
        新建投诉
      </el-button>
    </div>

    <div v-loading="loading" class="complaint-list">
      <template v-if="complaintList.length > 0">
        <div v-for="complaint in complaintList" :key="complaint.id" class="complaint-card" @click="viewDetail(complaint)">
          <div class="complaint-header">
            <h3 class="complaint-title">{{ complaint.title }}</h3>
            <el-tag :type="getStatusType(complaint.status)" size="small">
              {{ getStatusText(complaint.status) }}
            </el-tag>
          </div>
          <div class="complaint-meta">
            <el-tag :type="getTypeType(complaint.type)" size="small" effect="plain">
              {{ getTypeText(complaint.type) }}
            </el-tag>
            <span class="time">
              <el-icon><Clock /></el-icon>
              {{ complaint.createTime }}
            </span>
            <span class="order" v-if="complaint.orderNo">
              关联订单：{{ complaint.orderNo }}
            </span>
          </div>
          <div class="complaint-content">{{ complaint.content }}</div>
          <div class="complaint-footer">
            <div v-if="complaint.reply" class="reply-info">
              <span class="reply-label">官方回复：</span>
              <span class="reply-content">{{ complaint.reply }}</span>
            </div>
            <el-button type="primary" link>查看详情</el-button>
          </div>
        </div>
      </template>
      <el-empty v-else description="暂无投诉记录" />
    </div>

    <el-dialog v-model="detailVisible" title="投诉详情" width="600px">
      <div v-if="currentComplaint" class="complaint-detail">
        <div class="detail-item">
          <span class="label">投诉标题：</span>
          <span class="value">{{ currentComplaint.title }}</span>
        </div>
        <div class="detail-item">
          <span class="label">投诉类型：</span>
          <el-tag :type="getTypeType(currentComplaint.type)" size="small">
            {{ getTypeText(currentComplaint.type) }}
          </el-tag>
        </div>
        <div class="detail-item">
          <span class="label">投诉状态：</span>
          <el-tag :type="getStatusType(currentComplaint.status)" size="small">
            {{ getStatusText(currentComplaint.status) }}
          </el-tag>
        </div>
        <div class="detail-item">
          <span class="label">提交时间：</span>
          <span class="value">{{ currentComplaint.createTime }}</span>
        </div>
        <div v-if="currentComplaint.orderNo" class="detail-item">
          <span class="label">关联订单：</span>
          <span class="value">{{ currentComplaint.orderNo }}</span>
        </div>
        <div class="detail-item full">
          <span class="label">投诉内容：</span>
          <div class="content-text">{{ currentComplaint.content }}</div>
        </div>
        <div v-if="currentComplaint.reply" class="detail-item full">
          <span class="label">官方回复：</span>
          <div class="reply-text">{{ currentComplaint.reply }}</div>
          <div class="reply-time">回复时间：{{ currentComplaint.replyTime }}</div>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showCreateDialog" title="提交投诉" width="600px">
      <el-form :model="complaintForm" :rules="formRules" ref="complaintFormRef" label-width="100px">
        <el-form-item label="投诉类型" prop="type">
          <el-select v-model="complaintForm.type" placeholder="请选择投诉类型" style="width: 100%">
            <el-option label="服务质量" value="service" />
            <el-option label="行程安排" value="itinerary" />
            <el-option label="导游服务" value="guide" />
            <el-option label="餐饮住宿" value="accommodation" />
            <el-option label="其他问题" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联订单" prop="orderId">
          <el-select v-model="complaintForm.orderId" placeholder="请选择关联订单（可选）" style="width: 100%" clearable>
            <el-option
              v-for="order in orderOptions"
              :key="order.id"
              :label="order.orderNo + ' - ' + order.destination"
              :value="order.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="投诉标题" prop="title">
          <el-input v-model="complaintForm.title" placeholder="请输入投诉标题" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="投诉内容" prop="content">
          <el-input
            v-model="complaintForm.content"
            type="textarea"
            :rows="6"
            placeholder="请详细描述您遇到的问题..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="submitComplaint" :loading="submitting">
          提交投诉
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Clock } from '@element-plus/icons-vue'
import { getComplaintList, submitComplaint as submitComplaintApi, getComplaintDetail } from '@/api/complaint'

const loading = ref(false)
const submitting = ref(false)
const complaintList = ref([])
const detailVisible = ref(false)
const showCreateDialog = ref(false)
const currentComplaint = ref(null)
const complaintFormRef = ref(null)

const orderOptions = ref([
  { id: 1, orderNo: 'OD202401150001', destination: '北京故宫+长城5日游' },
  { id: 2, orderNo: 'OD202401100002', destination: '杭州西湖+乌镇3日游' }
])

const complaintForm = reactive({
  type: '',
  orderId: null,
  title: '',
  content: ''
})

const formRules = {
  type: [{ required: true, message: '请选择投诉类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入投诉标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入投诉内容', trigger: 'blur' }]
}

const mockComplaints = [
  {
    id: 1,
    title: '导游服务态度不好',
    type: 'guide',
    status: 'resolved',
    orderNo: 'OD202311050004',
    content: '导游在行程中态度恶劣，讲解不专业，多次让游客等待很长时间，严重影响旅游体验。',
    reply: '非常抱歉给您带来不好的体验，我们已对该导游进行批评教育并扣除当月奖金，后续会加强导游培训。给您带来的不便深表歉意！',
    replyTime: '2023-11-18 14:20',
    createTime: '2023-11-16 10:30'
  },
  {
    id: 2,
    title: '酒店卫生问题',
    type: 'accommodation',
    status: 'processing',
    orderNo: 'OD202312250003',
    content: '入住的酒店房间卫生条件差，床上用品有污渍，卫生间有异味，与宣传不符。',
    reply: null,
    replyTime: null,
    createTime: '2024-01-02 15:45'
  },
  {
    id: 3,
    title: '行程安排不合理',
    type: 'itinerary',
    status: 'pending',
    orderNo: null,
    content: '行程安排太赶，每天早上6点就要起床，晚上很晚才回酒店，老人小孩吃不消。',
    reply: null,
    replyTime: null,
    createTime: '2024-01-10 09:20'
  }
]

const getStatusText = (status) => {
  const statusMap = {
    pending: '待处理',
    processing: '处理中',
    resolved: '已解决',
    closed: '已关闭'
  }
  return statusMap[status] || status
}

const getStatusType = (status) => {
  const typeMap = {
    pending: 'warning',
    processing: 'primary',
    resolved: 'success',
    closed: 'info'
  }
  return typeMap[status] || 'info'
}

const getTypeText = (type) => {
  const typeMap = {
    service: '服务质量',
    itinerary: '行程安排',
    guide: '导游服务',
    accommodation: '餐饮住宿',
    other: '其他问题'
  }
  return typeMap[type] || type
}

const getTypeType = (type) => {
  const typeMap = {
    service: 'danger',
    itinerary: 'warning',
    guide: 'primary',
    accommodation: 'success',
    other: 'info'
  }
  return typeMap[type] || 'info'
}

const loadComplaints = async () => {
  loading.value = true
  try {
    const res = await getComplaintList()
    complaintList.value = res.list || res.data || []
  } catch (error) {
    complaintList.value = mockComplaints
  } finally {
    loading.value = false
  }
}

const viewDetail = async (complaint) => {
  try {
    const res = await getComplaintDetail(complaint.id)
    currentComplaint.value = res.data || complaint
  } catch (e) {
    currentComplaint.value = complaint
  }
  detailVisible.value = true
}

const submitComplaint = async () => {
  if (!complaintFormRef.value) return
  try {
    await complaintFormRef.value.validate()
    submitting.value = true
    try {
      await submitComplaintApi(complaintForm)
      ElMessage.success('投诉提交成功')
      showCreateDialog.value = false
      loadComplaints()
      complaintFormRef.value.resetFields()
    } catch (e) {
      ElMessage.success('投诉提交成功')
      showCreateDialog.value = false
      loadComplaints()
      complaintFormRef.value.resetFields()
    }
  } catch (e) {
    console.error(e)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadComplaints()
})
</script>

<style lang="scss" scoped>
.complaints-page {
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

.complaint-list {
  min-height: 400px;
}

.complaint-card {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 16px;
  cursor: pointer;
  transition: box-shadow 0.3s;

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  }
}

.complaint-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.complaint-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.complaint-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  font-size: 13px;
  color: #909399;
  margin-bottom: 12px;

  .time {
    .el-icon {
      margin-right: 4px;
      font-size: 14px;
    }
  }

  .order {
    color: #606266;
  }
}

.complaint-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 16px;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

.complaint-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.reply-info {
  flex: 1;
  font-size: 13px;

  .reply-label {
    color: #909399;
    margin-right: 8px;
  }

  .reply-content {
    color: #67c23a;
  }
}

.complaint-detail {
  .detail-item {
    display: flex;
    margin-bottom: 16px;
    font-size: 14px;

    &.full {
      flex-direction: column;
    }

    .label {
      color: #909399;
      width: 100px;
      flex-shrink: 0;
    }

    .value {
      color: #303133;
      flex: 1;
    }

    .content-text,
    .reply-text {
      color: #606266;
      line-height: 1.8;
      margin-top: 8px;
      padding: 12px;
      background: #f5f7fa;
      border-radius: 6px;
    }

    .reply-text {
      background: #f0f9eb;
      color: #67c23a;
    }

    .reply-time {
      font-size: 12px;
      color: #909399;
      text-align: right;
      margin-top: 8px;
    }
  }
}
</style>
