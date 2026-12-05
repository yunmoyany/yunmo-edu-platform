import { request } from './request'

export function pageClazzsApi(params) {
  return request({ url: '/clazzs', method: 'get', params })
}

export function listClazzsApi() {
  return request({ url: '/clazzs/list', method: 'get' })
}

export function getClazzApi(id) {
  return request({ url: `/clazzs/${id}`, method: 'get' })
}

export function createClazzApi(data) {
  return request({ url: '/clazzs', method: 'post', data })
}

export function updateClazzApi(data) {
  return request({ url: '/clazzs', method: 'put', data })
}

export function deleteClazzApi(id) {
  return request({ url: `/clazzs/${id}`, method: 'delete' })
}
