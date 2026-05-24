const state = {
  sidebarCollapsed: false,
  breadcrumb: []
}

const mutations = {
  TOGGLE_SIDEBAR(state) {
    state.sidebarCollapsed = !state.sidebarCollapsed
  },
  SET_BREADCRUMB(state, breadcrumb) {
    state.breadcrumb = breadcrumb
  }
}

const actions = {
  toggleSidebar({ commit }) {
    commit('TOGGLE_SIDEBAR')
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}
