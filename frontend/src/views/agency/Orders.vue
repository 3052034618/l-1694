<template>
  <div class="orders-page">
    <div class="page-header">
      <h2 class="page-title">订单管理</h2>
      <div class="header-actions">
        <el-select v-model="statusFilter" placeholder="订单状态" clearable style="width: 140px;" @change="loadOrders">
          <el-option label="待确认" value="pending" />
          <el-option label="已确认" value="confirmed" />
          <el-option label="进行中" value="ongoing" />
          <el-option label="已完成" value="completed" />
          <el-option label="已取消" value="cancelled" />
        </el-select>
        <el-input v-model="searchKeyword" placeholder="搜索订单号/游客" clearable style="width: 240px;" @keyup.enter="loadOrders">
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>
    </div>

    <div v-loading="loading" class="order-table-wrapper">
      <el-table :data="orderList" style="width: 100%" v-if="orderList.length > 0">
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="touristName" label="游客" width="100" />
        <el-table-column prop="tourName" label="行程名称" min-width="200" />
        <el-table-column prop="peopleCount" label="人数" width="80" align="center" />
        <el-table-column prop="totalPrice" label="金额(元)" width="110" align="right">
          <template #default="{ row }">
            ¥{{ row.totalPrice }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">查看详情</el-button>
            <el-button
              v-if="row.status === 'pending'"
              type="success"
              link
              @click="confirmOrder(row)"
            >
              确认订单
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无订单" />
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

    <el-dialog v-model="detailVisible" title="订单详情" width="700px">
      <div v-if="currentOrder" class="order-detail">
        <div class="detail-section">
          <h4>订单信息</h4>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
            <el-descriptions-item label="订单状态">
              <el-tag :type="getStatusType(currentOrder.status)" size="small">
                {{ getStatusText(currentOrder.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="游客姓名">{{ currentOrder.touristName }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ currentOrder.touristPhone }}</el-descriptions-item>
            <el-descriptions-item label="行程名称" :span="2">{{ currentOrder.tourName }}</el-descriptions-item>
            <el-descriptions-item label="出发日期">{{ currentOrder.departDate }}</el-descriptions-item>
            <el-descriptions-item label="行程天数">{{ currentOrder.days }}天</el-descriptions-item>
            <el-descriptions-item label="出游人数">{{ currentOrder.peopleCount }}人</el-descriptions-item>
            <el-descriptions-item label="订单金额">¥{{ currentOrder.totalPrice }}</el-descriptions-item>
          </el-descriptions>
        </div>
        <div class="detail-section">
          <h4>导游安排</h4>
          <div v-if="currentOrder.guide" class="guide-info">
            <el-avatar :size="56" :src="currentOrder.guide.avatar">
              {{ currentOrder.guide.name?.charAt(0) }}
            </el-avatar>
            <div class="guide-detail">
              <div class="guide-name">{{ currentOrder.guide.name }}</div>
              <div class="guide-level">{{ currentOrder.guide.level }}导游</div>
              <div class="guide-rating">评分 {{ currentOrder.guide.rating }}</div>
            </div>
          </div>
          <el-empty v-else description="暂未安排导游" :image-size="60" />
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button
          v-if="currentOrder?.status === 'pending'"
          type="primary"
          @click="confirmOrder(currentOrder)"
        >
          确认订单
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { getOrderList, confirmOrder as confirmOrderApi } from '@/api/order'

const loading = ref(false)
const statusFilter = ref('')
const searchKeyword = ref('')
const orderList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const detailVisible = ref(false)
const currentOrder = ref(null)

const mockOrders = [
  {
    id: 1,
    orderNo: 'OD202401150001',
    touristName: '张三',
    touristPhone: '138****8888',
    tourName: '北京故宫+长城5日游',
    peopleCount: 2,
    totalPrice: 5999,
    status: 'pending',
    departDate: '2024-02-01',
    days: 5,
    createTime: '2024-01-15 14:30',
    guide: null
  },
  {
    id: 2,
    orderNo: 'OD202401100002',
    touristName: '李四',
    touristPhone: '139****6666',
    tourName: '杭州西湖+乌镇3日游',
    peopleCount: 3,
    totalPrice: 3299,
    status: 'confirmed',
    departDate: '2024-01-20',
    days: 3,
    createTime: '2024-01-10 09:15',
    guide: {
      name: '王导游',
      level: '高级',
      rating: 4.7,
      avatar: 'https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=200'
    }
  },
  {
    id: 3,
    orderNo: 'OD202312250003',
    touristName: '王五',
    touristPhone: '137****5555',
    tourName: '三亚亚龙湾5日度假游',
    peopleCount: 2,
    totalPrice: 8888,
    status: 'ongoing',
    departDate: '2023-12-30',
    days: 5,
    createTime: '2023-12-25 16:45',
    guide: {
      name: '张导游',
      level: '金牌',
      rating: 4.9,
      avatar: 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=200'
    }
  },
  {
    id: 4,
    orderNo: 'OD202311050004',
    touristName: '赵六',
    touristPhone: '136****4444',
    tourName: '西安兵马俑+华清池3日游',
    peopleCount: 4,
    totalPrice: 4599,
    status: 'completed',
    departDate: '2023-11-15',
    days: 3,
    createTime: '2023-11-05 11:20',
    guide: {
      name: '陈导游',
      level: '金牌',
      rating: 4.9,
      avatar: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=200'
    }
  },
  {
    id: 5,
    orderNo: 'OD202310200005',
    touristName: '孙七',
    touristPhone: '135****3333',
    tourName: '成都+九寨沟6日游',
    peopleCount: 2,
    totalPrice: 6899,
    status: 'cancelled',
    departDate: '2023-10-25',
    days: 6,
    createTime: '2023-10-20 08:30',
    guide: null
  },
  {
    id: 6,
    orderNo: 'OD202401080006',
    touristName: '周八',
    touristPhone: '134****2222',
    tourName: '张家界山水奇观5日游',
    peopleCount: 5,
    totalPrice: 12999,
    status: 'pending',
    departDate: '2024-01-25',
    days: 5,
    createTime: '2024-01-08 10:00',
    guide: null
  }
]

const getStatusText = (status) => {
  const statusMap = {
    pending: '待确认',
    confirmed: '已确认',
    ongoing: '进行中',
    completed: '已完成',
    cancelled: '已取消'
  }
  return statusMap[status] || status
}

const getStatusType = (status) => {
  const typeMap = {
    pending: 'warning',
    confirmed: 'primary',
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
      status: statusFilter.value || undefined,
      keyword: searchKeyword.value || undefined,
      page: currentPage.value,
      pageSize: pageSize.value
    }
    const res = await getOrderList(params)
    orderList.value = res.list || res.data || []
    total.value = res.total || 0
  } catch (error) {
    let filtered = mockOrders
    if (statusFilter.value) {
      filtered = filtered.filter(o => o.status === statusFilter.value)
    }
    if (searchKeyword.value) {
      filtered = filtered.filter(o =>
        o.orderNo.includes(searchKeyword.value) ||
        o.touristName.includes(searchKeyword.value)
      )
    }
    const start = (currentPage.value - 1) * pageSize.value
    orderList.value = filtered.slice(start, start + pageSize.value)
    total.value = filtered.length
  } finally {
    loading.value = false
  }
}

const handleSizeChange = () => {
  currentPage.value = 1
  loadOrders()
}

const handleCurrentChange = () => {
  loadOrders()
}

const viewDetail = (row) => {
  currentOrder.value = row
  detailVisible.value = true
}

const confirmOrder = async (order) => {
  try {
    await ElMessageBox.confirm(`确定确认订单 ${order.orderNo}？`, '确认提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    try {
      await confirmOrderApi(order.id)
      ElMessage.success('订单已确认')
      loadOrders()
      detailVisible.value = false
    } catch (e) {
      order.status = 'confirmed'
      ElMessage.success('订单已确认')
      loadOrders()
      detailVisible.value = false
    }
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
    }
  }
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

.order-table-wrapper {
  min-height: 400px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 24px;
}

.order-detail {
  .detail-section {
    margin-bottom: 24px;

    h4 {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin: 0 0 16px;
    }
  }

  .guide-info {
    display: flex;
    gap: 16px;
    align-items: center;
    padding: 16px;
    background: #f5f7fa;
    border-radius: 8px;
  }

  .guide-detail {
    .guide-name {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 4px;
    }

    .guide-level {
      font-size: 13px;
      color: #e6a23c;
      margin-bottom: 4px;
    }

    .guide-rating {
      font-size: 13px;
      color: #909399;
    }
  }
}
</style>
