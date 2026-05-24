import { login, getUserInfo } from '@/api'

const state = {
  token: localStorage.getItem('token') || '',
  userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null'),
  roles: []
}

const mutations = {
  SET_TOKEN(state, token) {
    state.token = token
    localStorage.setItem('token', token)
  },
  SET_USER_INFO(state, info) {
    state.userInfo = info
    state.roles = info ? info.roles : []
    localStorage.setItem('userInfo', JSON.stringify(info))
  },
  CLEAR_USER(state) {
    state.token = ''
    state.userInfo = null
    state.roles = []
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }
}

const actions = {
  async login({ commit }, credentials) {
    const res = await login(credentials)
    if (res.code === 0) {
      commit('SET_TOKEN', res.data.token)
      commit('SET_USER_INFO', res.data.userInfo)
    }
    return res
  },
  async getUserInfo({ commit }) {
    const res = await getUserInfo()
    if (res.code === 0) {
      commit('SET_USER_INFO', res.data)
    }
    return res
  },
  logout({ commit }) {
    commit('CLEAR_USER')
  }
}

const getters = {
  token: state => state.token,
  userInfo: state => state.userInfo,
  roles: state => state.roles,
  isLoggedIn: state => !!state.token
}

export default {
  namespaced: true,
  state,
  mutations,
  actions,
  getters
}
