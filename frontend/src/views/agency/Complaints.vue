<template>
  <div class="complaints-page">
    <div class="page-header">
      <h2 class="page-title">投诉处理</h2>
      <div class="header-actions">
        <el-select v-model="statusFilter" placeholder="投诉状态" clearable style="width: 140px;" @change="loadComplaints">
          <el-option label="待处理" value="pending" />
          <el-option label="处理中" value="processing" />
          <el-option label="已解决" value="resolved" />
          <el-option label="已关闭" value="closed" />
        </el-select>
      </div>
    </div>

    <div v-loading="loading" class="complaint-table-wrapper">
      <el-table :data="complaintList" style="width: 100%" v-if="complaintList.length > 0">
        <el-table-column prop="title" label="投诉标题" min-width="200" />
        <el-table-column label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getTypeType(row.type)" size="small">
              {{ getTypeText(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="touristName" label="游客" width="100" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="180" />
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">查看详情</el-button>
            <el-button
              v-if="row.status === 'pending'"
              type="success"
              link
              @click="handleComplaint(row)"
            >
              处理
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无投诉" />
    </div>

    <el-pagination
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :total="total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next, jumper"
      class="pagination"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />

    <el-dialog v-model="detailVisible" title="投诉详情" width="600px">
      <div v-if="currentComplaint" class="complaint-detail">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="投诉编号">{{ currentComplaint.complaintNo }}</el-descriptions-item>
          <el-descriptions-item label="投诉类型">
            <el-tag :type="getTypeType(currentComplaint.type)" size="small">
              {{ getTypeText(currentComplaint.type) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="游客姓名">{{ currentComplaint.touristName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ currentComplaint.touristPhone }}</el-descriptions-item>
          <el-descriptions-item label="关联订单">{{ currentComplaint.orderNo || '无' }}</el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ currentComplaint.createTime }}</el-descriptions-item>
        </el-descriptions>
        <div class="detail-section">
          <h4>投诉内容</h4>
          <div class="complaint-content">{{ currentComplaint.content }}</div>
        </div>
        <div v-if="currentComplaint.reply" class="detail-section">
          <h4>处理回复</h4>
          <div class="reply-content">{{ currentComplaint.reply }}</div>
          <div class="reply-time">回复时间：{{ currentComplaint.replyTime }}</div>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button
          v-if="currentComplaint?.status !== 'resolved' && currentComplaint?.status !== 'closed'"
          type="primary"
          @click="handleComplaint(currentComplaint)"
        >
          处理投诉
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="handleVisible" title="处理投诉" width="500px">
      <el-form :model="handleForm" :rules="handleRules" ref="handleFormRef" label-width="80px">
        <el-form-item label="处理结果" prop="result">
          <el-radio-group v-model="handleForm.result">
            <el-radio label="resolved">已解决</el-radio>
            <el-radio label="closed">关闭</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="回复内容" prop="reply">
          <el-input
            v-model="handleForm.reply"
            type="textarea"
            :rows="6"
            placeholder="请输入回复内容..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleVisible = false">取消</el-button>
        <el-button type="primary" @click="submitHandle" :loading="submitting">
          提交回复
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getComplaintList, getComplaintDetail, handleComplaint as handleComplaintApi } from '@/api/complaint'

const loading = ref(false)
const submitting = ref(false)
const statusFilter = ref('')
const complaintList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const detailVisible = ref(false)
const handleVisible = ref(false)
const currentComplaint = ref(null)
const handleFormRef = ref(null)

const handleForm = reactive({
  result: 'resolved',
  reply: ''
})

const handleRules = {
  result: [{ required: true, message: '请选择处理结果', trigger: 'change' }],
  reply: [{ required: true, message: '请输入回复内容', trigger: 'blur' }]
}

const mockComplaints = [
  {
    id: 1,
    complaintNo: 'TS202401020001',
    title: '酒店卫生问题',
    type: 'accommodation',
    touristName: '王五',
    touristPhone: '137****5555',
    orderNo: 'OD202312250003',
    status: 'processing',
    content: '入住的酒店房间卫生条件差，床上用品有污渍，卫生间有异味，与宣传不符。',
    reply: null,
    replyTime: null,
    createTime: '2024-01-02 15:45'
  },
  {
    id: 2,
    complaintNo: 'TS202311160002',
    title: '导游服务态度不好',
    type: 'guide',
    touristName: '赵六',
    touristPhone: '136****4444',
    orderNo: 'OD202311050004',
    status: 'resolved',
    content: '导游在行程中态度恶劣，讲解不专业，多次让游客等待很长时间，严重影响旅游体验。',
    reply: '非常抱歉给您带来不好的体验，我们已对该导游进行批评教育并扣除当月奖金，后续会加强导游培训。给您带来的不便深表歉意！',
    replyTime: '2023-11-18 14:20',
    createTime: '2023-11-16 10:30'
  },
  {
    id: 3,
    complaintNo: 'TS202401100003',
    title: '行程安排不合理',
    type: 'itinerary',
    touristName: '孙七',
    touristPhone: '135****3333',
    orderNo: null,
    status: 'pending',
    content: '行程安排太赶，每天早上6点就要起床，晚上很晚才回酒店，老人小孩吃不消。',
    reply: null,
    replyTime: null,
    createTime: '2024-01-10 09:20'
  },
  {
    id: 4,
    complaintNo: 'TS202401120004',
    title: '餐饮质量差',
    type: 'service',
    touristName: '周八',
    touristPhone: '134****2222',
    orderNo: 'OD202401080006',
    status: 'pending',
    content: '团餐质量很差，菜量少而且不好吃，与承诺的标准不符。',
    reply: null,
    replyTime: null,
    createTime: '2024-01-12 12:00'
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
    const params = {
      status: statusFilter.value || undefined,
      page: currentPage.value,
      pageSize: pageSize.value
    }
    const res = await getComplaintList(params)
    complaintList.value = res.list || res.data || []
    total.value = res.total || 0
  } catch (error) {
    let filtered = mockComplaints
    if (statusFilter.value) {
      filtered = filtered.filter(c => c.status === statusFilter.value)
    }
    const start = (currentPage.value - 1) * pageSize.value
    complaintList.value = filtered.slice(start, start + pageSize.value)
    total.value = filtered.length
  } finally {
    loading.value = false
  }
}

const handleSizeChange = () => {
  currentPage.value = 1
  loadComplaints()
}

const handleCurrentChange = () => {
  loadComplaints()
}

const viewDetail = async (row) => {
  try {
    const res = await getComplaintDetail(row.id)
    currentComplaint.value = res.data || row
  } catch (e) {
    currentComplaint.value = row
  }
  detailVisible.value = true
}

const handleComplaint = (complaint) => {
  currentComplaint.value = complaint
  handleForm.reply = ''
  handleForm.result = 'resolved'
  handleVisible.value = true
}

const submitHandle = async () => {
  if (!handleFormRef.value) return
  try {
    await handleFormRef.value.validate()
    submitting.value = true
    try {
      await handleComplaintApi(currentComplaint.value.id, handleForm.reply)
      ElMessage.success('回复提交成功')
      handleVisible.value = false
      detailVisible.value = false
      loadComplaints()
    } catch (e) {
      currentComplaint.value.status = handleForm.result
      currentComplaint.value.reply = handleForm.reply
      currentComplaint.value.replyTime = new Date().toLocaleString()
      ElMessage.success('回复提交成功')
      handleVisible.value = false
      detailVisible.value = false
      loadComplaints()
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

.header-actions {
  display: flex;
  gap: 12px;
}

.complaint-table-wrapper {
  min-height: 400px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 24px;
}

.complaint-detail {
  .detail-section {
    margin-top: 20px;

    h4 {
      font-size: 14px;
      font-weight: 600;
      color: #303133;
      margin: 0 0 12px;
    }
  }

  .complaint-content,
  .reply-content {
    padding: 12px;
    border-radius: 6px;
    line-height: 1.8;
    font-size: 14px;
  }

  .complaint-content {
    background: #f5f7fa;
    color: #606266;
  }

  .reply-content {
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
</style>
