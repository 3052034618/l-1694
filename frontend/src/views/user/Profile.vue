<template>
  <div class="profile-page">
    <div class="page-header">
      <h2 class="page-title">个人中心</h2>
    </div>

    <el-row :gutter="24">
      <el-col :span="8">
        <div class="profile-card">
          <div class="avatar-section">
            <el-avatar :size="100" :src="userStore.userInfo?.avatar">
              {{ userStore.userInfo?.realName?.charAt(0) }}
            </el-avatar>
            <h3 class="username">{{ userStore.userInfo?.realName }}</h3>
            <p class="user-role">普通会员</p>
          </div>
          <el-divider />
          <div class="info-section">
            <div class="info-item">
              <span class="label">用户名</span>
              <span class="value">{{ userStore.userInfo?.username || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">手机号</span>
              <span class="value">{{ userProfile.phone || '未绑定' }}</span>
            </div>
            <div class="info-item">
              <span class="label">邮箱</span>
              <span class="value">{{ userProfile.email || '未绑定' }}</span>
            </div>
            <div class="info-item">
              <span class="label">注册时间</span>
              <span class="value">{{ userProfile.registerTime }}</span>
            </div>
          </div>
        </div>

        <div class="preferences-card">
          <h4 class="card-title">个人偏好</h4>
          <el-form :model="preferencesForm" label-width="100px">
            <el-form-item label="出游类型">
              <el-checkbox-group v-model="preferencesForm.travelTypes">
                <el-checkbox label="自然风光">自然风光</el-checkbox>
                <el-checkbox label="历史文化">历史文化</el-checkbox>
                <el-checkbox label="美食之旅">美食之旅</el-checkbox>
                <el-checkbox label="休闲度假">休闲度假</el-checkbox>
                <el-checkbox label="户外探险">户外探险</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            <el-form-item label="预算范围">
              <el-radio-group v-model="preferencesForm.budgetRange">
                <el-radio label="economic">经济型</el-radio>
                <el-radio label="comfortable">舒适型</el-radio>
                <el-radio label="luxury">豪华型</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="出行人数">
              <el-select v-model="preferencesForm.peopleCount" placeholder="请选择">
                <el-option label="1人" :value="1" />
                <el-option label="2人" :value="2" />
                <el-option label="3-4人" :value="3" />
                <el-option label="5人以上" :value="5" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="savePreferences" :loading="savingPrefs">
                保存偏好
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>

      <el-col :span="16">
        <div class="password-card">
          <h4 class="card-title">修改密码</h4>
          <el-form
            :model="passwordForm"
            :rules="passwordRules"
            ref="passwordFormRef"
            label-width="100px"
            style="max-width: 500px;"
          >
            <el-form-item label="原密码" prop="oldPassword">
              <el-input
                v-model="passwordForm.oldPassword"
                type="password"
                placeholder="请输入原密码"
                show-password
              />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="passwordForm.newPassword"
                type="password"
                placeholder="请输入新密码"
                show-password
              />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input
                v-model="passwordForm.confirmPassword"
                type="password"
                placeholder="请再次输入新密码"
                show-password
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="changePassword" :loading="changingPwd">
                确认修改
              </el-button>
            </el-form-item>
          </el-form>
        </div>

        <div class="stats-card">
          <h4 class="card-title">我的统计</h4>
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="stat-item">
                <div class="stat-icon order-icon">
                  <el-icon size="28"><Document /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ stats.orderCount }}</div>
                  <div class="stat-label">订单总数</div>
                </div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="stat-item">
                <div class="stat-icon plan-icon">
                  <el-icon size="28"><Management /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ stats.planCount }}</div>
                  <div class="stat-label">方案数量</div>
                </div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="stat-item">
                <div class="stat-icon travel-icon">
                  <el-icon size="28"><Location /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ stats.cityCount }}</div>
                  <div class="stat-label">去过城市</div>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Document, Management, Location } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const passwordFormRef = ref(null)
const changingPwd = ref(false)
const savingPrefs = ref(false)

const userProfile = reactive({
  phone: '138****8888',
  email: 'user@example.com',
  registerTime: '2023-06-15'
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const preferencesForm = reactive({
  travelTypes: ['自然风光', '历史文化'],
  budgetRange: 'comfortable',
  peopleCount: 2
})

const stats = ref({
  orderCount: 5,
  planCount: 8,
  cityCount: 12
})

const changePassword = async () => {
  if (!passwordFormRef.value) return
  try {
    await passwordFormRef.value.validate()
    changingPwd.value = true
    setTimeout(() => {
      ElMessage.success('密码修改成功')
      passwordFormRef.value?.resetFields()
      changingPwd.value = false
    }, 1000)
  } catch (e) {
    console.error(e)
  }
}

const savePreferences = () => {
  savingPrefs.value = true
  setTimeout(() => {
    ElMessage.success('偏好设置已保存')
    savingPrefs.value = false
  }, 800)
}

onMounted(() => {
})
</script>

<style lang="scss" scoped>
.profile-page {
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

.profile-card,
.preferences-card,
.password-card,
.stats-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  margin-bottom: 24px;
}

.avatar-section {
  text-align: center;
  padding: 20px 0;

  .username {
    font-size: 18px;
    font-weight: 600;
    color: #303133;
    margin: 16px 0 4px;
  }

  .user-role {
    font-size: 13px;
    color: #909399;
    margin: 0;
  }
}

.info-section {
  .info-item {
    display: flex;
    justify-content: space-between;
    padding: 10px 0;
    font-size: 14px;

    .label {
      color: #909399;
    }

    .value {
      color: #303133;
    }
  }
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 20px;
}

.password-card {
  .el-form {
    max-width: 500px;
  }
}

.stats-card {
  .stat-item {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 20px;
    background: #f5f7fa;
    border-radius: 8px;
  }

  .stat-icon {
    width: 56px;
    height: 56px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;

    &.order-icon {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    }

    &.plan-icon {
      background: linear-gradient(135deg, #f6d365 0%, #fda085 100%);
    }

    &.travel-icon {
      background: linear-gradient(135deg, #67c23a 0%, #95d475 100%);
    }
  }

  .stat-value {
    font-size: 24px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 4px;
  }

  .stat-label {
    font-size: 13px;
    color: #909399;
  }
}

:deep(.el-checkbox-group) {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
</style>
