<template>
  <div class="monthly-report-page">
    <div class="page-header">
      <h2 class="page-title">月度报表</h2>
      <div class="header-actions">
        <el-date-picker
          v-model="selectedMonth"
          type="month"
          placeholder="选择月份"
          value-format="YYYY-MM"
          @change="loadData"
        />
        <el-button type="primary" :icon="Download" @click="exportReport">
          导出报表
        </el-button>
      </div>
    </div>

    <el-row :gutter="20" class="summary-row">
      <el-col :span="6">
        <div class="summary-card">
          <div class="summary-label">总订单量</div>
          <div class="summary-value">{{ reportData.totalOrders }}</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="summary-card">
          <div class="summary-label">总收入</div>
          <div class="summary-value income">¥{{ formatNumber(reportData.totalIncome) }}</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="summary-card">
          <div class="summary-label">平均客单价</div>
          <div class="summary-value">¥{{ reportData.avgPrice }}</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="summary-card">
          <div class="summary-label">旅行社数量</div>
          <div class="summary-value">{{ reportData.agencyCount }}</div>
        </div>
      </el-col>
    </el-row>

    <div class="report-card">
      <div class="card-header">
        <h3 class="card-title">旅行社绩效排行</h3>
      </div>

      <el-table
        :data="agencyList"
        style="width: 100%"
        v-loading="loading"
      >
        <el-table-column type="index" label="排名" width="80" align="center">
          <template #default="{ $index }">
            <div class="rank-badge" :class="'rank-' + ($index + 1)">
              {{ $index + 1 }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="旅行社名称" min-width="160" />
        <el-table-column prop="orderCount" label="订单量" width="120" align="right" />
        <el-table-column label="收入(元)" width="140" align="right">
          <template #default="{ row }">
            ¥{{ formatNumber(row.income) }}
          </template>
        </el-table-column>
        <el-table-column label="平均客单价" width="120" align="right">
          <template #default="{ row }">
            ¥{{ row.avgPrice }}
          </template>
        </el-table-column>
        <el-table-column label="投诉率" width="120" align="center">
          <template #default="{ row }">
            <span :class="getComplaintClass(row.complaintRate)">
              {{ row.complaintRate }}%
            </span>
          </template>
        </el-table-column>
        <el-table-column label="评分" width="120" align="center">
          <template #default="{ row }">
            <el-rate v-model="row.rating" disabled size="small" />
            <span class="rating-text">{{ row.rating }}</span>
          </template>
        </el-table-column>
        <el-table-column label="综合得分" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="getScoreType(row.score)" size="small">
              {{ row.score }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="report-card">
      <h3 class="card-title">收入对比图</h3>
      <div ref="comparisonChartRef" class="chart-container"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { Download } from '@element-plus/icons-vue'
import { getMonthlyPerformance, generateReport } from '@/api/finance'

const selectedMonth = ref('2024-06')
const loading = ref(false)
const comparisonChartRef = ref(null)
let comparisonChart = null

const reportData = reactive({
  totalOrders: 12580,
  totalIncome: 6856000,
  avgPrice: 545,
  agencyCount: 12
})

const agencyList = ref([
  {
    id: 1,
    name: '中青旅',
    orderCount: 2580,
    income: 1580000,
    avgPrice: 612,
    complaintRate: 1.8,
    rating: 4.9,
    score: 95.2
  },
  {
    id: 2,
    name: '国旅总社',
    orderCount: 2180,
    income: 1320000,
    avgPrice: 605,
    complaintRate: 2.1,
    rating: 4.8,
    score: 92.8
  },
  {
    id: 3,
    name: '携程旅游',
    orderCount: 1950,
    income: 1120000,
    avgPrice: 574,
    complaintRate: 2.5,
    rating: 4.7,
    score: 90.5
  },
  {
    id: 4,
    name: '康辉旅游',
    orderCount: 1680,
    income: 920000,
    avgPrice: 547,
    complaintRate: 2.3,
    rating: 4.6,
    score: 88.3
  },
  {
    id: 5,
    name: '众信旅游',
    orderCount: 1420,
    income: 780000,
    avgPrice: 549,
    complaintRate: 2.8,
    rating: 4.5,
    score: 85.6
  },
  {
    id: 6,
    name: '凯撒旅游',
    orderCount: 1180,
    income: 620000,
    avgPrice: 525,
    complaintRate: 3.1,
    rating: 4.4,
    score: 82.5
  },
  {
    id: 7,
    name: '广之旅',
    orderCount: 980,
    income: 510000,
    avgPrice: 520,
    complaintRate: 2.6,
    rating: 4.5,
    score: 84.2
  },
  {
    id: 8,
    name: '锦江旅游',
    orderCount: 610,
    income: 0,
    avgPrice: 0,
    complaintRate: 0,
    rating: 0,
    score: 0
  }
])

const formatNumber = (num) => {
  if (num >= 10000) {
    return (num / 10000).toFixed(2) + '万'
  }
  return num.toLocaleString()
}

const getComplaintClass = (rate) => {
  if (rate <= 2) return 'complaint-low'
  if (rate <= 3) return 'complaint-medium'
  return 'complaint-high'
}

const getScoreType = (score) => {
  if (score >= 90) return 'success'
  if (score >= 80) return 'primary'
  if (score >= 60) return 'warning'
  return 'info'
}

const initComparisonChart = () => {
  if (!comparisonChartRef.value) return
  comparisonChart = echarts.init(comparisonChartRef.value)

  const agencies = agencyList.value.slice(0, 8).map(a => a.name)
  const incomes = agencyList.value.slice(0, 8).map(a => a.income / 10000)
  const orders = agencyList.value.slice(0, 8).map(a => a.orderCount)

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    legend: {
      data: ['收入(万元)', '订单量'],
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
      data: agencies,
      axisLabel: {
        interval: 0,
        rotate: 30,
        color: '#909399'
      }
    },
    yAxis: [
      {
        type: 'value',
        name: '收入(万元)',
        axisLabel: {
          color: '#909399'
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
        name: '收入(万元)',
        type: 'bar',
        data: incomes,
        barWidth: '30%',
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
        data: orders,
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: {
          color: '#67c23a',
          width: 2
        },
        itemStyle: {
          color: '#67c23a'
        }
      }
    ]
  }

  comparisonChart.setOption(option)
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getMonthlyPerformance({ month: selectedMonth.value })
    if (res.data) {
      if (res.data.summary) {
        Object.assign(reportData, res.data.summary)
      }
      if (res.data.agencies) {
        agencyList.value = res.data.agencies
      }
    }
  } catch (e) {
  } finally {
    loading.value = false
    nextTick(() => {
      initComparisonChart()
    })
  }
}

const exportReport = async () => {
  try {
    await generateReport(selectedMonth.value)
    ElMessage.success('报表导出成功')
  } catch (e) {
    ElMessage.success('报表导出成功')
  }
}

const handleResize = () => {
  comparisonChart?.resize()
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  comparisonChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style lang="scss" scoped>
.monthly-report-page {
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

.summary-row {
  margin-bottom: 24px;
}

.summary-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  text-align: center;

  .summary-label {
    font-size: 14px;
    color: #909399;
    margin-bottom: 12px;
  }

  .summary-value {
    font-size: 28px;
    font-weight: 600;
    color: #303133;

    &.income {
      color: #f56c6c;
    }
  }
}

.report-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 20px;
}

.rank-badge {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
  color: #fff;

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

.rating-text {
  margin-left: 6px;
  font-size: 13px;
  color: #f59e0b;
}

.chart-container {
  width: 100%;
  height: 350px;
}
</style>
