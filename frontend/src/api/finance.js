import request from '@/utils/request'

export function getMonthlyPerformance(params) {
  return request({
    url: '/finance/monthly-performance',
    method: 'get',
    params
  })
}

export function getAgencyRanking(month) {
  return request({
    url: '/finance/agency-ranking',
    method: 'get',
    params: { month }
  })
}

export function generateReport(month) {
  return request({
    url: '/finance/generate-report',
    method: 'post',
    data: { month }
  })
}

export function getAgencyStats(year) {
  return request({
    url: '/finance/agency-stats',
    method: 'get',
    params: { year }
  })
}
