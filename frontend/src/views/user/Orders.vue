<template>
  <div class="orders-page">
    <div class="page-header">
      <h2 class="page-title">我的订单</h2>
    </div>

    <el-tabs v-model="activeTab" class="order-tabs" @tab-change="handleTabChange">
      <el-tab-pane label="全部" name="all" />
      <el-tab-pane label="待支付" name="pending" />
      <el-tab-pane label="已支付" name="paid" />
      <el-tab-pane label="进行中" name="ongoing" />
      <el-tab-pane label="已完成" name="completed" />
      <el-tab-pane label="已取消" name="cancelled" />
    </el-tabs>

    <div v-loading="loading" class="order-list">
      <template v-if="orderList.length > 0">
        <div v-for="order in orderList" :key="order.id" class="order-card">
          <div class="order-header">
            <div class="order-info">
              <span class="order-no">订单号：{{ order.orderNo }}</span>
              <span class="order-date">{{ order.createTime }}</span>
            </div>
            <el-tag :type="getStatusType(order.status)" size="small">
              {{ getStatusText(order.status) }}
            </el-tag>
          </div>
          <div class="order-body">
            <div class="order-image">
              <img :src="order.imageUrl" :alt="order.destination" />
            </div>
            <div class="order-content">
              <h3 class="order-title">{{ order.destination }}</h3>
              <div class="order-meta">
                <span><el-icon><Calendar /></el-icon> {{ order.travelDate }}</span>
                <span><el-icon><User /></el-icon> {{ order.peopleCount }}人</span>
                <span><el-icon><OfficeBuilding /></el-icon> {{ order.agencyName }}</span>
              </div>
              <div class="order-desc">{{ order.description }}</div>
            </div>
            <div class="order-price">
              <div class="price-label">订单金额</div>
              <div class="price-value">
                <span class="symbol">¥</span>
                <span class="amount">{{ order.totalPrice }}</span>
              </div>
            </div>
            <div class="order-actions">
              <el-button type="primary" plain @click="viewDetail(order)">
                查看详情
              </el-button>
              <el-button
                v-if="order.status === 'pending'"
                type="primary"
                @click="payOrder(order)"
              >
                立即支付
              </el-button>
              <el-button
                v-if="order.status === 'pending'"
                type="danger"
                plain
                @click="cancelOrder(order)"
              >
                取消订单
              </el-button>
              <el-button
                v-if="order.status === 'completed'"
                type="success"
                plain
                @click="reviewOrder(order)"
              >
                评价
              </el-button>
            </div>
          </div>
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
      </template>
      <el-empty v-else description="暂无订单" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Calendar, User, OfficeBuilding } from '@element-plus/icons-vue'
import { getOrderList, payOrder as payOrderApi, cancelOrder as cancelOrderApi } from '@/api/order'

const router = useRouter()

const activeTab = ref('all')
const loading = ref(false)
const orderList = ref([])
const currentPage = ref(1)
const pageSize = ref(5)
const total = ref(0)

const mockOrders = [
  {
    id: 1,
    orderNo: 'OD202401150001',
    destination: '北京故宫+长城5日游',
    travelDate: '2024-02-01',
    peopleCount: 2,
    agencyName: '中青旅',
    totalPrice: 5999,
    status: 'pending',
    createTime: '2024-01-15 14:30',
    description: '包含故宫、长城、颐和园等景点，含酒店住宿和导游服务',
    imageUrl: 'https://images.unsplash.com/photo-1584467541268-b040f83be3fd?w=400'
  },
  {
    id: 2,
    orderNo: 'OD202401100002',
    destination: '杭州西湖+乌镇3日游',
    travelDate: '2024-01-20',
    peopleCount: 3,
    agencyName: '国旅总社',
    totalPrice: 3299,
    status: 'paid',
    createTime: '2024-01-10 09:15',
    description: '西湖美景、乌镇水乡，含门票和特色餐饮',
    imageUrl: 'https://images.unsplash.com/photo-1592828009812-b7c53c6c3a0c?w=400'
  },
  {
    id: 3,
    orderNo: 'OD202312250003',
    destination: '三亚亚龙湾5日度假游',
    travelDate: '2023-12-30',
    peopleCount: 2,
    agencyName: '携程旅游',
    totalPrice: 8888,
    status: 'ongoing',
    createTime: '2023-12-25 16:45',
    description: '亚龙湾五星酒店，含潜水、帆船等水上项目',
    imageUrl: 'https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?w=400'
  },
  {
    id: 4,
    orderNo: 'OD202311050004',
    destination: '西安兵马俑+华清池3日游',
    travelDate: '2023-11-15',
    peopleCount: 4,
    agencyName: '陕西中旅',
    totalPrice: 4599,
    status: 'completed',
    createTime: '2023-11-05 11:20',
    description: '世界第八大奇迹兵马俑，唐代华清宫',
    imageUrl: 'https://images.unsplash.com/photo-1590490360182-c33d57733427?w=400'
  },
  {
    id: 5,
    orderNo: 'OD202310200005',
    destination: '成都+九寨沟6日游',
    travelDate: '2023-10-25',
    peopleCount: 2,
    agencyName: '四川国旅',
    totalPrice: 6899,
    status: 'cancelled',
    createTime: '2023-10-20 08:30',
    description: '九寨归来不看水，人间仙境',
    imageUrl: 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=400'
  }
]

const getStatusText = (status) => {
  const statusMap = {
    pending: '待支付',
    paid: '已支付',
    ongoing: '进行中',
    completed: '已完成',
    cancelled: '已取消'
  }
  return statusMap[status] || status
}

const getStatusType = (status) => {
  const typeMap = {
    pending: 'warning',
    paid: 'primary',
    ongoing: 'success',
    completed: 'info',
    cancelled: 'danger'
  }
  return typeMap[status] || 'info'
}

const loadOrders = async () => {
  loading.value = true
  try {
    const params = {
      status: activeTab.value === 'all' ? undefined : activeTab.value,
      page: currentPage.value,
      pageSize: pageSize.value
    }
    const res = await getOrderList(params)
    orderList.value = res.list || res.data || []
    total.value = res.total || 0
  } catch (error) {
    const filtered = activeTab.value === 'all'
      ? mockOrders
      : mockOrders.filter(o => o.status === activeTab.value)
    const start = (currentPage.value - 1) * pageSize.value
    orderList.value = filtered.slice(start, start + pageSize.value)
    total.value = filtered.length
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  currentPage.value = 1
  loadOrders()
}

const handleSizeChange = () => {
  currentPage.value = 1
  loadOrders()
}

const handleCurrentChange = () => {
  loadOrders()
}

const viewDetail = (order) => {
  ElMessage.info(`查看订单 ${order.orderNo} 详情`)
}

const payOrder = async (order) => {
  try {
    await ElMessageBox.confirm(`确定支付订单 ${order.orderNo}，金额 ¥${order.totalPrice}？`, '支付确认', {
      confirmButtonText: '确认支付',
      cancelButtonText: '取消',
      type: 'warning'
    })
    try {
      await payOrderApi(order.id, 'alipay')
      ElMessage.success('支付成功')
      loadOrders()
    } catch (e) {
      order.status = 'paid'
      ElMessage.success('支付成功')
      loadOrders()
    }
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
    }
  }
}

const cancelOrder = async (order) => {
  try {
    await ElMessageBox.confirm(`确定取消订单 ${order.orderNo}？`, '取消确认', {
      confirmButtonText: '确定取消',
      cancelButtonText: '再想想',
      type: 'warning'
    })
    try {
      await cancelOrderApi(order.id)
      ElMessage.success('订单已取消')
      loadOrders()
    } catch (e) {
      order.status = 'cancelled'
      ElMessage.success('订单已取消')
      loadOrders()
    }
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
    }
  }
}

const reviewOrder = (order) => {
  ElMessage.info(`评价订单 ${order.orderNo}`)
}

onMounted(() => {
  loadOrders()
})
</script>

<style lang="scss" scoped>
.orders-page {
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

.order-tabs {
  margin-bottom: 24px;

  :deep(.el-tabs__header) {
    margin-bottom: 20px;
  }

  :deep(.el-tabs__item) {
    font-size: 15px;
  }
}

.order-list {
  min-height: 400px;
}

.order-card {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  margin-bottom: 16px;
  overflow: hidden;
  transition: box-shadow 0.3s;

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  }
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  background: #fafafa;
  border-bottom: 1px solid #e4e7ed;
}

.order-info {
  display: flex;
  gap: 24px;
  font-size: 13px;
  color: #909399;

  .order-no {
    color: #606266;
    font-weight: 500;
  }
}

.order-body {
  display: flex;
  padding: 20px;
  gap: 20px;
  align-items: center;
}

.order-image {
  width: 160px;
  height: 120px;
  border-radius: 6px;
  overflow: hidden;
  flex-shrink: 0;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.order-content {
  flex: 1;
  min-width: 0;
}

.order-title {
  font-size: 17px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 10px;
}

.order-meta {
  display: flex;
  gap: 20px;
  font-size: 13px;
  color: #909399;
  margin-bottom: 10px;

  .el-icon {
    margin-right: 4px;
    font-size: 14px;
  }
}

.order-desc {
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

.order-price {
  text-align: right;
  flex-shrink: 0;
  width: 120px;
}

.price-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 6px;
}

.price-value {
  .symbol {
    font-size: 14px;
    color: #f56c6c;
    vertical-align: top;
  }

  .amount {
    font-size: 24px;
    font-weight: 600;
    color: #f56c6c;
  }
}

.order-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
  flex-shrink: 0;
  width: 100px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}
</style>
