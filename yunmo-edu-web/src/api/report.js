import { request } from './request'

export function getEmpJobDataApi() {
  return request({ url: '/report/empJobData', method: 'get' })
}

export function getEmpGenderDataApi() {
  return request({ url: '/report/empGenderData', method: 'get' })
}

export function getEmpDeptDataApi() {
  return request({ url: '/report/empDeptData', method: 'get' })
}

export function getStudentDegreeDataApi() {
  return request({ url: '/report/studentDegreeData', method: 'get' })
}

export function getStudentCountDataApi() {
  return request({ url: '/report/studentCountData', method: 'get' })
}
