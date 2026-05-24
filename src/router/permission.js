import router from '@/router'
import store from '@/store'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'

NProgress.configure({ showSpinner: false })

const whiteList = ['/login']

router.beforeEach(async (to, from, next) => {
  NProgress.start()
  
  const hasToken = store.getters['user/token']
  
  if (hasToken) {
    if (to.path === '/login') {
      next({ path: '/' })
      NProgress.done()
    } else {
      const hasRoles = store.getters['user/roles'] && store.getters['user/roles'].length > 0
      if (hasRoles) {
        if (store.state.permission.routes.length === 0) {
          const { roles } = store.state.user.userInfo || {}
          await store.dispatch('permission/generateRoutes', roles || ['staff'])
        }
        next()
      } else {
        try {
          const userInfoRes = await store.dispatch('user/getUserInfo')
          const roles = userInfoRes.data?.roles || ['staff']
          await store.dispatch('permission/generateRoutes', roles)
          next({ ...to, replace: true })
        } catch (error) {
          await store.dispatch('user/logout')
          next(`/login?redirect=${to.path}`)
          NProgress.done()
        }
      }
    }
  } else {
    if (whiteList.indexOf(to.path) !== -1) {
      next()
    } else {
      next(`/login?redirect=${to.path}`)
      NProgress.done()
    }
  }
})

router.afterEach(() => {
  NProgress.done()
})
