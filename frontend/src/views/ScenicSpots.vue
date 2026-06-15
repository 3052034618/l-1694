<template>
  <div class="scenic-spots-container">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">景点推荐</h1>
        <p class="page-subtitle">发现国内外热门景点，开启精彩旅程</p>
      </div>
    </div>

    <div class="page-content">
      <el-card class="filter-card">
        <el-form :model="filterForm" inline>
          <el-form-item label="城市">
            <el-select
              v-model="filterForm.city"
              placeholder="请选择城市"
              clearable
              style="width: 140px"
            >
              <el-option label="北京" value="北京" />
              <el-option label="上海" value="上海" />
              <el-option label="杭州" value="杭州" />
              <el-option label="成都" value="成都" />
              <el-option label="西安" value="西安" />
              <el-option label="三亚" value="三亚" />
            </el-select>
          </el-form-item>
          <el-form-item label="类型">
            <el-select
              v-model="filterForm.type"
              placeholder="请选择类型"
              clearable
              style="width: 140px"
            >
              <el-option label="自然风光" value="nature" />
              <el-option label="历史文化" value="culture" />
              <el-option label="主题乐园" value="theme" />
              <el-option label="园林景观" value="garden" />
              <el-option label="博物馆" value="museum" />
            </el-select>
          </el-form-item>
          <el-form-item label="等级">
            <el-select
              v-model="filterForm.level"
              placeholder="请选择等级"
              clearable
              style="width: 120px"
            >
              <el-option label="5A" value="5A" />
              <el-option label="4A" value="4A" />
              <el-option label="3A" value="3A" />
            </el-select>
          </el-form-item>
          <el-form-item label="关键词">
            <el-input
              v-model="filterForm.keyword"
              placeholder="搜索景点"
              clearable
              style="width: 200px"
              @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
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

      <div class="list-area" v-loading="loading">
        <template v-if="scenicList.length > 0">
          <div class="list-header">
            <span class="result-count">共 <em>{{ total }}</em> 个景点</span>
            <div class="sort-options">
              <span class="sort-label">排序：</span>
              <el-radio-group v-model="sortBy" size="small" @change="handleSearch">
                <el-radio-button value="default">默认</el-radio-button>
                <el-radio-button value="price">价格</el-radio-button>
                <el-radio-button value="rating">评分</el-radio-button>
                <el-radio-button value="hot">热度</el-radio-button>
              </el-radio-group>
            </div>
          </div>
          <div class="scenic-grid">
            <div
              v-for="spot in scenicList"
              :key="spot.id"
              class="scenic-card"
              @click="goToDetail(spot.id)"
            >
              <div class="scenic-image">
                <img :src="spot.imageUrl" :alt="spot.name" />
                <div class="scenic-level" v-if="spot.level">{{ spot.level }}</div>
              </div>
              <div class="scenic-info">
                <h3 class="scenic-name">{{ spot.name }}</h3>
                <div class="scenic-meta">
                  <div class="scenic-rating">
                    <el-rate v-model="spot.rating" disabled size="small" />
                    <span class="rating-text">{{ spot.rating }}分</span>
                  </div>
                  <span class="scenic-city">
                    <el-icon><Location /></el-icon>
                    {{ spot.city }}
                  </span>
                </div>
                <p class="scenic-desc">{{ spot.description }}</p>
                <div class="scenic-bottom">
                  <div class="scenic-price">
                    <span class="price-symbol">¥</span>
                    <span class="price-value">{{ spot.price }}</span>
                    <span class="price-unit">起</span>
                  </div>
                  <div class="scenic-hot">
                    <el-icon><Star /></el-icon>
                    热度 {{ spot.hot }}
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div class="pagination">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :total="total"
              :page-sizes="[12, 24, 36, 48]"
              layout="total, sizes, prev, pager, next, jumper"
              background
              @size-change="handleSizeChange"
              @current-change="handlePageChange"
            />
          </div>
        </template>
        <template v-else>
          <el-empty description="暂无景点数据" />
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Location, Star } from '@element-plus/icons-vue'
import { getScenicList } from '@/api/scenic'

const router = useRouter()

const loading = ref(false)
const scenicList = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)
const sortBy = ref('default')

const filterForm = reactive({
  city: '',
  type: '',
  level: '',
  keyword: ''
})

const mockScenicList = [
  { id: 1, name: '故宫博物院', city: '北京', level: '5A', rating: 4.8, price: 60, hot: 9999, description: '中国明清两代的皇家宫殿，世界文化遗产', imageUrl: 'https://images.unsplash.com/photo-1584467541268-b040f83be3fd?w=400' },
  { id: 2, name: '八达岭长城', city: '北京', level: '5A', rating: 4.7, price: 45, hot: 8888, description: '万里长城的重要组成部分，雄伟壮观', imageUrl: 'https://images.unsplash.com/photo-1508804185872-d7badad00f7d?w=400' },
  { id: 3, name: '西湖风景区', city: '杭州', level: '5A', rating: 4.9, price: 0, hot: 7777, description: '人间天堂，湖光山色交相辉映', imageUrl: 'https://images.unsplash.com/photo-1592828009812-b7c53c6c3a0c?w=400' },
  { id: 4, name: '黄山风景区', city: '黄山', level: '5A', rating: 4.8, price: 190, hot: 6666, description: '五岳归来不看山，黄山归来不看岳', imageUrl: 'https://images.unsplash.com/photo-1544735716-392fe2489ffa?w=400' },
  { id: 5, name: '张家界国家森林公园', city: '张家界', level: '5A', rating: 4.7, price: 225, hot: 5555, description: '阿凡达取景地，奇峰异石仙境', imageUrl: 'https://images.unsplash.com/photo-1537531383496-f4749b8032cf?w=400' },
  { id: 6, name: '九寨沟', city: '九寨沟', level: '5A', rating: 4.9, price: 169, hot: 4444, description: '人间仙境，童话世界', imageUrl: 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=400' },
  { id: 7, name: '外滩', city: '上海', level: '4A', rating: 4.6, price: 0, hot: 9999, description: '万国建筑博览群，魔都夜景', imageUrl: 'https://images.unsplash.com/photo-1474181487882-5abf3f0ba6c2?w=400' },
  { id: 8, name: '迪士尼乐园', city: '上海', level: '5A', rating: 4.8, price: 399, hot: 8888, description: '梦幻童话世界，欢乐无限', imageUrl: 'https://images.unsplash.com/photo-1597466599360-3b9775841aec?w=400' },
  { id: 9, name: '兵马俑', city: '西安', level: '5A', rating: 4.7, price: 120, hot: 7777, description: '世界第八大奇迹，历史瑰宝', imageUrl: 'https://images.unsplash.com/photo-1591017403286-fd8493524e1e?w=400' },
  { id: 10, name: '大雁塔', city: '西安', level: '5A', rating: 4.5, price: 50, hot: 5555, description: '千年古塔，佛教圣地', imageUrl: 'https://images.unsplash.com/photo-1583847268964-b28dc8f51f92?w=400' },
  { id: 11, name: '亚龙湾', city: '三亚', level: '5A', rating: 4.8, price: 0, hot: 6666, description: '天下第一湾，碧海银沙', imageUrl: 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=400' },
  { id: 12, name: '天涯海角', city: '三亚', level: '4A', rating: 4.3, price: 81, hot: 4444, description: '浪漫圣地，海天一色', imageUrl: 'https://images.unsplash.com/photo-1519046904884-53103b34b206?w=400' }
]

const loadScenicList = async () => {
  loading.value = true
  try {
    const params = {
      ...filterForm,
      page: currentPage.value,
      pageSize: pageSize.value,
      sortBy: sortBy.value
    }
    const result = await getScenicList(params)
    scenicList.value = result.list || result.data?.list || []
    total.value = result.total || result.data?.total || 0
  } catch (error) {
    const start = (currentPage.value - 1) * pageSize.value
    const end = start + pageSize.value
    scenicList.value = mockScenicList.slice(start, end)
    total.value = mockScenicList.length
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadScenicList()
}

const handleReset = () => {
  filterForm.city = ''
  filterForm.type = ''
  filterForm.level = ''
  filterForm.keyword = ''
  sortBy.value = 'default'
  currentPage.value = 1
  loadScenicList()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadScenicList()
}

const handlePageChange = (page) => {
  currentPage.value = page
  loadScenicList()
}

const goToDetail = (id) => {
  console.log('景点详情:', id)
}

onMounted(() => {
  loadScenicList()
})
</script>

<style lang="scss" scoped>
.scenic-spots-container {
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
  margin-bottom: 20px;
}

.list-area {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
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

.sort-options {
  display: flex;
  align-items: center;
  gap: 8px;
}

.sort-label {
  font-size: 14px;
  color: #606266;
}

.scenic-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.scenic-card {
  background: #fff;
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

.scenic-image {
  position: relative;
  height: 180px;
  overflow: hidden;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform 0.5s;
  }

  &:hover img {
    transform: scale(1.05);
  }
}

.scenic-level {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 4px 10px;
  background: linear-gradient(135deg, #f6d365 0%, #fda085 100%);
  color: #fff;
  font-size: 12px;
  border-radius: 4px;
  font-weight: 500;
}

.scenic-info {
  padding: 16px;
}

.scenic-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.scenic-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.scenic-rating {
  display: flex;
  align-items: center;
  gap: 6px;

  .rating-text {
    font-size: 13px;
    color: #f59e0b;
    font-weight: 500;
  }
}

.scenic-city {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;

  .el-icon {
    font-size: 12px;
  }
}

.scenic-desc {
  font-size: 13px;
  color: #606266;
  line-height: 1.5;
  margin: 0 0 12px 0;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  height: 39px;
}

.scenic-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.scenic-price {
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

.scenic-hot {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #f59e0b;

  .el-icon {
    font-size: 14px;
  }
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

@media (max-width: 1200px) {
  .scenic-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 900px) {
  .scenic-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 600px) {
  .scenic-grid {
    grid-template-columns: 1fr;
  }
}
</style>
