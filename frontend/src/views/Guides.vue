<template>
  <div class="guides-container">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">导游服务</h1>
        <p class="page-subtitle">专业导游团队，为您提供优质讲解服务</p>
      </div>
    </div>

    <div class="page-content">
      <el-card class="filter-card">
        <el-form :model="filterForm" inline>
          <el-form-item label="旅行社">
            <el-select
              v-model="filterForm.agency"
              placeholder="请选择旅行社"
              clearable
              style="width: 180px"
            >
              <el-option label="中旅总社" value="1" />
              <el-option label="国旅集团" value="2" />
              <el-option label="中青旅" value="3" />
              <el-option label="康辉旅游" value="4" />
            </el-select>
          </el-form-item>
          <el-form-item label="专长">
            <el-select
              v-model="filterForm.specialty"
              placeholder="请选择专长"
              clearable
              style="width: 160px"
            >
              <el-option label="历史文化" value="history" />
              <el-option label="自然风光" value="nature" />
              <el-option label="美食之旅" value="food" />
              <el-option label="户外探险" value="adventure" />
              <el-option label="亲子游" value="family" />
              <el-option label="摄影" value="photography" />
            </el-select>
          </el-form-item>
          <el-form-item label="语言">
            <el-select
              v-model="filterForm.language"
              placeholder="请选择语言"
              clearable
              style="width: 140px"
            >
              <el-option label="普通话" value="mandarin" />
              <el-option label="英语" value="english" />
              <el-option label="日语" value="japanese" />
              <el-option label="韩语" value="korean" />
              <el-option label="法语" value="french" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <div class="top-guides-section" v-if="topGuides.length > 0">
        <h2 class="section-title">
          <el-icon color="#f59e0b"><Medal /></el-icon>
          金牌导游推荐
        </h2>
        <div class="top-guides-grid">
          <div
            v-for="guide in topGuides"
            :key="guide.id"
            class="top-guide-card"
            @click="goToDetail(guide.id)"
          >
            <div class="top-guide-badge">TOP{{ guide.rank }}</div>
            <div class="guide-avatar">
              <img :src="guide.avatar" :alt="guide.name" />
              <div class="medal-badge">
                <el-icon><Medal /></el-icon>
              </div>
            </div>
            <div class="guide-info">
              <h3 class="guide-name">{{ guide.name }}</h3>
              <div class="guide-level">{{ guide.level }}导游</div>
              <div class="guide-stats">
                <span class="stat">
                  <el-icon><Star /></el-icon>
                  {{ guide.rating }}
                </span>
                <span class="stat">
                  <el-icon><UserFilled /></el-icon>
                  带团{{ guide.tourCount }}次
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="list-area" v-loading="loading">
        <template v-if="guideList.length > 0">
          <div class="list-header">
            <span class="result-count">共 <em>{{ total }}</em> 位导游</span>
          </div>
          <div class="guide-grid">
            <div
              v-for="guide in guideList"
              :key="guide.id"
              class="guide-card"
              @click="goToDetail(guide.id)"
            >
              <div class="card-header">
                <div class="guide-avatar">
                  <img :src="guide.avatar" :alt="guide.name" />
                  <div class="level-badge" v-if="guide.level === '金牌'">
                    <el-icon><Medal /></el-icon>
                  </div>
                </div>
                <div class="guide-basic">
                  <h3 class="guide-name">{{ guide.name }}</h3>
                  <div class="guide-level">{{ guide.level }}导游</div>
                </div>
              </div>
              <div class="card-body">
                <div class="guide-stats">
                  <div class="stat-item">
                    <div class="stat-value">{{ guide.rating }}</div>
                    <div class="stat-label">评分</div>
                  </div>
                  <div class="stat-divider"></div>
                  <div class="stat-item">
                    <div class="stat-value">{{ guide.tourCount }}</div>
                    <div class="stat-label">带团次数</div>
                  </div>
                  <div class="stat-divider"></div>
                  <div class="stat-item">
                    <div class="stat-value">{{ guide.experience }}年</div>
                    <div class="stat-label">从业经验</div>
                  </div>
                </div>
                <div class="guide-specialties">
                  <span class="specialty-label">专长：</span>
                  <el-tag size="small" v-for="s in guide.specialties" :key="s">
                    {{ s }}
                  </el-tag>
                </div>
                <p class="guide-bio">{{ guide.bio }}</p>
              </div>
              <div class="card-footer">
                <div class="guide-price">
                  <span class="price-symbol">¥</span>
                  <span class="price-value">{{ guide.price || 300 }}</span>
                  <span class="price-unit">/天</span>
                </div>
                <el-button type="primary" size="small">查看详情</el-button>
              </div>
            </div>
          </div>
          <div class="pagination">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :total="total"
              :page-sizes="[8, 16, 24, 32]"
              layout="total, sizes, prev, pager, next, jumper"
              background
              @size-change="handleSizeChange"
              @current-change="handlePageChange"
            />
          </div>
        </template>
        <template v-else>
          <el-empty description="暂无导游数据" />
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search, Medal, Star, UserFilled } from '@element-plus/icons-vue'
import { getGuideList, getTopGuides } from '@/api/guide'

const loading = ref(false)
const guideList = ref([])
const topGuides = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(8)

const filterForm = reactive({
  agency: '',
  specialty: '',
  language: ''
})

const mockTopGuides = [
  { id: 1, rank: 1, name: '张导游', level: '金牌', rating: 4.9, tourCount: 256, avatar: 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=200' },
  { id: 2, rank: 2, name: '李导游', level: '金牌', rating: 4.8, tourCount: 198, avatar: 'https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=200' },
  { id: 3, rank: 3, name: '陈导游', level: '金牌', rating: 4.9, tourCount: 223, avatar: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=200' },
  { id: 4, rank: 4, name: '刘导游', level: '金牌', rating: 4.7, tourCount: 187, avatar: 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=200' }
]

const mockGuideList = [
  { id: 1, name: '张导游', level: '金牌', rating: 4.9, tourCount: 256, experience: 10, price: 500, specialties: ['历史文化', '自然风光', '摄影'], bio: '从事导游工作10年，熟悉北京及周边景点，讲解生动有趣，深受游客好评', avatar: 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=200' },
  { id: 2, name: '李导游', level: '金牌', rating: 4.8, tourCount: 198, experience: 8, price: 450, specialties: ['美食之旅', '城市观光', '亲子游'], bio: '资深导游，擅长上海及华东地区线路，对本地美食了如指掌', avatar: 'https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=200' },
  { id: 3, name: '王导游', level: '高级', rating: 4.7, tourCount: 156, experience: 6, price: 380, specialties: ['自然风光', '户外探险', '徒步'], bio: '专业户外导游，擅长黄山、张家界线路，体力充沛，经验丰富', avatar: 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=200' },
  { id: 4, name: '陈导游', level: '金牌', rating: 4.9, tourCount: 223, experience: 12, price: 520, specialties: ['历史文化', '艺术鉴赏', '讲解'], bio: '历史专业背景，西安及西北线路专家，讲解深入浅出', avatar: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=200' },
  { id: 5, name: '刘导游', level: '高级', rating: 4.6, tourCount: 145, experience: 5, price: 350, specialties: ['海滨度假', '潜水', '亲子游'], bio: '三亚本地导游，熟悉各大海滩和潜水点，热情开朗', avatar: 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=200' },
  { id: 6, name: '赵导游', level: '中级', rating: 4.5, tourCount: 98, experience: 3, price: 280, specialties: ['城市观光', '美食', '购物'], bio: '成都本地导游，带你吃遍地道美食，体验巴蜀文化', avatar: 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200' },
  { id: 7, name: '孙导游', level: '高级', rating: 4.8, tourCount: 167, experience: 7, price: 400, specialties: ['历史文化', '园林', '江南水乡'], bio: '苏杭线路资深导游，温婉知性，讲解细致', avatar: 'https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=200' },
  { id: 8, name: '周导游', level: '中级', rating: 4.4, tourCount: 89, experience: 4, price: 260, specialties: ['自然风光', '民族风情', '摄影'], bio: '云南线路导游，熟悉少数民族文化，摄影爱好者', avatar: 'https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=200' }
]

const loadTopGuides = async () => {
  try {
    const result = await getTopGuides(4)
    topGuides.value = (result.list || result.data || []).map((g, i) => ({ ...g, rank: i + 1 }))
  } catch (error) {
    topGuides.value = mockTopGuides
  }
}

const loadGuideList = async () => {
  loading.value = true
  try {
    const params = {
      ...filterForm,
      page: currentPage.value,
      pageSize: pageSize.value
    }
    const result = await getGuideList(params)
    guideList.value = result.list || result.data?.list || []
    total.value = result.total || result.data?.total || 0
  } catch (error) {
    const start = (currentPage.value - 1) * pageSize.value
    const end = start + pageSize.value
    guideList.value = mockGuideList.slice(start, end)
    total.value = mockGuideList.length
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadGuideList()
}

const handleReset = () => {
  filterForm.agency = ''
  filterForm.specialty = ''
  filterForm.language = ''
  currentPage.value = 1
  loadGuideList()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadGuideList()
}

const handlePageChange = (page) => {
  currentPage.value = page
  loadGuideList()
}

const goToDetail = (id) => {
  console.log('导游详情:', id)
}

onMounted(() => {
  loadTopGuides()
  loadGuideList()
})
</script>

<style lang="scss" scoped>
.guides-container {
  min-height: 100vh;
  background: #f5f7fa;
}

.page-header {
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

.page-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
}

.filter-card {
  border-radius: 12px;
  margin-bottom: 24px;
}

.top-guides-section {
  margin-bottom: 24px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 16px 0;
}

.top-guides-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.top-guide-card {
  position: relative;
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  text-align: center;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);

  &:hover {
    transform: translateY(-6px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  }
}

.top-guide-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  width: 32px;
  height: 32px;
  background: linear-gradient(135deg, #f6d365 0%, #fda085 100%);
  border-radius: 50%;
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
}

.guide-avatar {
  position: relative;
  width: 72px;
  height: 72px;
  margin: 0 auto 12px;

  img {
    width: 100%;
    height: 100%;
    border-radius: 50%;
    object-fit: cover;
  }
}

.medal-badge {
  position: absolute;
  bottom: -4px;
  right: -4px;
  width: 24px;
  height: 24px;
  background: linear-gradient(135deg, #f6d365 0%, #fda085 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 12px;
}

.level-badge {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 20px;
  height: 20px;
  background: linear-gradient(135deg, #f6d365 0%, #fda085 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 10px;
}

.guide-info {
  .guide-name {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
    margin: 0 0 4px 0;
  }

  .guide-level {
    font-size: 12px;
    color: #e6a23c;
    margin-bottom: 8px;
  }
}

.guide-stats {
  display: flex;
  justify-content: center;
  gap: 16px;

  .stat {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 12px;
    color: #606266;

    .el-icon {
      color: #f59e0b;
      font-size: 12px;
    }
  }
}

.list-area {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
}

.list-header {
  margin-bottom: 20px;
}

.result-count {
  font-size: 14px;
  color: #606266;

  em {
    color: #409eff;
    font-style: normal;
    font-weight: 600;
    margin: 0 4px;
  }
}

.guide-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.guide-card {
  border: 1px solid #ebeef5;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  }
}

.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 20px 20px 16px;
  border-bottom: 1px solid #f5f7fa;
}

.card-header .guide-avatar {
  width: 56px;
  height: 56px;
  margin: 0;
}

.guide-basic {
  .guide-name {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
    margin: 0 0 4px 0;
  }

  .guide-level {
    font-size: 12px;
    color: #e6a23c;
  }
}

.card-body {
  padding: 16px 20px;
}

.card-body .guide-stats {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  gap: 0;
}

.stat-item {
  flex: 1;
  text-align: center;

  .stat-value {
    font-size: 18px;
    font-weight: 600;
    color: #409eff;
    margin-bottom: 2px;
  }

  .stat-label {
    font-size: 12px;
    color: #909399;
  }
}

.stat-divider {
  width: 1px;
  height: 28px;
  background: #ebeef5;
}

.guide-specialties {
  margin-bottom: 10px;
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  align-items: center;

  .specialty-label {
    font-size: 12px;
    color: #909399;
  }
}

.guide-bio {
  font-size: 13px;
  color: #606266;
  line-height: 1.5;
  margin: 0;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  height: 39px;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  background: #fafafa;
  border-top: 1px solid #ebeef5;
}

.guide-price {
  .price-symbol {
    font-size: 13px;
    color: #f56c6c;
  }

  .price-value {
    font-size: 20px;
    font-weight: 600;
    color: #f56c6c;
  }

  .price-unit {
    font-size: 12px;
    color: #909399;
  }
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

@media (max-width: 1200px) {
  .top-guides-grid,
  .guide-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 900px) {
  .top-guides-grid,
  .guide-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 600px) {
  .top-guides-grid,
  .guide-grid {
    grid-template-columns: 1fr;
  }
}
</style>
