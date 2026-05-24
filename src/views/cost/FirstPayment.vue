<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">
        <span v-if="fromProject" class="back-link">
          <router-link :to="{ path: '/project/tracking', query: { highlight: fromProject } }" class="back-btn">← 项目追踪</router-link>
          <span class="separator">/</span>
        </span>
        收款管理
      </h1>
      <div class="page-actions">
        <button class="layui-btn layui-btn-sm" @click="refreshData" :disabled="loading">
          <span v-if="loading">加载中...</span>
          <span v-else>🔄 刷新</span>
        </button>
        <button class="layui-btn" v-if="canAdd" @click="openModal('add')">+ 新增收款</button>
      </div>
    </div>

    <div class="layui-card">
      <div class="layui-card-body">
        <div class="search-area">
          <div class="search-bar">
            <select v-model="searchForm.projectName" class="layui-input" @change="handleSearch">
              <option value="">全部项目</option>
              <option v-for="p in searchProjectList" :key="p.id" :value="p.name">{{ p.name }}</option>
            </select>
            <select v-model="searchForm.status" class="layui-input" @change="handleSearch">
              <option value="">全部状态</option>
              <option value="待收款">待收款</option>
              <option value="已收款">已收款</option>
              <option value="逾期">逾期</option>
            </select>
            <select v-model="searchForm.creator" class="layui-input" @change="handleSearch">
              <option value="">全部创建人</option>
              <option v-for="u in creatorList" :key="u.id" :value="u.id">{{ u.name }}</option>
            </select>
            <button class="layui-btn layui-btn-primary" @click="handleSearch">搜索</button>
            <button class="layui-btn layui-btn-primary" @click="resetSearch">重置</button>
          </div>
          <div class="summary-stats" v-if="projectSummary.length > 0">
            <div class="stat-card total">
              <div class="stat-value">¥{{ formatAmount(projectSummary.reduce((sum, p) => sum + (p.totalPaymentAmount || 0), 0)) }}</div>
              <div class="stat-label">应收总额</div>
            </div>
            <div class="stat-card received">
              <div class="stat-value">¥{{ formatAmount(projectSummary.reduce((sum, p) => sum + (p.receivedAmount || 0), 0)) }}</div>
              <div class="stat-label">已收款</div>
            </div>
            <div class="stat-card pending">
              <div class="stat-value">¥{{ formatAmount(projectSummary.reduce((sum, p) => sum + (p.pendingAmount || 0), 0)) }}</div>
              <div class="stat-label">待收款</div>
            </div>
          </div>
        </div>

        <div class="project-summary-section" v-if="projectSummary.length > 0">
          <div class="section-header" @click="toggleSummary">
            <span class="section-title">按项目汇总</span>
            <span class="toggle-icon">{{ showSummaryTable ? '▼' : '▶' }}</span>
          </div>
          <div class="summary-table-wrap" v-show="showSummaryTable">
            <table class="layui-table summary-table">
              <thead>
                <tr>
                  <th>项目名称</th>
                  <th>合同金额</th>
                  <th>应收总额</th>
                  <th>已收款</th>
                  <th>待收款</th>
                  <th>收款进度</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="item in projectSummary" :key="item.projectId">
                  <td>{{ item.projectName }}</td>
                  <td>¥{{ formatAmount(item.contractAmount) }}</td>
                  <td>¥{{ formatAmount(item.totalPaymentAmount) }}</td>
                  <td class="text-success">¥{{ formatAmount(item.receivedAmount) }}</td>
                  <td class="text-warning">¥{{ formatAmount(item.pendingAmount) }}</td>
                  <td>
                    <div class="progress-cell">
                      <div class="mini-progress">
                        <div class="mini-progress-bar" :style="{ width: getProgressPercent(item) + '%' }"></div>
                      </div>
                      <span>{{ getProgressPercent(item) }}%</span>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <div class="layui-table-wrap">
          <table class="layui-table">
            <thead>
              <tr>
                <th>项目名称</th>
                <th>合同金额</th>
                <th>收款比例</th>
                <th>收款金额</th>
                <th>收款日期</th>
                <th>状态</th>
                <th>创建人</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in tableData" :key="item.id" :class="{ 'highlight-row': highlightProject && item.projectName === highlightProject }">
                <td>
                  <span class="project-name">{{ item.projectName }}</span>
                  <router-link :to="{ path: '/project/tracking', query: { highlight: item.projectName } }" class="quick-link">[项目]</router-link>
                </td>
                <td>¥{{ (item.contractAmount || 0).toLocaleString() }}</td>
                <td>{{ item.ratio }}%</td>
                <td>¥{{ (item.paymentAmount || 0).toLocaleString() }}</td>
                <td>{{ item.receiveDate }}</td>
                <td>
                  <span class="layui-badge" :class="'layui-badge-' + item.statusClass">{{ item.status }}</span>
                </td>
                <td>{{ item.creator }}</td>
                <td>
                  <a class="text-primary" @click="openModal('view', item)">详情</a>
                  <span class="text-muted" v-if="canEdit(item)"> | </span>
                  <a class="text-primary" v-if="canEdit(item)" @click="openModal('edit', item)">编辑</a>
                  <span class="text-muted" v-if="canDelete(item)"> | </span>
                  <a class="text-danger" v-if="canDelete(item)" @click="handleDelete(item)">删除</a>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <div class="custom-pagination" v-if="pagination.total > 0">
          <div class="pagination-info">
            共 <span class="text-primary">{{ pagination.total }}</span> 条记录，每页
            <select class="page-size-select" v-model="pagination.pageSize" @change="handlePageSizeChange">
              <option :value="10">10</option>
              <option :value="20">20</option>
              <option :value="50">50</option>
              <option :value="100">100</option>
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

    <div class="modal-mask" v-if="showModal" @click="showModal = false">
      <div class="modal" @click.stop>
        <div class="modal-header">
          <span>{{ modalTitle }}</span>
          <button class="modal-close" @click="showModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="layui-form-item" v-if="modalType !== 'view'">
            <label class="layui-form-label">项目名称 <span class="required">*</span></label>
            <div class="layui-form-input">
              <select v-model="form.projectId" class="layui-input">
                <option :value="null">请选择项目</option>
                <option v-for="p in getAvailableProjects()" :key="p.id" :value="p.id">{{ p.name }}</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item" v-if="modalType !== 'view'">
            <label class="layui-form-label">合同金额</label>
            <div class="layui-form-input">
              <input type="number" v-model="form.contractAmount" class="layui-input" placeholder="请输入合同金额" />
            </div>
          </div>
          <div class="layui-form-item" v-if="modalType !== 'view'">
            <label class="layui-form-label">收款比例(%)</label>
            <div class="layui-form-input">
              <input type="number" v-model="form.ratio" class="layui-input" placeholder="请输入收款比例" />
            </div>
          </div>
          <div class="layui-form-item" v-if="modalType !== 'view'">
            <label class="layui-form-label">收款日期</label>
            <div class="layui-form-input">
              <input type="date" v-model="form.receiveDate" class="layui-input" />
            </div>
          </div>
          <div class="layui-form-item" v-if="modalType !== 'view'">
            <label class="layui-form-label">状态</label>
            <div class="layui-form-input">
              <select v-model="form.status" class="layui-input">
                <option value="待收款">待收款</option>
                <option value="已收款">已收款</option>
                <option value="逾期">逾期</option>
              </select>
            </div>
          </div>
          <template v-if="modalType === 'view'">
            <div class="detail-row">
              <span class="detail-label">项目名称：</span>
              <span class="detail-value">{{ form.projectName }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">合同金额：</span>
              <span class="detail-value">¥{{ form.contractAmount?.toLocaleString() }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">收款比例：</span>
              <span class="detail-value">{{ form.ratio }}%</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">收款金额：</span>
              <span class="detail-value">¥{{ form.paymentAmount?.toLocaleString() }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">收款日期：</span>
              <span class="detail-value">{{ form.receiveDate }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">状态：</span>
              <span class="layui-badge" :class="'layui-badge-' + form.statusClass">{{ form.status }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">创建人：</span>
              <span class="detail-value">{{ form.creator }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">创建时间：</span>
              <span class="detail-value">{{ form.createTime }}</span>
            </div>
          </template>
        </div>
        <div class="modal-footer">
          <button class="layui-btn layui-btn-primary" @click="showModal = false">取消</button>
          <button class="layui-btn" v-if="modalType !== 'view'" @click="handleSubmit">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapState } from 'vuex'
import { getPaymentPage, createPayment, updatePayment, deletePayment, getProjectList, getPaymentSummaryByProject, getUserList } from '@/api'

export default {
  name: 'FirstPayment',
  data() {
    return {
      loading: false,
      searchForm: { projectName: '', status: '', creator: '' },
      tableData: [],
      pagination: {
        page: 1,
        pageSize: 10,
        total: 0
      },
      showModal: false,
      modalType: 'add',
      form: {},
      fromProject: '',
      highlightProject: '',
      projectList: [],
      searchProjectList: [],
      creatorList: [],
      projectSummary: [],
      summaryLoading: false,
      showSummaryTable: false
    }
  },
  computed: {
    ...mapState('user', ['userInfo']),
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
    userRole() {
      return this.userInfo?.roles?.[0] || 'staff'
    },
    canAdd() {
      return true
    },
    modalTitle() {
      const titles = { add: '新增收款', edit: '编辑收款', view: '收款详情' }
      return titles[this.modalType]
    }
  },
  mounted() {
    this.checkQueryParams()
    this.loadData()
    this.loadProjectList()
    this.loadSearchProjectList()
    this.loadCreatorList()
    this.loadProjectSummary()
  },
  watch: {
    '$route.query.project'(val) {
      this.checkQueryParams()
      this.loadData()
    }
  },
  methods: {
    canEdit(item) {
      if (this.userRole === 'admin') return true
      if (this.userRole === 'departmentmanager') {
        return Number(item.createBy) === Number(this.userInfo?.id)
      }
      if (this.userRole === 'projectmanager' || this.userRole === 'staff') {
        const project = this.projectList.find(p => Number(p.id) === Number(item.projectId))
        if (!project) return false
        const isMyProject = Number(project.leaderId) === Number(this.userInfo?.id)
        const isMyCreate = Number(item.createBy) === Number(this.userInfo?.id)
        return isMyProject && isMyCreate
      }
      return false
    },
    canDelete(item) {
      return this.canEdit(item)
    },
    getAvailableProjects() {
      if (this.userRole === 'admin' || this.userRole === 'departmentmanager') {
        return this.projectList
      }
      if (this.userRole === 'projectmanager' || this.userRole === 'staff') {
        return this.projectList.filter(p => Number(p.leaderId) === Number(this.userInfo?.id))
      }
      return []
    },
    checkQueryParams() {
      const project = this.$route.query.project
      if (project) {
        this.highlightProject = project
        this.searchForm.projectName = project
        this.fromProject = project
      } else {
        this.highlightProject = ''
        this.fromProject = ''
        this.searchForm.projectName = ''
      }
    },
    async loadData() {
      this.loading = true
      try {
        const params = {
          page: this.pagination.page,
          size: this.pagination.pageSize
        }
        if (this.searchForm.projectName) params.projectName = this.searchForm.projectName
        if (this.searchForm.status) params.status = this.searchForm.status
        if (this.searchForm.creator) params.createBy = this.searchForm.creator
        const res = await getPaymentPage(params)
        if (res.code === 0) {
          this.tableData = res.data.records || []
          this.pagination.total = res.data.total || 0
        }
      } catch (error) {
        console.error('加载失败:', error)
      }
      this.loading = false
    },
    async loadProjectList() {
      try {
        const res = await getProjectList()
        if (res.code === 0) {
          this.projectList = res.data || []
        }
      } catch (error) {
        console.error('加载项目列表失败:', error)
      }
    },
    async loadSearchProjectList() {
      try {
        const res = await getProjectList()
        if (res.code === 0) {
          this.searchProjectList = res.data || []
        }
      } catch (error) {
        console.error('加载项目列表失败:', error)
      }
    },
    async loadCreatorList() {
      try {
        const res = await getUserList({ page: 1, size: 9999 })
        if (res.code === 0) {
          this.creatorList = (res.data && res.data.records) ? res.data.records : []
        }
      } catch (error) {
        console.error('加载用户列表失败:', error)
      }
    },
    async loadProjectSummary() {
      this.summaryLoading = true
      try {
        const res = await getPaymentSummaryByProject()
        if (res.code === 0) {
          this.projectSummary = res.data || []
        }
      } catch (error) {
        console.error('加载项目汇总失败:', error)
      }
      this.summaryLoading = false
    },
    handleSearch() {
      this.pagination.page = 1
      this.loadData()
    },
    resetSearch() {
      this.searchForm = { projectName: '', status: '', creator: '' }
      this.highlightProject = ''
      this.fromProject = ''
      this.pagination.page = 1
      this.loadData()
    },
    refreshData() {
      this.loadData()
    },
    goToPage(page) {
      if (page >= 1 && page <= this.totalPages) {
        this.pagination.page = page
        this.loadData()
      }
    },
    handlePageSizeChange() {
      this.pagination.page = 1
      this.loadData()
    },
    openModal(type, item) {
      this.modalType = type
      if (type === 'add') {
        this.form = {
          projectId: null,
          contractAmount: '',
          ratio: '',
          receiveDate: '',
          status: '待收款',
          statusClass: 'warning'
        }
        if (this.highlightProject) {
          const project = this.projectList.find(p => p.name === this.highlightProject)
          if (project) {
            this.form.projectId = project.id
          }
        }
      } else if (type === 'edit' || type === 'view') {
        this.form = { ...item }
        if (item.projectName) {
          const project = this.projectList.find(p => p.name === item.projectName)
          if (project) {
            this.form.projectId = project.id
          }
        }
      }
      this.showModal = true
    },
    async handleSubmit() {
      if (!this.form.projectId || !this.form.contractAmount || !this.form.ratio) {
        this.$message.warning('请填写完整信息')
        return
      }
      const project = this.projectList.find(p => p.id === this.form.projectId)
      this.form.projectName = project ? project.name : ''
      this.form.paymentAmount = Math.round(this.form.contractAmount * this.form.ratio / 100)
      this.form.statusClass = this.form.status === '已收款' ? 'success' : this.form.status === '逾期' ? 'danger' : 'warning'
      
      try {
        if (this.modalType === 'add') {
          await createPayment(this.form)
        } else {
          await updatePayment(this.form.id, this.form)
        }
        this.showModal = false
        this.loadData()
        this.$message.success('保存成功')
      } catch (error) {
        this.$message.error('操作失败')
      }
    },
    async handleDelete(item) {
      try {
        await this.$confirm(`确定要删除「${item.projectName}」的收款记录吗？`, '提示')
        await deletePayment(item.id)
        this.loadData()
        this.loadProjectSummary()
        this.$message.success('删除成功')
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败')
        }
      }
    },
    formatAmount(amount) {
      if (amount == null) return '0'
      return Number(amount).toLocaleString()
    },
    getProgressPercent(item) {
      if (!item.totalPaymentAmount || item.totalPaymentAmount === 0) return 0
      return Math.round((item.receivedAmount || 0) / item.totalPaymentAmount * 100)
    },
    toggleSummary() {
      this.showSummaryTable = !this.showSummaryTable
    }
  }
}
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  display: flex;
  align-items: center;
}

.back-link {
  display: flex;
  align-items: center;
  margin-right: 8px;
}

.back-btn {
  color: var(--primary);
  text-decoration: none;
  font-size: 14px;
  font-weight: normal;
}

.back-btn:hover {
  text-decoration: underline;
}

.separator {
  margin: 0 8px;
  color: var(--text-muted);
}

.page-actions {
  display: flex;
  gap: 10px;
}

.search-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.search-bar .layui-input {
  width: 160px;
}

.search-area {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 20px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.summary-stats {
  display: flex;
  gap: 16px;
}

.stat-card {
  padding: 12px 20px;
  border-radius: 8px;
  text-align: center;
  min-width: 120px;
}

.stat-card.total {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.stat-card.received {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  color: #fff;
}

.stat-card.pending {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: #fff;
}

.stat-value {
  font-size: 18px;
  font-weight: 600;
}

.stat-label {
  font-size: 12px;
  opacity: 0.9;
  margin-top: 4px;
}

.project-summary-section {
  margin-bottom: 16px;
  border: 1px solid var(--border-color);
  border-radius: 8px;
  overflow: hidden;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #f8f9fa;
  cursor: pointer;
  user-select: none;
}

.section-header:hover {
  background: #f0f1f2;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.toggle-icon {
  font-size: 12px;
  color: #666;
}

.summary-table-wrap {
  padding: 0;
}

.summary-table {
  margin: 0;
}

.summary-table th {
  background: #fafafa;
}

.progress-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.mini-progress {
  width: 60px;
  height: 6px;
  background: #eee;
  border-radius: 3px;
  overflow: hidden;
}

.mini-progress-bar {
  height: 100%;
  background: #009688;
  transition: width 0.3s;
}

.text-success {
  color: #52c41a;
}

.text-warning {
  color: #fa8c16;
}

.modal-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.4);
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
}

.modal {
  background: #fff;
  border-radius: 8px;
  width: 500px;
  max-width: 90vw;
  box-shadow: 0 8px 32px rgba(0,0,0,0.16);
}

.modal-header {
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-color);
  font-size: 16px;
  font-weight: 600;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-close {
  background: none;
  border: none;
  font-size: 18px;
  cursor: pointer;
  color: var(--text-muted);
}

.modal-body {
  padding: 20px;
  max-height: 60vh;
  overflow-y: auto;
}

.modal-footer {
  padding: 12px 20px;
  border-top: 1px solid var(--border-color);
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.layui-form-item {
  display: flex;
  align-items: flex-start;
  margin-bottom: 16px;
}

.layui-form-label {
  width: 100px;
  padding: 8px 12px 8px 0;
  text-align: right;
  color: var(--text-color);
  flex-shrink: 0;
}

.layui-form-input {
  flex: 1;
}

.layui-form-input .layui-input {
  width: 100%;
}

.detail-row {
  display: flex;
  padding: 10px 0;
  border-bottom: 1px dashed var(--border-color);
}

.detail-label {
  width: 100px;
  color: var(--text-muted);
  flex-shrink: 0;
}

.detail-value {
  flex: 1;
  color: var(--text-color);
}

.text-danger { color: var(--danger); }

.highlight-row {
  background: rgba(0, 150, 136, 0.1) !important;
}

.project-name {
  color: var(--text-color);
}
.quick-link {
  color: var(--primary);
  text-decoration: underline;
  font-size: 12px;
  margin-left: 6px;
  cursor: pointer;
}
.quick-link:hover {
  color: var(--primary-hover);
}

.custom-pagination {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
  flex-wrap: wrap;
  gap: 12px;
}

.pagination-info {
  color: var(--text-muted);
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.pagination-info .text-primary {
  color: var(--primary);
  font-weight: 600;
}

.page-size-select {
  padding: 6px 12px;
  border: 1px solid var(--border-color);
  border-radius: 4px;
  background: #fff;
  color: var(--text-color);
  font-size: 14px;
  cursor: pointer;
  outline: none;
  transition: border-color 0.2s;
}

.page-size-select:hover {
  border-color: var(--primary);
}

.page-size-select:focus {
  border-color: var(--primary);
  box-shadow: 0 0 0 2px rgba(0, 150, 136, 0.1);
}

.pagination-controls {
  display: flex;
  align-items: center;
  gap: 4px;
}

.page-btn {
  min-width: 36px;
  height: 36px;
  padding: 0 8px;
  border: 1px solid var(--border-color);
  border-radius: 6px;
  background: #fff;
  color: var(--text-color);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.page-btn:hover:not(:disabled) {
  border-color: var(--primary);
  color: var(--primary);
  background: rgba(0, 150, 136, 0.05);
}

.page-btn.active {
  background: var(--primary);
  border-color: var(--primary);
  color: #fff;
  font-weight: 600;
}

.page-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
  background: #f5f5f5;
}

.page-btn.ellipsis {
  border: none;
  background: transparent;
  cursor: default;
  color: var(--text-muted);
}

.page-btn.ellipsis:hover {
  border: none;
  color: var(--text-muted);
  background: transparent;
}

@media (max-width: 768px) {
  .custom-pagination {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .pagination-controls {
    flex-wrap: wrap;
  }
}
</style>
