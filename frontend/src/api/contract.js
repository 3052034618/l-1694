import request from '@/utils/request'

export function getContractList(params) {
  return request({
    url: '/contracts',
    method: 'get',
    params
  })
}

export function getContractDetail(id) {
  return request({
    url: '/contracts/' + id,
    method: 'get'
  })
}

export function createContract(orderId) {
  return request({
    url: '/contracts',
    method: 'post',
    data: { orderId }
  })
}

export function signContract(id, signature) {
  return request({
    url: '/contracts/' + id + '/sign',
    method: 'post',
    data: { signature }
  })
}

export function downloadContract(id) {
  return request({
    url: '/contracts/' + id + '/download',
    method: 'get',
    responseType: 'blob'
  })
}
