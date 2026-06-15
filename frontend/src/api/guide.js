import request from '@/utils/request'

export function getGuideList(params) {
  return request({
    url: '/guides',
    method: 'get',
    params
  })
}

export function getGuideDetail(id) {
  return request({
    url: '/guides/' + id,
    method: 'get'
  })
}

export function getTopGuides(limit) {
  return request({
    url: '/guides/top',
    method: 'get',
    params: { limit }
  })
}

export function getGuideTasks(params) {
  return request({
    url: '/guide/tasks',
    method: 'get',
    params
  })
}

export function getGuideTaskDetail(id) {
  return request({
    url: '/guide/tasks/' + id,
    method: 'get'
  })
}

export function claimTask(id) {
  return request({
    url: '/guide/tasks/' + id + '/claim',
    method: 'post'
  })
}

export function checkIn(taskId, location) {
  return request({
    url: '/guide/tasks/' + taskId + '/checkin',
    method: 'post',
    data: { location }
  })
}

export function publishDynamic(taskId, data) {
  return request({
    url: '/guide/tasks/' + taskId + '/dynamics',
    method: 'post',
    data
  })
}

export function getGuideRatings(params) {
  return request({
    url: '/guide/ratings',
    method: 'get',
    params
  })
}

export function replyRating(id, reply) {
  return request({
    url: '/guide/ratings/' + id + '/reply',
    method: 'post',
    data: { reply }
  })
}

export function addGuide(data) {
  return request({
    url: '/guides',
    method: 'post',
    data
  })
}

export function assignGuideTask(guideId, taskId) {
  return request({
    url: '/guides/' + guideId + '/tasks',
    method: 'post',
    data: { taskId }
  })
}
