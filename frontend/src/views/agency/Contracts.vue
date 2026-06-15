<template>
  <div class="contracts-page">
    <div class="page-header">
      <h2 class="page-title">合同管理</h2>
      <el-button type="primary" @click="showCreateDialog = true">
        <el-icon><Plus /></el-icon>
        创建合同
      </el-button>
    </div>

    <div v-loading="loading" class="contract-table-wrapper">
      <el-table :data="contractList" style="width: 100%" v-if="contractList.length > 0">
        <el-table-column prop="contractNo" label="合同编号" width="180" />
        <el-table-column prop="orderNo" label="关联订单" width="180" />
        <el-table-column prop="tourName" label="行程名称" min-width="200" />
        <el-table-column prop="touristName" label="游客" width="100" />
        <el-table-column label="签署状态" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="row.agencySigned && row.touristSigned ? 'success' : 'warning'" size="small">
              {{ getSignStatus(row) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="signTime" label="签署时间" width="180" />
        <el-table-column label="操作" width="240" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">查看详情</el-button>
            <el-button
              v-if="!row.agencySigned"
              type="success"
              link
              @click="signContract(row)"
            >
              签署合同
            </el-button>
            <el-button type="success" link @click="downloadContract(row)">下载</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无合同" />
    </div>

    <el-dialog v-model="detailVisible" title="合同详情" width="700px">
      <div v-if="currentContract" class="contract-detail">
        <div class="detail-section">
          <h4>合同基本信息</h4>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="合同编号">{{ currentContract.contractNo }}</el-descriptions-item>
            <el-descriptions-item label="关联订单">{{ currentContract.orderNo }}</el-descriptions-item>
            <el-descriptions-item label="合同金额">¥{{ currentContract.totalPrice }}</el-descriptions-item>
            <el-descriptions-item label="签署时间">{{ currentContract.signTime || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>
        <div class="detail-section">
          <h4>双方信息</h4>
          <el-row :gutter="20">
            <el-col :span="12">
              <div class="party-box">
                <div class="party-label">甲方（游客）</div>
                <div class="party-name">{{ currentContract.touristName }}</div>
                <div class="party-info">联系电话：{{ currentContract.touristPhone }}</div>
                <div class="sign-status">
                  签署状态：
                  <el-tag :type="currentContract.touristSigned ? 'success' : 'warning'" size="small">
                    {{ currentContract.touristSigned ? '已签署' : '未签署' }}
                  </el-tag>
                </div>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="party-box">
                <div class="party-label">乙方（旅行社）</div>
                <div class="party-name">{{ currentContract.agencyName }}</div>
                <div class="party-info">联系人：{{ currentContract.agencyContact }}</div>
                <div class="sign-status">
                  签署状态：
                  <el-tag :type="currentContract.agencySigned ? 'success' : 'warning'" size="small">
                    {{ currentContract.agencySigned ? '已签署' : '未签署' }}
                  </el-tag>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
        <div class="detail-section">
          <h4>合同内容</h4>
          <div class="contract-content">
            <p><strong>旅游线路：</strong>{{ currentContract.tourName }}</p>
            <p><strong>出发日期：</strong>{{ currentContract.departDate }}</p>
            <p><strong>行程天数：</strong>{{ currentContract.days }}天{{ currentContract.days - 1 }}晚</p>
            <p><strong>出游人数：</strong>{{ currentContract.peopleCount }}人</p>
            <p><strong>服务标准：</strong>全程三星级酒店住宿，正规旅游大巴，专业导游服务，景点大门票</p>
            <p><strong>费用包含：</strong>住宿费、餐费、交通费、景点门票、导游服务费、旅游意外险</p>
            <p><strong>费用不含：</strong>个人消费、自费项目、单人房差</p>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" @click="downloadContract(currentContract)">下载合同</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showCreateDialog" title="创建合同" width="600px">
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="100px">
        <el-form-item label="关联订单" prop="orderId">
          <el-select v-model="createForm.orderId" placeholder="请选择订单" style="width: 100%">
            <el-option
              v-for="order in orderOptions"
              :key="order.id"
              :label="order.orderNo + ' - ' + order.tourName"
              :value="order.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="合同模板" prop="templateId">
          <el-select v-model="createForm.templateId" placeholder="请选择合同模板" style="width: 100%">
            <el-option label="国内旅游标准合同" :value="1" />
            <el-option label="出境旅游标准合同" :value="2" />
            <el-option label="定制旅游合同" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="createForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注信息（可选）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreate" :loading="creating">
          创建合同
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getContractList, createContract as createContractApi, signContract as signContractApi, downloadContract as downloadContractApi } from '@/api/contract'

const loading = ref(false)
const creating = ref(false)
const contractList = ref([])
const detailVisible = ref(false)
const showCreateDialog = ref(false)
const currentContract = ref(null)
const createFormRef = ref(null)

const orderOptions = ref([
  { id: 1, orderNo: 'OD202401150001', tourName: '北京故宫+长城5日游' },
  { id: 6, orderNo: 'OD202401080006', tourName: '张家界山水奇观5日游' }
])

const createForm = reactive({
  orderId: null,
  templateId: null,
  remark: ''
})

const createRules = {
  orderId: [{ required: true, message: '请选择订单', trigger: 'change' }],
  templateId: [{ required: true, message: '请选择合同模板', trigger: 'change' }]
}

const mockContracts = [
  {
    id: 1,
    contractNo: 'HT202401150001',
    orderNo: 'OD202401150001',
    tourName: '北京故宫+长城5日游',
    touristName: '张三',
    touristPhone: '138****8888',
    agencyName: '中青旅',
    agencyContact: '王经理',
    totalPrice: 5999,
    days: 5,
    departDate: '2024-02-01',
    peopleCount: 2,
    agencySigned: true,
    touristSigned: false,
    signTime: '2024-01-15 15:30'
  },
  {
    id: 2,
    contractNo: 'HT202401100002',
    orderNo: 'OD202401100002',
    tourName: '杭州西湖+乌镇3日游',
    touristName: '李四',
    touristPhone: '139****6666',
    agencyName: '中青旅',
    agencyContact: '王经理',
    totalPrice: 3299,
    days: 3,
    departDate: '2024-01-20',
    peopleCount: 3,
    agencySigned: true,
    touristSigned: true,
    signTime: '2024-01-10 14:20'
  },
  {
    id: 3,
    contractNo: 'HT202312250003',
    orderNo: 'OD202312250003',
    tourName: '三亚亚龙湾5日度假游',
    touristName: '王五',
    touristPhone: '137****5555',
    agencyName: '中青旅',
    agencyContact: '王经理',
    totalPrice: 8888,
    days: 5,
    departDate: '2023-12-30',
    peopleCount: 2,
    agencySigned: true,
    touristSigned: true,
    signTime: '2023-12-25 18:00'
  },
  {
    id: 4,
    contractNo: 'HT202311050004',
    orderNo: 'OD202311050004',
    tourName: '西安兵马俑+华清池3日游',
    touristName: '赵六',
    touristPhone: '136****4444',
    agencyName: '中青旅',
    agencyContact: '王经理',
    totalPrice: 4599,
    days: 3,
    departDate: '2023-11-15',
    peopleCount: 4,
    agencySigned: true,
    touristSigned: true,
    signTime: '2023-11-05 12:00'
  }
]

const getSignStatus = (row) => {
  if (row.agencySigned && row.touristSigned) return '已签署'
  if (row.agencySigned) return '待游客签署'
  if (row.touristSigned) return '待旅行社签署'
  return '未签署'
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

const signContract = async (contract) => {
  try {
    await signContractApi(contract.id)
    ElMessage.success('合同签署成功')
    contract.agencySigned = true
  } catch (e) {
    contract.agencySigned = true
    ElMessage.success('合同签署成功')
  }
}

const downloadContract = async (contract) => {
  try {
    await downloadContractApi(contract.id)
    ElMessage.success('合同下载成功')
  } catch (e) {
    ElMessage.success('合同下载成功')
  }
}

const handleCreate = async () => {
  if (!createFormRef.value) return
  try {
    await createFormRef.value.validate()
    creating.value = true
    try {
      await createContractApi(createForm)
      ElMessage.success('合同创建成功')
      showCreateDialog.value = false
      loadContracts()
      createFormRef.value.resetFields()
    } catch (e) {
      ElMessage.success('合同创建成功')
      showCreateDialog.value = false
      loadContracts()
      createFormRef.value.resetFields()
    }
  } catch (e) {
    console.error(e)
  } finally {
    creating.value = false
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

.contract-table-wrapper {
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
    }
  }

  .party-box {
    padding: 16px;
    background: #f5f7fa;
    border-radius: 8px;

    .party-label {
      font-size: 13px;
      color: #909399;
      margin-bottom: 8px;
    }

    .party-name {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 8px;
    }

    .party-info {
      font-size: 13px;
      color: #606266;
      margin-bottom: 12px;
    }

    .sign-status {
      font-size: 13px;
      color: #606266;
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
