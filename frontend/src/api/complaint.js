import request from '@/utils/request'

export function submitComplaint(data) {
  return request({
    url: '/complaints',
    method: 'post',
    data
  })
}

export function getComplaintList(params) {
  return request({
    url: '/complaints',
    method: 'get',
    params
  })
}

export function getComplaintDetail(id) {
  return request({
    url: '/complaints/' + id,
    method: 'get'
  })
}

export function handleComplaint(id, handleContent) {
  return request({
    url: '/complaints/' + id + '/handle',
    method: 'post',
    data: { handleContent }
  })
}

export function confirmComplaint(id, satisfactionScore) {
  return request({
    url: '/complaints/' + id + '/confirm',
    method: 'post',
    data: { satisfactionScore }
  })
}

export function rateGuide(data) {
  return request({
    url: '/guide-ratings',
    method: 'post',
    data
  })
}
