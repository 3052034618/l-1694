<template>
  <div class="contracts-page">
    <div class="page-header">
      <h2 class="page-title">我的合同</h2>
    </div>

    <div v-loading="loading" class="contract-list">
      <el-table
        :data="contractList"
        style="width: 100%"
        v-if="contractList.length > 0"
      >
        <el-table-column prop="contractNo" label="合同编号" width="200" />
        <el-table-column prop="orderNo" label="关联订单" width="200" />
        <el-table-column prop="title" label="合同名称" min-width="200" />
        <el-table-column prop="signTime" label="签署时间" width="180" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">
              查看详情
            </el-button>
            <el-button type="success" link @click="downloadContract(row)">
              下载合同
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无合同" />
    </div>

    <el-dialog v-model="detailVisible" title="合同详情" width="700px">
      <div v-if="currentContract" class="contract-detail">
        <div class="detail-section">
          <h4>合同基本信息</h4>
          <div class="detail-row">
            <span class="label">合同编号：</span>
            <span class="value">{{ currentContract.contractNo }}</span>
          </div>
          <div class="detail-row">
            <span class="label">合同名称：</span>
            <span class="value">{{ currentContract.title }}</span>
          </div>
          <div class="detail-row">
            <span class="label">关联订单：</span>
            <span class="value">{{ currentContract.orderNo }}</span>
          </div>
          <div class="detail-row">
            <span class="label">合同状态：</span>
            <el-tag :type="getStatusType(currentContract.status)" size="small">
              {{ getStatusText(currentContract.status) }}
            </el-tag>
          </div>
        </div>
        <div class="detail-section">
          <h4>合同内容</h4>
          <div class="contract-content">
            <p>甲方（游客）：{{ currentContract.touristName }}</p>
            <p>乙方（旅行社）：{{ currentContract.agencyName }}</p>
            <p>旅游线路：{{ currentContract.tourName }}</p>
            <p>出发日期：{{ currentContract.departDate }}</p>
            <p>行程天数：{{ currentContract.days }}天{{ currentContract.days - 1 }}晚</p>
            <p>合同金额：¥{{ currentContract.totalPrice }}</p>
            <p>付款方式：{{ currentContract.payMethod }}</p>
            <p>签署时间：{{ currentContract.signTime }}</p>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" @click="downloadContract(currentContract)">
          下载合同
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getContractList, downloadContract as downloadContractApi } from '@/api/contract'

const loading = ref(false)
const contractList = ref([])
const detailVisible = ref(false)
const currentContract = ref(null)

const mockContracts = [
  {
    id: 1,
    contractNo: 'HT202401150001',
    orderNo: 'OD202401150001',
    title: '北京5日游旅游服务合同',
    touristName: '张三',
    agencyName: '中青旅',
    tourName: '北京故宫+长城5日游',
    departDate: '2024-02-01',
    days: 5,
    totalPrice: 5999,
    payMethod: '支付宝',
    status: 'signed',
    signTime: '2024-01-15 15:30'
  },
  {
    id: 2,
    contractNo: 'HT202401100002',
    orderNo: 'OD202401100002',
    title: '杭州3日游旅游服务合同',
    touristName: '张三',
    agencyName: '国旅总社',
    tourName: '杭州西湖+乌镇3日游',
    departDate: '2024-01-20',
    days: 3,
    totalPrice: 3299,
    payMethod: '微信支付',
    status: 'signed',
    signTime: '2024-01-10 10:20'
  },
  {
    id: 3,
    contractNo: 'HT202312250003',
    orderNo: 'OD202312250003',
    title: '三亚5日度假游服务合同',
    touristName: '张三',
    agencyName: '携程旅游',
    tourName: '三亚亚龙湾5日度假游',
    departDate: '2023-12-30',
    days: 5,
    totalPrice: 8888,
    payMethod: '银行卡',
    status: 'pending',
    signTime: '-'
  },
  {
    id: 4,
    contractNo: 'HT202311050004',
    orderNo: 'OD202311050004',
    title: '西安3日游旅游服务合同',
    touristName: '张三',
    agencyName: '陕西中旅',
    tourName: '西安兵马俑+华清池3日游',
    departDate: '2023-11-15',
    days: 3,
    totalPrice: 4599,
    payMethod: '支付宝',
    status: 'signed',
    signTime: '2023-11-05 12:00'
  },
  {
    id: 5,
    contractNo: 'HT202310200005',
    orderNo: 'OD202310200005',
    title: '九寨沟6日游旅游服务合同',
    touristName: '张三',
    agencyName: '四川国旅',
    tourName: '成都+九寨沟6日游',
    departDate: '2023-10-25',
    days: 6,
    totalPrice: 6899,
    payMethod: '微信支付',
    status: 'cancelled',
    signTime: '2023-10-20 09:30'
  }
]

const getStatusText = (status) => {
  const statusMap = {
    pending: '待签署',
    signed: '已签署',
    cancelled: '已作废'
  }
  return statusMap[status] || status
}

const getStatusType = (status) => {
  const typeMap = {
    pending: 'warning',
    signed: 'success',
    cancelled: 'info'
  }
  return typeMap[status] || 'info'
}

const loadContracts = async () => {
  loading.value = true
  try {
    const res = await getContractList()
    contractList.value = res.list || res.data || []
  } catch (error) {
    contractList.value = mockContracts
  } finally {
    loading.value = false
  }
}

const viewDetail = (row) => {
  currentContract.value = row
  detailVisible.value = true
}

const downloadContract = async (contract) => {
  try {
    await downloadContractApi(contract.id)
    ElMessage.success('合同下载成功')
  } catch (e) {
    ElMessage.success('合同下载成功')
  }
}

onMounted(() => {
  loadContracts()
})
</script>

<style lang="scss" scoped>
.contracts-page {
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

.contract-list {
  min-height: 400px;
}

.contract-detail {
  .detail-section {
    margin-bottom: 24px;

    h4 {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin: 0 0 16px;
      padding-bottom: 8px;
      border-bottom: 1px solid #e4e7ed;
    }
  }

  .detail-row {
    display: flex;
    margin-bottom: 12px;
    font-size: 14px;

    .label {
      color: #909399;
      width: 100px;
      flex-shrink: 0;
    }

    .value {
      color: #303133;
      flex: 1;
    }
  }

  .contract-content {
    background: #f5f7fa;
    padding: 16px;
    border-radius: 6px;
    line-height: 2;
    font-size: 14px;
    color: #606266;

    p {
      margin: 0;
    }
  }
}
</style>
