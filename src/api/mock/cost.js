const delay = (ms) => new Promise(resolve => setTimeout(resolve, ms))

let paymentId = 100
let paymentList = [
  { id: 1, projectName: '智慧园区管理系统', contractAmount: 500000, ratio: 30, paymentAmount: 150000, receiveDate: '2024-03-15', status: '已收款', statusClass: 'success', creator: '张经理', createTime: '2024-03-01' },
  { id: 2, projectName: '企业内部CRM系统', contractAmount: 300000, ratio: 40, paymentAmount: 120000, receiveDate: '2024-04-01', status: '待收款', statusClass: 'warning', creator: '李经理', createTime: '2024-03-15' },
  { id: 3, projectName: '财务报销系统', contractAmount: 200000, ratio: 30, paymentAmount: 60000, receiveDate: '2024-02-20', status: '已收款', statusClass: 'success', creator: '王主管', createTime: '2024-02-10' },
  { id: 4, projectName: '人力资源平台', contractAmount: 450000, ratio: 35, paymentAmount: 157500, receiveDate: '2024-04-10', status: '逾期', statusClass: 'danger', creator: '赵主管', createTime: '2024-03-20' },
  { id: 5, projectName: '智能监控系统', contractAmount: 280000, ratio: 30, paymentAmount: 84000, receiveDate: '2024-03-25', status: '已收款', statusClass: 'success', creator: '张经理', createTime: '2024-03-05' }
]

let budgetId = 100
let budgetList = [
  { id: 1, name: '智慧园区一期预算', project: '智慧园区管理系统', amount: 500000, year: '2024', creator: '张经理', creatorId: 2, status: '已通过', statusClass: 'success', createTime: '2024-01-15', approveTime: '2024-01-20', approver: '系统管理员' },
  { id: 2, name: 'CRM系统预算', project: '企业内部CRM', amount: 300000, year: '2024', creator: '李经理', creatorId: 2, status: '待审核', statusClass: 'warning', createTime: '2024-03-10', approveTime: '', approver: '' },
  { id: 3, name: '财务系统预算', project: '财务报销系统', amount: 200000, year: '2024', creator: '王主管', creatorId: 2, status: '草稿', statusClass: 'default', createTime: '2024-03-25', approveTime: '', approver: '' },
  { id: 4, name: '人力资源预算', project: '人力资源平台', amount: 350000, year: '2024', creator: '赵主管', creatorId: 2, status: '已通过', statusClass: 'success', createTime: '2024-02-01', approveTime: '2024-02-05', approver: '系统管理员' }
]

const costData = [
  { id: 1, projectName: '智慧园区管理系统', projectId: 1, type: '人工成本', budget: 200000, actual: 156000, diff: -44000, rate: 78 },
  { id: 2, projectName: '智慧园区管理系统', projectId: 1, type: '设备成本', budget: 80000, actual: 92000, diff: 12000, rate: 115 },
  { id: 3, projectName: '智慧园区管理系统', projectId: 1, type: '材料成本', budget: 50000, actual: 42000, diff: -8000, rate: 84 },
  { id: 4, projectName: '企业内部CRM', projectId: 2, type: '人工成本', budget: 150000, actual: 142000, diff: -8000, rate: 95 },
  { id: 5, projectName: '企业内部CRM', projectId: 2, type: '设备成本', budget: 60000, actual: 55000, diff: -5000, rate: 92 },
  { id: 6, projectName: '财务报销系统', projectId: 3, type: '人工成本', budget: 100000, actual: 85000, diff: -15000, rate: 85 },
  { id: 7, projectName: '财务报销系统', projectId: 3, type: '材料成本', budget: 50000, actual: 38000, diff: -12000, rate: 76 },
  { id: 8, projectName: '人力资源平台', projectId: 4, type: '人工成本', budget: 180000, actual: 120000, diff: -60000, rate: 67 }
]

export const costApi = {
  async getPaymentList(params) {
    await delay(300)
    let data = [...paymentList]
    if (params?.projectName) {
      data = data.filter(p => p.projectName.includes(params.projectName))
    }
    if (params?.status) {
      const statusMap = { pending: '待收款', received: '已收款', overdue: '逾期' }
      data = data.filter(p => p.status === statusMap[params.status])
    }
    return { code: 0, data }
  },

  async getPaymentDetail(id) {
    await delay(200)
    const item = paymentList.find(p => p.id === id)
    return item ? { code: 0, data: item } : { code: 404, message: '未找到' }
  },

  async createPayment(data) {
    await delay(300)
    const newPayment = {
      id: ++paymentId,
      ...data,
      status: '待收款',
      statusClass: 'warning',
      createTime: new Date().toISOString().split('T')[0]
    }
    paymentList.unshift(newPayment)
    return { code: 0, message: '创建成功', data: newPayment }
  },

  async updatePayment(id, data) {
    await delay(300)
    const index = paymentList.findIndex(p => p.id === id)
    if (index > -1) {
      paymentList[index] = { ...paymentList[index], ...data }
      return { code: 0, message: '更新成功' }
    }
    return { code: 404, message: '未找到' }
  },

  async deletePayment(id) {
    await delay(300)
    const index = paymentList.findIndex(p => p.id === id)
    if (index > -1) {
      paymentList.splice(index, 1)
      return { code: 0, message: '删除成功' }
    }
    return { code: 404, message: '未找到' }
  },

  async getCostStats() {
    await delay(200)
    const totalBudget = costData.reduce((sum, item) => sum + item.budget, 0)
    const totalActual = costData.reduce((sum, item) => sum + item.actual, 0)
    const rate = Math.round((totalActual / totalBudget) * 100)
    return {
      code: 0,
      data: {
        totalBudget,
        totalActual,
        rate
      }
    }
  },

  async getCostList(params) {
    await delay(300)
    let data = [...costData]
    if (params?.projectName) {
      data = data.filter(p => p.projectName.includes(params.projectName))
    }
    if (params?.type) {
      data = data.filter(p => p.type === params.type)
    }
    return { code: 0, data }
  },

  async getBudgetList(params) {
    await delay(300)
    let data = [...budgetList]
    if (params?.projectName) {
      data = data.filter(b => b.project.includes(params.projectName))
    }
    if (params?.status) {
      const statusMap = { draft: '草稿', pending: '待审核', approved: '已通过' }
      data = data.filter(b => b.status === statusMap[params.status])
    }
    return { code: 0, data }
  },

  async getBudgetDetail(id) {
    await delay(200)
    const item = budgetList.find(b => b.id === id)
    return item ? { code: 0, data: item } : { code: 404, message: '未找到' }
  },

  async createBudget(data) {
    await delay(300)
    const newBudget = {
      id: ++budgetId,
      ...data,
      status: '草稿',
      statusClass: 'default',
      createTime: new Date().toISOString().split('T')[0],
      approveTime: '',
      approver: ''
    }
    budgetList.unshift(newBudget)
    return { code: 0, message: '创建成功', data: newBudget }
  },

  async updateBudget(id, data) {
    await delay(300)
    const index = budgetList.findIndex(b => b.id === id)
    if (index > -1) {
      budgetList[index] = { ...budgetList[index], ...data }
      return { code: 0, message: '更新成功' }
    }
    return { code: 404, message: '未找到' }
  },

  async deleteBudget(id) {
    await delay(300)
    const index = budgetList.findIndex(b => b.id === id)
    if (index > -1) {
      budgetList.splice(index, 1)
      return { code: 0, message: '删除成功' }
    }
    return { code: 404, message: '未找到' }
  },

  async submitBudget(id) {
    await delay(300)
    const index = budgetList.findIndex(b => b.id === id)
    if (index > -1) {
      budgetList[index].status = '待审核'
      budgetList[index].statusClass = 'warning'
      return { code: 0, message: '提交成功' }
    }
    return { code: 404, message: '未找到' }
  },

  async approveBudget(id, userRole) {
    await delay(300)
    if (userRole !== 'admin') {
      return { code: 403, message: '无审批权限' }
    }
    const index = budgetList.findIndex(b => b.id === id)
    if (index > -1) {
      budgetList[index].status = '已通过'
      budgetList[index].statusClass = 'success'
      budgetList[index].approveTime = new Date().toISOString().split('T')[0]
      budgetList[index].approver = '系统管理员'
      return { code: 0, message: '审批通过' }
    }
    return { code: 404, message: '未找到' }
  }
}
