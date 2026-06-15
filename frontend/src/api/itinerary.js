import request from '@/utils/request'

export function generateItinerary(data) {
  return request({
    url: '/itinerary/plans/generate',
    method: 'post',
    data
  })
}

export function savePlan(data) {
  return request({
    url: '/itinerary/plans/save',
    method: 'post',
    data
  })
}

export function getPlanDetail(id) {
  return request({
    url: '/itinerary/plans/' + id,
    method: 'get'
  })
}

export function getMyPlans() {
  return request({
    url: '/itinerary/plans/my',
    method: 'get'
  })
}

export function confirmPlan(id) {
  return request({
    url: '/itinerary/plans/' + id + '/confirm',
    method: 'post'
  })
}
