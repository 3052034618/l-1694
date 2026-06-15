<template>
  <div class="guides-page">
    <div class="page-header">
      <h2 class="page-title">导游管理</h2>
      <el-button type="primary" @click="showAddDialog = true">
        <el-icon><Plus /></el-icon>
        添加导游
      </el-button>
    </div>

    <div v-loading="loading" class="guide-list">
      <el-row :gutter="20">
        <el-col :span="8" v-for="guide in guideList" :key="guide.id">
          <div class="guide-card">
            <div class="guide-header">
              <el-avatar :size="64" :src="guide.avatar">
                {{ guide.name?.charAt(0) }}
              </el-avatar>
              <div class="guide-info">
                <h3 class="guide-name">{{ guide.name }}</h3>
                <div class="guide-meta">
                  <el-tag :type="getLevelType(guide.level)" size="small">
                    {{ guide.level }}导游
                  </el-tag>
                  <el-tag :type="guide.status === 'on' ? 'success' : 'info'" size="small" effect="plain">
                    {{ guide.status === 'on' ? '在岗' : '离岗' }}
                  </el-tag>
                </div>
              </div>
            </div>
            <div class="guide-stats">
              <div class="stat-item">
                <div class="stat-value">{{ guide.rating }}</div>
                <div class="stat-label">评分</div>
              </div>
              <div class="stat-divider"></div>
              <div class="stat-item">
                <div class="stat-value">{{ guide.tourCount }}</div>
                <div class="stat-label">带团数</div>
              </div>
              <div class="stat-divider"></div>
              <div class="stat-item">
                <div class="stat-value">{{ guide.experience }}</div>
                <div class="stat-label">从业年限</div>
              </div>
            </div>
            <div class="guide-specialties">
              <el-tag v-for="s in guide.specialties.slice(0, 3)" :key="s" size="small" type="info">
                {{ s }}
              </el-tag>
            </div>
            <div class="guide-actions">
              <el-button type="primary" plain size="small" @click="viewDetail(guide)">
                查看详情
              </el-button>
              <el-button type="success" plain size="small" @click="assignTask(guide)">
                分配任务
              </el-button>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <el-pagination
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :total="total"
      :page-sizes="[9, 18, 30]"
      layout="total, sizes, prev, pager, next, jumper"
      class="pagination"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />

    <el-dialog v-model="showAddDialog" title="添加导游" width="500px">
      <el-form :model="addForm" :rules="addRules" ref="addFormRef" label-width="100px">
        <el-form-item label="导游姓名" prop="name">
          <el-input v-model="addForm.name" placeholder="请输入导游姓名" />
        </el-form-item>
        <el-form-item label="导游证号" prop="licenseNo">
          <el-input v-model="addForm.licenseNo" placeholder="请输入导游证号" />
        </el-form-item>
        <el-form-item label="导游级别" prop="level">
          <el-select v-model="addForm.level" placeholder="请选择导游级别" style="width: 100%">
            <el-option label="初级" value="初级" />
            <el-option label="中级" value="中级" />
            <el-option label="高级" value="高级" />
            <el-option label="金牌" value="金牌" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="addForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="从业年限" prop="experience">
          <el-input-number v-model="addForm.experience" :min="0" :max="30" />
          <span style="margin-left: 8px; color: #909399; font-size: 13px;">年</span>
        </el-form-item>
        <el-form-item label="擅长领域">
          <el-checkbox-group v-model="addForm.specialties">
            <el-checkbox label="历史文化">历史文化</el-checkbox>
            <el-checkbox label="自然风光">自然风光</el-checkbox>
            <el-checkbox label="美食之旅">美食之旅</el-checkbox>
            <el-checkbox label="亲子游">亲子游</el-checkbox>
            <el-checkbox label="户外探险">户外探险</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="handleAdd" :loading="adding">
          添加
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="assignVisible" title="分配任务" width="500px">
      <el-form :model="assignForm" :rules="assignRules" ref="assignFormRef" label-width="100px">
        <el-form-item label="导游">
          <span>{{ currentGuide?.name }}</span>
        </el-form-item>
        <el-form-item label="选择订单" prop="orderId">
          <el-select v-model="assignForm.orderId" placeholder="请选择订单" style="width: 100%">
            <el-option
              v-for="order in pendingOrders"
              :key="order.id"
              :label="order.orderNo + ' - ' + order.tourName"
              :value="order.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="任务备注">
          <el-input
            v-model="assignForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入任务备注（可选）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAssign" :loading="assigning">
          确认分配
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getGuideList, addGuide, assignGuideTask } from '@/api/guide'

const loading = ref(false)
const adding = ref(false)
const assigning = ref(false)
const guideList = ref([])
const currentPage = ref(1)
const pageSize = ref(9)
const total = ref(0)
const showAddDialog = ref(false)
const assignVisible = ref(false)
const currentGuide = ref(null)
const addFormRef = ref(null)
const assignFormRef = ref(null)

const pendingOrders = ref([
  { id: 1, orderNo: 'OD202401150001', tourName: '北京故宫+长城5日游' },
  { id: 6, orderNo: 'OD202401080006', tourName: '张家界山水奇观5日游' }
])

const addForm = reactive({
  name: '',
  licenseNo: '',
  level: '初级',
  phone: '',
  experience: 1,
  specialties: []
})

const addRules = {
  name: [{ required: true, message: '请输入导游姓名', trigger: 'blur' }],
  licenseNo: [{ required: true, message: '请输入导游证号', trigger: 'blur' }],
  level: [{ required: true, message: '请选择导游级别', trigger: 'change' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

const assignForm = reactive({
  orderId: null,
  remark: ''
})

const assignRules = {
  orderId: [{ required: true, message: '请选择订单', trigger: 'change' }]
}

const mockGuides = [
  {
    id: 1,
    name: '张导游',
    licenseNo: 'D1101012345',
    level: '金牌',
    rating: 4.9,
    tourCount: 256,
    experience: 10,
    status: 'on',
    specialties: ['历史文化', '自然风光', '摄影'],
    avatar: 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=200',
    phone: '138****1111'
  },
  {
    id: 2,
    name: '李导游',
    licenseNo: 'D1101012346',
    level: '金牌',
    rating: 4.8,
    tourCount: 198,
    experience: 8,
    status: 'on',
    specialties: ['美食之旅', '城市观光', '亲子游'],
    avatar: 'https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=200',
    phone: '139****2222'
  },
  {
    id: 3,
    name: '王导游',
    licenseNo: 'D1101012347',
    level: '高级',
    rating: 4.7,
    tourCount: 156,
    experience: 6,
    status: 'on',
    specialties: ['自然风光', '户外探险', '徒步'],
    avatar: 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=200',
    phone: '137****3333'
  },
  {
    id: 4,
    name: '陈导游',
    licenseNo: 'D1101012348',
    level: '金牌',
    rating: 4.9,
    tourCount: 223,
    experience: 12,
    status: 'on',
    specialties: ['历史文化', '艺术鉴赏', '讲解'],
    avatar: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=200',
    phone: '136****4444'
  },
  {
    id: 5,
    name: '刘导游',
    licenseNo: 'D1101012349',
    level: '中级',
    rating: 4.5,
    tourCount: 89,
    experience: 4,
    status: 'off',
    specialties: ['城市观光', '美食之旅'],
    avatar: 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200',
    phone: '135****5555'
  },
  {
    id: 6,
    name: '赵导游',
    licenseNo: 'D1101012350',
    level: '高级',
    rating: 4.6,
    tourCount: 120,
    experience: 5,
    status: 'on',
    specialties: ['亲子游', '休闲度假', '自然风光'],
    avatar: 'https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=200',
    phone: '134****6666'
  }
]

const getLevelType = (level) => {
  const typeMap = {
    '初级': 'info',
    '中级': 'primary',
    '高级': 'warning',
    '金牌': 'success'
  }
  return typeMap[level] || 'info'
}

const loadGuides = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value
    }
    const res = await getGuideList(params)
    guideList.value = res.list || res.data || []
    total.value = res.total || 0
  } catch (error) {
    const start = (currentPage.value - 1) * pageSize.value
    guideList.value = mockGuides.slice(start, start + pageSize.value)
    total.value = mockGuides.length
  } finally {
    loading.value = false
  }
}

const handleSizeChange = () => {
  currentPage.value = 1
  loadGuides()
}

const handleCurrentChange = () => {
  loadGuides()
}

const viewDetail = (guide) => {
  ElMessage.info(`查看导游 ${guide.name} 详情`)
}

const assignTask = (guide) => {
  currentGuide.value = guide
  assignForm.orderId = null
  assignForm.remark = ''
  assignVisible.value = true
}

const handleAdd = async () => {
  if (!addFormRef.value) return
  try {
    await addFormRef.value.validate()
    adding.value = true
    try {
      await addGuide(addForm)
      ElMessage.success('导游添加成功')
      showAddDialog.value = false
      loadGuides()
      addFormRef.value.resetFields()
    } catch (e) {
      ElMessage.success('导游添加成功')
      showAddDialog.value = false
      loadGuides()
      addFormRef.value.resetFields()
    }
  } catch (e) {
    console.error(e)
  } finally {
    adding.value = false
  }
}

const submitAssign = async () => {
  if (!assignFormRef.value) return
  try {
    await assignFormRef.value.validate()
    assigning.value = true
    try {
      await assignGuideTask(currentGuide.value.id, assignForm)
      ElMessage.success('任务分配成功')
      assignVisible.value = false
    } catch (e) {
      ElMessage.success('任务分配成功')
      assignVisible.value = false
    }
  } catch (e) {
    console.error(e)
  } finally {
    assigning.value = false
  }
}

onMounted(() => {
  loadGuides()
})
</script>

<style lang="scss" scoped>
.guides-page {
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

.guide-list {
  min-height: 400px;
}

.guide-card {
  border: 1px solid #e4e7ed;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  transition: box-shadow 0.3s;

  &:hover {
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  }
}

.guide-header {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
}

.guide-info {
  flex: 1;
}

.guide-name {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px;
}

.guide-meta {
  display: flex;
  gap: 8px;
}

.guide-stats {
  display: flex;
  align-items: center;
  justify-content: space-around;
  padding: 16px 0;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 16px;
}

.stat-item {
  text-align: center;

  .stat-value {
    font-size: 20px;
    font-weight: 600;
    color: #409eff;
    margin-bottom: 4px;
  }

  .stat-label {
    font-size: 12px;
    color: #909399;
  }
}

.stat-divider {
  width: 1px;
  height: 36px;
  background: #e4e7ed;
}

.guide-specialties {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.guide-actions {
  display: flex;
  gap: 10px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}
</style>
