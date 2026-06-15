<template>
  <div class="hotels-container">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">酒店预订</h1>
        <p class="page-subtitle">精选优质酒店，为您的旅途保驾护航</p>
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
          <el-form-item label="星级">
            <el-select
              v-model="filterForm.starLevel"
              placeholder="请选择星级"
              clearable
              style="width: 120px"
            >
              <el-option label="二星及以下" value="2" />
              <el-option label="三星级" value="3" />
              <el-option label="四星级" value="4" />
              <el-option label="五星级" value="5" />
            </el-select>
          </el-form-item>
          <el-form-item label="类型">
            <el-select
              v-model="filterForm.type"
              placeholder="请选择类型"
              clearable
              style="width: 140px"
            >
              <el-option label="商务酒店" value="business" />
              <el-option label="度假酒店" value="resort" />
              <el-option label="经济型" value="economy" />
              <el-option label="民宿客栈" value="homestay" />
            </el-select>
          </el-form-item>
          <el-form-item label="价格区间">
            <el-select
              v-model="filterForm.priceRange"
              placeholder="价格区间"
              clearable
              style="width: 160px"
            >
              <el-option label="¥200以下" value="0-200" />
              <el-option label="¥200-500" value="200-500" />
              <el-option label="¥500-1000" value="500-1000" />
              <el-option label="¥1000-2000" value="1000-2000" />
              <el-option label="¥2000以上" value="2000-" />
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

      <div class="list-area" v-loading="loading">
        <template v-if="hotelList.length > 0">
          <div class="list-header">
            <span class="result-count">共 <em>{{ total }}</em> 家酒店</span>
            <div class="sort-options">
              <span class="sort-label">排序：</span>
              <el-radio-group v-model="sortBy" size="small" @change="handleSearch">
                <el-radio-button value="default">默认</el-radio-button>
                <el-radio-button value="price">价格</el-radio-button>
                <el-radio-button value="rating">评分</el-radio-button>
              </el-radio-group>
            </div>
          </div>
          <div class="hotel-list">
            <div
              v-for="hotel in hotelList"
              :key="hotel.id"
              class="hotel-card"
              @click="goToDetail(hotel.id)"
            >
              <div class="hotel-image">
                <img :src="hotel.imageUrl" :alt="hotel.name" />
              </div>
              <div class="hotel-content">
                <div class="hotel-main">
                  <h3 class="hotel-name">{{ hotel.name }}</h3>
                  <div class="hotel-stars">
                    <el-icon v-for="i in hotel.starLevel" :key="i" class="star"><Star /></el-icon>
                  </div>
                  <div class="hotel-location">
                    <el-icon><LocationInformation /></el-icon>
                    <span>{{ hotel.address }}</span>
                  </div>
                  <div class="hotel-tags">
                    <el-tag size="small" v-for="tag in hotel.tags?.slice(0, 3)" :key="tag">
                      {{ tag }}
                    </el-tag>
                  </div>
                </div>
                <div class="hotel-side">
                  <div class="hotel-rating">
                    <div class="rating-score">{{ hotel.rating }}</div>
                    <div class="rating-text">
                      <el-rate v-model="hotel.rating" disabled size="small" />
                    </div>
                    <div class="rating-count">{{ hotel.reviewCount }}条点评</div>
                  </div>
                  <div class="hotel-price">
                    <span class="price-symbol">¥</span>
                    <span class="price-value">{{ hotel.price }}</span>
                    <span class="price-unit">起/晚</span>
                  </div>
                  <el-button type="primary" size="small">查看详情</el-button>
                </div>
              </div>
            </div>
          </div>
          <div class="pagination">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :total="total"
              :page-sizes="[10, 20, 30, 50]"
              layout="total, sizes, prev, pager, next, jumper"
              background
              @size-change="handleSizeChange"
              @current-change="handlePageChange"
            />
          </div>
        </template>
        <template v-else>
          <el-empty description="暂无酒店数据" />
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search, Star, LocationInformation } from '@element-plus/icons-vue'
import { getHotelList } from '@/api/hotel'

const loading = ref(false)
const hotelList = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const sortBy = ref('default')

const filterForm = reactive({
  city: '',
  starLevel: '',
  type: '',
  priceRange: ''
})

const mockHotelList = [
  { id: 1, name: '北京王府井希尔顿酒店', starLevel: 5, rating: 4.8, price: 888, reviewCount: 2356, address: '北京市东城区王府井大街8号', tags: ['商务', '豪华', '含早餐'], imageUrl: 'https://images.unsplash.com/photo-1566073771259-6a8506099945?w=400' },
  { id: 2, name: '上海外滩华尔道夫酒店', starLevel: 5, rating: 4.9, price: 1288, reviewCount: 1892, address: '上海市黄浦区中山东一路2号', tags: ['江景', '豪华', 'SPA'], imageUrl: 'https://images.unsplash.com/photo-1582719508461-905c673771fd?w=400' },
  { id: 3, name: '杭州西湖国宾馆', starLevel: 5, rating: 4.7, price: 1088, reviewCount: 1567, address: '杭州市西湖区杨公堤18号', tags: ['湖景', '园林', '度假'], imageUrl: 'https://images.unsplash.com/photo-1571896349842-33c89424de2d?w=400' },
  { id: 4, name: '三亚亚龙湾丽思卡尔顿', starLevel: 5, rating: 4.9, price: 1688, reviewCount: 3124, address: '三亚市亚龙湾国家旅游度假区', tags: ['海景', '沙滩', '亲子'], imageUrl: 'https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?w=400' },
  { id: 5, name: '成都香格里拉大酒店', starLevel: 5, rating: 4.6, price: 788, reviewCount: 2103, address: '成都市锦江区滨江东路9号', tags: ['商务', '市中心', '美食'], imageUrl: 'https://images.unsplash.com/photo-1590490360182-c33d57733427?w=400' },
  { id: 6, name: '西安华清御汤酒店', starLevel: 5, rating: 4.8, price: 988, reviewCount: 987, address: '西安市临潼区华清路38号', tags: ['温泉', '历史', '园林'], imageUrl: 'https://images.unsplash.com/photo-1551882547-ff40c63fe5fa?w=400' },
  { id: 7, name: '北京三里屯亚朵酒店', starLevel: 4, rating: 4.5, price: 458, reviewCount: 3456, address: '北京市朝阳区工人体育场北路', tags: ['商务', '文艺', '地铁旁'], imageUrl: 'https://images.unsplash.com/photo-1564501049412-61c2a3083791?w=400' },
  { id: 8, name: '上海陆家嘴全季酒店', starLevel: 4, rating: 4.4, price: 398, reviewCount: 2789, address: '上海市浦东新区陆家嘴环路', tags: ['商务', '经济', '地铁旁'], imageUrl: 'https://images.unsplash.com/photo-1590490360182-c33d57733427?w=400' },
  { id: 9, name: '杭州河坊街民宿', starLevel: 3, rating: 4.6, price: 288, reviewCount: 1234, address: '杭州市上城区河坊街', tags: ['民宿', '古风', '美食'], imageUrl: 'https://images.unsplash.com/photo-1618773928121-c32242e63f39?w=400' },
  { id: 10, name: '三亚海棠湾君悦酒店', starLevel: 5, rating: 4.8, price: 1388, reviewCount: 2567, address: '三亚市海棠湾海棠北路', tags: ['海景', '泳池', '度假'], imageUrl: 'https://images.unsplash.com/photo-1571896349842-33c89424de2d?w=400' },
  { id: 11, name: '成都春熙路如家酒店', starLevel: 3, rating: 4.2, price: 198, reviewCount: 5678, address: '成都市锦江区春熙路', tags: ['经济', '便利', '地铁旁'], imageUrl: 'https://images.unsplash.com/photo-1551882547-ff40c63fe5fa?w=400' },
  { id: 12, name: '西安钟楼桔子酒店', starLevel: 4, rating: 4.5, price: 328, reviewCount: 3421, address: '西安市碑林区东大街', tags: ['设计', '商务', '市中心'], imageUrl: 'https://images.unsplash.com/photo-1566073771259-6a8506099945?w=400' }
]

const loadHotelList = async () => {
  loading.value = true
  try {
    const params = {
      ...filterForm,
      page: currentPage.value,
      pageSize: pageSize.value,
      sortBy: sortBy.value
    }
    const result = await getHotelList(params)
    hotelList.value = result.list || result.data?.list || []
    total.value = result.total || result.data?.total || 0
  } catch (error) {
    const start = (currentPage.value - 1) * pageSize.value
    const end = start + pageSize.value
    hotelList.value = mockHotelList.slice(start, end)
    total.value = mockHotelList.length
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadHotelList()
}

const handleReset = () => {
  filterForm.city = ''
  filterForm.starLevel = ''
  filterForm.type = ''
  filterForm.priceRange = ''
  sortBy.value = 'default'
  currentPage.value = 1
  loadHotelList()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadHotelList()
}

const handlePageChange = (page) => {
  currentPage.value = page
  loadHotelList()
}

const goToDetail = (id) => {
  console.log('酒店详情:', id)
}

onMounted(() => {
  loadHotelList()
})
</script>

<style lang="scss" scoped>
.hotels-container {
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

.hotel-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.hotel-card {
  display: flex;
  border: 1px solid #ebeef5;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: box-shadow 0.3s;

  &:hover {
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  }
}

.hotel-image {
  width: 240px;
  height: 180px;
  flex-shrink: 0;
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

.hotel-content {
  flex: 1;
  display: flex;
  padding: 16px 20px;
  min-width: 0;
}

.hotel-main {
  flex: 1;
  min-width: 0;
}

.hotel-name {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 6px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.hotel-stars {
  margin-bottom: 8px;

  .star {
    color: #f59e0b;
    font-size: 14px;
  }
}

.hotel-location {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #909399;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;

  .el-icon {
    flex-shrink: 0;
    font-size: 13px;
  }
}

.hotel-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.hotel-side {
  width: 180px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  justify-content: space-between;
  border-left: 1px solid #ebeef5;
  padding-left: 20px;
  margin-left: 20px;
}

.hotel-rating {
  text-align: right;
  margin-bottom: 12px;
}

.rating-score {
  font-size: 24px;
  font-weight: 600;
  color: #409eff;
  line-height: 1;
  margin-bottom: 4px;
}

.rating-text {
  margin-bottom: 4px;
}

.rating-count {
  font-size: 12px;
  color: #909399;
}

.hotel-price {
  text-align: right;
  margin-bottom: 12px;

  .price-symbol {
    font-size: 14px;
    color: #f56c6c;
  }

  .price-value {
    font-size: 26px;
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

@media (max-width: 900px) {
  .hotel-card {
    flex-direction: column;
  }

  .hotel-image {
    width: 100%;
    height: 200px;
  }

  .hotel-content {
    flex-direction: column;
  }

  .hotel-side {
    width: 100%;
    flex-direction: row;
    align-items: center;
    border-left: none;
    border-top: 1px solid #ebeef5;
    padding-left: 0;
    padding-top: 16px;
    margin-left: 0;
    margin-top: 16px;
  }

  .hotel-rating {
    text-align: left;
    margin-bottom: 0;
  }

  .hotel-price {
    margin-bottom: 0;
  }
}
</style>
