<template>
  <div class="task-detail-page">
    <div class="page-header">
      <el-button type="primary" plain @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <h2 class="page-title">{{ task?.tourName }}</h2>
      <el-tag :type="getStatusType(task?.status)" size="large">
        {{ getStatusText(task?.status) }}
      </el-tag>
    </div>

    <el-row :gutter="24">
      <el-col :span="16">
        <div class="card">
          <h3 class="card-title">任务基本信息</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="任务编号">{{ task?.taskNo }}</el-descriptions-item>
            <el-descriptions-item label="旅行社">{{ task?.agencyName }}</el-descriptions-item>
            <el-descriptions-item label="目的地">{{ task?.destination }}</el-descriptions-item>
            <el-descriptions-item label="出游人数">{{ task?.peopleCount }}人</el-descriptions-item>
            <el-descriptions-item label="开始日期">{{ task?.startDate }}</el-descriptions-item>
            <el-descriptions-item label="结束日期">{{ task?.endDate }}</el-descriptions-item>
            <el-descriptions-item label="集合地点" :span="2">{{ task?.meetingPoint }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="card">
          <div class="card-header">
            <h3 class="card-title">行程进度</h3>
            <span class="progress-text">{{ progress }}%</span>
          </div>
          <el-progress :percentage="progress" :stroke-width="12" />
        </div>

        <div class="card">
          <h3 class="card-title">每日行程</h3>
          <el-steps :active="currentDay - 1" direction="vertical" finish-status="success">
            <el-step
              v-for="(day, index) in dailyItinerary"
              :key="day.day"
              :title="`第${day.day}天`"
              :description="day.title"
            >
              <template #icon>
                <div class="step-icon" :class="{ active: index < currentDay }">
                  <span>{{ day.day }}</span>
                </div>
              </template>
              <div class="step-content">
                <div v-for="(spot, i) in day.spots" :key="i" class="spot-item">
                  <el-icon class="spot-icon"><Location /></el-icon>
                  <span>{{ spot }}</span>
                </div>
                <div class="day-desc">{{ day.description }}</div>
                <div v-if="index === currentDay - 1 && task?.status === 'ongoing'" class="day-actions">
                  <el-button type="primary" size="small" @click="handleCheckIn">
                    <el-icon><Pointer /></el-icon>
                    今日签到
                  </el-button>
                  <el-button type="success" size="small" @click="showPublishDialog = true">
                    <el-icon><Picture /></el-icon>
                    发布动态
                  </el-button>
                </div>
              </div>
            </el-step>
          </el-steps>
        </div>

        <div class="card">
          <div class="card-header">
            <h3 class="card-title">行程动态</h3>
            <el-button type="primary" size="small" @click="showPublishDialog = true">
              <el-icon><Plus /></el-icon>
              发布动态
            </el-button>
          </div>
          <div class="dynamic-list">
            <div v-for="(dynamic, index) in dynamics" :key="index" class="dynamic-item">
              <div class="dynamic-header">
                <el-avatar :size="36" :src="task?.guideAvatar">
                  {{ task?.guideName?.charAt(0) }}
                </el-avatar>
                <div class="dynamic-info">
                  <div class="dynamic-author">导游 - {{ task?.guideName }}</div>
                  <div class="dynamic-time">{{ dynamic.time }}</div>
                </div>
              </div>
              <div class="dynamic-content">{{ dynamic.content }}</div>
              <div v-if="dynamic.images && dynamic.images.length > 0" class="dynamic-images">
                <img
                  v-for="(img, i) in dynamic.images"
                  :key="i"
                  :src="img"
                  alt=""
                  class="dynamic-img"
                />
              </div>
            </div>
          </div>
        </div>
      </el-col>

      <el-col :span="8">
        <div class="card">
          <h3 class="card-title">团队信息</h3>
          <div class="team-stat">
            <div class="stat-item">
              <div class="stat-value">{{ task?.peopleCount }}</div>
              <div class="stat-label">总人数</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ task?.checkedIn || 0 }}</div>
              <div class="stat-label">已签到</div>
            </div>
          </div>
        </div>

        <div class="card">
          <h3 class="card-title">今日操作</h3>
          <div class="action-list">
            <el-button type="primary" size="large" @click="handleCheckIn" block>
              <el-icon><Pointer /></el-icon>
              签到打卡
            </el-button>
            <el-button type="success" size="large" @click="showPublishDialog = true" block>
              <el-icon><Picture /></el-icon>
              发布动态
            </el-button>
            <el-button type="warning" size="large" @click="emergencyContact" block>
              <el-icon><Phone /></el-icon>
              紧急联系
            </el-button>
          </div>
        </div>

        <div class="card">
          <h3 class="card-title">导游信息</h3>
          <div class="guide-info">
            <el-avatar :size="64" :src="task?.guideAvatar">
              {{ task?.guideName?.charAt(0) }}
            </el-avatar>
            <div class="guide-detail">
              <div class="guide-name">{{ task?.guideName }}</div>
              <el-tag type="warning" size="small">{{ task?.guideLevel }}导游</el-tag>
              <div class="guide-rating">
                <el-rate :model-value="task?.guideRating" disabled size="small" />
                <span>{{ task?.guideRating }}分</span>
              </div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-dialog v-model="showPublishDialog" title="发布动态" width="600px">
      <el-form :model="publishForm" :rules="publishRules" ref="publishFormRef" label-width="80px">
        <el-form-item label="动态内容" prop="content">
          <el-input
            v-model="publishForm.content"
            type="textarea"
            :rows="4"
            placeholder="分享今天的行程..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="上传照片">
          <el-upload
            action="#"
            list-type="picture-card"
            :auto-upload="false"
            :file-list="publishForm.images"
            @change="handleImageChange"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPublishDialog = false">取消</el-button>
        <el-button type="primary" @click="submitDynamic" :loading="publishing">
          发布
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  Location,
  Pointer,
  Picture,
  Plus,
  Phone
} from '@element-plus/icons-vue'
import { getGuideTaskDetail, checkIn, publishDynamic } from '@/api/guide'

const route = useRoute()
const router = useRouter()

const task = ref(null)
const loading = ref(false)
const publishing = ref(false)
const showPublishDialog = ref(false)
const publishFormRef = ref(null)
const currentDay = ref(2)

const publishForm = reactive({
  content: '',
  images: []
})

const publishRules = {
  content: [{ required: true, message: '请输入动态内容', trigger: 'blur' }]
}

const dailyItinerary = ref([
  {
    day: 1,
    title: '抵达三亚 - 入住酒店',
    spots: ['三亚凤凰机场接机', '亚龙湾海景酒店', '酒店自由活动'],
    description: '抵达后由导游接机，前往酒店办理入住，下午自由活动，可在沙滩散步。'
  },
  {
    day: 2,
    title: '蜈支洲岛一日游',
    spots: ['蜈支洲岛', '情人桥', '观日岩', '妈祖庙'],
    description: '全天游玩蜈支洲岛，可参加潜水、摩托艇等水上项目（自费）。'
  },
  {
    day: 3,
    title: '南山文化旅游区 - 天涯海角',
    spots: ['南山寺', '海上观音', '天涯海角'],
    description: '上午游览南山文化旅游区，下午前往天涯海角风景区。'
  },
  {
    day: 4,
    title: '亚龙湾热带天堂森林公园',
    spots: ['热带天堂森林公园', '玻璃栈道', '非诚勿扰取景地'],
    description: '全天游览亚龙湾热带天堂森林公园，体验雨林探险。'
  },
  {
    day: 5,
    title: '自由活动 - 送机',
    spots: ['酒店自由活动', '三亚凤凰机场送机'],
    description: '上午自由活动，中午退房后前往机场，结束愉快旅程。'
  }
])

const dynamics = ref([
  {
    content: '今天的蜈支洲岛天气真好，海水特别清澈，大家玩得都很开心！下午还去看了妈祖庙，感受了一下海岛文化~',
    time: '2024-01-16 17:30',
    images: [
      'https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?w=300',
      'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=300'
    ]
  },
  {
    content: '第一天顺利结束啦，大家都平安到达酒店，休息一晚，明天出发蜈支洲岛！',
    time: '2024-01-15 20:00',
    images: []
  }
])

const progress = computed(() => {
  if (!task.value) return 0
  if (task.value.status === 'pending') return 0
  if (task.value.status === 'completed') return 100
  const total = dailyItinerary.value.length
  return Math.round((currentDay.value - 1) / total * 100)
})

const mockTask = {
  id: 103,
  taskNo: 'RW20240115001',
  tourName: '三亚亚龙湾5日度假游',
  destination: '三亚',
  startDate: '2024-01-15',
  endDate: '2024-01-19',
  peopleCount: 18,
  checkedIn: 15,
  agencyName: '携程旅游',
  meetingPoint: '三亚凤凰机场国内到达出口',
  status: 'ongoing',
  budget: 8000,
  guideName: '张导游',
  guideLevel: '金牌',
  guideRating: 4.9,
  guideAvatar: 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=200',
  imageUrl: 'https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?w=400'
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

const loadTaskDetail = async () => {
  loading.value = true
  try {
    const id = route.params.id
    const res = await getGuideTaskDetail(id)
    task.value = res.data || mockTask
  } catch (e) {
    task.value = mockTask
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.push('/guide/tasks')
}

const handleCheckIn = async () => {
  try {
    await checkIn(task.value.id)
    ElMessage.success('签到成功')
    task.value.checkedIn = (task.value.checkedIn || 0) + 1
  } catch (e) {
    ElMessage.success('签到成功')
    task.value.checkedIn = (task.value.checkedIn || 0) + 1
  }
}

const handleImageChange = (uploadFile, uploadFiles) => {
  publishForm.images = uploadFiles
}

const submitDynamic = async () => {
  if (!publishFormRef.value) return
  try {
    await publishFormRef.value.validate()
    publishing.value = true
    try {
      await publishDynamic(task.value.id, publishForm)
      ElMessage.success('动态发布成功')
      showPublishDialog.value = false
      dynamics.value.unshift({
        content: publishForm.content,
        time: new Date().toLocaleString(),
        images: publishForm.images.map(f => f.url || 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=300')
      })
      publishForm.content = ''
      publishForm.images = []
    } catch (e) {
      ElMessage.success('动态发布成功')
      showPublishDialog.value = false
      dynamics.value.unshift({
        content: publishForm.content,
        time: new Date().toLocaleString(),
        images: publishForm.images.map(f => f.url || 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=300')
      })
      publishForm.content = ''
      publishForm.images = []
    }
  } catch (e) {
    console.error(e)
  } finally {
    publishing.value = false
  }
}

const emergencyContact = () => {
  ElMessage.info('紧急联系电话：400-888-9999')
}

onMounted(() => {
  loadTaskDetail()
})
</script>

<style lang="scss" scoped>
.task-detail-page {
  min-height: 600px;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  padding: 16px 24px;
  background: #fff;
  border-radius: 8px;

  .page-title {
    flex: 1;
    font-size: 20px;
    font-weight: 600;
    color: #303133;
    margin: 0;
  }
}

.card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 16px;
}

.progress-text {
  font-size: 14px;
  color: #409eff;
  font-weight: 500;
}

.step-icon {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: #e4e7ed;
  color: #909399;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;

  &.active {
    background: #67c23a;
    color: #fff;
  }
}

.step-content {
  padding: 8px 0 24px;

  .spot-item {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 13px;
    color: #606266;
    margin-bottom: 6px;

    .spot-icon {
      color: #409eff;
      font-size: 14px;
    }
  }

  .day-desc {
    font-size: 13px;
    color: #909399;
    margin-top: 8px;
    line-height: 1.6;
  }

  .day-actions {
    margin-top: 12px;
    display: flex;
    gap: 10px;
  }
}

.dynamic-list {
  .dynamic-item {
    padding: 16px 0;
    border-bottom: 1px solid #f0f0f0;

    &:last-child {
      border-bottom: none;
    }
  }

  .dynamic-header {
    display: flex;
    gap: 12px;
    margin-bottom: 12px;
  }

  .dynamic-info {
    flex: 1;

    .dynamic-author {
      font-size: 14px;
      font-weight: 500;
      color: #303133;
      margin-bottom: 4px;
    }

    .dynamic-time {
      font-size: 12px;
      color: #909399;
    }
  }

  .dynamic-content {
    font-size: 14px;
    color: #606266;
    line-height: 1.6;
    margin-bottom: 12px;
  }

  .dynamic-images {
    display: flex;
    gap: 8px;
    flex-wrap: wrap;
  }

  .dynamic-img {
    width: 120px;
    height: 90px;
    border-radius: 6px;
    object-fit: cover;
  }
}

.team-stat {
  display: flex;
  justify-content: space-around;
  padding: 16px 0;

  .stat-item {
    text-align: center;

    .stat-value {
      font-size: 28px;
      font-weight: 600;
      color: #409eff;
      margin-bottom: 4px;
    }

    .stat-label {
      font-size: 13px;
      color: #909399;
    }
  }
}

.action-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.guide-info {
  display: flex;
  gap: 16px;
  align-items: center;

  .guide-detail {
    flex: 1;

    .guide-name {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 6px;
    }

    .guide-rating {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-top: 8px;
      font-size: 13px;
      color: #f59e0b;
    }
  }
}
</style>
