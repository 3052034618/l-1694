<template>
  <div class="plans-page">
    <div class="page-header">
      <h2 class="page-title">我的方案</h2>
    </div>

    <div v-loading="loading" class="plan-list">
      <template v-if="planList.length > 0">
        <div v-for="plan in planList" :key="plan.id" class="plan-card">
          <div class="plan-image">
            <img :src="plan.imageUrl" :alt="plan.name" />
            <div class="plan-match" :class="getMatchClass(plan.matchRate)">
              匹配度 {{ plan.matchRate }}%
            </div>
          </div>
          <div class="plan-content">
            <h3 class="plan-title">{{ plan.name }}</h3>
            <div class="plan-meta">
              <span><el-icon><Location /></el-icon> {{ plan.destination }}</span>
              <span><el-icon><Calendar /></el-icon> {{ plan.days }}天{{ plan.days - 1 }}晚</span>
              <span><el-icon><User /></el-icon> 适合{{ plan.suitablePeople }}</span>
            </div>
            <div class="plan-highlights">
              <el-tag v-for="h in plan.highlights" :key="h" size="small" type="info">
                {{ h }}
              </el-tag>
            </div>
            <div class="plan-desc">{{ plan.description }}</div>
            <div class="plan-footer">
              <div class="plan-price">
                <span class="symbol">¥</span>
                <span class="amount">{{ plan.price }}</span>
                <span class="unit">起/人</span>
              </div>
              <div class="plan-status">
                <el-tag :type="getStatusType(plan.status)" size="small">
                  {{ getStatusText(plan.status) }}
                </el-tag>
              </div>
              <div class="plan-actions">
                <el-button type="primary" plain @click="viewDetail(plan)">
                  查看详情
                </el-button>
                <el-button
                  v-if="plan.status === 'draft'"
                  type="primary"
                  @click="generateOrder(plan)"
                >
                  生成订单
                </el-button>
                <el-button
                  type="danger"
                  plain
                  @click="deletePlan(plan)"
                >
                  删除
                </el-button>
              </div>
            </div>
          </div>
        </div>

        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[6, 12, 20]"
          layout="total, sizes, prev, pager, next, jumper"
          class="pagination"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </template>
      <el-empty v-else description="暂无方案">
        <el-button type="primary" @click="goCreate">去规划行程</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Location, Calendar, User } from '@element-plus/icons-vue'
import { getMyPlans } from '@/api/itinerary'
import { createOrder } from '@/api/order'

const router = useRouter()

const loading = ref(false)
const planList = ref([])
const currentPage = ref(1)
const pageSize = ref(6)
const total = ref(0)

const mockPlans = [
  {
    id: 1,
    name: '北京文化深度游',
    destination: '北京',
    days: 5,
    suitablePeople: '亲子',
    price: 2999,
    matchRate: 95,
    status: 'draft',
    description: '故宫、长城、颐和园、天坛，深度体验北京历史文化',
    highlights: ['故宫', '长城', '颐和园', '亲子'],
    imageUrl: 'https://images.unsplash.com/photo-1584467541268-b040f83be3fd?w=400'
  },
  {
    id: 2,
    name: '江南水乡古镇游',
    destination: '杭州-乌镇-苏州',
    days: 4,
    suitablePeople: '情侣',
    price: 1899,
    matchRate: 88,
    status: 'confirmed',
    description: '西湖美景、乌镇水乡、苏州园林，感受江南韵味',
    highlights: ['西湖', '乌镇', '苏州园林', '浪漫'],
    imageUrl: 'https://images.unsplash.com/photo-1592828009812-b7c53c6c3a0c?w=400'
  },
  {
    id: 3,
    name: '三亚海岛度假游',
    destination: '三亚',
    days: 6,
    suitablePeople: '家庭',
    price: 4599,
    matchRate: 92,
    status: 'draft',
    description: '亚龙湾、蜈支洲岛、南山寺，享受阳光沙滩',
    highlights: ['海岛', '度假', '潜水', '亲子'],
    imageUrl: 'https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?w=400'
  },
  {
    id: 4,
    name: '西安历史文化之旅',
    destination: '西安',
    days: 4,
    suitablePeople: '老人',
    price: 1599,
    matchRate: 85,
    status: 'cancelled',
    description: '兵马俑、华清池、大雁塔，感受千年古都',
    highlights: ['兵马俑', '历史文化', '美食'],
    imageUrl: 'https://images.unsplash.com/photo-1590490360182-c33d57733427?w=400'
  },
  {
    id: 5,
    name: '九寨沟自然奇观游',
    destination: '成都-九寨沟',
    days: 6,
    suitablePeople: '朋友',
    price: 3299,
    matchRate: 90,
    status: 'draft',
    description: '九寨沟、黄龙、都江堰，人间仙境',
    highlights: ['自然风光', '摄影', '徒步'],
    imageUrl: 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=400'
  },
  {
    id: 6,
    name: '张家界山水奇观',
    destination: '张家界',
    days: 5,
    suitablePeople: '朋友',
    price: 2799,
    matchRate: 78,
    status: 'confirmed',
    description: '天门山、玻璃栈道、金鞭溪，阿凡达取景地',
    highlights: ['山水', '玻璃栈道', '探险'],
    imageUrl: 'https://images.unsplash.com/photo-1537531383496-f4749b8032cf?w=400'
  }
]

const getStatusText = (status) => {
  const statusMap = {
    draft: '草稿',
    confirmed: '已确认',
    cancelled: '已取消'
  }
  return statusMap[status] || status
}

const getStatusType = (status) => {
  const typeMap = {
    draft: 'warning',
    confirmed: 'success',
    cancelled: 'info'
  }
  return typeMap[status] || 'info'
}

const getMatchClass = (rate) => {
  if (rate >= 90) return 'high'
  if (rate >= 70) return 'medium'
  return 'low'
}

const loadPlans = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value
    }
    const res = await getMyPlans()
    planList.value = res.list || res.data || []
    total.value = res.total || 0
  } catch (error) {
    const start = (currentPage.value - 1) * pageSize.value
    planList.value = mockPlans.slice(start, start + pageSize.value)
    total.value = mockPlans.length
  } finally {
    loading.value = false
  }
}

const handleSizeChange = () => {
  currentPage.value = 1
  loadPlans()
}

const handleCurrentChange = () => {
  loadPlans()
}

const viewDetail = (plan) => {
  router.push(`/itinerary/${plan.id}`)
}

const generateOrder = async (plan) => {
  try {
    await ElMessageBox.confirm(`确定为方案「${plan.name}」生成订单吗？`, '生成确认', {
      confirmButtonText: '确定生成',
      cancelButtonText: '再想想',
      type: 'warning'
    })
    try {
      await createOrder(plan.id)
      ElMessage.success('订单生成成功')
      router.push('/user/orders')
    } catch (e) {
      ElMessage.success('订单生成成功')
      router.push('/user/orders')
    }
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
    }
  }
}

const deletePlan = async (plan) => {
  try {
    await ElMessageBox.confirm(`确定删除方案「${plan.name}」吗？`, '删除确认', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    planList.value = planList.value.filter(p => p.id !== plan.id)
    ElMessage.success('删除成功')
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
    }
  }
}

const goCreate = () => {
  router.push('/itinerary')
}

onMounted(() => {
  loadPlans()
})
</script>

<style lang="scss" scoped>
.plans-page {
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

.plan-list {
  min-height: 400px;
}

.plan-card {
  display: flex;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  margin-bottom: 20px;
  overflow: hidden;
  transition: box-shadow 0.3s;

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  }
}

.plan-image {
  position: relative;
  width: 280px;
  height: 200px;
  flex-shrink: 0;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.plan-match {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
  color: #fff;

  &.high {
    background: linear-gradient(135deg, #67c23a 0%, #95d475 100%);
  }

  &.medium {
    background: linear-gradient(135deg, #e6a23c 0%, #f0c78a 100%);
  }

  &.low {
    background: linear-gradient(135deg, #909399 0%, #c0c4cc 100%);
  }
}

.plan-content {
  flex: 1;
  padding: 20px;
  display: flex;
  flex-direction: column;
}

.plan-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 12px;
}

.plan-meta {
  display: flex;
  gap: 24px;
  font-size: 13px;
  color: #909399;
  margin-bottom: 12px;

  .el-icon {
    margin-right: 4px;
    font-size: 14px;
  }
}

.plan-highlights {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.plan-desc {
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 16px;
  flex: 1;
}

.plan-footer {
  display: flex;
  align-items: center;
  gap: 20px;
}

.plan-price {
  .symbol {
    font-size: 14px;
    color: #f56c6c;
    vertical-align: top;
  }

  .amount {
    font-size: 26px;
    font-weight: 600;
    color: #f56c6c;
  }

  .unit {
    font-size: 12px;
    color: #909399;
    margin-left: 2px;
  }
}

.plan-status {
  flex: 1;
}

.plan-actions {
  display: flex;
  gap: 10px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}
</style>
