/**
 * 演示模式本地内存适配器
 * 仅当用户在登录页主动点击「进入演示模式」时启用，所有接口返回与真实后端完全一致的结构。
 */

function nowStr() {
  const d = new Date()
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
}

function calcStatus(beginDate, endDate) {
  const today = nowStr().slice(0, 10)
  if (beginDate && beginDate > today) return '未开班'
  if (endDate && endDate < today) return '已结课'
  return '已开班'
}

const state = {
  nextId: 100,
  depts: [
    { id: 1, name: '教研中心', createTime: '2026-01-12 09:30:00', updateTime: '2026-10-18 14:20:00' },
    { id: 2, name: '学工运营部', createTime: '2026-01-12 09:35:00', updateTime: '2026-10-20 11:05:00' },
    { id: 3, name: '招生咨询部', createTime: '2026-02-01 10:00:00', updateTime: '2026-10-25 16:45:00' },
    { id: 4, name: '就业发展部', createTime: '2026-02-15 10:15:00', updateTime: '2026-11-01 09:50:00' },
    { id: 5, name: '综合行政部', createTime: '2026-03-01 11:00:00', updateTime: '2026-11-02 15:10:00' }
  ],
  emps: [
    {
      id: 1, username: 'admin', name: '林知远', gender: 1, phone: '13800138001',
      job: 4, salary: 18500, image: '', entryDate: '2024-03-01', deptId: 1,
      createTime: '2024-03-01 09:00:00', updateTime: '2026-11-06 18:10:00',
      exprList: [
        { id: 1, empId: 1, begin: '2020-07-01', end: '2024-02-20', company: '星辰云科技', job: '高级后端架构师' }
      ]
    },
    {
      id: 2, username: 'chenmo', name: '陈墨', gender: 1, phone: '13800138002',
      job: 2, salary: 15200, image: '', entryDate: '2024-06-15', deptId: 1,
      createTime: '2024-06-15 09:30:00', updateTime: '2026-11-05 16:22:00',
      exprList: [
        { id: 2, empId: 2, begin: '2021-04-01', end: '2024-05-30', company: '极光数科', job: 'Java 技术专家' }
      ]
    },
    {
      id: 3, username: 'suwan', name: '苏晚晴', gender: 2, phone: '13800138003',
      job: 1, salary: 11200, image: '', entryDate: '2024-09-10', deptId: 2,
      createTime: '2024-09-10 10:00:00', updateTime: '2026-11-05 11:40:00',
      exprList: []
    },
    {
      id: 4, username: 'zhouhang', name: '周行知', gender: 1, phone: '13800138004',
      job: 2, salary: 16000, image: '', entryDate: '2025-01-08', deptId: 1,
      createTime: '2025-01-08 09:15:00', updateTime: '2026-11-04 17:05:00',
      exprList: []
    },
    {
      id: 5, username: 'xuyu', name: '许语桐', gender: 2, phone: '13800138005',
      job: 3, salary: 13800, image: '', entryDate: '2025-02-20', deptId: 2,
      createTime: '2025-02-20 09:40:00', updateTime: '2026-11-04 10:15:00',
      exprList: []
    },
    {
      id: 6, username: 'guojing', name: '郭景澄', gender: 1, phone: '13800138006',
      job: 5, salary: 10500, image: '', entryDate: '2025-05-12', deptId: 3,
      createTime: '2025-05-12 10:20:00', updateTime: '2026-11-03 14:30:00',
      exprList: []
    },
    {
      id: 7, username: 'shenyi', name: '沈依琳', gender: 2, phone: '13800138007',
      job: 1, salary: 11800, image: '', entryDate: '2025-07-01', deptId: 2,
      createTime: '2025-07-01 09:00:00', updateTime: '2026-11-02 16:00:00',
      exprList: []
    },
    {
      id: 8, username: 'heming', name: '何明轩', gender: 1, phone: '13800138008',
      job: 5, salary: 9800, image: '', entryDate: '2025-09-18', deptId: 4,
      createTime: '2025-09-18 11:10:00', updateTime: '2026-11-01 13:45:00',
      exprList: []
    }
  ],
  clazzs: [
    {
      id: 1, name: '2026 秋季 Java 全栈精英 01 期', room: '云墨楼 A-302',
      beginDate: '2026-09-01', endDate: '2027-02-28', masterId: 3, subject: 1,
      createTime: '2026-08-15 10:00:00', updateTime: '2026-11-05 15:20:00'
    },
    {
      id: 2, name: '2026 前端架构与工程化 02 期', room: '云墨楼 B-205',
      beginDate: '2026-10-10', endDate: '2027-03-15', masterId: 7, subject: 2,
      createTime: '2026-09-20 14:10:00', updateTime: '2026-11-04 11:10:00'
    },
    {
      id: 3, name: '2026 Python 与 AI 应用实战班', room: '云墨楼 A-401',
      beginDate: '2026-12-20', endDate: '2027-05-20', masterId: 3, subject: 4,
      createTime: '2026-10-28 09:40:00', updateTime: '2026-11-06 09:30:00'
    },
    {
      id: 4, name: '2026 春季 Go 云原生特训营', room: '云墨楼 C-108',
      beginDate: '2026-03-01', endDate: '2026-08-30', masterId: 7, subject: 5,
      createTime: '2026-02-10 11:00:00', updateTime: '2026-09-01 18:00:00'
    }
  ],
  students: [
    {
      id: 1, name: '陆子昂', no: 'YM20260901', gender: 1, phone: '13911002201',
      idCard: '310104200105121234', isCollege: 1, address: '上海市徐汇区漕河泾',
      degree: 4, graduationDate: '2026-06-30', clazzId: 1, violationCount: 0, violationScore: 0,
      createTime: '2026-09-01 09:00:00', updateTime: '2026-11-05 10:15:00'
    },
    {
      id: 2, name: '温若溪', no: 'YM20260902', gender: 2, phone: '13911002202',
      idCard: '330106200208194521', isCollege: 1, address: '浙江省杭州市西湖区',
      degree: 5, graduationDate: '2026-06-30', clazzId: 1, violationCount: 0, violationScore: 0,
      createTime: '2026-09-01 09:12:00', updateTime: '2026-11-04 16:40:00'
    },
    {
      id: 3, name: '顾景明', no: 'YM20260903', gender: 1, phone: '13911002203',
      idCard: '320102200011033318', isCollege: 0, address: '江苏省南京市鼓楼区',
      degree: 3, graduationDate: '2023-06-30', clazzId: 1, violationCount: 1, violationScore: 2,
      createTime: '2026-09-02 10:25:00', updateTime: '2026-11-06 14:12:00'
    },
    {
      id: 4, name: '唐诗语', no: 'YM20261001', gender: 2, phone: '13911002204',
      idCard: '440305200203218824', isCollege: 1, address: '广东省深圳市南山区',
      degree: 4, graduationDate: '2026-06-30', clazzId: 2, violationCount: 0, violationScore: 0,
      createTime: '2026-10-10 08:50:00', updateTime: '2026-11-03 11:30:00'
    },
    {
      id: 5, name: '宋泽宇', no: 'YM20261002', gender: 1, phone: '13911002205',
      idCard: '110108200107154410', isCollege: 1, address: '北京市海淀区中关村',
      degree: 4, graduationDate: '2025-06-30', clazzId: 2, violationCount: 2, violationScore: 5,
      createTime: '2026-10-10 09:05:00', updateTime: '2026-11-05 17:50:00'
    },
    {
      id: 6, name: '江清韵', no: 'YM20261201', gender: 2, phone: '13911002206',
      idCard: '510107200304116629', isCollege: 1, address: '四川省成都市武侯区',
      degree: 5, graduationDate: '2027-06-30', clazzId: 3, violationCount: 0, violationScore: 0,
      createTime: '2026-10-29 14:00:00', updateTime: '2026-11-06 09:20:00'
    },
    {
      id: 7, name: '梁嘉禾', no: 'YM20260301', gender: 1, phone: '13911002207',
      idCard: '420106199912082217', isCollege: 0, address: '湖北省武汉市武昌区',
      degree: 3, graduationDate: '2022-06-30', clazzId: 4, violationCount: 0, violationScore: 0,
      createTime: '2026-03-01 09:30:00', updateTime: '2026-08-30 15:00:00'
    }
  ],
  logs: [
    {
      id: 1001, operateEmpId: 1, operateEmpName: '林知远',
      operateTime: '2026-12-05 18:40:12',
      className: 'com.yunmo.edu.controller.ClazzController',
      methodName: 'addClazz',
      methodParams: '[{"name":"2026 Python 与 AI 应用实战班","room":"云墨楼 A-401"}]',
      returnValue: '{"code":1,"msg":"success","data":null}',
      costTime: 18
    },
    {
      id: 1002, operateEmpId: 5, operateEmpName: '许语桐',
      operateTime: '2026-12-05 17:12:45',
      className: 'com.yunmo.edu.controller.StudentController',
      methodName: 'updateViolation',
      methodParams: '[5, 3]',
      returnValue: '{"code":1,"msg":"success","data":null}',
      costTime: 12
    },
    {
      id: 1003, operateEmpId: 1, operateEmpName: '林知远',
      operateTime: '2026-12-05 15:05:31',
      className: 'com.yunmo.edu.controller.EmpController',
      methodName: 'update',
      methodParams: '[{"id":2,"name":"陈墨","salary":15200}]',
      returnValue: '{"code":1,"msg":"success","data":null}',
      costTime: 24
    },
    {
      id: 1004, operateEmpId: 3, operateEmpName: '苏晚晴',
      operateTime: '2026-12-04 16:33:09',
      className: 'com.yunmo.edu.controller.StudentController',
      methodName: 'save',
      methodParams: '[{"name":"江清韵","no":"YM20261201","clazzId":3}]',
      returnValue: '{"code":1,"msg":"success","data":null}',
      costTime: 15
    }
  ]
}

function appendLog(className, methodName, params) {
  state.logs.unshift({
    id: ++state.nextId + 1000,
    operateEmpId: 1,
    operateEmpName: '林知远',
    operateTime: nowStr(),
    className: `com.yunmo.edu.controller.${className}`,
    methodName,
    methodParams: JSON.stringify(params ?? []),
    returnValue: '{"code":1,"msg":"success"}',
    costTime: Math.floor(Math.random() * 22) + 6
  })
}

function enrichEmp(e) {
  const dept = state.depts.find((d) => d.id === Number(e.deptId))
  return { ...e, deptName: dept ? dept.name : '未分配' }
}

function enrichClazz(c) {
  const master = state.emps.find((e) => e.id === Number(c.masterId))
  return {
    ...c,
    masterName: master ? master.name : '待指派',
    status: calcStatus(c.beginDate, c.endDate)
  }
}

function enrichStudent(s) {
  const clazz = state.clazzs.find((c) => c.id === Number(s.clazzId))
  return { ...s, clazzName: clazz ? clazz.name : '未分班' }
}

function paginate(list, page = 1, pageSize = 10) {
  const p = Math.max(1, Number(page) || 1)
  const ps = Math.max(1, Number(pageSize) || 10)
  const start = (p - 1) * ps
  return { total: list.length, rows: list.slice(start, start + ps) }
}

const ok = (data = null) => ({ code: 1, msg: 'success', data })
const fail = (msg) => ({ code: 0, msg, data: null })

export async function handleMockRequest(config) {
  await new Promise((r) => setTimeout(r, 120))
  const method = (config.method || 'get').toUpperCase()
  const rawUrl = (config.url || '').replace(/^\/api/, '')
  const [path, queryStr] = rawUrl.split('?')
  const params = { ...(config.params || {}) }
  if (queryStr) {
    new URLSearchParams(queryStr).forEach((v, k) => {
      params[k] = v
    })
  }
  const body = typeof config.data === 'string' ? JSON.parse(config.data || '{}') : config.data || {}

  // 登录
  if (method === 'POST' && path === '/login') {
    return ok({ id: 1, username: body.username || 'admin', name: '林知远', token: 'demo-jwt-yunmo-edu-token' })
  }

  // 部门管理
  if (path === '/depts') {
    if (method === 'GET') {
      const sorted = [...state.depts].sort((a, b) => b.updateTime.localeCompare(a.updateTime))
      return ok(sorted)
    }
    if (method === 'POST') {
      if (!body.name?.trim()) return fail('部门名称不能为空')
      if (state.depts.some((d) => d.name === body.name.trim())) return fail(`'${body.name.trim()}' 已存在`)
      const now = nowStr()
      state.depts.unshift({ id: ++state.nextId, name: body.name.trim(), createTime: now, updateTime: now })
      appendLog('DeptController', 'add', body)
      return ok()
    }
    if (method === 'PUT') {
      const target = state.depts.find((d) => d.id === Number(body.id))
      if (!target) return fail('部门不存在')
      if (state.depts.some((d) => d.id !== target.id && d.name === body.name.trim())) {
        return fail(`'${body.name.trim()}' 已存在`)
      }
      target.name = body.name.trim()
      target.updateTime = nowStr()
      appendLog('DeptController', 'update', body)
      return ok()
    }
    if (method === 'DELETE') {
      const id = Number(params.id)
      state.depts = state.depts.filter((d) => d.id !== id)
      appendLog('DeptController', 'delete', { id })
      return ok()
    }
  }
  if (method === 'GET' && /^\/depts\/\d+$/.test(path)) {
    const id = Number(path.split('/')[2])
    return ok(state.depts.find((d) => d.id === id) || null)
  }

  // 班级管理
  if (path === '/clazzs/list' && method === 'GET') {
    return ok(state.clazzs.map(enrichClazz))
  }
  if (path === '/clazzs') {
    if (method === 'GET') {
      let list = state.clazzs.map(enrichClazz)
      if (params.name) list = list.filter((c) => c.name.toLowerCase().includes(String(params.name).toLowerCase()))
      if (params.begin) list = list.filter((c) => c.endDate >= params.begin)
      if (params.end) list = list.filter((c) => c.beginDate <= params.end)
      list.sort((a, b) => b.updateTime.localeCompare(a.updateTime))
      return ok(paginate(list, params.page, params.pageSize))
    }
    if (method === 'POST') {
      const now = nowStr()
      state.clazzs.unshift({
        ...body,
        id: ++state.nextId,
        masterId: body.masterId ? Number(body.masterId) : null,
        subject: Number(body.subject || 1),
        createTime: now,
        updateTime: now
      })
      appendLog('ClazzController', 'addClazz', body)
      return ok()
    }
    if (method === 'PUT') {
      const idx = state.clazzs.findIndex((c) => c.id === Number(body.id))
      if (idx === -1) return fail('班级不存在')
      state.clazzs[idx] = {
        ...state.clazzs[idx],
        ...body,
        masterId: body.masterId ? Number(body.masterId) : null,
        subject: Number(body.subject || 1),
        updateTime: nowStr()
      }
      appendLog('ClazzController', 'update', body)
      return ok()
    }
  }
  if (/^\/clazzs\/\d+$/.test(path)) {
    const id = Number(path.split('/')[2])
    if (method === 'GET') {
      const item = state.clazzs.find((c) => c.id === id)
      return ok(item ? enrichClazz(item) : null)
    }
    if (method === 'DELETE') {
      state.clazzs = state.clazzs.filter((c) => c.id !== id)
      appendLog('ClazzController', 'deleteById', { id })
      return ok()
    }
  }

  // 学员管理
  if (path === '/students') {
    if (method === 'GET') {
      let list = state.students.map(enrichStudent)
      if (params.name) list = list.filter((s) => s.name.toLowerCase().includes(String(params.name).toLowerCase()))
      if (params.degree) list = list.filter((s) => s.degree === Number(params.degree))
      if (params.clazzId) list = list.filter((s) => s.clazzId === Number(params.clazzId))
      list.sort((a, b) => b.updateTime.localeCompare(a.updateTime))
      return ok(paginate(list, params.page, params.pageSize))
    }
    if (method === 'POST') {
      const now = nowStr()
      state.students.unshift({
        ...body,
        id: ++state.nextId,
        gender: Number(body.gender || 1),
        isCollege: Number(body.isCollege ?? 1),
        degree: Number(body.degree || 4),
        clazzId: body.clazzId ? Number(body.clazzId) : null,
        violationCount: 0,
        violationScore: 0,
        createTime: now,
        updateTime: now
      })
      appendLog('StudentController', 'save', body)
      return ok()
    }
    if (method === 'PUT') {
      const idx = state.students.findIndex((s) => s.id === Number(body.id))
      if (idx === -1) return fail('学员不存在')
      state.students[idx] = {
        ...state.students[idx],
        ...body,
        gender: Number(body.gender || 1),
        isCollege: Number(body.isCollege ?? 1),
        degree: Number(body.degree || 4),
        clazzId: body.clazzId ? Number(body.clazzId) : null,
        updateTime: nowStr()
      }
      appendLog('StudentController', 'update', body)
      return ok()
    }
  }
  if (method === 'PUT' && /^\/students\/violation\/\d+\/\d+$/.test(path)) {
    const [, , , idStr, scoreStr] = path.split('/')
    const s = state.students.find((item) => item.id === Number(idStr))
    if (!s) return fail('学员不存在')
    s.violationCount = (s.violationCount || 0) + 1
    s.violationScore = (s.violationScore || 0) + Number(scoreStr)
    s.updateTime = nowStr()
    appendLog('StudentController', 'updateViolation', [Number(idStr), Number(scoreStr)])
    return ok()
  }
  if (/^\/students\/[\d,]+$/.test(path)) {
    const seg = path.split('/')[2]
    if (method === 'GET') {
      const item = state.students.find((s) => s.id === Number(seg))
      return ok(item ? enrichStudent(item) : null)
    }
    if (method === 'DELETE') {
      const ids = seg.split(',').map(Number)
      state.students = state.students.filter((s) => !ids.includes(s.id))
      appendLog('StudentController', 'deleteByIds', ids)
      return ok()
    }
  }

  // 员工管理
  if (path === '/emps/list' && method === 'GET') {
    return ok(state.emps.map(enrichEmp))
  }
  if (path === '/emps/updatePwd' && method === 'PUT') {
    if (!body.oldPwd || !body.newPwd) return fail('请完整填写旧密码与新密码')
    return ok()
  }
  if (path === '/emps') {
    if (method === 'GET') {
      let list = state.emps.map(enrichEmp)
      if (params.name) list = list.filter((e) => e.name.toLowerCase().includes(String(params.name).toLowerCase()))
      if (params.gender) list = list.filter((e) => e.gender === Number(params.gender))
      if (params.begin && params.end) {
        list = list.filter((e) => e.entryDate >= params.begin && e.entryDate <= params.end)
      }
      list.sort((a, b) => b.updateTime.localeCompare(a.updateTime))
      return ok(paginate(list, params.page, params.pageSize))
    }
    if (method === 'POST') {
      if (state.emps.some((e) => e.username === body.username)) return fail(`'${body.username}' 已存在`)
      const now = nowStr()
      state.emps.unshift({
        ...body,
        id: ++state.nextId,
        gender: Number(body.gender || 1),
        job: Number(body.job || 2),
        deptId: body.deptId ? Number(body.deptId) : null,
        salary: body.salary ? Number(body.salary) : 10000,
        exprList: body.exprList || [],
        createTime: now,
        updateTime: now
      })
      appendLog('EmpController', 'save', body)
      return ok()
    }
    if (method === 'PUT') {
      const idx = state.emps.findIndex((e) => e.id === Number(body.id))
      if (idx === -1) return fail('员工不存在')
      state.emps[idx] = {
        ...state.emps[idx],
        ...body,
        gender: Number(body.gender || 1),
        job: Number(body.job || 2),
        deptId: body.deptId ? Number(body.deptId) : null,
        salary: body.salary ? Number(body.salary) : 10000,
        exprList: body.exprList || [],
        updateTime: nowStr()
      }
      appendLog('EmpController', 'update', body)
      return ok()
    }
    if (method === 'DELETE') {
      const ids = String(params.ids || '').split(',').filter(Boolean).map(Number)
      state.emps = state.emps.filter((e) => !ids.includes(e.id))
      appendLog('EmpController', 'delete', ids)
      return ok()
    }
  }
  if (method === 'GET' && /^\/emps\/\d+$/.test(path)) {
    const id = Number(path.split('/')[2])
    const emp = state.emps.find((e) => e.id === id)
    return ok(emp ? enrichEmp(emp) : null)
  }

  // 文件上传
  if (method === 'POST' && path === '/upload') {
    const svg = encodeURIComponent(
      `<svg xmlns="http://www.w3.org/2000/svg" width="96" height="96"><rect width="96" height="96" rx="16" fill="#356AE6"/><text x="50%" y="54%" dominant-baseline="middle" text-anchor="middle" fill="#fff" font-size="30" font-family="sans-serif" font-weight="600">YM</text></svg>`
    )
    return ok(`data:image/svg+xml,${svg}`)
  }

  // 报表统计
  if (method === 'GET' && path === '/report/empJobData') {
    const map = { 1: '班主任', 2: '讲师', 3: '学工主管', 4: '教研主管', 5: '咨询师' }
    const counts = {}
    state.emps.forEach((e) => {
      const key = map[e.job] || '其他'
      counts[key] = (counts[key] || 0) + 1
    })
    const entries = Object.entries(counts).sort((a, b) => a[1] - b[1])
    return ok({ jobList: entries.map(([k]) => k), dataList: entries.map(([, v]) => v) })
  }
  if (method === 'GET' && path === '/report/empGenderData') {
    const male = state.emps.filter((e) => e.gender === 1).length
    const female = state.emps.filter((e) => e.gender === 2).length
    return ok([
      { name: '男性员工', value: male },
      { name: '女性员工', value: female }
    ])
  }
  if (method === 'GET' && path === '/report/empDeptData') {
    const counts = {}
    state.emps.forEach((e) => {
      const d = state.depts.find((x) => x.id === e.deptId)
      const label = d ? d.name : '未分配'
      counts[label] = (counts[label] || 0) + 1
    })
    return ok(
      Object.entries(counts)
        .sort((a, b) => a[1] - b[1])
        .map(([name, value]) => ({ name, value }))
    )
  }
  if (method === 'GET' && path === '/report/studentDegreeData') {
    const map = { 1: '初中', 2: '高中', 3: '大专', 4: '本科', 5: '硕士', 6: '博士' }
    const counts = {}
    state.students.forEach((s) => {
      const label = map[s.degree] || '其他'
      counts[label] = (counts[label] || 0) + 1
    })
    return ok(Object.entries(counts).map(([name, value]) => ({ name, value })))
  }
  if (method === 'GET' && path === '/report/studentCountData') {
    const counts = {}
    state.students.forEach((s) => {
      const c = state.clazzs.find((x) => x.id === s.clazzId)
      const label = c ? c.name : '未分班'
      counts[label] = (counts[label] || 0) + 1
    })
    const entries = Object.entries(counts).sort((a, b) => a[1] - b[1])
    return ok({ clazzList: entries.map(([k]) => k), dataList: entries.map(([, v]) => v) })
  }

  // 操作日志
  if (method === 'GET' && path === '/log/page') {
    return ok(paginate(state.logs, params.page, params.pageSize))
  }

  return fail(`演示模式暂未匹配接口: ${method} ${path}`)
}
