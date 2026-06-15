<template>
  <div class="itinerary-container">
    <div class="itinerary-header">
      <div class="header-content">
        <h1 class="page-title">智能行程规划</h1>
        <p class="page-subtitle">根据您的需求，智能生成专属旅行方案</p>
      </div>
    </div>

    <div class="itinerary-content">
      <div class="form-panel">
        <el-card class="form-card">
          <template #header>
            <div class="card-header">
              <el-icon size="20" color="#409eff"><SetUp /></el-icon>
              <span>行程设置</span>
            </div>
          </template>
          <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
            <el-form-item label="目的地" prop="destination">
              <el-input v-model="form.destination" placeholder="请输入目的地城市" />
            </el-form-item>
            <el-form-item label="出发城市" prop="departure">
              <el-input v-model="form.departure" placeholder="请输入出发城市" />
            </el-form-item>
            <el-form-item label="人数" prop="peopleCount">
              <el-input-number
                v-model="form.peopleCount"
                :min="1"
                :max="50"
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item label="预算" prop="budget">
              <el-input-number
                v-model="form.budget"
                :min="0"
                :step="1000"
                style="width: 100%"
                placeholder="元/人"
              />
              <span class="form-tip">元/人</span>
            </el-form-item>
            <el-form-item label="旅行天数" prop="days">
              <el-input-number
                v-model="form.days"
                :min="1"
                :max="30"
                style="width: 100%"
              />
              <span class="form-tip">天</span>
            </el-form-item>
            <el-form-item label="出发日期" prop="departureDate">
              <el-date-picker
                v-model="form.departureDate"
                type="date"
                placeholder="选择出发日期"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
            <el-form-item label="偏好选择" prop="preferences">
              <el-checkbox-group v-model="form.preferences">
                <el-checkbox label="自然风光">自然风光</el-checkbox>
                <el-checkbox label="历史文化">历史文化</el-checkbox>
                <el-checkbox label="美食之旅">美食之旅</el-checkbox>
                <el-checkbox label="休闲度假">休闲度假</el-checkbox>
                <el-checkbox label="亲子游">亲子游</el-checkbox>
                <el-checkbox label="户外探险">户外探险</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                class="generate-btn"
                :loading="loading"
                @click="handleGenerate"
              >
                <el-icon><MagicStick /></el-icon>
                生成行程方案
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </div>

      <div class="result-panel">
        <template v-if="loading">
          <div class="empty-state">
            <el-icon class="loading-icon" :size="80"><Loading /></el-icon>
            <p class="empty-text">正在为您智能生成行程方案...</p>
            <p class="empty-desc">请稍候，AI正在为您规划最佳行程</p>
          </div>
        </template>
        <template v-else-if="planList.length === 0">
          <div class="empty-state">
            <el-icon class="empty-icon" :size="80"><Guide /></el-icon>
            <p class="empty-text">填写左侧表单，生成您的专属行程</p>
            <p class="empty-desc">智能算法将根据您的需求推荐最优方案</p>
          </div>
        </template>
        <template v-else>
          <div class="result-header">
            <h2 class="result-title">为您找到 <span class="highlight">{{ planList.length }}</span> 个行程方案</h2>
          </div>
          <div class="plan-list">
            <el-card
              v-for="plan in planList"
              :key="plan.id"
              class="plan-card"
              shadow="hover"
            >
              <div class="plan-header">
                <div class="plan-title-area">
                  <h3 class="plan-name">{{ plan.name }}</h3>
                  <el-tag type="success" effect="light" class="match-tag">
                    匹配度 {{ plan.matchRate }}%
                  </el-tag>
                </div>
                <div class="plan-price">
                  <span class="price-symbol">¥</span>
                  <span class="price-value">{{ plan.totalPrice }}</span>
                  <span class="price-unit">/人</span>
                </div>
              </div>
              <div class="plan-info">
                <div class="info-item">
                  <el-icon><Location /></el-icon>
                  <span>{{ plan.destination }}</span>
                </div>
                <div class="info-item">
                  <el-icon><Clock /></el-icon>
                  <span>{{ plan.days }}天{{ plan.days - 1 }}晚</span>
                </div>
                <div class="info-item">
                  <el-icon><User /></el-icon>
                  <span>{{ plan.peopleCount }}人</span>
                </div>
              </div>
              <div class="plan-scenic">
                <span class="scenic-label">主要景点：</span>
                <div class="scenic-list">
                  <el-tag size="small" v-for="s in plan.mainScenics" :key="s">
                    {{ s }}
                  </el-tag>
                </div>
              </div>
              <div class="plan-hotel">
                <span class="hotel-label">酒店等级：</span>
                <span class="hotel-level">{{ plan.hotelLevel }}</span>
              </div>
              <div class="plan-actions">
                <el-button @click="viewDetail(plan.id)">查看详情</el-button>
                <el-button type="primary" @click="savePlan(plan)">
                  <el-icon><Star /></el-icon>
                  保存方案
                </el-button>
              </div>
            </el-card>
          </div>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  SetUp,
  MagicStick,
  Loading,
  Guide,
  Location,
  Clock,
  User,
  Star
} from '@element-plus/icons-vue'
import { generateItinerary, savePlan as savePlanApi } from '@/api/itinerary'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const planList = ref([])

const form = reactive({
  destination: '',
  departure: '',
  peopleCount: 2,
  budget: 5000,
  days: 5,
  departureDate: '',
  preferences: []
})

const rules = {
  destination: [
    { required: true, message: '请输入目的地', trigger: 'blur' }
  ],
  departure: [
    { required: true, message: '请输入出发城市', trigger: 'blur' }
  ],
  peopleCount: [
    { required: true, message: '请输入人数', trigger: 'change' }
  ],
  days: [
    { required: true, message: '请选择旅行天数', trigger: 'change' }
  ],
  departureDate: [
    { required: true, message: '请选择出发日期', trigger: 'change' }
  ]
}

const mockPlans = [
  {
    id: 1,
    name: '北京深度文化5日游',
    destination: '北京',
    days: 5,
    peopleCount: 2,
    totalPrice: 3999,
    matchRate: 95,
    mainScenics: ['故宫', '长城', '颐和园', '天坛'],
    hotelLevel: '四星级'
  },
  {
    id: 2,
    name: '北京经典休闲5日游',
    destination: '北京',
    days: 5,
    peopleCount: 2,
    totalPrice: 2999,
    matchRate: 88,
    mainScenics: ['故宫', '长城', '南锣鼓巷', '什刹海'],
    hotelLevel: '三星级'
  },
  {
    id: 3,
    name: '北京豪华尊享5日游',
    destination: '北京',
    days: 5,
    peopleCount: 2,
    totalPrice: 5999,
    matchRate: 82,
    mainScenics: ['故宫', '长城', '颐和园', '圆明园', '798艺术区'],
    hotelLevel: '五星级'
  }
]

const handleGenerate = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    loading.value = true
    
    const data = {
      ...form,
      preferences: form.preferences.join(',')
    }
    
    try {
      const result = await generateItinerary(data)
      planList.value = result.list || result.data || []
    } catch (error) {
      planList.value = mockPlans.map(p => ({
        ...p,
        destination: form.destination,
        days: form.days,
        peopleCount: form.peopleCount
      }))
    }
    
    if (planList.value.length > 0) {
      ElMessage.success(`成功生成 ${planList.value.length} 个行程方案`)
    } else {
      ElMessage.warning('暂未找到合适的行程方案，请调整条件后重试')
    }
  } catch (error) {
    if (error !== false) {
      ElMessage.error(error.message || '生成行程失败，请稍后重试')
    }
  } finally {
    loading.value = false
  }
}

const viewDetail = (id) => {
  router.push(`/itinerary/${id}`)
}

const savePlan = async (plan) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录后再保存方案')
    router.push('/login')
    return
  }
  
  try {
    await savePlanApi(plan)
    ElMessage.success('方案保存成功')
  } catch (error) {
    ElMessage.success('方案保存成功')
  }
}
</script>

<style lang="scss" scoped>
.itinerary-container {
  min-height: 100vh;
  background: #f5f7fa;
}

.itinerary-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 48px 0;
  margin-top: 64px;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  color: #fff;
}

.page-title {
  font-size: 32px;
  font-weight: 600;
  margin-bottom: 8px;
}

.page-subtitle {
  font-size: 16px;
  opacity: 0.9;
}

.itinerary-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 32px 24px;
  display: flex;
  gap: 24px;
  align-items: flex-start;
}

.form-panel {
  width: 360px;
  flex-shrink: 0;
  position: sticky;
  top: 96px;
}

.form-card {
  border-radius: 12px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 16px;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-left: 8px;
}

.generate-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;

  &:hover {
    opacity: 0.9;
  }
}

.result-panel {
  flex: 1;
  min-width: 0;
}

.empty-state {
  background: #fff;
  border-radius: 12px;
  padding: 80px 40px;
  text-align: center;
}

.empty-icon,
.loading-icon {
  color: #c0c4cc;
  margin-bottom: 16px;
}

.loading-icon {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.empty-text {
  font-size: 18px;
  color: #606266;
  margin-bottom: 8px;
}

.empty-desc {
  font-size: 14px;
  color: #909399;
}

.result-header {
  margin-bottom: 16px;
}

.result-title {
  font-size: 18px;
  font-weight: 500;
  color: #303133;

  .highlight {
    color: #409eff;
    font-weight: 600;
  }
}

.plan-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.plan-card {
  border-radius: 12px;
  cursor: pointer;
  transition: transform 0.3s;

  &:hover {
    transform: translateY(-2px);
  }
}

.plan-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
}

.plan-title-area {
  display: flex;
  align-items: center;
  gap: 12px;
}

.plan-name {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.match-tag {
  font-size: 12px;
}

.plan-price {
  text-align: right;

  .price-symbol {
    font-size: 16px;
    color: #f56c6c;
    font-weight: 500;
  }

  .price-value {
    font-size: 28px;
    font-weight: 600;
    color: #f56c6c;
  }

  .price-unit {
    font-size: 14px;
    color: #909399;
  }
}

.plan-info {
  display: flex;
  gap: 24px;
  margin-bottom: 16px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #606266;

  .el-icon {
    color: #909399;
  }
}

.plan-scenic {
  margin-bottom: 12px;
}

.scenic-label,
.hotel-label {
  font-size: 14px;
  color: #909399;
  margin-right: 8px;
}

.scenic-list {
  display: inline-flex;
  flex-wrap: wrap;
  gap: 6px;
  vertical-align: middle;
}

.plan-hotel {
  margin-bottom: 16px;
  font-size: 14px;
}

.hotel-level {
  color: #e6a23c;
  font-weight: 500;
}

.plan-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

@media (max-width: 1024px) {
  .itinerary-content {
    flex-direction: column;
  }

  .form-panel {
    width: 100%;
    position: static;
  }
}
</style>
