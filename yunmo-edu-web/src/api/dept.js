import { request } from './request'

export function listDeptsApi() {
  return request({ url: '/depts', method: 'get' })
}

export function getDeptApi(id) {
  return request({ url: `/depts/${id}`, method: 'get' })
}

export function createDeptApi(data) {
  return request({ url: '/depts', method: 'post', data })
}

export function updateDeptApi(data) {
  return request({ url: '/depts', method: 'put', data })
}

export function deleteDeptApi(id) {
  return request({ url: '/depts', method: 'delete', params: { id } })
}
