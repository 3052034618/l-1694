<template>
  <div class="dashboard-page">
    <div class="page-header">
      <h2 class="page-title">财务概览</h2>
      <div class="header-actions">
        <el-date-picker
          v-model="dateRange"
          type="monthrange"
          range-separator="至"
          start-placeholder="开始月份"
          end-placeholder="结束月份"
          value-format="YYYY-MM"
          size="default"
          @change="loadData"
        />
      </div>
    </div>

    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <div class="stat-card order-card">
          <div class="stat-icon">
            <el-icon size="32"><Document /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalOrders }}</div>
            <div class="stat-label">总订单量</div>
            <div class="stat-trend" :class="stats.orderGrowth >= 0 ? 'up' : 'down'">
              <el-icon><TrendCharts /></el-icon>
              {{ Math.abs(stats.orderGrowth) }}% 同比
            </div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card income-card">
          <div class="stat-icon">
            <el-icon size="32"><Money /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">
              <span class="unit">¥</span>
              {{ formatNumber(stats.totalIncome) }}
            </div>
            <div class="stat-label">总收入</div>
            <div class="stat-trend" :class="stats.incomeGrowth >= 0 ? 'up' : 'down'">
              <el-icon><TrendCharts /></el-icon>
              {{ Math.abs(stats.incomeGrowth) }}% 同比
            </div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card avg-card">
          <div class="stat-icon">
            <el-icon size="32"><DataAnalysis /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">
              <span class="unit">¥</span>
              {{ formatNumber(stats.avgPrice) }}
            </div>
            <div class="stat-label">平均客单价</div>
            <div class="stat-trend" :class="stats.priceGrowth >= 0 ? 'up' : 'down'">
              <el-icon><TrendCharts /></el-icon>
              {{ Math.abs(stats.priceGrowth) }}% 同比
            </div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card complaint-card">
          <div class="stat-icon">
            <el-icon size="32"><ChatDotRound /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.complaintRate }}%</div>
            <div class="stat-label">投诉率</div>
            <div class="stat-trend" :class="stats.complaintGrowth <= 0 ? 'up' : 'down'">
              <el-icon><TrendCharts /></el-icon>
              {{ Math.abs(stats.complaintGrowth) }}% 同比
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="16">
        <div class="chart-card">
          <h3 class="card-title">收入趋势</h3>
          <div ref="incomeChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <h3 class="card-title">旅行社排行</h3>
          <div class="ranking-list">
            <div
              v-for="(agency, index) in agencyRanking"
              :key="agency.id"
              class="ranking-item"
            >
              <div class="rank-num" :class="'rank-' + (index + 1)">{{ index + 1 }}</div>
              <div class="rank-info">
                <div class="rank-name">{{ agency.name }}</div>
                <div class="rank-bar">
                  <div class="rank-fill" :style="{ width: (agency.score / 100 * 100) + '%' }"></div>
                </div>
              </div>
              <div class="rank-score">{{ agency.score }}</div>
            </div>
          </div>
          <div class="view-more">
            <el-button type="primary" link @click="goToRanking">查看完整排行 →</el-button>
          </div>
        </div>
      </el-col>
    </el-row>

    <div class="chart-card">
      <h3 class="card-title">订单类型分布</h3>
      <div ref="orderTypeChartRef" class="chart-container pie-chart"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import {
  Document,
  Money,
  DataAnalysis,
  ChatDotRound,
  TrendCharts
} from '@element-plus/icons-vue'
import { getMonthlyPerformance, getAgencyStats } from '@/api/finance'

const router = useRouter()

const dateRange = ref(['2024-01', '2024-06'])
const incomeChartRef = ref(null)
const orderTypeChartRef = ref(null)
let incomeChart = null
let orderTypeChart = null

const stats = reactive({
  totalOrders: 12580,
  totalIncome: 6856000,
  avgPrice: 545,
  complaintRate: 2.3,
  orderGrowth: 15.6,
  incomeGrowth: 22.8,
  priceGrowth: 6.2,
  complaintGrowth: -8.5
})

const agencyRanking = ref([
  { id: 1, name: '中青旅', score: 95.2 },
  { id: 2, name: '国旅总社', score: 92.8 },
  { id: 3, name: '携程旅游', score: 90.5 },
  { id: 4, name: '康辉旅游', score: 88.3 },
  { id: 5, name: '众信旅游', score: 85.6 }
])

const mockIncomeData = [
  { month: '1月', income: 980000, orders: 1800 },
  { month: '2月', income: 1120000, orders: 2100 },
  { month: '3月', income: 1050000, orders: 1950 },
  { month: '4月', income: 1280000, orders: 2400 },
  { month: '5月', income: 1450000, orders: 2700 },
  { month: '6月', income: 976000, orders: 1630 }
]

const mockOrderTypes = [
  { name: '跟团游', value: 4520 },
  { name: '自由行', value: 3280 },
  { name: '定制游', value: 2680 },
  { name: '周边游', value: 2100 }
]

const formatNumber = (num) => {
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万'
  }
  return num.toLocaleString()
}

const initIncomeChart = () => {
  if (!incomeChartRef.value) return
  incomeChart = echarts.init(incomeChartRef.value)

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
      }
    },
    legend: {
      data: ['收入', '订单量'],
      top: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: mockIncomeData.map(d => d.month),
      axisLine: {
        lineStyle: {
          color: '#e4e7ed'
        }
      },
      axisLabel: {
        color: '#909399'
      }
    },
    yAxis: [
      {
        type: 'value',
        name: '收入(万元)',
        axisLine: {
          show: false
        },
        axisLabel: {
          color: '#909399',
          formatter: (value) => {
            return value / 10000
          }
        },
        splitLine: {
          lineStyle: {
            color: '#f0f0f0'
          }
        }
      },
      {
        type: 'value',
        name: '订单量',
        axisLine: {
          show: false
        },
        axisLabel: {
          color: '#909399'
        },
        splitLine: {
          show: false
        }
      }
    ],
    series: [
      {
        name: '收入',
        type: 'bar',
        data: mockIncomeData.map(d => d.income),
        barWidth: 30,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#667eea' },
            { offset: 1, color: '#764ba2' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      },
      {
        name: '订单量',
        type: 'line',
        yAxisIndex: 1,
        data: mockIncomeData.map(d => d.orders),
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: {
          color: '#67c23a',
          width: 2
        },
        itemStyle: {
          color: '#67c23a'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
            { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }
          ])
        }
      }
    ]
  }

  incomeChart.setOption(option)
}

const initOrderTypeChart = () => {
  if (!orderTypeChartRef.value) return
  orderTypeChart = echarts.init(orderTypeChartRef.value)

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '10%',
      top: 'center'
    },
    series: [
      {
        name: '订单类型',
        type: 'pie',
        radius: ['45%', '70%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 8,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 16,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: mockOrderTypes.map((item, index) => ({
          ...item,
          itemStyle: {
            color: ['#667eea', '#67c23a', '#e6a23c', '#f56c6c'][index]
          }
        }))
      }
    ]
  }

  orderTypeChart.setOption(option)
}

const loadData = async () => {
  try {
    const [perfRes, statsRes] = await Promise.all([
      getMonthlyPerformance({ start: dateRange.value[0], end: dateRange.value[1] }),
      getAgencyStats()
    ])
    if (perfRes.data) {
      Object.assign(stats, perfRes.data)
    }
    if (statsRes.data) {
      agencyRanking.value = statsRes.data.list || statsRes.data
    }
  } catch (e) {
  }
}

const goToRanking = () => {
  router.push('/finance/agency-ranking')
}

const handleResize = () => {
  incomeChart?.resize()
  orderTypeChart?.resize()
}

onMounted(() => {
  loadData()
  nextTick(() => {
    initIncomeChart()
    initOrderTypeChart()
  })
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  incomeChart?.dispose()
  orderTypeChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style lang="scss" scoped>
.dashboard-page {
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

.stats-row {
  margin-bottom: 24px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  transition: transform 0.3s, box-shadow 0.3s;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
  }

  &.order-card .stat-icon {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  }

  &.income-card .stat-icon {
    background: linear-gradient(135deg, #67c23a 0%, #95d475 100%);
  }

  &.avg-card .stat-icon {
    background: linear-gradient(135deg, #e6a23c 0%, #f0c78a 100%);
  }

  &.complaint-card .stat-icon {
    background: linear-gradient(135deg, #f56c6c 0%, #f89898 100%);
  }
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
  min-width: 0;
}

.stat-value {
  font-size: 26px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;

  .unit {
    font-size: 14px;
    font-weight: 400;
    margin-right: 2px;
  }
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 6px;
}

.stat-trend {
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 4px;

  &.up {
    color: #67c23a;
  }

  &.down {
    color: #f56c6c;
  }
}

.chart-card {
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
  height: 350px;

  &.pie-chart {
    height: 300px;
  }
}

.ranking-list {
  .ranking-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 0;
    border-bottom: 1px solid #f0f0f0;

    &:last-child {
      border-bottom: none;
    }
  }

  .rank-num {
    width: 28px;
    height: 28px;
    border-radius: 6px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 14px;
    font-weight: 600;
    color: #fff;
    flex-shrink: 0;

    &.rank-1 {
      background: linear-gradient(135deg, #f6d365 0%, #fda085 100%);
    }

    &.rank-2 {
      background: linear-gradient(135deg, #c0c4cc 0%, #909399 100%);
    }

    &.rank-3 {
      background: linear-gradient(135deg, #d4a574 0%, #b08d57 100%);
    }

    &:not(.rank-1):not(.rank-2):not(.rank-3) {
      background: #f0f0f0;
      color: #909399;
    }
  }

  .rank-info {
    flex: 1;
    min-width: 0;
  }

  .rank-name {
    font-size: 14px;
    color: #303133;
    margin-bottom: 6px;
  }

  .rank-bar {
    height: 6px;
    background: #f0f0f0;
    border-radius: 3px;
    overflow: hidden;
  }

  .rank-fill {
    height: 100%;
    background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
    border-radius: 3px;
    transition: width 0.5s;
  }

  .rank-score {
    font-size: 16px;
    font-weight: 600;
    color: #409eff;
    flex-shrink: 0;
  }
}

.view-more {
  text-align: center;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}
</style>
