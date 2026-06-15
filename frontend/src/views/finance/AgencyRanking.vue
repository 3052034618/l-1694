<template>
  <div class="agency-ranking-page">
    <div class="page-header">
      <h2 class="page-title">旅行社排行</h2>
      <div class="header-actions">
        <el-date-picker
          v-model="selectedMonth"
          type="month"
          placeholder="选择月份"
          value-format="YYYY-MM"
          @change="loadData"
        />
        <el-select v-model="rankType" size="default" style="width: 140px;" @change="loadData">
          <el-option label="综合排行" value="overall" />
          <el-option label="收入排行" value="income" />
          <el-option label="订单量排行" value="orders" />
          <el-option label="评分排行" value="rating" />
        </el-select>
      </div>
    </div>

    <div class="ranking-container">
      <div class="top-three">
        <div
          v-for="(agency, index) in topThree"
          :key="agency.id"
          class="top-card"
          :class="'top-' + (index + 1)"
        >
          <div class="top-rank">
            <el-icon size="40"><Trophy /></el-icon>
            <span class="rank-text">第{{ index + 1 }}名</span>
          </div>
          <el-avatar :size="80" :src="agency.logo" class="top-avatar">
            {{ agency.name?.charAt(0) }}
          </el-avatar>
          <h3 class="top-name">{{ agency.name }}</h3>
          <div class="top-score">
            <span class="score-value">{{ agency.score }}</span>
            <span class="score-label">综合得分</span>
          </div>
          <div class="top-stats">
            <div class="top-stat">
              <div class="stat-value">{{ agency.orderCount }}</div>
              <div class="stat-label">订单量</div>
            </div>
            <div class="top-stat">
              <div class="stat-value">¥{{ formatNumber(agency.income) }}</div>
              <div class="stat-label">收入</div>
            </div>
            <div class="top-stat">
              <div class="stat-value">{{ agency.rating }}</div>
              <div class="stat-label">评分</div>
            </div>
          </div>
        </div>
      </div>

      <div class="ranking-list">
        <div class="list-header">
          <span>排名</span>
          <span>旅行社</span>
          <span>综合得分</span>
          <span>订单量</span>
          <span>收入</span>
          <span>平均客单价</span>
          <span>投诉率</span>
          <span>评分</span>
        </div>
        <div
          v-for="(agency, index) in restList"
          :key="agency.id"
          class="list-item"
        >
          <span class="list-rank">{{ index + 4 }}</span>
          <span class="list-agency">
            <el-avatar :size="32" :src="agency.logo">
              {{ agency.name?.charAt(0) }}
            </el-avatar>
            {{ agency.name }}
          </span>
          <span class="list-score">
            <el-tag :type="getScoreType(agency.score)" size="small">
              {{ agency.score }}
            </el-tag>
          </span>
          <span class="list-orders">{{ agency.orderCount }}</span>
          <span class="list-income">¥{{ formatNumber(agency.income) }}</span>
          <span class="list-price">¥{{ agency.avgPrice }}</span>
          <span class="list-complaint" :class="getComplaintClass(agency.complaintRate)">
            {{ agency.complaintRate }}%
          </span>
          <span class="list-rating">
            <el-rate v-model="agency.rating" disabled size="small" />
          </span>
        </div>
      </div>
    </div>

    <div class="chart-card">
      <h3 class="card-title">各维度指标对比</h3>
      <div ref="radarChartRef" class="chart-container"></div>
    </div>

    <div class="heatmap-card">
      <h3 class="card-title">热力图 - 旅行社绩效分布</h3>
      <div ref="heatmapChartRef" class="chart-container heatmap"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { Trophy } from '@element-plus/icons-vue'
import { getAgencyRanking } from '@/api/finance'

const selectedMonth = ref('2024-06')
const rankType = ref('overall')
const radarChartRef = ref(null)
const heatmapChartRef = ref(null)
let radarChart = null
let heatmapChart = null

const mockData = [
  {
    id: 1,
    name: '中青旅',
    logo: 'https://images.unsplash.com/photo-1566073771259-6a8506099945?w=200',
    score: 95.2,
    orderCount: 2580,
    income: 1580000,
    avgPrice: 612,
    complaintRate: 1.8,
    rating: 4.9,
    dimensions: {
      service: 96,
      quality: 94,
      price: 88,
      innovation: 92,
      reputation: 98,
      scale: 90
    }
  },
  {
    id: 2,
    name: '国旅总社',
    logo: 'https://images.unsplash.com/photo-1582719508461-905c673771fd?w=200',
    score: 92.8,
    orderCount: 2180,
    income: 1320000,
    avgPrice: 605,
    complaintRate: 2.1,
    rating: 4.8,
    dimensions: {
      service: 94,
      quality: 92,
      price: 85,
      innovation: 90,
      reputation: 95,
      scale: 92
    }
  },
  {
    id: 3,
    name: '携程旅游',
    logo: 'https://images.unsplash.com/photo-1571896349842-33c89424de2d?w=200',
    score: 90.5,
    orderCount: 1950,
    income: 1120000,
    avgPrice: 574,
    complaintRate: 2.5,
    rating: 4.7,
    dimensions: {
      service: 92,
      quality: 90,
      price: 90,
      innovation: 88,
      reputation: 92,
      scale: 88
    }
  },
  {
    id: 4,
    name: '康辉旅游',
    logo: 'https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?w=200',
    score: 88.3,
    orderCount: 1680,
    income: 920000,
    avgPrice: 547,
    complaintRate: 2.3,
    rating: 4.6,
    dimensions: {
      service: 88,
      quality: 86,
      price: 92,
      innovation: 85,
      reputation: 90,
      scale: 86
    }
  },
  {
    id: 5,
    name: '众信旅游',
    logo: 'https://images.unsplash.com/photo-1590490360182-c33d57733427?w=200',
    score: 85.6,
    orderCount: 1420,
    income: 780000,
    avgPrice: 549,
    complaintRate: 2.8,
    rating: 4.5,
    dimensions: {
      service: 85,
      quality: 84,
      price: 88,
      innovation: 82,
      reputation: 88,
      scale: 84
    }
  },
  {
    id: 6,
    name: '凯撒旅游',
    logo: 'https://images.unsplash.com/photo-1551882547-ff40c63fe5fa?w=200',
    score: 82.5,
    orderCount: 1180,
    income: 620000,
    avgPrice: 525,
    complaintRate: 3.1,
    rating: 4.4,
    dimensions: {
      service: 82,
      quality: 80,
      price: 85,
      innovation: 80,
      reputation: 85,
      scale: 82
    }
  },
  {
    id: 7,
    name: '广之旅',
    logo: 'https://images.unsplash.com/photo-1564501049412-61c2a3083791?w=200',
    score: 84.2,
    orderCount: 980,
    income: 510000,
    avgPrice: 520,
    complaintRate: 2.6,
    rating: 4.5,
    dimensions: {
      service: 86,
      quality: 85,
      price: 90,
      innovation: 78,
      reputation: 86,
      scale: 76
    }
  },
  {
    id: 8,
    name: '锦江旅游',
    logo: 'https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?w=200',
    score: 78.6,
    orderCount: 610,
    income: 320000,
    avgPrice: 524,
    complaintRate: 3.5,
    rating: 4.3,
    dimensions: {
      service: 78,
      quality: 76,
      price: 82,
      innovation: 75,
      reputation: 80,
      scale: 72
    }
  }
]

const agencyList = ref(mockData)

const topThree = computed(() => agencyList.value.slice(0, 3))
const restList = computed(() => agencyList.value.slice(3))

const formatNumber = (num) => {
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万'
  }
  return num.toLocaleString()
}

const getScoreType = (score) => {
  if (score >= 90) return 'success'
  if (score >= 80) return 'primary'
  if (score >= 60) return 'warning'
  return 'info'
}

const getComplaintClass = (rate) => {
  if (rate <= 2) return 'complaint-low'
  if (rate <= 3) return 'complaint-medium'
  return 'complaint-high'
}

const initRadarChart = () => {
  if (!radarChartRef.value) return
  radarChart = echarts.init(radarChartRef.value)

  const topAgencies = agencyList.value.slice(0, 5)
  const indicators = [
    { name: '服务质量', max: 100 },
    { name: '产品品质', max: 100 },
    { name: '价格优势', max: 100 },
    { name: '创新能力', max: 100 },
    { name: '品牌口碑', max: 100 },
    { name: '规模实力', max: 100 }
  ]

  const colors = ['#667eea', '#67c23a', '#e6a23c', '#f56c6c', '#909399']

  const option = {
    tooltip: {
      trigger: 'item'
    },
    legend: {
      data: topAgencies.map(a => a.name),
      top: 0
    },
    radar: {
      indicator: indicators,
      center: ['50%', '55%'],
      radius: '65%',
      axisName: {
        color: '#606266'
      },
      splitArea: {
        areaStyle: {
          color: ['#fafafa', '#fff']
        }
      },
      axisLine: {
        lineStyle: {
          color: '#e4e7ed'
        }
      },
      splitLine: {
        lineStyle: {
          color: '#e4e7ed'
        }
      }
    },
    series: [
      {
        type: 'radar',
        data: topAgencies.map((agency, index) => ({
          value: Object.values(agency.dimensions),
          name: agency.name,
          itemStyle: {
            color: colors[index]
          },
          lineStyle: {
            width: 2,
            color: colors[index]
          },
          areaStyle: {
            color: colors[index],
            opacity: 0.1
          }
        }))
      }
    ]
  }

  radarChart.setOption(option)
}

const initHeatmapChart = () => {
  if (!heatmapChartRef.value) return
  heatmapChart = echarts.init(heatmapChartRef.value)

  const agencies = agencyList.value.map(a => a.name)
  const dimensions = ['订单量', '收入', '客单价', '投诉率(反向)', '评分', '综合得分']

  const data = []
  agencyList.value.forEach((agency, i) => {
    data.push([i, 0, Math.round(agency.orderCount / 30)])
    data.push([i, 1, Math.round(agency.income / 20000)])
    data.push([i, 2, Math.round(agency.avgPrice / 10)])
    data.push([i, 3, Math.round((10 - agency.complaintRate) * 10)])
    data.push([i, 4, Math.round(agency.rating * 20)])
    data.push([i, 5, Math.round(agency.score)])
  })

  const option = {
    tooltip: {
      position: 'top',
      formatter: (params) => {
        return `${agencies[params.data[0]]}<br/>${dimensions[params.data[1]]}: ${params.data[2]}`
      }
    },
    grid: {
      top: '10%',
      left: '15%',
      right: '5%',
      bottom: '15%'
    },
    xAxis: {
      type: 'category',
      data: agencies,
      axisLabel: {
        rotate: 30,
        interval: 0,
        color: '#606266'
      },
      axisLine: {
        lineStyle: {
          color: '#e4e7ed'
        }
      }
    },
    yAxis: {
      type: 'category',
      data: dimensions,
      axisLabel: {
        color: '#606266'
      },
      axisLine: {
        lineStyle: {
          color: '#e4e7ed'
        }
      }
    },
    visualMap: {
      min: 0,
      max: 100,
      calculable: true,
      orient: 'horizontal',
      left: 'center',
      bottom: '0%',
      inRange: {
        color: ['#e0f3ff', '#667eea', '#764ba2']
      }
    },
    series: [
      {
        type: 'heatmap',
        data: data,
        label: {
          show: true,
          color: '#333',
          fontSize: 12
        },
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowColor: 'rgba(0, 0, 0, 0.3)'
          }
        }
      }
    ]
  }

  heatmapChart.setOption(option)
}

const loadData = async () => {
  try {
    const res = await getAgencyRanking(selectedMonth.value)
    if (res.data) {
      agencyList.value = res.data.list || res.data
    }
  } catch (e) {
  }
  nextTick(() => {
    initRadarChart()
    initHeatmapChart()
  })
}

const handleResize = () => {
  radarChart?.resize()
  heatmapChart?.resize()
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  radarChart?.dispose()
  heatmapChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style lang="scss" scoped>
.agency-ranking-page {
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

.ranking-container {
  margin-bottom: 24px;
}

.top-three {
  display: flex;
  justify-content: center;
  align-items: flex-end;
  gap: 24px;
  margin-bottom: 32px;
  padding: 40px 0;
}

.top-card {
  background: #fff;
  border-radius: 16px;
  padding: 32px 24px;
  text-align: center;
  width: 280px;
  position: relative;
  transition: transform 0.3s, box-shadow 0.3s;

  &:hover {
    transform: translateY(-8px);
    box-shadow: 0 12px 32px rgba(0, 0, 0, 0.1);
  }

  &.top-1 {
    order: 2;
    transform: scale(1.05);
    background: linear-gradient(180deg, #fff 0%, #fef7e0 100%);
    box-shadow: 0 4px 20px rgba(246, 211, 101, 0.3);

    &:hover {
      transform: scale(1.05) translateY(-8px);
    }

    .top-rank {
      color: #f6d365;
    }
  }

  &.top-2 {
    order: 1;
    background: linear-gradient(180deg, #fff 0%, #f0f2f5 100%);
  }

  &.top-3 {
    order: 3;
    background: linear-gradient(180deg, #fff 0%, #f5efe6 100%);
  }
}

.top-rank {
  position: absolute;
  top: 16px;
  right: 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  color: #c0c4cc;

  .rank-text {
    font-size: 12px;
    margin-top: 2px;
  }
}

.top-avatar {
  margin-bottom: 16px;
  border: 4px solid #fff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.top-name {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 12px;
}

.top-score {
  margin-bottom: 20px;

  .score-value {
    font-size: 36px;
    font-weight: 600;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
    margin-right: 4px;
  }

  .score-label {
    font-size: 13px;
    color: #909399;
  }
}

.top-stats {
  display: flex;
  justify-content: space-around;
  padding-top: 16px;
  border-top: 1px solid #e4e7ed;
}

.top-stat {
  .stat-value {
    font-size: 18px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 4px;
  }

  .stat-label {
    font-size: 12px;
    color: #909399;
  }
}

.ranking-list {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
}

.list-header {
  display: grid;
  grid-template-columns: 80px 1fr 120px 100px 120px 120px 100px 150px;
  padding: 16px 20px;
  background: #fafafa;
  font-size: 14px;
  font-weight: 500;
  color: #909399;
  border-bottom: 1px solid #e4e7ed;
  align-items: center;
}

.list-item {
  display: grid;
  grid-template-columns: 80px 1fr 120px 100px 120px 120px 100px 150px;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
  font-size: 14px;
  color: #606266;
  align-items: center;
  transition: background 0.2s;

  &:hover {
    background: #f5f7fa;
  }

  &:last-child {
    border-bottom: none;
  }
}

.list-rank {
  font-weight: 600;
  color: #909399;
}

.list-agency {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #303133;
  font-weight: 500;
}

.complaint-low {
  color: #67c23a;
  font-weight: 500;
}

.complaint-medium {
  color: #e6a23c;
  font-weight: 500;
}

.complaint-high {
  color: #f56c6c;
  font-weight: 500;
}

.chart-card,
.heatmap-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 24px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 20px;
}

.chart-container {
  width: 100%;
  height: 400px;

  &.heatmap {
    height: 350px;
  }
}
</style>
