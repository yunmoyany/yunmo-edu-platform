const TOKEN_KEY = 'yunmo_edu_token'
const USER_KEY = 'yunmo_edu_user'
const DEMO_KEY = 'yunmo_edu_demo_mode'
const SIDEBAR_KEY = 'yunmo_edu_sidebar_collapsed'

export function getToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

export function getUser() {
  try {
    const raw = localStorage.getItem(USER_KEY)
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}

export function isDemoMode() {
  return localStorage.getItem(DEMO_KEY) === '1'
}

export function setAuthSession(loginInfo, demo = false) {
  localStorage.setItem(TOKEN_KEY, loginInfo.token || '')
  localStorage.setItem(
    USER_KEY,
    JSON.stringify({
      id: loginInfo.id,
      username: loginInfo.username,
      name: loginInfo.name
    })
  )
  if (demo) {
    localStorage.setItem(DEMO_KEY, '1')
  } else {
    localStorage.removeItem(DEMO_KEY)
  }
}

export function clearAuthSession() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
  localStorage.removeItem(DEMO_KEY)
}

export function getSidebarCollapsed() {
  return localStorage.getItem(SIDEBAR_KEY) === '1'
}

export function setSidebarCollapsed(collapsed) {
  localStorage.setItem(SIDEBAR_KEY, collapsed ? '1' : '0')
}
