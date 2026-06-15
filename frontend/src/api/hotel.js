import request from '@/utils/request'

export function getHotelList(params) {
  return request({
    url: '/hotels',
    method: 'get',
    params
  })
}

export function getHotelDetail(id) {
  return request({
    url: '/hotels/' + id,
    method: 'get'
  })
}

export function getHotelRooms(hotelId) {
  return request({
    url: '/hotels/' + hotelId + '/rooms',
    method: 'get'
  })
}
