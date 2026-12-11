import { reactive, readonly } from 'vue'

const TOKEN_KEY = 'token'
const USER_KEY = 'user'

function readStoredUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch {
    return null
  }
}

const state = reactive({
  token: localStorage.getItem(TOKEN_KEY) || '',
  user: readStoredUser()
})

// 接收成员乙 POST /api/auth/login 返回的 { token, user }。
function login({ token, user }) {
  if (!token || !user) throw new Error('登录响应缺少 token 或 user')
  state.token = token
  state.user = user
  localStorage.setItem(TOKEN_KEY, token)
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

// 个人资料保存成功后同步导航栏显示。
function updateUser(user) {
  state.user = user
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

function logout() {
  state.token = ''
  state.user = null
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

export function useAuth() {
  return {
    auth: readonly(state),
    login,
    updateUser,
    logout
  }
}