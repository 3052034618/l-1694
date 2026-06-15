import request from '@/utils/request'

export function getOrderList(params) {
  return request({
    url: '/orders',
    method: 'get',
    params
  })
}

export function getOrderDetail(id) {
  return request({
    url: '/orders/' + id,
    method: 'get'
  })
}

export function createOrder(planId) {
  return request({
    url: '/orders',
    method: 'post',
    data: { planId }
  })
}

export function payOrder(id, payMethod) {
  return request({
    url: '/orders/' + id + '/pay',
    method: 'post',
    data: { payMethod }
  })
}

export function confirmOrder(id) {
  return request({
    url: '/orders/' + id + '/confirm',
    method: 'post'
  })
}

export function cancelOrder(id) {
  return request({
    url: '/orders/' + id + '/cancel',
    method: 'post'
  })
}

export function completeOrder(id) {
  return request({
    url: '/orders/' + id + '/complete',
    method: 'post'
  })
}
