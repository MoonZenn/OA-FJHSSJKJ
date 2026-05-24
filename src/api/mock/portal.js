const delay = (ms) => new Promise(resolve => setTimeout(resolve, ms))

const getRoleLevel = (role) => {
  if (role === 'admin') return 4
  if (role === 'departmentmanager') return 3
  if (role === 'projectmanager') return 2
  return 1
}

const statsMap = {
  admin: {
    runningProjects: 15,
    completedTasks: 42,
    pendingTasks: 8,
    meetings: 5
  },
  departmentmanager: {
    runningProjects: 12,
    completedTasks: 35,
    pendingTasks: 6,
    meetings: 4
  },
  projectmanager: {
    runningProjects: 8,
    completedTasks: 25,
    pendingTasks: 5,
    meetings: 3
  },
  staff: {
    runningProjects: 5,
    completedTasks: 28,
    pendingTasks: 5,
    meetings: 3
  }
}

const projectsMap = {
  admin: [
    { id: 1, name: '智慧园区管理系统', progress: 78, status: '进行中', statusClass: 'primary' },
    { id: 2, name: '企业内部CRM系统', progress: 55, status: '进行中', statusClass: 'primary' },
    { id: 3, name: '财务报销系统', progress: 92, status: '即将完成', statusClass: 'success' },
    { id: 4, name: '人力资源平台', progress: 30, status: '刚启动', statusClass: 'info' }
  ],
  departmentmanager: [
    { id: 1, name: '智慧园区管理系统', progress: 78, status: '进行中', statusClass: 'primary' },
    { id: 2, name: '企业内部CRM系统', progress: 55, status: '进行中', statusClass: 'primary' },
    { id: 3, name: '财务报销系统', progress: 92, status: '即将完成', statusClass: 'success' }
  ],
  projectmanager: [
    { id: 1, name: '智慧园区管理系统', progress: 78, status: '进行中', statusClass: 'primary' },
    { id: 2, name: '财务报销系统', progress: 92, status: '即将完成', statusClass: 'success' }
  ],
  staff: [
    { id: 1, name: '智慧园区管理系统', progress: 78, status: '进行中', statusClass: 'primary' },
    { id: 2, name: '财务报销系统', progress: 92, status: '即将完成', statusClass: 'success' }
  ]
}

const tasksMap = {
  admin: [
    { id: 1, title: '完成项目需求文档', project: '智慧园区', deadline: '今日', priority: '紧急', priorityClass: 'danger', completed: false },
    { id: 2, title: '审核技术方案', project: 'CRM系统', deadline: '明日', priority: '重要', priorityClass: 'warning', completed: false },
    { id: 3, title: '整理会议纪要', project: '财务系统', deadline: '后天', priority: '普通', priorityClass: 'info', completed: false },
    { id: 4, title: '审批采购单', project: '物资管理', deadline: '今日', priority: '重要', priorityClass: 'warning', completed: true },
    { id: 5, title: '更新项目进度', project: '人力资源', deadline: '明日', priority: '普通', priorityClass: 'info', completed: false }
  ],
  departmentmanager: [
    { id: 1, title: '完成项目需求文档', project: '智慧园区', deadline: '今日', priority: '紧急', priorityClass: 'danger', completed: false },
    { id: 2, title: '审核技术方案', project: 'CRM系统', deadline: '明日', priority: '重要', priorityClass: 'warning', completed: false },
    { id: 3, title: '整理会议纪要', project: '财务系统', deadline: '后天', priority: '普通', priorityClass: 'info', completed: false }
  ],
  projectmanager: [
    { id: 1, title: '完成模块开发', project: '智慧园区', deadline: '今日', priority: '紧急', priorityClass: 'danger', completed: false },
    { id: 2, title: '编写测试用例', project: '财务系统', deadline: '明日', priority: '重要', priorityClass: 'warning', completed: false }
  ],
  staff: [
    { id: 1, title: '完成模块开发', project: '智慧园区', deadline: '今日', priority: '紧急', priorityClass: 'danger', completed: false },
    { id: 2, title: '编写测试用例', project: '财务系统', deadline: '明日', priority: '重要', priorityClass: 'warning', completed: false },
    { id: 3, title: '整理文档', project: 'CRM系统', deadline: '后天', priority: '普通', priorityClass: 'info', completed: false }
  ]
}

const deptStatsMap = {
  admin: {
    members: 48,
    runningProjects: 25,
    monthBudget: 1560000,
    completionRate: 87
  },
  departmentmanager: {
    members: 45,
    runningProjects: 23,
    monthBudget: 1280000,
    completionRate: 85
  },
  projectmanager: {
    members: 20,
    runningProjects: 10,
    monthBudget: 800000,
    completionRate: 80
  },
  staff: {
    members: 45,
    runningProjects: 23,
    monthBudget: 1280000,
    completionRate: 85
  }
}

export const portalApi = {
  async getPersonalStats(userRole) {
    await delay(300)
    return { code: 0, data: statsMap[userRole] || statsMap.staff }
  },

  async getPersonalProjects(userRole) {
    await delay(300)
    return { code: 0, data: projectsMap[userRole] || projectsMap.staff }
  },

  async getPersonalTasks(userRole) {
    await delay(300)
    return { code: 0, data: tasksMap[userRole] || tasksMap.staff }
  },

  async getActivities(userRole) {
    await delay(300)
    const activities = [
      { id: 1, user: '张经理', action: '完成', target: '项目立项报告', time: '10分钟前', avatar: '张' },
      { id: 2, user: '李员工', action: '上传', target: '需求文档V2.0', time: '1小时前', avatar: '李' },
      { id: 3, user: '王同事', action: '评论', target: '技术评审会议', time: '2小时前', avatar: '王' },
      { id: 4, user: '赵主管', action: '创建', target: '新项目"智慧园区"', time: '昨天', avatar: '赵' },
      { id: 5, user: '钱工程师', action: '更新', target: '项目进度至75%', time: '昨天', avatar: '钱' }
    ]
    return { code: 0, data: activities }
  },

  async getDepartmentStats(userRole) {
    await delay(300)
    return { code: 0, data: deptStatsMap[userRole] || deptStatsMap.staff }
  },

  async getDepartmentProjects(userRole) {
    await delay(300)
    const projects = [
      { id: 1, name: '智慧园区管理系统', leader: '张经理', progress: 78, status: '进行中', statusClass: 'primary' },
      { id: 2, name: '企业内部CRM系统', leader: '李经理', progress: 55, status: '进行中', statusClass: 'primary' },
      { id: 3, name: '财务报销系统', leader: '王主管', progress: 92, status: '即将完成', statusClass: 'success' },
      { id: 4, name: '人力资源平台', leader: '赵主管', progress: 30, status: '刚启动', statusClass: 'info' },
      { id: 5, name: '智能监控系统', leader: '李员工', progress: 88, status: '延期', statusClass: 'danger' }
    ]
    return { code: 0, data: projects }
  },

  async getNotices(userRole) {
    await delay(300)
    const notices = [
      { id: 1, title: '关于2024年五一劳动节放假安排的通知', author: '行政部', time: '2024-04-25', important: true },
      { id: 2, title: '第一季度项目评审会议纪要', author: '项目管理部', time: '2024-03-28', important: false },
      { id: 3, title: '新增考勤打卡制度说明', author: '人力资源部', time: '2024-03-25', important: false },
      { id: 4, title: '关于开展安全生产月活动的通知', author: '安全部', time: '2024-03-20', important: true },
      { id: 5, title: '技术分享沙龙安排', author: '技术研发部', time: '2024-03-18', important: false }
    ]
    return { code: 0, data: notices }
  },

  async toggleTask(taskId) {
    await delay(200)
    return { code: 0, message: '任务状态已更新' }
  }
}
