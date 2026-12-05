import { request } from './request'

export function pageEmpsApi(params) {
  return request({ url: '/emps', method: 'get', params })
}

export function listEmpsApi() {
  return request({ url: '/emps/list', method: 'get' })
}

export function getEmpApi(id) {
  return request({ url: `/emps/${id}`, method: 'get' })
}

export function createEmpApi(data) {
  return request({ url: '/emps', method: 'post', data })
}

export function updateEmpApi(data) {
  return request({ url: '/emps', method: 'put', data })
}

export function deleteEmpsApi(ids) {
  const value = Array.isArray(ids) ? ids.join(',') : String(ids)
  return request({ url: '/emps', method: 'delete', params: { ids: value } })
}

export function uploadAvatarApi(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/upload',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
