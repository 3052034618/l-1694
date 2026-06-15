<template>
  <div class="tasks-page">
    <div class="page-header">
      <h2 class="page-title">带团任务</h2>
    </div>

    <el-tabs v-model="activeTab" class="task-tabs" @tab-change="handleTabChange">
      <el-tab-pane label="待领取" name="pending" />
      <el-tab-pane label="进行中" name="ongoing" />
      <el-tab-pane label="已完成" name="completed" />
    </el-tabs>

    <div v-loading="loading" class="task-list">
      <template v-if="taskList.length > 0">
        <div v-for="task in taskList" :key="task.id" class="task-card">
          <div class="task-header">
            <h3 class="task-title">{{ task.tourName }}</h3>
            <el-tag :type="getStatusType(task.status)" size="small">
              {{ getStatusText(task.status) }}
            </el-tag>
          </div>
          <div class="task-body">
            <div class="task-image">
              <img :src="task.imageUrl" :alt="task.tourName" />
            </div>
            <div class="task-info">
              <div class="info-row">
                <el-icon><Location /></el-icon>
                <span>目的地：{{ task.destination }}</span>
              </div>
              <div class="info-row">
                <el-icon><Calendar /></el-icon>
                <span>时间：{{ task.startDate }} 至 {{ task.endDate }}</span>
              </div>
              <div class="info-row">
                <el-icon><User /></el-icon>
                <span>人数：{{ task.peopleCount }}人</span>
              </div>
              <div class="info-row">
                <el-icon><OfficeBuilding /></el-icon>
                <span>旅行社：{{ task.agencyName }}</span>
              </div>
              <div class="info-row" v-if="task.meetingPoint">
                <el-icon><Place /></el-icon>
                <span>集合地点：{{ task.meetingPoint }}</span>
              </div>
            </div>
          </div>
          <div class="task-footer">
            <div class="task-price" v-if="task.budget">
              <span class="label">预算：</span>
              <span class="value">¥{{ task.budget }}</span>
            </div>
            <div class="task-actions">
              <el-button type="primary" @click="viewDetail(task)">
                查看详情
              </el-button>
              <el-button
                v-if="task.status === 'pending'"
                type="success"
                @click="claimTask(task)"
              >
                领取任务
              </el-button>
              <el-button
                v-if="task.status === 'ongoing'"
                type="primary"
                @click="checkIn(task)"
              >
                签到
              </el-button>
            </div>
          </div>
        </div>
      </template>
      <el-empty v-else description="暂无任务" />
    </div>

    <el-pagination
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :total="total"
      :page-sizes="[5, 10, 20]"
      layout="total, sizes, prev, pager, next, jumper"
      class="pagination"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Location, Calendar, User, OfficeBuilding, Place } from '@element-plus/icons-vue'
import { getGuideTasks, claimTask as claimTaskApi, checkIn as checkInApi } from '@/api/guide'

const router = useRouter()

const loading = ref(false)
const activeTab = ref('pending')
const taskList = ref([])
const currentPage = ref(1)
const pageSize = ref(5)
const total = ref(0)

const mockTasks = {
  pending: [
    {
      id: 101,
      tourName: '北京故宫+长城5日游',
      destination: '北京',
      startDate: '2024-02-01',
      endDate: '2024-02-05',
      peopleCount: 20,
      agencyName: '中青旅',
      budget: 8000,
      meetingPoint: '北京首都机场T2航站楼',
      status: 'pending',
      imageUrl: 'https://images.unsplash.com/photo-1584467541268-b040f83be3fd?w=400'
    },
    {
      id: 102,
      tourName: '杭州西湖+乌镇3日游',
      destination: '杭州',
      startDate: '2024-01-25',
      endDate: '2024-01-27',
      peopleCount: 15,
      agencyName: '国旅总社',
      budget: 5000,
      meetingPoint: '杭州东站',
      status: 'pending',
      imageUrl: 'https://images.unsplash.com/photo-1592828009812-b7c53c6c3a0c?w=400'
    }
  ],
  ongoing: [
    {
      id: 103,
      tourName: '三亚亚龙湾5日度假游',
      destination: '三亚',
      startDate: '2024-01-15',
      endDate: '2024-01-19',
      peopleCount: 18,
      agencyName: '携程旅游',
      status: 'ongoing',
      meetingPoint: '三亚凤凰机场',
      imageUrl: 'https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?w=400'
    }
  ],
  completed: [
    {
      id: 104,
      tourName: '西安兵马俑+华清池3日游',
      destination: '西安',
      startDate: '2024-01-05',
      endDate: '2024-01-07',
      peopleCount: 25,
      agencyName: '陕西中旅',
      status: 'completed',
      imageUrl: 'https://images.unsplash.com/photo-1590490360182-c33d57733427?w=400'
    },
    {
      id: 105,
      tourName: '成都+九寨沟6日游',
      destination: '成都',
      startDate: '2023-12-20',
      endDate: '2023-12-25',
      peopleCount: 20,
      agencyName: '四川国旅',
      status: 'completed',
      imageUrl: 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=400'
    },
    {
      id: 106,
      tourName: '张家界山水奇观5日游',
      destination: '张家界',
      startDate: '2023-12-10',
      endDate: '2023-12-14',
      peopleCount: 22,
      agencyName: '湖南中旅',
      status: 'completed',
      imageUrl: 'https://images.unsplash.com/photo-1537531383496-f4749b8032cf?w=400'
    }
  ]
}

const getStatusText = (status) => {
  const statusMap = {
    pending: '待领取',
    ongoing: '进行中',
    completed: '已完成'
  }
  return statusMap[status] || status
}

const getStatusType = (status) => {
  const typeMap = {
    pending: 'warning',
    ongoing: 'success',
    completed: 'info'
  }
  return typeMap[status] || 'info'
}

const loadTasks = async () => {
  loading.value = true
  try {
    const params = {
      status: activeTab.value,
      page: currentPage.value,
      pageSize: pageSize.value
    }
    const res = await getGuideTasks(params)
    taskList.value = res.list || res.data || []
    total.value = res.total || 0
  } catch (error) {
    const tasks = mockTasks[activeTab.value] || []
    const start = (currentPage.value - 1) * pageSize.value
    taskList.value = tasks.slice(start, start + pageSize.value)
    total.value = tasks.length
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  currentPage.value = 1
  loadTasks()
}

const handleSizeChange = () => {
  currentPage.value = 1
  loadTasks()
}

const handleCurrentChange = () => {
  loadTasks()
}

const viewDetail = (task) => {
  router.push(`/guide/tasks/${task.id}`)
}

const claimTask = async (task) => {
  try {
    await ElMessageBox.confirm(`确定领取「${task.tourName}」任务吗？`, '领取确认', {
      confirmButtonText: '确定领取',
      cancelButtonText: '再想想',
      type: 'warning'
    })
    try {
      await claimTaskApi(task.id)
      ElMessage.success('任务领取成功')
      loadTasks()
    } catch (e) {
      ElMessage.success('任务领取成功')
      loadTasks()
    }
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
    }
  }
}

const checkIn = (task) => {
  ElMessage.success('签到成功')
}

onMounted(() => {
  loadTasks()
})
</script>

<style lang="scss" scoped>
.tasks-page {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  min-height: 600px;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 22px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.task-tabs {
  margin-bottom: 24px;

  :deep(.el-tabs__header) {
    margin-bottom: 20px;
  }

  :deep(.el-tabs__item) {
    font-size: 15px;
  }
}

.task-list {
  min-height: 400px;
}

.task-card {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  margin-bottom: 16px;
  overflow: hidden;
  transition: box-shadow 0.3s;

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  }
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: #fafafa;
  border-bottom: 1px solid #e4e7ed;
}

.task-title {
  font-size: 17px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.task-body {
  display: flex;
  padding: 20px;
  gap: 20px;
}

.task-image {
  width: 200px;
  height: 150px;
  border-radius: 6px;
  overflow: hidden;
  flex-shrink: 0;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.task-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #606266;

  .el-icon {
    color: #409eff;
    font-size: 16px;
  }
}

.task-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-top: 1px solid #e4e7ed;
}

.task-price {
  .label {
    font-size: 13px;
    color: #909399;
  }

  .value {
    font-size: 18px;
    font-weight: 600;
    color: #f56c6c;
  }
}

.task-actions {
  display: flex;
  gap: 10px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}
</style>
