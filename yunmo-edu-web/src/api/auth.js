import { request } from './request'

export function loginApi(data) {
  return request({ url: '/login', method: 'post', data, forceReal: true })
}

export function updatePwdApi(data) {
  return request({ url: '/emps/updatePwd', method: 'put', data })
}
