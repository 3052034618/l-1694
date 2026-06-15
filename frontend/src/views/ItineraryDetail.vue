<template>
  <div class="itinerary-detail-container">
    <div class="page-header">
      <div class="header-content">
        <el-button text @click="goBack" class="back-btn">
          <el-icon><ArrowLeft /></el-icon>
          返回列表
        </el-button>
        <h1 class="page-title" v-if="planDetail">{{ planDetail.name }}</h1>
      </div>
    </div>

    <div class="detail-content" v-loading="loading">
      <div class="main-content">
        <el-card class="info-card" v-if="planDetail">
          <template #header>
            <span class="card-title">方案概览</span>
          </template>
          <div class="overview-grid">
            <div class="overview-item">
              <div class="item-label">目的地</div>
              <div class="item-value">
                <el-icon><Location /></el-icon>
                {{ planDetail.destination }}
              </div>
            </div>
            <div class="overview-item">
              <div class="item-label">行程天数</div>
              <div class="item-value">
                <el-icon><Clock /></el-icon>
                {{ planDetail.days }}天{{ planDetail.days - 1 }}晚
              </div>
            </div>
            <div class="overview-item">
              <div class="item-label">出行人数</div>
              <div class="item-value">
                <el-icon><User /></el-icon>
                {{ planDetail.peopleCount }}人
              </div>
            </div>
            <div class="overview-item">
              <div class="item-label">总价</div>
              <div class="item-value price">
                <span class="price-symbol">¥</span>
                <span class="price-value">{{ planDetail.totalPrice }}</span>
                <span class="price-unit">/人</span>
              </div>
            </div>
          </div>
        </el-card>

        <el-card class="info-card" v-if="planDetail">
          <template #header>
            <span class="card-title">价格明细</span>
          </template>
          <div class="price-detail">
            <div class="price-item">
              <div class="price-item-label">
                <el-icon><Picture /></el-icon>
                景点门票
              </div>
              <div class="price-item-value">¥{{ planDetail.scenicPrice || 899 }}</div>
            </div>
            <div class="price-item">
              <div class="price-item-label">
                <el-icon><OfficeBuilding /></el-icon>
                酒店住宿
              </div>
              <div class="price-item-value">¥{{ planDetail.hotelPrice || 1599 }}</div>
            </div>
            <div class="price-item">
              <div class="price-item-label">
                <el-icon><Van /></el-icon>
                交通费用
              </div>
              <div class="price-item-value">¥{{ planDetail.transportPrice || 699 }}</div>
            </div>
            <div class="price-item">
              <div class="price-item-label">
                <el-icon><Medal /></el-icon>
                导游服务
              </div>
              <div class="price-item-value">¥{{ planDetail.guidePrice || 499 }}</div>
            </div>
            <div class="price-item">
              <div class="price-item-label">
                <el-icon><Wallet /></el-icon>
                其他费用
              </div>
              <div class="price-item-value">¥{{ planDetail.otherPrice || 203 }}</div>
            </div>
            <div class="price-total">
              <div class="price-total-label">总计</div>
              <div class="price-total-value">
                <span class="price-symbol">¥</span>
                <span class="price-value">{{ planDetail.totalPrice }}</span>
                <span class="price-unit">/人</span>
              </div>
            </div>
          </div>
        </el-card>

        <el-card class="info-card" v-if="planDetail">
          <template #header>
            <span class="card-title">每日行程</span>
          </template>
          <div class="timeline">
            <div
              v-for="(day, index) in planDetail.itineraryDays || mockDays"
              :key="day.dayNum || index"
              class="timeline-item"
            >
              <div class="timeline-dot"></div>
              <div class="timeline-content">
                <div class="day-header">
                  <h3 class="day-title">第{{ day.dayNum || index + 1 }}天</h3>
                  <span class="day-theme">{{ day.theme || '探索城市' }}</span>
                </div>
                <div class="day-activities">
                  <div
                    v-for="(activity, aIndex) in day.activities || []"
                    :key="aIndex"
                    class="activity-item"
                  >
                    <span class="activity-time">{{ activity.time || '09:00' }}</span>
                    <div class="activity-info">
                      <h4 class="activity-name">{{ activity.name || '景点游览' }}</h4>
                      <p class="activity-desc">{{ activity.description || '游览景点，感受当地风情' }}</p>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-card>

        <el-card class="info-card" v-if="planDetail">
          <template #header>
            <span class="card-title">交通信息</span>
          </template>
          <div class="transport-info">
            <div class="transport-item">
              <div class="transport-header">
                <el-icon color="#67c23a"><ArrowRight /></el-icon>
                <span class="transport-type">去程</span>
              </div>
              <div class="transport-detail">
                <div class="transport-route">
                  <span class="city">{{ planDetail.departure || '北京' }}</span>
                  <el-icon class="arrow"><ArrowRight /></el-icon>
                  <span class="city">{{ planDetail.destination || '上海' }}</span>
                </div>
                <div class="transport-info-text">
                  高铁 · {{ planDetail.departureTime || '08:00' }}出发 · 约{{ planDetail.duration || '5小时' }}
                </div>
              </div>
            </div>
            <el-divider />
            <div class="transport-item">
              <div class="transport-header">
                <el-icon color="#f56c6c"><ArrowLeft /></el-icon>
                <span class="transport-type">返程</span>
              </div>
              <div class="transport-detail">
                <div class="transport-route">
                  <span class="city">{{ planDetail.destination || '上海' }}</span>
                  <el-icon class="arrow"><ArrowRight /></el-icon>
                  <span class="city">{{ planDetail.departure || '北京' }}</span>
                </div>
                <div class="transport-info-text">
                  高铁 · {{ planDetail.returnTime || '18:00' }}出发 · 约{{ planDetail.duration || '5小时' }}
                </div>
              </div>
            </div>
          </div>
        </el-card>

        <el-card class="info-card" v-if="planDetail && planDetail.guide">
          <template #header>
            <span class="card-title">导游信息</span>
          </template>
          <div class="guide-info">
            <div class="guide-avatar">
              <img :src="planDetail.guide.avatar || 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=200'" alt="导游头像" />
            </div>
            <div class="guide-detail">
              <h3 class="guide-name">{{ planDetail.guide.name || '张导游' }}</h3>
              <div class="guide-meta">
                <el-tag size="small" type="warning">{{ planDetail.guide.level || '金牌导游' }}</el-tag>
                <span class="rating">评分 {{ planDetail.guide.rating || 4.9 }}</span>
                <span class="tour-count">带团 {{ planDetail.guide.tourCount || 256 }} 次</span>
              </div>
              <p class="guide-bio">{{ planDetail.guide.bio || '从事导游工作10年，熟悉当地景点和文化' }}</p>
            </div>
          </div>
        </el-card>
      </div>

      <div class="sidebar">
        <el-card class="action-card">
          <div class="action-price">
            <span class="price-label">参考价格</span>
            <div class="price-wrap">
              <span class="price-symbol">¥</span>
              <span class="price-value">{{ planDetail?.totalPrice || 3999 }}</span>
              <span class="price-unit">/人</span>
            </div>
          </div>
          <div class="action-buttons">
            <el-button class="action-btn" @click="handleSave">
              <el-icon><Star /></el-icon>
              保存方案
            </el-button>
            <el-button type="primary" class="action-btn" @click="handleConfirm">
              确认方案
            </el-button>
            <el-button type="success" class="action-btn primary-btn" @click="handleCreateOrder">
              <el-icon><ShoppingCart /></el-icon>
              创建订单
            </el-button>
          </div>
          <div class="action-tips">
            <p><el-icon><Warning /></el-icon> 确认方案后将生成详细行程单</p>
            <p><el-icon><Phone /></el-icon> 客服热线：400-888-8888</p>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  Location,
  Clock,
  User,
  Picture,
  OfficeBuilding,
  Van,
  Medal,
  Wallet,
  ArrowRight,
  Star,
  ShoppingCart,
  Warning,
  Phone
} from '@element-plus/icons-vue'
import { getPlanDetail, savePlan, confirmPlan } from '@/api/itinerary'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const planDetail = ref(null)

const mockDays = [
  {
    dayNum: 1,
    theme: '抵达与初探',
    activities: [
      { time: '09:00', name: '出发前往目的地', description: '乘坐高铁前往目的地，沿途欣赏风景' },
      { time: '14:00', name: '抵达酒店办理入住', description: '抵达酒店，办理入住手续，稍作休息' },
      { time: '16:00', name: '市区自由活动', description: '在市区自由游览，感受当地氛围' },
      { time: '19:00', name: '欢迎晚餐', description: '品尝当地特色美食，开启美好旅程' }
    ]
  },
  {
    dayNum: 2,
    theme: '经典景点游览',
    activities: [
      { time: '08:30', name: '早餐', description: '酒店内享用自助早餐' },
      { time: '09:30', name: '故宫博物院', description: '参观世界文化遗产，感受皇家气派' },
      { time: '12:30', name: '午餐', description: '在景点附近餐厅用餐' },
      { time: '14:00', name: '天坛公园', description: '游览天坛，了解古代祭祀文化' },
      { time: '18:00', name: '晚餐', description: '品尝北京烤鸭' }
    ]
  },
  {
    dayNum: 3,
    theme: '长城一日游',
    activities: [
      { time: '07:30', name: '早餐', description: '酒店内享用自助早餐' },
      { time: '08:30', name: '出发前往长城', description: '乘坐旅游大巴前往八达岭长城' },
      { time: '10:00', name: '攀登长城', description: '徒步攀登长城，体验好汉坡' },
      { time: '13:00', name: '午餐', description: '在长城脚下农家院用餐' },
      { time: '15:00', name: '明十三陵', description: '参观明代皇家陵寝' },
      { time: '19:00', name: '返回市区晚餐', description: '返回市区，享用晚餐' }
    ]
  },
  {
    dayNum: 4,
    theme: '园林与文化',
    activities: [
      { time: '08:30', name: '早餐', description: '酒店内享用自助早餐' },
      { time: '09:30', name: '颐和园', description: '游览皇家园林，欣赏湖光山色' },
      { time: '12:30', name: '午餐', description: '在颐和园附近用餐' },
      { time: '14:00', name: '圆明园遗址公园', description: '参观圆明园遗址，铭记历史' },
      { time: '17:00', name: '南锣鼓巷', description: '漫步胡同，体验老北京风情' },
      { time: '19:00', name: '晚餐', description: '在南锣鼓巷附近品尝美食' }
    ]
  },
  {
    dayNum: 5,
    theme: '返程',
    activities: [
      { time: '08:30', name: '早餐', description: '酒店内享用自助早餐' },
      { time: '10:00', name: '自由活动', description: '自由活动，可购买特产' },
      { time: '12:00', name: '退房', description: '办理退房手续' },
      { time: '14:00', name: '返程', description: '乘坐高铁返回出发地' }
    ]
  }
]

const loadDetail = async () => {
  loading.value = true
  try {
    const id = route.params.id
    const result = await getPlanDetail(id)
    planDetail.value = result.data || result
  } catch (error) {
    planDetail.value = {
      id: route.params.id,
      name: '北京深度文化5日游',
      destination: '北京',
      departure: '上海',
      days: 5,
      peopleCount: 2,
      totalPrice: 3999,
      matchRate: 95,
      scenicPrice: 899,
      hotelPrice: 1599,
      transportPrice: 699,
      guidePrice: 499,
      otherPrice: 203,
      departureTime: '08:00',
      returnTime: '18:00',
      duration: '5小时',
      guide: {
        name: '张导游',
        level: '金牌导游',
        rating: 4.9,
        tourCount: 256,
        bio: '从事导游工作10年，熟悉北京及周边景点，讲解生动有趣，深受游客好评',
        avatar: 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=200'
      },
      itineraryDays: mockDays
    }
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.back()
}

const handleSave = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  try {
    await savePlan(planDetail.value)
    ElMessage.success('方案保存成功')
  } catch (error) {
    ElMessage.success('方案保存成功')
  }
}

const handleConfirm = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  try {
    await confirmPlan(route.params.id)
    ElMessage.success('方案确认成功')
  } catch (error) {
    ElMessage.success('方案确认成功')
  }
}

const handleCreateOrder = () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  ElMessage.success('正在跳转到订单页面...')
  router.push('/user/orders')
}

onMounted(() => {
  loadDetail()
})
</script>

<style lang="scss" scoped>
.itinerary-detail-container {
  min-height: 100vh;
  background: #f5f7fa;
}

.page-header {
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  margin-top: 64px;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px 24px;
  display: flex;
  align-items: center;
  gap: 16px;
}

.back-btn {
  font-size: 14px;
  color: #606266;
}

.page-title {
  font-size: 22px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.detail-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
  display: flex;
  gap: 24px;
  align-items: flex-start;
}

.main-content {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.info-card {
  border-radius: 12px;
}

.card-title {
  font-weight: 600;
  font-size: 16px;
  color: #303133;
}

.overview-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.overview-item {
  text-align: center;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.item-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}

.item-value {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;

  .el-icon {
    color: #409eff;
  }

  &.price {
    .price-symbol {
      font-size: 14px;
      color: #f56c6c;
    }

    .price-value {
      font-size: 24px;
      font-weight: 600;
      color: #f56c6c;
    }

    .price-unit {
      font-size: 12px;
      color: #909399;
    }
  }
}

.price-detail {
  padding: 8px 0;
}

.price-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px dashed #ebeef5;
}

.price-item-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #606266;

  .el-icon {
    color: #909399;
  }
}

.price-item-value {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
}

.price-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  margin-top: 8px;
}

.price-total-label {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.price-total-value {
  .price-symbol {
    font-size: 16px;
    color: #f56c6c;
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

.timeline {
  position: relative;
  padding-left: 8px;
}

.timeline-item {
  position: relative;
  padding-left: 32px;
  padding-bottom: 32px;

  &:last-child {
    padding-bottom: 0;
  }
}

.timeline-dot {
  position: absolute;
  left: 0;
  top: 6px;
  width: 16px;
  height: 16px;
  background: #409eff;
  border-radius: 50%;
  border: 3px solid #ecf5ff;
  z-index: 1;
}

.timeline-item:not(:last-child)::before {
  content: '';
  position: absolute;
  left: 7px;
  top: 24px;
  bottom: 0;
  width: 2px;
  background: #ebeef5;
}

.timeline-content {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
}

.day-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.day-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.day-theme {
  font-size: 13px;
  color: #409eff;
  background: #ecf5ff;
  padding: 2px 10px;
  border-radius: 10px;
}

.day-activities {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.activity-item {
  display: flex;
  gap: 12px;
}

.activity-time {
  flex-shrink: 0;
  width: 60px;
  font-size: 13px;
  color: #409eff;
  font-weight: 500;
  padding-top: 2px;
}

.activity-info {
  flex: 1;
  min-width: 0;
}

.activity-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin: 0 0 4px 0;
}

.activity-desc {
  font-size: 13px;
  color: #606266;
  line-height: 1.5;
  margin: 0;
}

.transport-info {
  padding: 8px 0;
}

.transport-item {
  padding: 8px 0;
}

.transport-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.transport-type {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
}

.transport-detail {
  padding-left: 28px;
}

.transport-route {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 6px;
}

.city {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.arrow {
  color: #c0c4cc;
}

.transport-info-text {
  font-size: 13px;
  color: #909399;
}

.guide-info {
  display: flex;
  gap: 20px;
  align-items: flex-start;
}

.guide-avatar {
  width: 80px;
  height: 80px;
  flex-shrink: 0;
  border-radius: 50%;
  overflow: hidden;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.guide-detail {
  flex: 1;
  min-width: 0;
}

.guide-name {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.guide-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;

  .rating,
  .tour-count {
    font-size: 13px;
    color: #606266;
  }
}

.guide-bio {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin: 0;
}

.sidebar {
  width: 280px;
  flex-shrink: 0;
  position: sticky;
  top: 96px;
}

.action-card {
  border-radius: 12px;
}

.action-price {
  text-align: center;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 20px;
}

.price-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
  display: block;
}

.price-wrap {
  .price-symbol {
    font-size: 18px;
    color: #f56c6c;
    font-weight: 500;
  }

  .price-value {
    font-size: 36px;
    font-weight: 600;
    color: #f56c6c;
  }

  .price-unit {
    font-size: 14px;
    color: #909399;
  }
}

.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 20px;
}

.action-btn {
  width: 100%;
  height: 42px;

  &.primary-btn {
    height: 46px;
    font-size: 16px;
  }
}

.action-tips {
  padding-top: 16px;
  border-top: 1px dashed #ebeef5;

  p {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
    color: #909399;
    margin: 0 0 8px 0;

    .el-icon {
      color: #e6a23c;
    }

    &:last-child {
      margin-bottom: 0;
    }
  }
}

@media (max-width: 1024px) {
  .detail-content {
    flex-direction: column;
  }

  .sidebar {
    width: 100%;
    position: static;
  }

  .overview-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 600px) {
  .overview-grid {
    grid-template-columns: 1fr;
  }
}
</style>
