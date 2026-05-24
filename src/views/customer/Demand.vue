<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">需求管理</h1>
      <div class="page-actions">
        <button class="layui-btn layui-btn-sm" @click="refreshData" :disabled="loading">
          <span v-if="loading">加载中...</span>
          <span v-else>刷新</span>
        </button>
        <button class="layui-btn" @click="openCreateModal">+ 新增需求</button>
      </div>
    </div>

    <div class="stat-cards" style="grid-template-columns: repeat(4, 1fr);">
      <div class="stat-card hover-card" @click="filterByStatus('')">
        <div class="stat-card-icon teal">📋</div>
        <div class="stat-card-info"><div class="stat-card-num">{{ stats.total || 0 }}</div><div class="stat-card-label">需求总数</div></div>
      </div>
      <div class="stat-card hover-card" @click="filterByStatus('待处理')">
        <div class="stat-card-icon blue">⏳</div>
        <div class="stat-card-info"><div class="stat-card-num">{{ stats.pending || 0 }}</div><div class="stat-card-label">待处理</div></div>
      </div>
      <div class="stat-card hover-card" @click="filterByStatus('处理中')">
        <div class="stat-card-icon orange">🔄</div>
        <div class="stat-card-info"><div class="stat-card-num">{{ stats.processing || 0 }}</div><div class="stat-card-label">处理中</div></div>
      </div>
      <div class="stat-card hover-card" @click="filterByStatus('已完成')">
        <div class="stat-card-icon green">✅</div>
        <div class="stat-card-info"><div class="stat-card-num">{{ stats.completed || 0 }}</div><div class="stat-card-label">已完成</div></div>
      </div>
    </div>

    <div class="layui-card">
      <div class="layui-card-body">
        <div class="search-bar">
          <input type="text" v-model="searchForm.title" placeholder="需求标题" class="layui-input" style="width: 180px;" @keyup.enter="handleSearch" />
          <select v-model="searchForm.status" class="layui-input" style="width: 120px;" @change="handleSearch">
            <option value="">全部状态</option>
            <option value="待处理">待处理</option>
            <option value="处理中">处理中</option>
            <option value="已完成">已完成</option>
          </select>
          <select v-model="searchForm.priority" class="layui-input" style="width: 120px;" @change="handleSearch">
            <option value="">全部优先级</option>
            <option value="紧急">紧急</option>
            <option value="重要">重要</option>
            <option value="普通">普通</option>
          </select>
          <button class="layui-btn layui-btn-primary" @click="handleSearch">搜索</button>
          <button class="layui-btn layui-btn-primary" @click="resetSearch">重置</button>
        </div>
        <div class="layui-table-wrap">
          <table class="layui-table">
            <thead>
              <tr>
                <th>需求编号</th>
                <th>需求标题</th>
                <th>客户名称</th>
                <th>优先级</th>
                <th>状态</th>
                <th>请求人</th>
                <th>负责人</th>
                <th>创建时间</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in demandList" :key="item.id">
                <td>{{ item.code }}</td>
                <td>{{ item.title }}</td>
                <td>{{ item.customer || '-' }}</td>
                <td><span class="layui-badge" :class="'layui-badge-' + getPriorityClass(item.priority)">{{ item.priority }}</span></td>
                <td><span class="layui-badge" :class="'layui-badge-' + getStatusClass(item.status)">{{ item.status }}</span></td>
                <td>{{ getUserName(item.createBy) }}</td>
                <td>{{ item.handler || '-' }}</td>
                <td>{{ formatTime(item.createTime) }}</td>
                <td>
                  <a class="text-primary" @click="openDetailModal(item)">详情</a>
                  <template v-if="canHandle(item)">
                    <span class="text-muted"> | </span>
                    <a class="text-success" @click="handleDemand(item)">处理</a>
                  </template>
                  <template v-if="canComplete(item)">
                    <span class="text-muted"> | </span>
                    <a class="text-primary" @click="completeDemand(item)">完成</a>
                  </template>
                  <template v-if="canEdit(item)">
                    <span class="text-muted"> | </span>
                    <a class="text-primary" @click="openEditModal(item)">编辑</a>
                  </template>
                  <template v-if="canDelete(item)">
                    <span class="text-muted"> | </span>
                    <a class="text-danger" @click="handleDelete(item)">删除</a>
                  </template>
                </td>
              </tr>
              <tr v-if="demandList.length === 0 && !loading">
                <td colspan="9" class="empty-tip">暂无数据</td>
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
      <div class="modal" style="width:600px">
        <div class="modal-header">
          <span>需求详情</span>
          <button class="modal-close" @click="showDetailModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="detail-grid">
            <div class="detail-item"><label>需求编号</label><span>{{ detailItem.code }}</span></div>
            <div class="detail-item"><label>需求标题</label><span>{{ detailItem.title }}</span></div>
            <div class="detail-item"><label>客户名称</label><span>{{ detailItem.customer || '-' }}</span></div>
            <div class="detail-item"><label>优先级</label><span class="layui-badge" :class="'layui-badge-' + getPriorityClass(detailItem.priority)">{{ detailItem.priority }}</span></div>
            <div class="detail-item"><label>状态</label><span class="layui-badge" :class="'layui-badge-' + getStatusClass(detailItem.status)">{{ detailItem.status }}</span></div>
            <div class="detail-item"><label>请求人</label><span>{{ getUserName(detailItem.createBy) }}</span></div>
            <div class="detail-item"><label>负责人</label><span>{{ detailItem.handler || '-' }}</span></div>
            <div class="detail-item"><label>关联项目</label><span>{{ detailItem.projectName || '-' }}</span></div>
            <div class="detail-item"><label>创建时间</label><span>{{ formatTime(detailItem.createTime) }}</span></div>
            <div class="detail-item full-width"><label>需求描述</label><span>{{ detailItem.description || '暂无描述' }}</span></div>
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
          <span>{{ formMode === 'create' ? '新增需求' : '编辑需求' }}</span>
          <button class="modal-close" @click="showFormModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="layui-form-item">
            <label class="layui-form-label">需求编号</label>
            <div class="layui-input-block">
              <input v-model="demandForm.code" class="layui-input" disabled placeholder="自动生成" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">需求标题 <span class="required">*</span></label>
            <div class="layui-input-block">
              <input v-model="demandForm.title" class="layui-input" placeholder="请输入需求标题" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">客户名称</label>
            <div class="layui-input-block">
              <select v-model="demandForm.customer" class="layui-input">
                <option value="">请选择客户</option>
                <option v-for="c in customerList" :key="c.id" :value="c.name">{{ c.name }}</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">优先级</label>
            <div class="layui-input-block">
              <select v-model="demandForm.priority" class="layui-input">
                <option value="普通">普通</option>
                <option value="重要">重要</option>
                <option value="紧急">紧急</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">关联项目</label>
            <div class="layui-input-block">
              <select v-model="demandForm.projectId" class="layui-input">
                <option :value="null">请选择项目</option>
                <option v-for="p in projectList" :key="p.id" :value="p.id">{{ p.name }}</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">负责人 <span class="required">*</span></label>
            <div class="layui-input-block">
              <select v-model="demandForm.handlerId" class="layui-input" @change="onHandlerChange">
                <option :value="null">请选择负责人</option>
                <option v-for="u in userList" :key="u.id" :value="u.id">{{ u.name }}</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">需求描述</label>
            <div class="layui-input-block">
              <textarea v-model="demandForm.description" class="layui-textarea" rows="4" placeholder="请输入需求描述"></textarea>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="layui-btn layui-btn-primary" @click="showFormModal = false">取消</button>
          <button class="layui-btn" @click="handleFormSubmit" :disabled="submitting || !demandForm.title || !demandForm.handlerId">{{ submitting ? '提交中...' : '提交' }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getDemandPage, getDemandStat, createDemand, updateDemand, deleteDemand, handleDemand, completeDemand, getProjectList, getUserList, getCustomerList } from '@/api'

export default {
  name: 'CustomerDemand',
  data() {
    return {
      loading: false,
      submitting: false,
      currentUser: null,
      searchForm: { title: '', status: '', priority: '' },
      demandList: [],
      stats: { total: 0, pending: 0, processing: 0, completed: 0 },
      pagination: { page: 1, pageSize: 10, total: 0 },
      projectList: [],
      userList: [],
      customerList: [],
      showDetailModal: false,
      detailItem: {},
      showFormModal: false,
      formMode: 'create',
      demandForm: { code: '', title: '', customer: '', priority: '普通', projectId: null, handler: '', handlerId: null, description: '' }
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
    }
  },
  mounted() {
    this.loadCurrentUser()
    this.loadDemands()
    this.loadStats()
    this.loadProjects()
    this.loadUsers()
    this.loadCustomers()
  },
  methods: {
    loadCurrentUser() {
      const userInfo = localStorage.getItem('userInfo')
      if (userInfo) {
        try { this.currentUser = JSON.parse(userInfo) } catch (e) { this.currentUser = null }
      }
    },
    async loadDemands() {
      this.loading = true
      try {
        const params = { page: this.pagination.page, size: this.pagination.pageSize }
        if (this.searchForm.title) params.title = this.searchForm.title
        if (this.searchForm.status) params.status = this.searchForm.status
        if (this.searchForm.priority) params.priority = this.searchForm.priority
        const res = await getDemandPage(params)
        if (res.code === 0) {
          this.demandList = res.data.records || []
          this.pagination.total = res.data.total || 0
        }
      } catch (e) {}
      this.loading = false
    },
    async loadStats() {
      try {
        const res = await getDemandStat()
        if (res.code === 0) {
          this.stats = res.data || {}
        }
      } catch (e) {}
    },
    async loadProjects() {
      try {
        const res = await getProjectList()
        if (res.code === 0) {
          this.projectList = res.data || []
        }
      } catch (e) {}
    },
    async loadUsers() {
      try {
        const res = await getUserList({ page: 1, size: 999 })
        if (res.code === 0) {
          this.userList = res.data.records || []
        }
      } catch (e) {}
    },
    async loadCustomers() {
      try {
        const res = await getCustomerList()
        if (res.code === 0) {
          this.customerList = res.data || []
        }
      } catch (e) {}
    },
    handleSearch() {
      this.pagination.page = 1
      this.loadDemands()
    },
    resetSearch() {
      this.searchForm = { title: '', status: '', priority: '' }
      this.pagination.page = 1
      this.loadDemands()
    },
    filterByStatus(status) {
      this.searchForm.status = status
      this.pagination.page = 1
      this.loadDemands()
    },
    refreshData() {
      this.loadDemands()
      this.loadStats()
    },
    goToPage(page) {
      if (page >= 1 && page <= this.totalPages) {
        this.pagination.page = page
        this.loadDemands()
      }
    },
    handlePageSizeChange() {
      this.pagination.page = 1
      this.loadDemands()
    },
    openDetailModal(item) {
      this.detailItem = item
      const project = this.projectList.find(p => p.id === item.projectId)
      this.detailItem.projectName = project ? project.name : '-'
      this.showDetailModal = true
    },
    openCreateModal() {
      this.formMode = 'create'
      this.demandForm = { code: '自动生成', title: '', customer: '', priority: '普通', projectId: null, handler: '', handlerId: null, description: '' }
      this.showFormModal = true
    },
    openEditModal(item) {
      this.formMode = 'edit'
      this.demandForm = { ...item }
      this.showFormModal = true
    },
    onHandlerChange() {
      const user = this.userList.find(u => u.id === this.demandForm.handlerId)
      this.demandForm.handler = user ? user.name : ''
    },
    async handleFormSubmit() {
      if (!this.demandForm.title) {
        this.$message.warning('请输入需求标题')
        return
      }
      if (!this.demandForm.handlerId) {
        this.$message.warning('请选择负责人')
        return
      }
      this.submitting = true
      try {
        if (this.formMode === 'create') {
          const res = await createDemand(this.demandForm)
          if (res.code === 0) {
            this.$message.success('需求添加成功，已通知负责人')
            this.showFormModal = false
            this.loadDemands()
            this.loadStats()
          } else {
            this.$message.error(res.message || '添加失败')
          }
        } else {
          const res = await updateDemand(this.demandForm)
          if (res.code === 0) {
            this.$message.success('保存成功')
            this.showFormModal = false
            this.loadDemands()
          } else {
            this.$message.error(res.message || '保存失败')
          }
        }
      } catch (e) {
        this.$message.error(this.formMode === 'create' ? '添加失败' : '保存失败')
      }
      this.submitting = false
    },
    async handleDemand(item) {
      try {
        await this.$confirm('确认开始处理该需求？', '提示', { type: 'info' })
        const res = await handleDemand(item.id)
        if (res.code === 0) {
          this.$message.success('已开始处理')
          this.loadDemands()
          this.loadStats()
        }
      } catch (e) {}
    },
    async completeDemand(item) {
      try {
        await this.$confirm('确认该需求已完成？', '提示', { type: 'info' })
        const res = await completeDemand(item.id)
        if (res.code === 0) {
          this.$message.success('需求已完成')
          this.loadDemands()
          this.loadStats()
        }
      } catch (e) {}
    },
    async handleDelete(item) {
      try {
        await this.$confirm('确定要删除该需求吗？', '提示', { type: 'warning' })
        const res = await deleteDemand(item.id)
        if (res.code === 0) {
          this.$message.success('删除成功')
          this.loadDemands()
          this.loadStats()
        } else {
          this.$message.error(res.message || '删除失败')
        }
      } catch (e) {}
    },
    canHandle(item) {
      if (item.status !== '待处理') return false
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      if (roles.includes('admin') || roles.includes('departmentmanager')) return true
      return item.handlerId === this.currentUser.id
    },
    canComplete(item) {
      if (item.status !== '处理中') return false
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      if (roles.includes('admin') || roles.includes('departmentmanager')) return true
      return item.handlerId === this.currentUser.id
    },
    canEdit(item) {
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      if (roles.includes('admin') || roles.includes('departmentmanager')) return true
      return item.createBy === this.currentUser.id
    },
    canDelete(item) {
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      return roles.includes('admin') || roles.includes('departmentmanager')
    },
    getPriorityClass(priority) {
      if (priority === '紧急') return 'danger'
      if (priority === '重要') return 'warning'
      return 'primary'
    },
    getUserName(userId) {
      if (!userId) return '-'
      const user = this.userList.find(u => u.id === userId)
      return user ? user.name : '-'
    },
    getStatusClass(status) {
      if (status === '已完成') return 'success'
      if (status === '处理中') return 'warning'
      if (status === '待处理') return 'info'
      return 'primary'
    },
    formatTime(time) {
      if (!time) return '-'
      if (typeof time === 'string') return time
      const d = new Date(time)
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
    }
  }
}
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-title { font-size: 18px; font-weight: 600; }
.page-actions { display: flex; gap: 10px; }

.stat-cards { display: grid; gap: 16px; margin-bottom: 16px; }
.stat-card { display: flex; align-items: center; gap: 16px; padding: 20px; background: #fff; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); cursor: pointer; transition: all 0.3s ease; }
.stat-card.hover-card:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,0.12); }
.stat-card-icon { width: 48px; height: 48px; border-radius: 12px; display: flex; align-items: center; justify-content: center; font-size: 24px; }
.stat-card-icon.teal { background: rgba(0, 150, 136, 0.1); }
.stat-card-icon.blue { background: rgba(33, 150, 243, 0.1); }
.stat-card-icon.orange { background: rgba(255, 152, 0, 0.1); }
.stat-card-icon.green { background: rgba(76, 175, 80, 0.1); }
.stat-card-num { font-size: 24px; font-weight: 600; color: var(--text-color); }
.stat-card-label { font-size: 13px; color: var(--text-muted); }

.search-bar { display: flex; gap: 10px; align-items: center; margin-bottom: 16px; flex-wrap: wrap; }

.text-primary { color: var(--primary); cursor: pointer; }
.text-success { color: #4caf50; cursor: pointer; }
.text-danger { color: #ff5722; cursor: pointer; }
.text-muted { color: var(--text-muted); }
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
.page-size-select { padding: 6px 12px; border: 1px solid var(--border-color); border-radius: 4px; background: #fff; color: var(--text-color); font-size: 14px; cursor: pointer; outline: none; transition: border-color 0.2s; }
.page-size-select:hover { border-color: var(--primary); }
.page-size-select:focus { border-color: var(--primary); box-shadow: 0 0 0 2px rgba(0, 150, 136, 0.1); }
.pagination-controls { display: flex; align-items: center; gap: 4px; }
.page-btn { min-width: 36px; height: 36px; padding: 0 8px; border: 1px solid var(--border-color); border-radius: 6px; background: #fff; color: var(--text-color); font-size: 14px; cursor: pointer; transition: all 0.2s; display: flex; align-items: center; justify-content: center; }
.page-btn:hover:not(:disabled) { border-color: var(--primary); color: var(--primary); background: rgba(0, 150, 136, 0.05); }
.page-btn.active { background: var(--primary); border-color: var(--primary); color: #fff; font-weight: 600; }
.page-btn:disabled { opacity: 0.4; cursor: not-allowed; background: #f5f5f5; }
.page-btn.ellipsis { border: none; background: transparent; cursor: default; color: var(--text-muted); }
.page-btn.ellipsis:hover { border: none; color: var(--text-muted); background: transparent; }
</style>
