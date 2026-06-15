import request from '@/utils/request'

export function getTaskList(params) {
  return request({
    url: '/tour/tasks',
    method: 'get',
    params
  })
}

export function getTaskDetail(id) {
  return request({
    url: '/tour/tasks/' + id,
    method: 'get'
  })
}

export function acceptTask(id) {
  return request({
    url: '/tour/tasks/' + id + '/accept',
    method: 'post'
  })
}

export function checkIn(data) {
  return request({
    url: '/tour/check-in',
    method: 'post',
    data
  })
}

export function publishDynamic(data) {
  return request({
    url: '/tour/dynamics',
    method: 'post',
    data
  })
}

export function getTaskProgress(id) {
  return request({
    url: '/tour/tasks/' + id + '/progress',
    method: 'get'
  })
}

export function completeTask(id) {
  return request({
    url: '/tour/tasks/' + id + '/complete',
    method: 'post'
  })
}
