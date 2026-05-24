<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">项目计划</h1>
      <div class="page-actions">
        <button class="layui-btn layui-btn-sm" @click="refreshData" :disabled="loading">
          <span v-if="loading">加载中...</span>
          <span v-else>刷新</span>
        </button>
        <button class="layui-btn" @click="openCreateModal">+ 新建计划</button>
      </div>
    </div>

    <div class="layui-card">
      <div class="layui-card-body">
        <div class="search-bar">
          <input type="text" v-model="searchForm.name" placeholder="计划名称" class="layui-input" @keyup.enter="handleSearch" />
          <select v-model="searchForm.status" class="layui-input" @change="handleSearch">
            <option value="">全部状态</option>
            <option value="未开始">未开始</option>
            <option value="进行中">进行中</option>
            <option value="已完成">已完成</option>
          </select>
          <select v-model="searchForm.projectId" class="layui-input" @change="handleSearch">
            <option value="">全部项目</option>
            <option v-for="p in projectList" :key="p.id" :value="p.id">{{ p.name }}</option>
          </select>
          <button class="layui-btn layui-btn-primary" @click="handleSearch">搜索</button>
          <button class="layui-btn layui-btn-primary" @click="resetSearch">重置</button>
        </div>
        <div class="layui-table-wrap">
          <table class="layui-table">
            <thead>
              <tr>
                <th>计划名称</th>
                <th>关联项目</th>
                <th>计划周期</th>
                <th>计划负责人</th>
                <th>进度</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in plans" :key="item.id">
                <td>{{ item.name }}</td>
                <td>{{ getProjectName(item.projectId) }}</td>
                <td>{{ formatDateRange(item.startDate, item.endDate) }}</td>
                <td>{{ getLeaderName(item.leaderId) }}</td>
                <td>
                  <div class="progress-bar-inline">
                    <div class="progress-bar"><div class="progress-value" :style="{width: (item.progress || 0) + '%', background: (item.progress || 0) < 50 ? '#ff9800' : ''}"></div></div>
                    <span>{{ item.progress || 0 }}%</span>
                  </div>
                </td>
                <td><span class="layui-badge" :class="'layui-badge-' + getStatusClass(item.status)">{{ item.status }}</span></td>
                <td>
                  <a class="text-primary" @click="openDetailModal(item)">详情</a>
                  <template v-if="canEditPlan(item)">
                    <span class="text-muted"> | </span>
                    <a class="text-primary" @click="openEditModal(item)">编辑</a>
                  </template>
                  <template v-if="canDeletePlan(item)">
                    <span class="text-muted"> | </span>
                    <a class="text-danger" @click="handleDelete(item)">删除</a>
                  </template>
                </td>
              </tr>
              <tr v-if="plans.length === 0">
                <td colspan="7" class="empty-tip">暂无数据</td>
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
      <div class="modal" style="width:500px">
        <div class="modal-header">
          <span>计划详情</span>
          <button class="modal-close" @click="showDetailModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="detail-grid">
            <div class="detail-item"><label>计划名称</label><span>{{ detailPlan.name }}</span></div>
            <div class="detail-item"><label>关联项目</label><span>{{ getProjectName(detailPlan.projectId) }}</span></div>
            <div class="detail-item"><label>开始日期</label><span>{{ formatDate(detailPlan.startDate) }}</span></div>
            <div class="detail-item"><label>结束日期</label><span>{{ formatDate(detailPlan.endDate) }}</span></div>
            <div class="detail-item"><label>负责人</label><span>{{ getLeaderName(detailPlan.leaderId) }}</span></div>
            <div class="detail-item"><label>进度</label><span>{{ detailPlan.progress || 0 }}%</span></div>
            <div class="detail-item"><label>状态</label><span class="layui-badge" :class="'layui-badge-' + getStatusClass(detailPlan.status)">{{ detailPlan.status }}</span></div>
            <div class="detail-item"><label>创建时间</label><span>{{ formatDateTime(detailPlan.createTime) }}</span></div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="layui-btn layui-btn-primary" @click="showDetailModal = false">关闭</button>
        </div>
      </div>
    </div>

    <div class="modal-mask" v-if="showFormModal" @click.self="showFormModal = false">
      <div class="modal" style="width:500px">
        <div class="modal-header">
          <span>{{ formMode === 'create' ? '新建计划' : '编辑计划' }}</span>
          <button class="modal-close" @click="showFormModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="layui-form-item">
            <label class="layui-form-label">计划名称 <span class="required">*</span></label>
            <div class="layui-input-block">
              <input v-model="planForm.name" class="layui-input" placeholder="请输入计划名称" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">关联项目 <span class="required">*</span></label>
            <div class="layui-input-block">
              <select v-model="planForm.projectId" class="layui-input">
                <option :value="null">请选择项目</option>
                <option v-for="p in projectList" :key="p.id" :value="p.id">{{ p.name }}</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">开始日期</label>
            <div class="layui-input-block">
              <input v-model="planForm.startDate" type="date" class="layui-input" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">结束日期</label>
            <div class="layui-input-block">
              <input v-model="planForm.endDate" type="date" class="layui-input" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">负责人</label>
            <div class="layui-input-block">
              <select v-model="planForm.leaderId" class="layui-input">
                <option :value="null">请选择负责人</option>
                <option v-for="u in userList" :key="u.id" :value="u.id">{{ u.name }}</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">进度</label>
            <div class="layui-input-block">
              <input v-model.number="planForm.progress" type="number" min="0" max="100" class="layui-input" placeholder="0-100" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">状态</label>
            <div class="layui-input-block">
              <select v-model="planForm.status" class="layui-input">
                <option value="未开始">未开始</option>
                <option value="进行中">进行中</option>
                <option value="已完成">已完成</option>
              </select>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="layui-btn" @click="handleFormSubmit" :disabled="formSubmitting">
            {{ formSubmitting ? '保存中...' : '保存' }}
          </button>
          <button class="layui-btn layui-btn-primary" @click="showFormModal = false">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getPlanPage, getPlanById, createPlan, updatePlan, deletePlan, getProjectList, getUserList } from '@/api'

export default {
  name: 'ProjectPlan',
  data() {
    return {
      loading: false,
      searchForm: { name: '', status: '', projectId: '' },
      plans: [],
      projectList: [],
      userList: [],
      pagination: { page: 1, pageSize: 10, total: 0 },
      currentUser: null,
      showDetailModal: false,
      detailPlan: {},
      showFormModal: false,
      formMode: 'create',
      formSubmitting: false,
      planForm: {
        id: null,
        name: '',
        projectId: null,
        startDate: '',
        endDate: '',
        leaderId: null,
        progress: 0,
        status: '未开始'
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
    }
  },
  mounted() {
    this.loadCurrentUser()
    this.loadDropdownData()
    this.loadPlans()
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
        const [projRes, userRes] = await Promise.all([
          getProjectList(),
          getUserList({ page: 1, size: 9999 })
        ])
        if (projRes.code === 0) this.projectList = projRes.data || []
        if (userRes.code === 0) this.userList = (userRes.data && userRes.data.records) ? userRes.data.records : []
      } catch (e) {}
    },
    async loadPlans() {
      this.loading = true
      try {
        const params = { page: this.pagination.page, size: this.pagination.pageSize }
        if (this.searchForm.name) params.name = this.searchForm.name
        if (this.searchForm.status) params.status = this.searchForm.status
        if (this.searchForm.projectId) params.projectId = this.searchForm.projectId
        const res = await getPlanPage(params)
        if (res.code === 0) {
          this.plans = res.data.records || []
          this.pagination.total = res.data.total || 0
        }
      } catch (e) {}
      this.loading = false
    },
    handleSearch() {
      this.pagination.page = 1
      this.loadPlans()
    },
    resetSearch() {
      this.searchForm = { name: '', status: '', projectId: '' }
      this.pagination.page = 1
      this.loadPlans()
    },
    refreshData() {
      this.loadPlans()
    },
    goToPage(page) {
      if (page >= 1 && page <= this.totalPages) {
        this.pagination.page = page
        this.loadPlans()
      }
    },
    handlePageSizeChange() {
      this.pagination.page = 1
      this.loadPlans()
    },
    openDetailModal(item) {
      this.detailPlan = item
      this.showDetailModal = true
    },
    openCreateModal() {
      this.formMode = 'create'
      this.planForm = {
        id: null,
        name: '',
        projectId: null,
        startDate: '',
        endDate: '',
        leaderId: null,
        progress: 0,
        status: '未开始'
      }
      this.showFormModal = true
    },
    openEditModal(item) {
      this.formMode = 'edit'
      this.planForm = {
        id: item.id,
        name: item.name || '',
        projectId: item.projectId,
        startDate: this.toDateInputValue(item.startDate),
        endDate: this.toDateInputValue(item.endDate),
        leaderId: item.leaderId,
        progress: item.progress || 0,
        status: item.status || '未开始'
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
      if (!this.planForm.name.trim()) { this.$message.warning('请输入计划名称'); return }
      if (!this.planForm.projectId) { this.$message.warning('请选择关联项目'); return }
      this.formSubmitting = true
      try {
        const data = { ...this.planForm }
        const res = this.formMode === 'create'
          ? await createPlan(data)
          : await updatePlan(data)
        if (res.code === 0) {
          this.$message.success(this.formMode === 'create' ? '计划创建成功' : '计划更新成功')
          this.showFormModal = false
          this.loadPlans()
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
        await this.$confirm('确定要删除该计划吗？此操作不可恢复。', '提示', {
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          type: 'warning'
        })
        const res = await deletePlan(item.id)
        if (res.code === 0) {
          this.$message.success('删除成功')
          this.loadPlans()
        }
      } catch (e) {}
    },
    canEditPlan(item) {
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      if (roles.includes('admin') || roles.includes('departmentmanager')) return true
      const project = this.projectList.find(p => p.id === item.projectId)
      if (project && project.leaderId === this.currentUser.id) return true
      if (item.leaderId === this.currentUser.id) return true
      if (item.createBy === this.currentUser.id) return true
      return false
    },
    canDeletePlan(item) {
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      if (roles.includes('admin') || roles.includes('departmentmanager')) return true
      const project = this.projectList.find(p => p.id === item.projectId)
      if (project && project.leaderId === this.currentUser.id) return true
      if (item.leaderId === this.currentUser.id) return true
      if (item.createBy === this.currentUser.id) return true
      return false
    },
    getProjectName(projectId) {
      if (!projectId) return '-'
      const project = this.projectList.find(p => p.id === projectId)
      return project ? project.name : '-'
    },
    getLeaderName(leaderId) {
      if (!leaderId) return '-'
      const user = this.userList.find(u => u.id === leaderId)
      return user ? user.name : '-'
    },
    getStatusClass(status) {
      if (status === '进行中') return 'primary'
      if (status === '已完成') return 'success'
      if (status === '未开始') return 'warning'
      return ''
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
    }
  }
}
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-title { font-size: 18px; font-weight: 600; }
.page-actions { display: flex; gap: 10px; }

.search-bar { display: flex; gap: 10px; align-items: center; margin-bottom: 16px; flex-wrap: wrap; }
.search-bar .layui-input { width: 160px; }

.text-primary { color: var(--primary); cursor: pointer; }
.text-danger { color: #ff5722; cursor: pointer; }
.text-muted { color: var(--text-muted); }
.empty-tip { text-align: center; color: var(--text-muted); padding: 20px; }

.progress-bar-inline { display: flex; align-items: center; gap: 8px; }
.progress-bar-inline .progress-bar { width: 80px; }

.modal-mask { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.4); z-index: 1000; display: flex; align-items: center; justify-content: center; }
.modal { background: #fff; border-radius: 8px; max-width: 90vw; box-shadow: 0 8px 32px rgba(0,0,0,0.16); }
.modal-header { padding: 16px 20px; border-bottom: 1px solid var(--border-color); font-size: 16px; font-weight: 600; display: flex; justify-content: space-between; align-items: center; }
.modal-body { padding: 20px; max-height: 60vh; overflow-y: auto; }
.modal-footer { padding: 12px 20px; border-top: 1px solid var(--border-color); display: flex; justify-content: flex-end; gap: 8px; }
.modal-close { background: none; border: none; font-size: 18px; cursor: pointer; color: var(--text-muted); }

.detail-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.detail-item { display: flex; flex-direction: column; gap: 4px; }
.detail-item label { font-size: 12px; color: var(--text-muted); }
.detail-item span { font-size: 14px; color: var(--text-color); }

.layui-form-item { display: flex; align-items: flex-start; margin-bottom: 16px; }
.layui-form-label { width: 100px; padding: 8px 0 0 0; text-align: right; font-size: 14px; color: var(--text-color); flex-shrink: 0; }
.layui-input-block { flex: 1; }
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
