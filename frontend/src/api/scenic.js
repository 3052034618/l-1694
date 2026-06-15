import request from '@/utils/request'

export function getScenicList(params) {
  return request({
    url: '/scenic-spots',
    method: 'get',
    params
  })
}

export function getScenicDetail(id) {
  return request({
    url: '/scenic-spots/' + id,
    method: 'get'
  })
}
