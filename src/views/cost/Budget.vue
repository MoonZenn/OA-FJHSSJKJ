<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">预算制定</h1>
      <div class="page-actions">
        <button class="layui-btn layui-btn-sm" @click="refreshData" :disabled="loading">
          <span v-if="loading">加载中...</span>
          <span v-else>🔄 刷新</span>
        </button>
        <button class="layui-btn" v-if="canAdd" @click="openModal('add')">+ 新增预算</button>
      </div>
    </div>

    <div class="layui-card">
      <div class="layui-card-body">
        <div class="search-bar">
          <select v-model="searchForm.projectId" class="layui-input" @change="handleSearch">
            <option value="">全部项目</option>
            <option v-for="p in projectList" :key="p.id" :value="p.id">{{ p.name }}</option>
          </select>
          <select v-model="searchForm.status" class="layui-input" @change="handleSearch">
            <option value="">全部状态</option>
            <option value="草稿">草稿</option>
            <option value="待审核">待审核</option>
            <option value="已通过">已通过</option>
          </select>
          <select v-model="searchForm.creator" class="layui-input" @change="handleSearch">
            <option value="">全部创建人</option>
            <option v-for="u in creatorList" :key="u.id" :value="u.id">{{ u.name }}</option>
          </select>
          <button class="layui-btn layui-btn-primary" @click="handleSearch">搜索</button>
          <button class="layui-btn layui-btn-primary" @click="resetSearch">重置</button>
        </div>
        <div class="layui-table-wrap">
          <table class="layui-table">
            <thead>
              <tr>
                <th>预算名称</th>
                <th>所属项目</th>
                <th>预算金额</th>
                <th>预算年度</th>
                <th>预算类型</th>
                <th>编制人</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in tableData" :key="item.id">
                <td>{{ item.name }}</td>
                <td>{{ item.project }}</td>
                <td>¥{{ (item.amount || 0).toLocaleString() }}</td>
                <td>{{ item.year }}</td>
                <td>{{ item.type || '-' }}</td>
                <td>{{ item.creator }}</td>
                <td>
                  <span class="layui-badge" :class="'layui-badge-' + item.statusClass">{{ item.status }}</span>
                </td>
                <td>
                  <a class="text-primary" @click="openModal('view', item)">详情</a>
                  <span class="text-muted" v-if="canEdit && item.status !== '已通过'"> | </span>
                  <a class="text-primary" v-if="canEdit && item.status !== '已通过'" @click="openModal('edit', item)">编辑</a>
                  <span class="text-muted" v-if="canSubmit && item.status === '草稿'"> | </span>
                  <a class="text-warning" v-if="canSubmit && item.status === '草稿'" @click="handleSubmit(item)">提交</a>
                  <span class="text-muted" v-if="canApprove && item.status === '待审核'"> | </span>
                  <a class="text-success" v-if="canApprove && item.status === '待审核'" @click="handleApprove(item)">审批</a>
                  <span class="text-muted" v-if="canDelete && item.status !== '已通过'"> | </span>
                  <a class="text-danger" v-if="canDelete && item.status !== '已通过'" @click="handleDelete(item)">删除</a>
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
            <label class="layui-form-label">预算名称</label>
            <div class="layui-form-input">
              <input type="text" v-model="form.name" class="layui-input" placeholder="请输入预算名称" />
            </div>
          </div>
          <div class="layui-form-item" v-if="modalType !== 'view'">
            <label class="layui-form-label">所属项目</label>
            <div class="layui-form-input">
              <select v-model="form.projectId" class="layui-input">
                <option :value="null">请选择项目</option>
                <option v-for="p in projectList" :key="p.id" :value="p.id">{{ p.name }}</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item" v-if="modalType !== 'view'">
            <label class="layui-form-label">预算金额</label>
            <div class="layui-form-input">
              <input type="number" v-model="form.amount" class="layui-input" placeholder="请输入预算金额" @input="handleAmountChange" />
              <div v-if="form.projectId && form.amount" class="budget-check-tip" :class="{ 'is-warning': !budgetCheck.valid }">
                <template v-if="budgetCheck.contractAmount > 0">
                  <span>合同金额: ¥{{ budgetCheck.contractAmount?.toLocaleString() }}</span>
                  <span> | 已有预算: ¥{{ budgetCheck.existingBudget?.toLocaleString() }}</span>
                  <span> | 预算总额: ¥{{ budgetCheck.newTotal?.toLocaleString() }}</span>
                  <span v-if="!budgetCheck.valid" class="warning-text"> ⚠️ {{ budgetCheck.message }}</span>
                </template>
                <template v-else>
                  <span class="warning-text">⚠️ 项目合同金额未设置</span>
                </template>
              </div>
            </div>
          </div>
          <div class="layui-form-item" v-if="modalType !== 'view'">
            <label class="layui-form-label">预算年度</label>
            <div class="layui-form-input">
              <select v-model="form.year" class="layui-input">
                <option value="2024">2024</option>
                <option value="2025">2025</option>
                <option value="2026">2026</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item" v-if="modalType !== 'view'">
            <label class="layui-form-label">预算类型</label>
            <div class="layui-form-input">
              <select v-model="form.type" class="layui-input">
                <option value="人工成本">人工成本</option>
                <option value="设备成本">设备成本</option>
                <option value="材料成本">材料成本</option>
                <option value="其他">其他</option>
              </select>
            </div>
          </div>
          <template v-if="modalType === 'view'">
            <div class="detail-row">
              <span class="detail-label">预算名称：</span>
              <span class="detail-value">{{ form.name }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">所属项目：</span>
              <span class="detail-value">{{ getProjectName(form.projectId) }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">预算金额：</span>
              <span class="detail-value">¥{{ (form.amount || 0).toLocaleString() }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">预算年度：</span>
              <span class="detail-value">{{ form.year }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">预算类型：</span>
              <span class="detail-value">{{ form.type || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">编制人：</span>
              <span class="detail-value">{{ form.creator }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">状态：</span>
              <span class="layui-badge" :class="'layui-badge-' + form.statusClass">{{ form.status }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">创建时间：</span>
              <span class="detail-value">{{ form.createTime }}</span>
            </div>
            <div class="detail-row" v-if="form.approveTime">
              <span class="detail-label">审批时间：</span>
              <span class="detail-value">{{ form.approveTime }}</span>
            </div>
            <div class="detail-row" v-if="form.approver">
              <span class="detail-label">审批人：</span>
              <span class="detail-value">{{ form.approver }}</span>
            </div>
          </template>
        </div>
        <div class="modal-footer">
          <button class="layui-btn layui-btn-primary" @click="showModal = false">取消</button>
          <button class="layui-btn" v-if="modalType !== 'view'" @click="handleSubmitForm">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapState } from 'vuex'
import { getBudgetPage, createBudget, updateBudget, deleteBudget, submitBudget, approveBudget, getProjectList, checkBudget, getUserList } from '@/api'

export default {
  name: 'Budget',
  data() {
    return {
      loading: false,
      searchForm: { projectId: '', status: '', creator: '' },
      tableData: [],
      projectList: [],
      creatorList: [],
      pagination: {
        page: 1,
        pageSize: 10,
        total: 0
      },
      showModal: false,
      budgetCheck: {
        valid: true,
        message: '',
        contractAmount: 0,
        existingBudget: 0,
        newTotal: 0
      },
      modalType: 'add',
      form: {}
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
      return this.userRole === 'admin' || this.userRole === 'departmentmanager' || this.userRole === 'projectmanager'
    },
    canEdit() {
      return this.userRole === 'admin' || this.userRole === 'departmentmanager' || this.userRole === 'projectmanager'
    },
    canDelete() {
      return this.userRole === 'admin'
    },
    canSubmit() {
      return this.userRole === 'admin' || this.userRole === 'departmentmanager' || this.userRole === 'projectmanager'
    },
    canApprove() {
      return this.userRole === 'admin'
    },
    modalTitle() {
      const titles = { add: '新增预算', edit: '编辑预算', view: '预算详情' }
      return titles[this.modalType]
    }
  },
  mounted() {
    this.loadProjectList()
    this.loadCreatorList()
    this.loadData()
  },
  methods: {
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
    async loadData() {
      this.loading = true
      try {
        const params = {
          page: this.pagination.page,
          size: this.pagination.pageSize
        }
        if (this.searchForm.projectId) {
          params.projectId = this.searchForm.projectId
        }
        if (this.searchForm.status) {
          params.status = this.searchForm.status
        }
        if (this.searchForm.creator) {
          params.createBy = this.searchForm.creator
        }
        const res = await getBudgetPage(params)
        if (res.code === 0) {
          this.tableData = res.data.records || []
          this.pagination.total = res.data.total || 0
        }
      } catch (error) {
        console.error('加载失败:', error)
      }
      this.loading = false
    },
    handleSearch() {
      this.pagination.page = 1
      this.loadData()
    },
    resetSearch() {
      this.searchForm = { projectId: '', status: '', creator: '' }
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
      this.budgetCheck = { valid: true, message: '', contractAmount: 0, existingBudget: 0, newTotal: 0 }
      if (type === 'add') {
        this.form = {
          name: '',
          projectId: null,
          amount: '',
          year: '2024',
          type: '人工成本',
          status: '草稿',
          statusClass: 'default'
        }
      } else if (type === 'edit' || type === 'view') {
        this.form = { ...item }
      }
      this.showModal = true
    },
    getProjectName(projectId) {
      if (!projectId) return '-'
      const project = this.projectList.find(p => p.id === projectId)
      return project ? project.name : '-'
    },
    async handleAmountChange() {
      if (!this.form.projectId || !this.form.amount) {
        this.budgetCheck = { valid: true, message: '', contractAmount: 0, existingBudget: 0, newTotal: 0 }
        return
      }
      try {
        const params = {
          projectId: this.form.projectId,
          amount: Number(this.form.amount)
        }
        if (this.modalType === 'edit' && this.form.id) {
          params.excludeId = this.form.id
        }
        const res = await checkBudget(params)
        if (res.code === 0) {
          this.budgetCheck = res.data
        }
      } catch (error) {
        console.error('预算校验失败:', error)
      }
    },
    async handleSubmitForm() {
      if (!this.form.name || !this.form.projectId || !this.form.amount) {
        this.$message.warning('请填写完整信息')
        return
      }
      
      if (!this.budgetCheck.valid) {
        this.$message.warning(this.budgetCheck.message || '预算总额将超过合同金额')
        return
      }
      
      const project = this.projectList.find(p => p.id === this.form.projectId)
      const submitData = {
        ...this.form,
        project: project ? project.name : ''
      }
      
      try {
        let res
        if (this.modalType === 'add') {
          res = await createBudget(submitData)
        } else {
          res = await updateBudget(this.form.id, submitData)
        }
        if (res.code === 0) {
          this.showModal = false
          this.$message.success('保存成功')
          this.loadData()
        } else {
          this.$message.error(res.message || '操作失败')
        }
      } catch (error) {
        this.$message.error('操作失败')
      }
    },
    async handleSubmit(item) {
      try {
        await this.$confirm(`确定要提交「${item.name}」进行审批吗？`, '提示')
        await submitBudget(item.id)
        this.$message.success('提交成功')
        this.loadData()
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('提交失败')
        }
      }
    },
    async handleApprove(item) {
      try {
        await this.$confirm(`确定要审批通过「${item.name}」吗？`, '提示')
        await approveBudget(item.id, this.userRole)
        this.$message.success('审批成功')
        this.loadData()
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('审批失败')
        }
      }
    },
    async handleDelete(item) {
      try {
        await this.$confirm(`确定要删除「${item.name}」吗？`, '提示')
        await deleteBudget(item.id)
        this.$message.success('删除成功')
        this.loadData()
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败')
        }
      }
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

.budget-check-tip {
  margin-top: 8px;
  padding: 8px 12px;
  background: #f0f9f8;
  border-radius: 4px;
  font-size: 12px;
  color: #666;
}

.budget-check-tip.is-warning {
  background: #fff7e6;
  border: 1px solid #ffd591;
}

.budget-check-tip .warning-text {
  color: #fa8c16;
  font-weight: 500;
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
.text-success { color: var(--success); }
.text-warning { color: var(--warning); }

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
</style>
