import Mock from './mock-adapter'

export { Mock }

const users = [
  {
    id: 1,
    username: 'admin',
    password: 'admin123',
    name: '系统管理员',
    avatar: '',
    roles: ['admin'],
    department: '信息技术部',
    phone: '13800000001',
    email: 'admin@company.com'
  },
  {
    id: 2,
    username: 'zhang',
    password: '123456',
    name: '张经理',
    avatar: '',
    roles: ['departmentmanager'],
    department: '项目管理部',
    phone: '13800000002',
    email: 'zhang@company.com'
  },
  {
    id: 3,
    username: 'wu',
    password: '123456',
    name: '吴经理',
    avatar: '',
    roles: ['projectmanager'],
    department: '项目管理部',
    phone: '13800000009',
    email: 'wu@company.com'
  },
  {
    id: 4,
    username: 'staff',
    password: '123456',
    name: '李员工',
    avatar: '',
    roles: ['staff'],
    department: '技术研发部',
    phone: '13800000003',
    email: 'li@company.com'
  }
]

export function loginMock(username, password) {
  const user = users.find(u => u.username === username && u.password === password)
  if (user) {
    const { password, ...userInfo } = user
    return {
      code: 0,
      message: '登录成功',
      data: {
        token: 'mock-token-' + user.id + '-' + Date.now(),
        userInfo
      }
    }
  }
  return { code: 401, message: '用户名或密码错误', data: null }
}

export function getUserInfoMock() {
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || 'null')
  if (userInfo) {
    return { code: 0, data: userInfo }
  }
  return { code: 401, message: '未登录', data: null }
}

export { users as mockUsers }
