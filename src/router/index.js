import Vue from 'vue'
import VueRouter from 'vue-router'
import RouterViewWrapper from '@/components/layout/RouterViewWrapper.vue'

Vue.use(VueRouter)

export const constantRoutes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue'),
    meta: { title: '登录', hidden: true }
  },
  {
    path: '/',
    component: () => import('@/components/layout/MainLayout.vue'),
    redirect: '/portal',
    children: [
      {
        path: '/portal',
        name: 'Portal',
        component: () => import('@/views/portal/Portal.vue'),
        meta: { title: '门户首页', icon: 'layui-icon-home', roles: ['admin', 'departmentmanager', 'projectmanager', 'staff'] }
      },
      {
        path: '/completed-tasks',
        name: 'CompletedTasks',
        component: () => import('@/views/portal/CompletedTasks.vue'),
        meta: { title: '已完成任务', hidden: true }
      },
      {
        path: '/cost',
        component: RouterViewWrapper,
        redirect: '/cost/first-payment',
        meta: { title: '成本管理', icon: 'layui-icon-money', roles: ['admin', 'departmentmanager', 'projectmanager', 'staff'] },
        children: [
          {
            path: 'first-payment',
            name: 'FirstPayment',
            component: () => import('@/views/cost/FirstPayment.vue'),
            meta: { title: '收款管理', roles: ['admin', 'departmentmanager', 'projectmanager', 'staff'] }
          },
          {
            path: 'cost-tracking',
            name: 'CostTracking',
            component: () => import('@/views/cost/CostTracking.vue'),
            meta: { title: '成本追踪', roles: ['admin', 'departmentmanager', 'projectmanager', 'staff'] }
          },
          {
            path: 'budget',
            name: 'Budget',
            component: () => import('@/views/cost/Budget.vue'),
            meta: { title: '预算制定', roles: ['admin', 'departmentmanager', 'projectmanager', 'staff'] }
          }
        ]
      },
      {
        path: '/document',
        component: RouterViewWrapper,
        redirect: '/document/category',
        meta: { title: '文档管理', icon: 'layui-icon-file', roles: ['admin', 'departmentmanager', 'projectmanager', 'staff'] },
        children: [
          {
            path: 'category',
            name: 'DocumentCategory',
            component: () => import('@/views/document/Category.vue'),
            meta: { title: '分类与管理', roles: ['admin', 'departmentmanager', 'projectmanager', 'staff'] }
          },
          {
            path: 'permission',
            name: 'DocumentPermission',
            component: () => import('@/views/document/Permission.vue'),
            meta: { title: '权限管理', roles: ['admin'] }
          }
        ]
      },
      {
        path: '/project',
        component: RouterViewWrapper,
        redirect: '/project/ledger',
        meta: { title: '项目管理', icon: 'layui-icon-project', roles: ['admin', 'departmentmanager', 'projectmanager', 'staff'] },
        children: [
          {
            path: 'communication',
            name: 'ProjectCommunication',
            component: () => import('@/views/project/Communication.vue'),
            meta: { title: '项目沟通协作', roles: ['admin', 'departmentmanager', 'projectmanager', 'staff'] }
          },
          {
            path: 'tracking',
            name: 'ProjectTracking',
            component: () => import('@/views/project/Tracking.vue'),
            meta: { title: '项目追踪', roles: ['admin', 'departmentmanager', 'projectmanager', 'staff'] }
          },
          {
            path: 'plan',
            name: 'ProjectPlan',
            component: () => import('@/views/project/Plan.vue'),
            meta: { title: '项目计划', roles: ['admin', 'departmentmanager', 'projectmanager', 'staff'] }
          },
          {
            path: 'team',
            name: 'ProjectTeam',
            component: () => import('@/views/project/Team.vue'),
            meta: { title: '项目团队', roles: ['admin', 'departmentmanager', 'projectmanager', 'staff'] }
          },
          {
            path: 'ledger',
            name: 'ProjectLedger',
            component: () => import('@/views/project/Ledger.vue'),
            meta: { title: '项目台账', roles: ['admin', 'departmentmanager', 'projectmanager', 'staff'] }
          }
        ]
      },
      {
        path: '/material',
        component: RouterViewWrapper,
        redirect: '/material/purchase',
        meta: { title: '物资管理', icon: 'layui-icon-goods', roles: ['admin', 'departmentmanager', 'projectmanager', 'staff'] },
        children: [
          {
            path: 'purchase',
            name: 'MaterialPurchase',
            component: () => import('@/views/material/Purchase.vue'),
            meta: { title: '物资采购', roles: ['admin', 'departmentmanager', 'projectmanager', 'staff'] }
          },
          {
            path: 'supplier',
            name: 'Supplier',
            component: () => import('@/views/material/Supplier.vue'),
            meta: { title: '供应商管理', roles: ['admin', 'departmentmanager', 'projectmanager', 'staff'] }
          }
        ]
      },
      {
        path: '/customer',
        component: RouterViewWrapper,
        redirect: '/customer/demand',
        meta: { title: '客户管理', icon: 'layui-icon-user', roles: ['admin', 'departmentmanager', 'projectmanager', 'staff'] },
        children: [
          {
            path: 'demand',
            name: 'CustomerDemand',
            component: () => import('@/views/customer/Demand.vue'),
            meta: { title: '需求管理', roles: ['admin', 'departmentmanager', 'projectmanager', 'staff'] }
          },
          {
            path: 'info',
            name: 'CustomerInfo',
            component: () => import('@/views/customer/Info.vue'),
            meta: { title: '信息管理', roles: ['admin', 'departmentmanager', 'projectmanager', 'staff'] }
          }
        ]
      },
      {
        path: '/settings',
        component: RouterViewWrapper,
        redirect: '/settings/user',
        meta: { title: '系统设置', icon: 'layui-icon-set', roles: ['admin'] },
        children: [
          {
            path: 'user',
            name: 'UserManagement',
            component: () => import('@/views/settings/User.vue'),
            meta: { title: '用户管理', roles: ['admin', 'departmentmanager', 'projectmanager', 'staff'] }
          },
          {
            path: 'role',
            name: 'RoleManagement',
            component: () => import('@/views/settings/Role.vue'),
            meta: { title: '角色管理', roles: ['admin'], hidden: true }
          },
          {
            path: 'department',
            name: 'DepartmentManagement',
            component: () => import('@/views/settings/Department.vue'),
            meta: { title: '部门管理', roles: ['admin', 'departmentmanager', 'projectmanager', 'staff'] }
          },
          {
            path: 'notification',
            name: 'Notification',
            component: () => import('@/views/settings/Notification.vue'),
            meta: { title: '通知中心', roles: ['admin', 'departmentmanager', 'projectmanager', 'staff'] }
          }
        ]
      }
    ]
  }
]

export const asyncRoutes = []

const router = new VueRouter({
  mode: 'hash',
  scrollBehavior: () => ({ y: 0 }),
  routes: constantRoutes
})

export default router
