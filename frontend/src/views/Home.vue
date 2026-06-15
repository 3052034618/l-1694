<template>
  <div class="home-container">
    <header class="header">
      <div class="header-content">
        <div class="logo" @click="goHome">
          <el-icon size="28"><Promotion /></el-icon>
          <span class="logo-text">智游天下</span>
        </div>
        <nav class="nav-menu">
          <router-link to="/home" class="nav-item">首页</router-link>
          <router-link to="/scenic-spots" class="nav-item">景点</router-link>
          <router-link to="/hotels" class="nav-item">酒店</router-link>
          <router-link to="/guides" class="nav-item">导游</router-link>
          <router-link to="/itinerary" class="nav-item">行程规划</router-link>
        </nav>
        <div class="user-area">
          <template v-if="userStore.isLoggedIn">
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-avatar :size="32" :src="userStore.userInfo?.avatar">
                  {{ userStore.userInfo?.realName?.charAt(0) }}
                </el-avatar>
                <span class="username">{{ userStore.userInfo?.realName }}</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="plans">我的方案</el-dropdown-item>
                  <el-dropdown-item command="orders">我的订单</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <router-link to="/login" class="login-btn">登录</router-link>
            <router-link to="/register" class="register-btn">注册</router-link>
          </template>
        </div>
      </div>
    </header>

    <section class="banner">
      <div class="banner-content">
        <h1 class="banner-title">探索世界，发现美好</h1>
        <p class="banner-subtitle">智能行程规划，一站式旅游服务</p>
        <el-button type="primary" size="large" class="banner-btn" @click="goToItinerary">
          开始规划行程
        </el-button>
      </div>
    </section>

    <section class="section">
      <div class="section-header">
        <h2 class="section-title">热门景点</h2>
        <router-link to="/scenic-spots" class="more-link">
          查看更多 <el-icon><ArrowRight /></el-icon>
        </router-link>
      </div>
      <div class="card-grid">
        <div
          v-for="spot in scenicList"
          :key="spot.id"
          class="spot-card"
          @click="goToScenicDetail(spot.id)"
        >
          <div class="spot-image">
            <img :src="spot.imageUrl" :alt="spot.name" />
            <div class="spot-level">{{ spot.level }}</div>
          </div>
          <div class="spot-info">
            <h3 class="spot-name">{{ spot.name }}</h3>
            <div class="spot-meta">
              <el-rate v-model="spot.rating" disabled size="small" />
              <span class="spot-score">{{ spot.rating }}</span>
            </div>
            <div class="spot-bottom">
              <span class="spot-price">
                <span class="price-symbol">¥</span>
                <span class="price-value">{{ spot.price }}</span>
                <span class="price-unit">起</span>
              </span>
              <span class="spot-hot">热度 {{ spot.hot }}</span>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="section section-gray">
      <div class="section-header">
        <h2 class="section-title">特色酒店</h2>
        <router-link to="/hotels" class="more-link">
          查看更多 <el-icon><ArrowRight /></el-icon>
        </router-link>
      </div>
      <div class="card-grid">
        <div
          v-for="hotel in hotelList"
          :key="hotel.id"
          class="hotel-card"
          @click="goToHotelDetail(hotel.id)"
        >
          <div class="hotel-image">
            <img :src="hotel.imageUrl" :alt="hotel.name" />
          </div>
          <div class="hotel-info">
            <h3 class="hotel-name">{{ hotel.name }}</h3>
            <div class="hotel-stars">
              <el-icon v-for="i in hotel.starLevel" :key="i" class="star"><Star /></el-icon>
            </div>
            <div class="hotel-meta">
              <el-rate v-model="hotel.rating" disabled size="small" />
              <span class="hotel-score">{{ hotel.rating }}分</span>
            </div>
            <div class="hotel-location">
              <el-icon><LocationInformation /></el-icon>
              <span>{{ hotel.address }}</span>
            </div>
            <div class="hotel-bottom">
              <span class="hotel-price">
                <span class="price-symbol">¥</span>
                <span class="price-value">{{ hotel.price }}</span>
                <span class="price-unit">起/晚</span>
              </span>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="section">
      <div class="section-header">
        <h2 class="section-title">金牌导游</h2>
        <router-link to="/guides" class="more-link">
          查看更多 <el-icon><ArrowRight /></el-icon>
        </router-link>
      </div>
      <div class="guide-grid">
        <div
          v-for="guide in guideList"
          :key="guide.id"
          class="guide-card"
          @click="goToGuideDetail(guide.id)"
        >
          <div class="guide-avatar">
            <img :src="guide.avatar" :alt="guide.name" />
            <div class="guide-badge" v-if="guide.level === '金牌'">
              <el-icon><Medal /></el-icon>
            </div>
          </div>
          <div class="guide-info">
            <h3 class="guide-name">{{ guide.name }}</h3>
            <div class="guide-level">{{ guide.level }}导游</div>
            <div class="guide-meta">
              <span>评分 {{ guide.rating }}</span>
              <span>带团 {{ guide.tourCount }} 次</span>
            </div>
            <div class="guide-specialty">
              <el-tag size="small" v-for="s in guide.specialties.slice(0, 3)" :key="s">
                {{ s }}
              </el-tag>
            </div>
            <p class="guide-bio">{{ guide.bio }}</p>
          </div>
        </div>
      </div>
    </section>

    <footer class="footer">
      <div class="footer-content">
        <div class="footer-section">
          <h4 class="footer-title">关于我们</h4>
          <p class="footer-desc">智游天下是专业的在线旅游行程规划平台，为您提供一站式旅游服务。</p>
        </div>
        <div class="footer-section">
          <h4 class="footer-title">热门服务</h4>
          <ul class="footer-links">
            <li>景点门票</li>
            <li>酒店预订</li>
            <li>导游服务</li>
            <li>行程规划</li>
          </ul>
        </div>
        <div class="footer-section">
          <h4 class="footer-title">帮助中心</h4>
          <ul class="footer-links">
            <li>常见问题</li>
            <li>用户协议</li>
            <li>隐私政策</li>
            <li>联系我们</li>
          </ul>
        </div>
        <div class="footer-section">
          <h4 class="footer-title">联系方式</h4>
          <p class="footer-contact">客服热线：400-888-8888</p>
          <p class="footer-contact">工作时间：9:00-21:00</p>
          <p class="footer-contact">邮箱：service@zhiyou.com</p>
        </div>
      </div>
      <div class="footer-bottom">
        <p>© 2024 智游天下 版权所有</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Promotion,
  ArrowRight,
  Star,
  LocationInformation,
  Medal
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getScenicList } from '@/api/scenic'
import { getHotelList } from '@/api/hotel'
import { getTopGuides } from '@/api/guide'

const router = useRouter()
const userStore = useUserStore()

const scenicList = ref([])
const hotelList = ref([])
const guideList = ref([])

const mockScenicList = [
  { id: 1, name: '故宫博物院', level: '5A', rating: 4.8, price: 60, hot: 9999, imageUrl: 'https://images.unsplash.com/photo-1584467541268-b040f83be3fd?w=400' },
  { id: 2, name: '长城', level: '5A', rating: 4.7, price: 45, hot: 8888, imageUrl: 'https://images.unsplash.com/photo-1508804185872-d7badad00f7d?w=400' },
  { id: 3, name: '西湖', level: '5A', rating: 4.9, price: 0, hot: 7777, imageUrl: 'https://images.unsplash.com/photo-1592828009812-b7c53c6c3a0c?w=400' },
  { id: 4, name: '黄山', level: '5A', rating: 4.8, price: 190, hot: 6666, imageUrl: 'https://images.unsplash.com/photo-1544735716-392fe2489ffa?w=400' },
  { id: 5, name: '张家界', level: '5A', rating: 4.7, price: 225, hot: 5555, imageUrl: 'https://images.unsplash.com/photo-1537531383496-f4749b8032cf?w=400' },
  { id: 6, name: '九寨沟', level: '5A', rating: 4.9, price: 169, hot: 4444, imageUrl: 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=400' }
]

const mockHotelList = [
  { id: 1, name: '北京王府井希尔顿酒店', starLevel: 5, rating: 4.8, price: 888, address: '北京市东城区王府井', imageUrl: 'https://images.unsplash.com/photo-1566073771259-6a8506099945?w=400' },
  { id: 2, name: '上海外滩华尔道夫酒店', starLevel: 5, rating: 4.9, price: 1288, address: '上海市黄浦区外滩', imageUrl: 'https://images.unsplash.com/photo-1582719508461-905c673771fd?w=400' },
  { id: 3, name: '杭州西湖国宾馆', starLevel: 5, rating: 4.7, price: 1088, address: '杭州市西湖区', imageUrl: 'https://images.unsplash.com/photo-1571896349842-33c89424de2d?w=400' },
  { id: 4, name: '三亚亚龙湾丽思卡尔顿', starLevel: 5, rating: 4.9, price: 1688, address: '三亚市亚龙湾', imageUrl: 'https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?w=400' },
  { id: 5, name: '成都香格里拉大酒店', starLevel: 5, rating: 4.6, price: 788, address: '成都市锦江区', imageUrl: 'https://images.unsplash.com/photo-1590490360182-c33d57733427?w=400' },
  { id: 6, name: '西安华清御汤酒店', starLevel: 5, rating: 4.8, price: 988, address: '西安市临潼区', imageUrl: 'https://images.unsplash.com/photo-1551882547-ff40c63fe5fa?w=400' }
]

const mockGuideList = [
  { id: 1, name: '张导游', level: '金牌', rating: 4.9, tourCount: 256, specialties: ['历史文化', '自然风光', '摄影'], bio: '从事导游工作10年，熟悉北京及周边景点', avatar: 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=200' },
  { id: 2, name: '李导游', level: '金牌', rating: 4.8, tourCount: 198, specialties: ['美食之旅', '城市观光', '亲子游'], bio: '资深导游，擅长上海及华东地区线路', avatar: 'https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=200' },
  { id: 3, name: '王导游', level: '高级', rating: 4.7, tourCount: 156, specialties: ['自然风光', '户外探险', '徒步'], bio: '专业户外导游，擅长黄山、张家界线路', avatar: 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=200' },
  { id: 4, name: '陈导游', level: '金牌', rating: 4.9, tourCount: 223, specialties: ['历史文化', '艺术鉴赏', '讲解'], bio: '历史专业背景，西安及西北线路专家', avatar: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=200' }
]

const loadData = async () => {
  try {
    const [scenicRes, hotelRes, guideRes] = await Promise.all([
      getScenicList({ pageSize: 6 }),
      getHotelList({ pageSize: 6 }),
      getTopGuides(4)
    ])
    scenicList.value = scenicRes.list || scenicRes.data || []
    hotelList.value = hotelRes.list || hotelRes.data || []
    guideList.value = guideRes.list || guideRes.data || []
  } catch (error) {
    scenicList.value = mockScenicList
    hotelList.value = mockHotelList
    guideList.value = mockGuideList
  }
}

const goHome = () => {
  router.push('/home')
}

const goToItinerary = () => {
  router.push('/itinerary')
}

const goToScenicDetail = (id) => {
  router.push(`/scenic-spots/${id}`)
}

const goToHotelDetail = (id) => {
  router.push(`/hotels/${id}`)
}

const goToGuideDetail = (id) => {
  router.push(`/guides/${id}`)
}

const handleCommand = async (command) => {
  switch (command) {
    case 'profile':
      router.push('/user/profile')
      break
    case 'plans':
      router.push('/user/plans')
      break
    case 'orders':
      router.push('/user/orders')
      break
    case 'logout':
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await userStore.logout()
        ElMessage.success('退出成功')
        router.push('/home')
      } catch (e) {
        if (e !== 'cancel') {
          console.error(e)
        }
      }
      break
  }
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.home-container {
  min-height: 100vh;
  background: #f5f7fa;
}

.header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 64px;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  z-index: 1000;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #409eff;

  .logo-text {
    font-size: 20px;
    font-weight: 600;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
}

.nav-menu {
  display: flex;
  gap: 32px;
}

.nav-item {
  font-size: 15px;
  color: #606266;
  transition: color 0.3s;
  position: relative;

  &:hover,
  &.router-link-active {
    color: #409eff;
  }

  &.router-link-active::after {
    content: '';
    position: absolute;
    bottom: -22px;
    left: 0;
    right: 0;
    height: 2px;
    background: #409eff;
  }
}

.user-area {
  display: flex;
  align-items: center;
  gap: 16px;
}

.login-btn,
.register-btn {
  padding: 8px 20px;
  border-radius: 20px;
  font-size: 14px;
  transition: all 0.3s;
}

.login-btn {
  color: #606266;

  &:hover {
    color: #409eff;
  }
}

.register-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;

  &:hover {
    opacity: 0.9;
  }
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;

  .username {
    font-size: 14px;
    color: #606266;
  }
}

.banner {
  height: 480px;
  margin-top: 64px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: url('https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?w=1920') center/cover no-repeat;
    opacity: 0.3;
  }
}

.banner-content {
  position: relative;
  z-index: 1;
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  text-align: center;
  color: #fff;
  padding: 0 24px;
}

.banner-title {
  font-size: 48px;
  font-weight: 600;
  margin-bottom: 16px;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
}

.banner-subtitle {
  font-size: 20px;
  margin-bottom: 32px;
  opacity: 0.9;
}

.banner-btn {
  width: 200px;
  height: 52px;
  font-size: 18px;
  border-radius: 26px;
  background: #fff;
  color: #667eea;
  border: none;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 20px rgba(0, 0, 0, 0.2);
  }
}

.section {
  max-width: 1200px;
  margin: 0 auto;
  padding: 60px 24px;
}

.section-gray {
  background: #fff;
  max-width: none;
  
  .section-header,
  .card-grid {
    max-width: 1200px;
    margin-left: auto;
    margin-right: auto;
    padding-left: 24px;
    padding-right: 24px;
  }
  
  .section-header {
    padding-top: 60px;
  }
  
  .card-grid {
    padding-bottom: 60px;
  }
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
}

.section-title {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  position: relative;

  &::before {
    content: '';
    position: absolute;
    left: 0;
    bottom: -8px;
    width: 48px;
    height: 3px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 2px;
  }
}

.more-link {
  color: #909399;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 4px;
  transition: color 0.3s;

  &:hover {
    color: #409eff;
  }
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.spot-card,
.hotel-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);

  &:hover {
    transform: translateY(-6px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  }
}

.spot-image,
.hotel-image {
  position: relative;
  height: 200px;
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

.spot-level {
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

.spot-info,
.hotel-info {
  padding: 16px;
}

.spot-name,
.hotel-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.spot-meta,
.hotel-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;

  .spot-score,
  .hotel-score {
    font-size: 13px;
    color: #f59e0b;
    font-weight: 500;
  }
}

.spot-bottom,
.hotel-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.spot-price,
.hotel-price {
  .price-symbol {
    font-size: 14px;
    color: #f56c6c;
  }

  .price-value {
    font-size: 22px;
    font-weight: 600;
    color: #f56c6c;
  }

  .price-unit {
    font-size: 12px;
    color: #909399;
    margin-left: 2px;
  }
}

.spot-hot {
  font-size: 12px;
  color: #909399;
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
  gap: 4px;
  font-size: 13px;
  color: #909399;
  margin-bottom: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.guide-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.guide-card {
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

.guide-avatar {
  position: relative;
  width: 80px;
  height: 80px;
  margin: 0 auto 16px;

  img {
    width: 100%;
    height: 100%;
    border-radius: 50%;
    object-fit: cover;
  }
}

.guide-badge {
  position: absolute;
  bottom: -4px;
  right: -4px;
  width: 28px;
  height: 28px;
  background: linear-gradient(135deg, #f6d365 0%, #fda085 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 14px;
}

.guide-name {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.guide-level {
  font-size: 13px;
  color: #e6a23c;
  margin-bottom: 8px;
}

.guide-meta {
  display: flex;
  justify-content: center;
  gap: 16px;
  font-size: 12px;
  color: #909399;
  margin-bottom: 12px;
}

.guide-specialty {
  margin-bottom: 12px;
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 4px;
}

.guide-bio {
  font-size: 13px;
  color: #606266;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

.footer {
  background: #2d3748;
  color: #a0aec0;
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 48px 24px 32px;
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1.5fr;
  gap: 40px;
}

.footer-section {
  .footer-title {
    font-size: 16px;
    font-weight: 600;
    color: #fff;
    margin-bottom: 16px;
  }

  .footer-desc {
    font-size: 14px;
    line-height: 1.8;
    color: #a0aec0;
  }

  .footer-links {
    list-style: none;

    li {
      font-size: 14px;
      line-height: 2.2;
      cursor: pointer;
      transition: color 0.3s;

      &:hover {
        color: #fff;
      }
    }
  }

  .footer-contact {
    font-size: 14px;
    line-height: 2;
  }
}

.footer-bottom {
  text-align: center;
  padding: 16px 24px;
  border-top: 1px solid #4a5568;
  font-size: 13px;
}

@media (max-width: 1024px) {
  .card-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .guide-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .footer-content {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .nav-menu {
    display: none;
  }

  .banner-title {
    font-size: 32px;
  }

  .banner-subtitle {
    font-size: 16px;
  }

  .card-grid {
    grid-template-columns: 1fr;
  }

  .guide-grid {
    grid-template-columns: 1fr;
  }

  .footer-content {
    grid-template-columns: 1fr;
    gap: 32px;
  }
}
</style>
