<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">项目台账</h1>
      <div class="page-actions">
        <button class="layui-btn layui-btn-sm" @click="refreshData" :disabled="loading">
          <span v-if="loading">加载中...</span>
          <span v-else>刷新</span>
        </button>
        <button class="layui-btn" v-if="canAddProject" @click="openCreateModal">+ 新建项目</button>
      </div>
    </div>

    <div class="layui-card">
      <div class="layui-card-body">
        <div class="search-bar">
          <input type="text" v-model="searchForm.name" placeholder="项目名称" class="layui-input" style="width: 160px;" @keyup.enter="handleSearch" />
          <select v-model="searchForm.status" class="layui-input" style="width: 120px;" @change="handleSearch">
            <option value="">全部状态</option>
            <option value="筹备中">筹备中</option>
            <option value="进行中">进行中</option>
            <option value="已完成">已完成</option>
            <option value="已暂停">已暂停</option>
          </select>
          <button class="layui-btn layui-btn-primary" @click="handleSearch">搜索</button>
          <button class="layui-btn layui-btn-primary" @click="resetSearch">重置</button>
        </div>
        <div class="layui-table-wrap">
          <div class="table-scroll-container">
            <table class="layui-table">
              <thead>
                <tr>
                  <th class="col-fixed">项目编号</th>
                  <th class="col-fixed">项目名称</th>
                  <th>客户名称</th>
                  <th>合同金额</th>
                  <th>预算总额</th>
                  <th>已支出</th>
                  <th>剩余预算</th>
                  <th>项目利润</th>
                  <th>执行率</th>
                  <th>应收总额</th>
                  <th>已收款</th>
                  <th>待收款</th>
                  <th>项目周期</th>
                  <th>负责人</th>
                  <th>状态</th>
                  <th class="col-fixed">操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="item in projects" :key="item.id">
                  <td class="col-fixed">{{ item.code || '-' }}</td>
                  <td class="col-fixed">{{ item.name }}</td>
                  <td>{{ getCustomerName(item.customerId) }}</td>
                  <td>¥{{ formatAmount(item.contractAmount) }}</td>
                  <td>
                    <span :class="{ 'text-warning': item.totalBudget && item.contractAmount && item.totalBudget > item.contractAmount }">
                      ¥{{ formatAmount(item.totalBudget) }}
                    </span>
                  </td>
                  <td>¥{{ formatAmount(item.totalActualCost) }}</td>
                  <td>
                    <span :class="{ 'text-danger': item.remainingBudget === 0 || item.remainingBudget < 0 }">
                      ¥{{ formatAmount(item.remainingBudget) }}
                    </span>
                  </td>
                  <td>
                    <span :class="{ 'text-success': item.projectProfit > 0, 'text-danger': item.projectProfit < 0 }">
                      ¥{{ formatAmount(item.projectProfit) }}
                    </span>
                  </td>
                  <td>
                    <div class="rate-cell">
                      <div class="mini-progress">
                        <div class="mini-progress-bar" :style="{ width: Math.min(item.budgetExecutionRate || 0, 100) + '%' }" :class="{ 'over': item.budgetExecutionRate > 100 }"></div>
                      </div>
                      <span :class="{ 'text-danger': item.budgetExecutionRate > 100 }">{{ item.budgetExecutionRate || 0 }}%</span>
                    </div>
                  </td>
                  <td>¥{{ formatAmount(item.totalPaymentAmount) }}</td>
                  <td class="text-success">¥{{ formatAmount(item.receivedAmount) }}</td>
                  <td class="text-warning">¥{{ formatAmount(item.pendingPaymentAmount) }}</td>
                  <td>{{ formatDateRange(item.startDate, item.endDate) }}</td>
                  <td>{{ getLeaderName(item.leaderId) }}</td>
                  <td><span class="layui-badge" :class="'layui-badge-' + getStatusClass(item.status)">{{ item.status || '筹备中' }}</span></td>
                  <td class="col-fixed">
                    <a class="text-primary" @click="openDetailModal(item)">查看</a>
                    <template v-if="canEditProject(item)">
                      <span class="text-muted"> | </span>
                      <a class="text-primary" @click="openEditModal(item)">编辑</a>
                    </template>
                    <template v-if="canDeleteProject(item)">
                      <span class="text-muted"> | </span>
                      <a class="text-danger" @click="handleDelete(item)">删除</a>
                    </template>
                  </td>
                </tr>
                <tr v-if="projects.length === 0 && !loading">
                  <td colspan="16" class="empty-tip">暂无数据</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <div class="custom-pagination" v-if="pagination.total > 0">
          <div class="pagination-info">
            共 <span class="text-primary">{{ pagination.total }}</span> 条记录，每页
            <select class="page-size-select" v-model="pagination.pageSize" @change="handlePageSizeChange">
              <option :value="10">10</option>
              <option :value="20">20</option>
              <option :value="50">50</option>
            </select>
            条
          </div>
          <div class="pagination-controls">
            <button class="page-btn" :disabled="pagination.page <= 1" @click="goToPage(1)">«</button>
            <button class="page-btn" :disabled="pagination.page <= 1" @click="goToPage(pagination.page - 1)">‹</button>
            <button
              v-for="p in visiblePages"
              :key="p"
              class="page-btn"
              :class="{ active: p === pagination.page, ellipsis: p === '...' }"
              :disabled="p === '...'"
              @click="p !== '...' && goToPage(p)">
              {{ p }}
            </button>
            <button class="page-btn" :disabled="pagination.page >= totalPages" @click="goToPage(pagination.page + 1)">›</button>
            <button class="page-btn" :disabled="pagination.page >= totalPages" @click="goToPage(totalPages)">»</button>
          </div>
        </div>
      </div>
    </div>

    <div class="modal-mask" v-if="showDetailModal" @click.self="showDetailModal = false">
      <div class="modal" style="width:700px">
        <div class="modal-header">
          <span>项目详情</span>
          <button class="modal-close" @click="showDetailModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="detail-grid">
            <div class="detail-item"><label>项目编号</label><span>{{ detailProject.code || '-' }}</span></div>
            <div class="detail-item"><label>项目名称</label><span>{{ detailProject.name }}</span></div>
            <div class="detail-item"><label>客户名称</label><span>{{ getCustomerName(detailProject.customerId) }}</span></div>
            <div class="detail-item"><label>合同金额</label><span>¥{{ formatAmount(detailProject.contractAmount) }}</span></div>
            <div class="detail-item"><label>开始日期</label><span>{{ formatDate(detailProject.startDate) }}</span></div>
            <div class="detail-item"><label>结束日期</label><span>{{ formatDate(detailProject.endDate) }}</span></div>
            <div class="detail-item"><label>负责人</label><span>{{ getLeaderName(detailProject.leaderId) }}</span></div>
            <div class="detail-item"><label>进度</label><span>{{ detailProject.progress || 0 }}%</span></div>
            <div class="detail-item"><label>状态</label><span class="layui-badge" :class="'layui-badge-' + getStatusClass(detailProject.status)">{{ detailProject.status || '筹备中' }}</span></div>
            <div class="detail-item"><label>创建时间</label><span>{{ formatDateTime(detailProject.createTime) }}</span></div>
            <div class="detail-item full-width"><label>项目描述</label><span>{{ detailProject.description || '-' }}</span></div>
          </div>
          
          <div class="budget-summary" v-if="budgetSummary">
            <h4 class="summary-title">预算执行情况</h4>
            <div class="summary-cards">
              <div class="summary-card">
                <div class="summary-label">合同金额</div>
                <div class="summary-value">¥{{ formatAmount(budgetSummary.contractAmount) }}</div>
              </div>
              <div class="summary-card">
                <div class="summary-label">预算总额</div>
                <div class="summary-value" :class="{ 'warning': budgetSummary.totalBudget > budgetSummary.contractAmount }">
                  ¥{{ formatAmount(budgetSummary.totalBudget) }}
                </div>
              </div>
              <div class="summary-card">
                <div class="summary-label">实际支出</div>
                <div class="summary-value" :class="{ 'danger': budgetSummary.totalActual > budgetSummary.totalBudget }">
                  ¥{{ formatAmount(budgetSummary.totalActual) }}
                </div>
              </div>
              <div class="summary-card">
                <div class="summary-label">剩余预算</div>
                <div class="summary-value" :class="{ 'danger': budgetSummary.remainingBudget <= 0 }">
                  ¥{{ formatAmount(budgetSummary.remainingBudget) }}
                </div>
              </div>
              <div class="summary-card">
                <div class="summary-label">项目利润</div>
                <div class="summary-value" :class="{ 'success': budgetSummary.projectProfit > 0, 'danger': budgetSummary.projectProfit < 0 }">
                  ¥{{ formatAmount(budgetSummary.projectProfit) }}
                </div>
              </div>
              <div class="summary-card">
                <div class="summary-label">执行率</div>
                <div class="summary-value" :class="{ 'danger': budgetSummary.executionRate > 100 }">
                  {{ budgetSummary.executionRate }}%
                </div>
              </div>
            </div>
            <div class="budget-detail" v-if="budgetSummary.budgetByType && Object.keys(budgetSummary.budgetByType).length > 0">
              <h5>按类型分布</h5>
              <table class="layui-table" style="margin-top:8px;">
                <thead>
                  <tr>
                    <th>类型</th>
                    <th>预算金额</th>
                    <th>实际支出</th>
                    <th>执行率</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="(budget, type) in budgetSummary.budgetByType" :key="type">
                    <td>{{ type }}</td>
                    <td>¥{{ formatAmount(budget) }}</td>
                    <td>¥{{ formatAmount(budgetSummary.actualByType?.[type] || 0) }}</td>
                    <td>{{ budget > 0 ? Math.round((budgetSummary.actualByType?.[type] || 0) / budget * 100) : 0 }}%</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="layui-btn layui-btn-primary" @click="showDetailModal = false">关闭</button>
        </div>
      </div>
    </div>

    <div class="modal-mask" v-if="showFormModal" @click.self="showFormModal = false">
      <div class="modal" style="width:600px">
        <div class="modal-header">
          <span>{{ formMode === 'create' ? '新建项目' : '编辑项目' }}</span>
          <button class="modal-close" @click="showFormModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="layui-form-item">
            <label class="layui-form-label">项目编号</label>
            <div class="layui-input-block">
              <input v-model="projectForm.code" class="layui-input" placeholder="如：PRJ-2024-001" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">项目名称 <span class="required">*</span></label>
            <div class="layui-input-block">
              <input v-model="projectForm.name" class="layui-input" placeholder="请输入项目名称" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">客户名称</label>
            <div class="layui-input-block">
              <select v-model="projectForm.customerId" class="layui-input">
                <option :value="null">请选择客户</option>
                <option v-for="c in customerList" :key="c.id" :value="c.id">{{ c.name }}</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">合同金额</label>
            <div class="layui-input-block">
              <input v-model.number="projectForm.contractAmount" type="number" class="layui-input" placeholder="请输入合同金额" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">开始日期</label>
            <div class="layui-input-block">
              <input v-model="projectForm.startDate" type="date" class="layui-input" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">结束日期</label>
            <div class="layui-input-block">
              <input v-model="projectForm.endDate" type="date" class="layui-input" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">负责人</label>
            <div class="layui-input-block">
              <select v-model="projectForm.leaderId" class="layui-input">
                <option :value="null">请选择负责人</option>
                <option v-for="u in userList" :key="u.id" :value="u.id">{{ u.name }}</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">进度</label>
            <div class="layui-input-block">
              <input v-model.number="projectForm.progress" type="number" min="0" max="100" class="layui-input" placeholder="0-100" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">状态</label>
            <div class="layui-input-block">
              <select v-model="projectForm.status" class="layui-input">
                <option value="筹备中">筹备中</option>
                <option value="进行中">进行中</option>
                <option value="已完成">已完成</option>
                <option value="已暂停">已暂停</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">项目描述</label>
            <div class="layui-input-block">
              <textarea v-model="projectForm.description" class="layui-textarea" rows="3" placeholder="请输入项目描述"></textarea>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="layui-btn" @click="handleFormSubmit" :disabled="formSubmitting">{{ formSubmitting ? '保存中...' : '保存' }}</button>
          <button class="layui-btn layui-btn-primary" @click="showFormModal = false">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getProjectPage, getProjectById, createProject, updateProject, deleteProject, getUserList, getCustomerList, getProjectBudgetSummary } from '@/api'

export default {
  name: 'ProjectLedger',
  data() {
    return {
      loading: false,
      formSubmitting: false,
      currentUser: null,
      searchForm: { name: '', status: '' },
      projects: [],
      userList: [],
      customerList: [],
      pagination: { page: 1, pageSize: 10, total: 0 },
      showDetailModal: false,
      detailProject: {},
      budgetSummary: null,
      showFormModal: false,
      formMode: 'create',
      projectForm: {
        id: null,
        code: '',
        name: '',
        customerId: null,
        contractAmount: null,
        startDate: '',
        endDate: '',
        leaderId: null,
        progress: 0,
        status: '筹备中',
        description: ''
      }
    }
  },
  computed: {
    totalPages() {
      return Math.ceil(this.pagination.total / this.pagination.pageSize) || 1
    },
    visiblePages() {
      const total = this.totalPages
      const current = this.pagination.page
      const pages = []
      if (total <= 7) {
        for (let i = 1; i <= total; i++) pages.push(i)
      } else {
        if (current <= 4) {
          for (let i = 1; i <= 5; i++) pages.push(i)
          pages.push('...')
          pages.push(total)
        } else if (current >= total - 3) {
          pages.push(1)
          pages.push('...')
          for (let i = total - 4; i <= total; i++) pages.push(i)
        } else {
          pages.push(1)
          pages.push('...')
          for (let i = current - 1; i <= current + 1; i++) pages.push(i)
          pages.push('...')
          pages.push(total)
        }
      }
      return pages
    },
    canAddProject() {
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      return roles.includes('admin') || roles.includes('departmentmanager') || roles.includes('projectmanager') || roles.includes('staff')
    }
  },
  mounted() {
    this.loadCurrentUser()
    this.loadDropdownData()
    this.loadProjects()
  },
  methods: {
    loadCurrentUser() {
      const userInfo = localStorage.getItem('userInfo')
      if (userInfo) {
        try { this.currentUser = JSON.parse(userInfo) } catch (e) { this.currentUser = null }
      }
    },
    async loadDropdownData() {
      try {
        const [userRes, customerRes] = await Promise.all([
          getUserList({ page: 1, size: 9999 }),
          getCustomerList()
        ])
        if (userRes.code === 0) this.userList = (userRes.data && userRes.data.records) ? userRes.data.records : []
        if (customerRes.code === 0) this.customerList = customerRes.data || []
      } catch (e) {}
    },
    async loadProjects() {
      this.loading = true
      try {
        const params = { page: this.pagination.page, size: this.pagination.pageSize }
        if (this.searchForm.name) params.name = this.searchForm.name
        if (this.searchForm.status) params.status = this.searchForm.status
        const res = await getProjectPage(params)
        if (res.code === 0) {
          this.projects = res.data.records || []
          this.pagination.total = res.data.total || 0
        }
      } catch (e) {}
      this.loading = false
    },
    handleSearch() {
      this.pagination.page = 1
      this.loadProjects()
    },
    resetSearch() {
      this.searchForm = { name: '', status: '' }
      this.pagination.page = 1
      this.loadProjects()
    },
    refreshData() {
      this.loadProjects()
    },
    goToPage(page) {
      if (page >= 1 && page <= this.totalPages) {
        this.pagination.page = page
        this.loadProjects()
      }
    },
    handlePageSizeChange() {
      this.pagination.page = 1
      this.loadProjects()
    },
    async openDetailModal(item) {
      this.detailProject = item
      this.budgetSummary = null
      this.showDetailModal = true
      try {
        const res = await getProjectBudgetSummary(item.id)
        if (res.code === 0) {
          this.budgetSummary = res.data
        }
      } catch (error) {
        console.error('加载预算摘要失败:', error)
      }
    },
    openCreateModal() {
      this.formMode = 'create'
      this.projectForm = {
        id: null,
        code: '',
        name: '',
        customerId: null,
        contractAmount: null,
        startDate: '',
        endDate: '',
        leaderId: null,
        progress: 0,
        status: '筹备中',
        description: ''
      }
      this.showFormModal = true
    },
    openEditModal(item) {
      this.formMode = 'edit'
      this.projectForm = {
        id: item.id,
        code: item.code || '',
        name: item.name || '',
        customerId: item.customerId,
        contractAmount: item.contractAmount,
        startDate: this.toDateInputValue(item.startDate),
        endDate: this.toDateInputValue(item.endDate),
        leaderId: item.leaderId,
        progress: item.progress || 0,
        status: item.status || '筹备中',
        description: item.description || ''
      }
      this.showFormModal = true
    },
    toDateInputValue(date) {
      if (!date) return ''
      if (typeof date === 'string') return date
      if (Array.isArray(date)) {
        return `${date[0]}-${String(date[1]).padStart(2, '0')}-${String(date[2]).padStart(2, '0')}`
      }
      return ''
    },
    async handleFormSubmit() {
      if (!this.projectForm.name.trim()) { this.$message.warning('请输入项目名称'); return }
      this.formSubmitting = true
      try {
        const data = { ...this.projectForm }
        const res = this.formMode === 'create'
          ? await createProject(data)
          : await updateProject(data)
        if (res.code === 0) {
          this.$message.success(this.formMode === 'create' ? '项目创建成功' : '项目更新成功')
          this.showFormModal = false
          this.loadProjects()
        } else {
          this.$message.error(res.message || '操作失败')
        }
      } catch (e) {
        this.$message.error(this.formMode === 'create' ? '创建失败' : '更新失败')
      }
      this.formSubmitting = false
    },
    async handleDelete(item) {
      try {
        await this.$confirm(`确定要删除项目「${item.name}」吗？此操作不可恢复。`, '提示', {
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          type: 'warning'
        })
        const res = await deleteProject(item.id)
        if (res.code === 0) {
          this.$message.success('删除成功')
          this.loadProjects()
        }
      } catch (e) {}
    },
    canEditProject(item) {
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      if (roles.includes('admin') || roles.includes('departmentmanager')) return true
      if (roles.includes('projectmanager') || roles.includes('staff')) {
        return item.leaderId === this.currentUser.id
      }
      return false
    },
    canDeleteProject(item) {
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      if (roles.includes('admin') || roles.includes('departmentmanager')) return true
      if (roles.includes('projectmanager') || roles.includes('staff')) {
        return item.leaderId === this.currentUser.id
      }
      return false
    },
    getCustomerName(customerId) {
      if (!customerId) return '-'
      const customer = this.customerList.find(c => c.id === customerId)
      return customer ? customer.name : '-'
    },
    getLeaderName(leaderId) {
      if (!leaderId) return '-'
      const user = this.userList.find(u => u.id === leaderId)
      return user ? user.name : '-'
    },
    formatAmount(amount) {
      if (amount == null) return '0'
      return Number(amount).toLocaleString()
    },
    formatDate(date) {
      if (!date) return '-'
      if (typeof date === 'string') return date
      if (Array.isArray(date)) {
        const [y, m, d] = date
        return `${y}-${String(m).padStart(2, '0')}-${String(d).padStart(2, '0')}`
      }
      return date.toISOString ? date.toISOString().substring(0, 10) : '-'
    },
    formatDateRange(start, end) {
      const s = this.formatDate(start)
      const e = this.formatDate(end)
      if (s === '-' && e === '-') return '-'
      return `${s} 至 ${e}`
    },
    formatDateTime(datetime) {
      if (!datetime) return '-'
      if (typeof datetime === 'string') return datetime
      return '-'
    },
    getStatusClass(status) {
      if (status === '进行中') return 'primary'
      if (status === '已完成') return 'success'
      if (status === '筹备中') return 'warning'
      if (status === '已暂停') return 'danger'
      return ''
    }
  }
}
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-title { font-size: 18px; font-weight: 600; }
.page-actions { display: flex; gap: 10px; }

.search-bar { display: flex; gap: 10px; align-items: center; margin-bottom: 16px; flex-wrap: wrap; }

.layui-table-wrap {
  overflow: visible !important;
  width: 100%;
}

.table-scroll-container {
  width: 100%;
  overflow-x: auto !important;
  overflow-y: visible !important;
  -webkit-overflow-scrolling: touch;
  display: block;
}

.table-scroll-container::-webkit-scrollbar {
  height: 8px;
}

.table-scroll-container::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 4px;
}

.table-scroll-container::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 4px;
}

.table-scroll-container::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

.layui-table {
  width: max-content !important;
  min-width: 1600px;
}

.layui-table th, .layui-table td {
  white-space: nowrap;
  min-width: 80px;
  padding: 12px 10px;
}

.col-fixed {
  position: sticky;
  background: #fff;
  z-index: 10;
}

.layui-table th.col-fixed {
  background: #f2f2f2;
}

.layui-table th.col-fixed:first-child,
.layui-table td.col-fixed:first-child {
  left: 0;
  box-shadow: 2px 0 4px rgba(0,0,0,0.1);
}

.layui-table th.col-fixed:last-child,
.layui-table td.col-fixed:last-child {
  right: 0;
  box-shadow: -2px 0 4px rgba(0,0,0,0.1);
}

.text-primary { color: var(--primary); cursor: pointer; }
.text-danger { color: #ff5722; cursor: pointer; }
.text-muted { color: var(--text-muted); }
.text-warning { color: #fa8c16; }
.text-success { color: #52c41a; }
.empty-tip { text-align: center; color: var(--text-muted); padding: 20px; }

.modal-mask { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.4); z-index: 1000; display: flex; align-items: center; justify-content: center; }
.modal { background: #fff; border-radius: 8px; max-width: 90vw; box-shadow: 0 8px 32px rgba(0,0,0,0.16); }
.modal-header { padding: 16px 20px; border-bottom: 1px solid var(--border-color); font-size: 16px; font-weight: 600; display: flex; justify-content: space-between; align-items: center; }
.modal-body { padding: 20px; max-height: 60vh; overflow-y: auto; }
.modal-footer { padding: 12px 20px; border-top: 1px solid var(--border-color); display: flex; justify-content: flex-end; gap: 8px; }
.modal-close { background: none; border: none; font-size: 18px; cursor: pointer; color: var(--text-muted); }

.detail-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.detail-item { display: flex; flex-direction: column; gap: 4px; }
.detail-item.full-width { grid-column: 1 / -1; }
.detail-item label { font-size: 12px; color: var(--text-muted); }
.detail-item span { font-size: 14px; color: var(--text-color); }

.layui-form-item { display: flex; align-items: flex-start; margin-bottom: 16px; }
.layui-form-label { width: 100px; padding: 8px 0 0 0; text-align: right; font-size: 14px; color: var(--text-color); flex-shrink: 0; }
.layui-input-block { flex: 1; }
.layui-textarea { width: 100%; padding: 8px 12px; border: 1px solid var(--border-color); border-radius: var(--radius); font-size: 14px; resize: vertical; }
.required { color: #ff5722; }

.custom-pagination { display: flex; justify-content: space-between; align-items: center; padding: 16px 0; flex-wrap: wrap; gap: 12px; }
.pagination-info { color: var(--text-muted); font-size: 14px; display: flex; align-items: center; gap: 6px; }
.pagination-info .text-primary { color: var(--primary); font-weight: 600; }
.page-size-select { padding: 6px 12px; border: 1px solid var(--border-color); border-radius: 4px; background: #fff; color: var(--text-color); font-size: 14px; cursor: pointer; outline: none; }
.page-size-select:hover { border-color: var(--primary); }
.pagination-controls { display: flex; align-items: center; gap: 4px; }
.page-btn { min-width: 36px; height: 36px; padding: 0 8px; border: 1px solid var(--border-color); border-radius: 6px; background: #fff; color: var(--text-color); font-size: 14px; cursor: pointer; display: flex; align-items: center; justify-content: center; }
.page-btn:hover:not(:disabled) { border-color: var(--primary); color: var(--primary); background: rgba(0, 150, 136, 0.05); }
.page-btn.active { background: var(--primary); border-color: var(--primary); color: #fff; font-weight: 600; }
.page-btn:disabled { opacity: 0.4; cursor: not-allowed; background: #f5f5f5; }
.page-btn.ellipsis { border: none; background: transparent; cursor: default; color: var(--text-muted); }

.rate-cell { display: flex; align-items: center; gap: 6px; }
.mini-progress { width: 60px; height: 6px; background: #eee; border-radius: 3px; overflow: hidden; }
.mini-progress-bar { height: 100%; background: #009688; transition: width 0.3s; }
.mini-progress-bar.over { background: #ff5722; }

.budget-summary { margin-top: 20px; padding-top: 20px; border-top: 1px solid #eee; }
.summary-title { font-size: 14px; font-weight: 600; margin-bottom: 12px; color: #333; }
.summary-cards { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px; margin-bottom: 16px; }
.summary-card { background: #f8f9fa; padding: 12px; border-radius: 6px; text-align: center; }
.summary-label { font-size: 12px; color: #666; margin-bottom: 4px; }
.summary-value { font-size: 16px; font-weight: 600; color: #333; }
.summary-value.warning { color: #fa8c16; }
.summary-value.danger { color: #ff5722; }
.summary-value.success { color: #52c41a; }
.budget-detail { margin-top: 16px; }
.budget-detail h5 { font-size: 13px; font-weight: 500; color: #666; }
</style>
