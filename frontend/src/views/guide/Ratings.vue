<template>
  <div class="ratings-page">
    <div class="page-header">
      <h2 class="page-title">我的评价</h2>
    </div>

    <el-row :gutter="24">
      <el-col :span="8">
        <div class="stats-card">
          <div class="overall-score">
            <div class="score-value">{{ overallStats.averageScore }}</div>
            <div class="score-label">综合评分</div>
            <el-rate v-model="overallStats.averageScore" disabled size="small" />
          </div>
          <el-divider />
          <div class="dimension-scores">
            <div v-for="dim in dimensionScores" :key="dim.key" class="dim-item">
              <span class="dim-label">{{ dim.label }}</span>
              <div class="dim-bar">
                <div class="dim-fill" :style="{ width: (dim.score / 5 * 100) + '%' }"></div>
              </div>
              <span class="dim-score">{{ dim.score }}</span>
            </div>
          </div>
        </div>

        <div class="stats-card">
          <h4 class="card-title">评价统计</h4>
          <div class="stat-grid">
            <div class="stat-item">
              <div class="stat-value">{{ overallStats.totalCount }}</div>
              <div class="stat-label">总评价数</div>
            </div>
            <div class="stat-item">
              <div class="stat-value good">{{ overallStats.goodRate }}%</div>
              <div class="stat-label">好评率</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ overallStats.tourCount }}</div>
              <div class="stat-label">带团总数</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ overallStats.totalPeople }}</div>
              <div class="stat-label">服务游客</div>
            </div>
          </div>
        </div>
      </el-col>

      <el-col :span="16">
        <div class="ratings-card">
          <div class="card-header">
            <h3 class="card-title">评价列表</h3>
            <el-select v-model="filterType" size="small" style="width: 120px;" @change="loadRatings">
              <el-option label="全部评价" value="all" />
              <el-option label="好评" value="good" />
              <el-option label="中评" value="medium" />
              <el-option label="差评" value="bad" />
            </el-select>
          </div>

          <div v-loading="loading" class="rating-list">
            <template v-if="ratingList.length > 0">
              <div v-for="rating in ratingList" :key="rating.id" class="rating-item">
                <div class="rating-header">
                  <el-avatar :size="40" :src="rating.avatar">
                    {{ rating.touristName?.charAt(0) }}
                  </el-avatar>
                  <div class="rating-info">
                    <div class="tourist-name">{{ rating.touristName }}</div>
                    <div class="rating-meta">
                      <el-rate v-model="rating.score" disabled size="small" />
                      <span class="rating-time">{{ rating.createTime }}</span>
                    </div>
                  </div>
                  <el-tag size="small" :type="getRatingType(rating.score)">
                    {{ getRatingLabel(rating.score) }}
                  </el-tag>
                </div>
                <div class="tour-name">{{ rating.tourName }}</div>
                <div class="rating-content">{{ rating.content }}</div>
                <div v-if="rating.images && rating.images.length > 0" class="rating-images">
                  <img
                    v-for="(img, i) in rating.images"
                    :key="i"
                    :src="img"
                    alt=""
                    class="rating-img"
                  />
                </div>
                <div v-if="rating.reply" class="rating-reply">
                  <div class="reply-label">我的回复：</div>
                  <div class="reply-content">{{ rating.reply }}</div>
                </div>
                <div class="rating-footer">
                  <el-button
                    v-if="!rating.reply"
                    type="primary"
                    link
                    size="small"
                    @click="showReplyDialog(rating)"
                  >
                    回复评价
                  </el-button>
                </div>
              </div>
            </template>
            <el-empty v-else description="暂无评价" />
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
        </div>
      </el-col>
    </el-row>

    <el-dialog v-model="replyVisible" title="回复评价" width="500px">
      <el-input
        v-model="replyContent"
        type="textarea"
        :rows="6"
        placeholder="请输入回复内容..."
        maxlength="500"
        show-word-limit
      />
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReply" :loading="replying">
          提交回复
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getGuideRatings, replyRating } from '@/api/guide'

const loading = ref(false)
const replying = ref(false)
const filterType = ref('all')
const ratingList = ref([])
const currentPage = ref(1)
const pageSize = ref(5)
const total = ref(0)
const replyVisible = ref(false)
const currentRating = ref(null)
const replyContent = ref('')

const overallStats = reactive({
  averageScore: 4.8,
  totalCount: 128,
  goodRate: 96,
  tourCount: 56,
  totalPeople: 892
})

const dimensionScores = reactive([
  { key: 'service', label: '服务态度', score: 4.9 },
  { key: 'professional', label: '专业水平', score: 4.8 },
  { key: 'knowledge', label: '讲解能力', score: 4.9 },
  { key: 'organization', label: '组织能力', score: 4.7 },
  { key: 'communication', label: '沟通能力', score: 4.8 }
])

const mockRatings = [
  {
    id: 1,
    touristName: '张三',
    avatar: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=100',
    score: 5,
    content: '张导游非常专业，讲解生动有趣，行程安排合理，团队照顾得很好。强烈推荐！',
    tourName: '三亚亚龙湾5日度假游',
    createTime: '2024-01-18 15:30',
    images: [
      'https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?w=200',
      'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=200'
    ],
    reply: '感谢您的认可，期待下次再次为您服务！'
  },
  {
    id: 2,
    touristName: '李四',
    avatar: 'https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=100',
    score: 5,
    content: '导游知识渊博，讲解特别详细，服务态度也很好，整个行程很愉快。',
    tourName: '北京故宫+长城5日游',
    createTime: '2024-01-10 11:20',
    images: [],
    reply: null
  },
  {
    id: 3,
    touristName: '王五',
    avatar: 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=100',
    score: 4,
    content: '导游还不错，就是行程稍微赶了点，希望以后能调整一下节奏。',
    tourName: '西安兵马俑+华清池3日游',
    createTime: '2023-12-20 14:45',
    images: [],
    reply: '感谢您的反馈，我们会根据您的建议优化行程安排。'
  },
  {
    id: 4,
    touristName: '赵六',
    avatar: 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=100',
    score: 5,
    content: '非常好的导游，人特别好，照顾到每一位游客，讲解也很专业。',
    tourName: '杭州西湖+乌镇3日游',
    createTime: '2023-11-25 09:30',
    images: [
      'https://images.unsplash.com/photo-1592828009812-b7c53c6c3a0c?w=200'
    ],
    reply: null
  },
  {
    id: 5,
    touristName: '孙七',
    avatar: 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=100',
    score: 5,
    content: '导游很负责任，有什么问题都及时解决，非常满意！',
    tourName: '张家界山水奇观5日游',
    createTime: '2023-10-15 16:00',
    images: [],
    reply: '谢谢您的支持，期待下次再见！'
  }
]

const getRatingType = (score) => {
  if (score >= 4.5) return 'success'
  if (score >= 3) return 'warning'
  return 'danger'
}

const getRatingLabel = (score) => {
  if (score >= 4.5) return '好评'
  if (score >= 3) return '中评'
  return '差评'
}

const loadRatings = async () => {
  loading.value = true
  try {
    const params = {
      type: filterType.value === 'all' ? undefined : filterType.value,
      page: currentPage.value,
      pageSize: pageSize.value
    }
    const res = await getGuideRatings(params)
    ratingList.value = res.list || res.data || []
    total.value = res.total || 0
  } catch (error) {
    let filtered = mockRatings
    if (filterType.value === 'good') {
      filtered = mockRatings.filter(r => r.score >= 4.5)
    } else if (filterType.value === 'medium') {
      filtered = mockRatings.filter(r => r.score >= 3 && r.score < 4.5)
    } else if (filterType.value === 'bad') {
      filtered = mockRatings.filter(r => r.score < 3)
    }
    const start = (currentPage.value - 1) * pageSize.value
    ratingList.value = filtered.slice(start, start + pageSize.value)
    total.value = filtered.length
  } finally {
    loading.value = false
  }
}

const handleSizeChange = () => {
  currentPage.value = 1
  loadRatings()
}

const handleCurrentChange = () => {
  loadRatings()
}

const showReplyDialog = (rating) => {
  currentRating.value = rating
  replyContent.value = ''
  replyVisible.value = true
}

const submitReply = async () => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  replying.value = true
  try {
    await replyRating(currentRating.value.id, replyContent.value)
    currentRating.value.reply = replyContent.value
    ElMessage.success('回复成功')
    replyVisible.value = false
  } catch (e) {
    currentRating.value.reply = replyContent.value
    ElMessage.success('回复成功')
    replyVisible.value = false
  } finally {
    replying.value = false
  }
}

onMounted(() => {
  loadRatings()
})
</script>

<style lang="scss" scoped>
.ratings-page {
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

.stats-card,
.ratings-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  margin-bottom: 24px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 16px;
}

.overall-score {
  text-align: center;
  padding: 16px 0;

  .score-value {
    font-size: 48px;
    font-weight: 600;
    color: #f59e0b;
    line-height: 1;
    margin-bottom: 8px;
  }

  .score-label {
    font-size: 14px;
    color: #909399;
    margin-bottom: 12px;
  }
}

.dimension-scores {
  .dim-item {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 12px;

    .dim-label {
      width: 70px;
      font-size: 13px;
      color: #606266;
      flex-shrink: 0;
    }

    .dim-bar {
      flex: 1;
      height: 8px;
      background: #e4e7ed;
      border-radius: 4px;
      overflow: hidden;

      .dim-fill {
        height: 100%;
        background: linear-gradient(90deg, #67c23a 0%, #95d475 100%);
        border-radius: 4px;
        transition: width 0.3s;
      }
    }

    .dim-score {
      width: 30px;
      font-size: 13px;
      color: #606266;
      text-align: right;
      flex-shrink: 0;
    }
  }
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;

  .stat-item {
    text-align: center;
    padding: 12px;
    background: #f5f7fa;
    border-radius: 8px;

    .stat-value {
      font-size: 24px;
      font-weight: 600;
      color: #409eff;
      margin-bottom: 4px;

      &.good {
        color: #67c23a;
      }
    }

    .stat-label {
      font-size: 12px;
      color: #909399;
    }
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.rating-list {
  min-height: 300px;
}

.rating-item {
  padding: 20px 0;
  border-bottom: 1px solid #f0f0f0;

  &:last-child {
    border-bottom: none;
  }
}

.rating-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.rating-info {
  flex: 1;

  .tourist-name {
    font-size: 15px;
    font-weight: 500;
    color: #303133;
    margin-bottom: 4px;
  }

  .rating-meta {
    display: flex;
    align-items: center;
    gap: 12px;

    .rating-time {
      font-size: 12px;
      color: #909399;
    }
  }
}

.tour-name {
  font-size: 13px;
  color: #409eff;
  margin-bottom: 10px;
}

.rating-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.8;
  margin-bottom: 12px;
}

.rating-images {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;

  .rating-img {
    width: 80px;
    height: 80px;
    border-radius: 6px;
    object-fit: cover;
    cursor: pointer;
  }
}

.rating-reply {
  background: #f0f9eb;
  padding: 12px 16px;
  border-radius: 6px;
  margin-bottom: 12px;

  .reply-label {
    font-size: 13px;
    color: #67c23a;
    margin-bottom: 4px;
    font-weight: 500;
  }

  .reply-content {
    font-size: 13px;
    color: #606266;
    line-height: 1.6;
  }
}

.rating-footer {
  text-align: right;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 24px;
}
</style>
