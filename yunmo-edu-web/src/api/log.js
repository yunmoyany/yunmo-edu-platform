import { request } from './request'

export function pageLogsApi(params) {
  return request({ url: '/log/page', method: 'get', params })
}
