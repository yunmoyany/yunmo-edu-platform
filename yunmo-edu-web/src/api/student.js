import { request } from './request'

export function pageStudentsApi(params) {
  return request({ url: '/students', method: 'get', params })
}

export function getStudentApi(id) {
  return request({ url: `/students/${id}`, method: 'get' })
}

export function createStudentApi(data) {
  return request({ url: '/students', method: 'post', data })
}

export function updateStudentApi(data) {
  return request({ url: '/students', method: 'put', data })
}

export function deleteStudentsApi(ids) {
  const idPath = Array.isArray(ids) ? ids.join(',') : String(ids)
  return request({ url: `/students/${idPath}`, method: 'delete' })
}

export function recordViolationApi(id, score) {
  return request({ url: `/students/violation/${id}/${score}`, method: 'put' })
}
