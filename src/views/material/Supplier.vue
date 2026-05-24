<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">供应商管理</h1>
      <div class="page-actions">
        <button class="layui-btn layui-btn-sm" @click="refreshData" :disabled="loading">
          <span v-if="loading">加载中...</span>
          <span v-else>刷新</span>
        </button>
        <button class="layui-btn" @click="openCreateModal" v-if="canAdd">+ 添加供应商</button>
      </div>
    </div>

    <div class="stat-cards" style="grid-template-columns: repeat(3, 1fr);">
      <div class="stat-card hover-card" @click="filterByStatus('')">
        <div class="stat-card-icon teal">🏢</div>
        <div class="stat-card-info"><div class="stat-card-num">{{ stats.total || 0 }}</div><div class="stat-card-label">全部供应商</div></div>
      </div>
      <div class="stat-card hover-card" @click="filterByStatus('待审批')">
        <div class="stat-card-icon orange">⏳</div>
        <div class="stat-card-info"><div class="stat-card-num">{{ stats.pending || 0 }}</div><div class="stat-card-label">待审批</div></div>
      </div>
      <div class="stat-card hover-card" @click="filterByStatus('已通过')">
        <div class="stat-card-icon blue">✅</div>
        <div class="stat-card-info"><div class="stat-card-num">{{ stats.approved || 0 }}</div><div class="stat-card-label">已通过</div></div>
      </div>
    </div>

    <div class="layui-card">
      <div class="layui-card-body">
        <div class="search-bar">
          <input type="text" v-model="searchForm.name" placeholder="供应商名称" class="layui-input" style="width: 180px;" @keyup.enter="handleSearch" />
          <select v-model="searchForm.status" class="layui-input" style="width: 120px;" @change="handleSearch">
            <option value="">全部状态</option>
            <option value="待审批">待审批</option>
            <option value="已通过">已通过</option>
            <option value="已拒绝">已拒绝</option>
          </select>
          <button class="layui-btn layui-btn-primary" @click="handleSearch">搜索</button>
          <button class="layui-btn layui-btn-primary" @click="resetSearch">重置</button>
        </div>
        <div class="layui-table-wrap">
          <table class="layui-table">
            <thead>
              <tr>
                <th>供应商编号</th>
                <th>供应商名称</th>
                <th>联系人</th>
                <th>联系电话</th>
                <th>邮箱</th>
                <th>类别</th>
                <th>创建人</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in supplierList" :key="item.id">
                <td>{{ item.code }}</td>
                <td>{{ item.name }}</td>
                <td>{{ item.contact || '-' }}</td>
                <td>{{ item.phone || '-' }}</td>
                <td>{{ item.email || '-' }}</td>
                <td>{{ item.category || '-' }}</td>
                <td>{{ getUserName(item.createBy) }}</td>
                <td><span class="layui-badge" :class="'layui-badge-' + getStatusClass(item.status)">{{ item.status }}</span></td>
                <td>
                  <a class="text-primary" @click="openDetailModal(item)">详情</a>
                  <template v-if="canApprove(item)">
                    <span class="text-muted"> | </span>
                    <a class="text-success" @click="openApproveModal(item)">审批</a>
                  </template>
                  <template v-if="canEdit(item)">
                    <span class="text-muted"> | </span>
                    <a class="text-primary" @click="openEditModal(item)">编辑</a>
                  </template>
                  <template v-if="canResubmit(item)">
                    <span class="text-muted"> | </span>
                    <a class="text-warning" @click="handleResubmit(item)">重新提交</a>
                  </template>
                  <template v-if="canDelete(item)">
                    <span class="text-muted"> | </span>
                    <a class="text-danger" @click="handleDelete(item)">删除</a>
                  </template>
                </td>
              </tr>
              <tr v-if="supplierList.length === 0 && !loading">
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
            <button v-for="p in visiblePages" :key="p" class="page-btn" :class="{ active: p === pagination.page }" :disabled="p === '...'" @click="p !== '...' && goToPage(p)">{{ p }}</button>
            <button class="page-btn" :disabled="pagination.page >= totalPages" @click="goToPage(pagination.page + 1)">›</button>
            <button class="page-btn" :disabled="pagination.page >= totalPages" @click="goToPage(totalPages)">»</button>
          </div>
        </div>
      </div>
    </div>

    <div class="modal-mask" v-if="showDetailModal" @click.self="showDetailModal = false">
      <div class="modal" style="width:600px">
        <div class="modal-header">
          <span>供应商详情</span>
          <button class="modal-close" @click="showDetailModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="detail-grid">
            <div class="detail-item"><label>供应商编号</label><span>{{ detailSupplier.code }}</span></div>
            <div class="detail-item"><label>供应商名称</label><span>{{ detailSupplier.name }}</span></div>
            <div class="detail-item"><label>联系人</label><span>{{ detailSupplier.contact || '-' }}</span></div>
            <div class="detail-item"><label>联系电话</label><span>{{ detailSupplier.phone || '-' }}</span></div>
            <div class="detail-item"><label>邮箱</label><span>{{ detailSupplier.email || '-' }}</span></div>
            <div class="detail-item"><label>类别</label><span>{{ detailSupplier.category || '-' }}</span></div>
            <div class="detail-item"><label>地址</label><span>{{ detailSupplier.address || '-' }}</span></div>
            <div class="detail-item"><label>状态</label><span class="layui-badge" :class="'layui-badge-' + getStatusClass(detailSupplier.status)">{{ detailSupplier.status }}</span></div>
            <div class="detail-item full-width" v-if="detailSupplier.rejectReason"><label>拒绝原因</label><span>{{ detailSupplier.rejectReason }}</span></div>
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
          <span>{{ formMode === 'create' ? '添加供应商' : '编辑供应商' }}</span>
          <button class="modal-close" @click="showFormModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="layui-form-item">
            <label class="layui-form-label">供应商编号</label>
            <div class="layui-input-block">
              <input v-model="supplierForm.code" class="layui-input" disabled placeholder="自动生成" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">供应商名称 <span class="required">*</span></label>
            <div class="layui-input-block">
              <input v-model="supplierForm.name" class="layui-input" placeholder="请输入供应商名称" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">类别</label>
            <div class="layui-input-block">
              <select v-model="supplierForm.category" class="layui-input">
                <option value="">请选择类别</option>
                <option value="硬件设备">硬件设备</option>
                <option value="软件服务">软件服务</option>
                <option value="运维服务">运维服务</option>
                <option value="其他">其他</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">联系人</label>
            <div class="layui-input-block">
              <input v-model="supplierForm.contact" class="layui-input" placeholder="请输入联系人姓名" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">联系电话</label>
            <div class="layui-input-block">
              <input v-model="supplierForm.phone" class="layui-input" placeholder="请输入联系电话" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">邮箱</label>
            <div class="layui-input-block">
              <input v-model="supplierForm.email" class="layui-input" placeholder="请输入邮箱" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">地址</label>
            <div class="layui-input-block">
              <input v-model="supplierForm.address" class="layui-input" placeholder="请输入地址" />
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="layui-btn layui-btn-primary" @click="showFormModal = false">取消</button>
          <button class="layui-btn" @click="handleFormSubmit" :disabled="submitting || !supplierForm.name">{{ submitting ? '提交中...' : '提交' }}</button>
        </div>
      </div>
    </div>

    <div class="modal-mask" v-if="showApproveModal" @click.self="showApproveModal = false">
      <div class="modal" style="width:480px">
        <div class="modal-header">
          <span>审批供应商</span>
          <button class="modal-close" @click="showApproveModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="approve-info-card">
            <div class="approve-info-row">
              <span class="approve-label">供应商编号</span>
              <span class="approve-value">{{ approveSupplier.code }}</span>
            </div>
            <div class="approve-info-row">
              <span class="approve-label">供应商名称</span>
              <span class="approve-value">{{ approveSupplier.name }}</span>
            </div>
            <div class="approve-info-row">
              <span class="approve-label">联系人</span>
              <span class="approve-value">{{ approveSupplier.contact || '-' }}</span>
            </div>
            <div class="approve-info-row">
              <span class="approve-label">联系电话</span>
              <span class="approve-value">{{ approveSupplier.phone || '-' }}</span>
            </div>
            <div class="approve-info-row">
              <span class="approve-label">类别</span>
              <span class="approve-value highlight">{{ approveSupplier.category || '-' }}</span>
            </div>
          </div>
          <div class="reject-reason-section">
            <label class="reject-label">拒绝原因</label>
            <textarea v-model="rejectReason" class="reject-textarea" rows="3" placeholder="如拒绝请填写原因"></textarea>
          </div>
        </div>
        <div class="modal-footer">
          <button class="layui-btn layui-btn-primary" @click="showApproveModal = false">取消</button>
          <button class="layui-btn layui-btn-danger" @click="handleApprove(false)" :disabled="submitting">{{ submitting ? '处理中...' : '拒绝' }}</button>
          <button class="layui-btn layui-btn-success" @click="handleApprove(true)" :disabled="submitting">{{ submitting ? '处理中...' : '通过' }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getSupplierPage, createSupplier, updateSupplier, deleteSupplier, approveSupplier, resubmitSupplier, getUserList } from '@/api'

export default {
  name: 'Supplier',
  data() {
    return {
      loading: false,
      submitting: false,
      currentUser: null,
      searchForm: { name: '', status: '' },
      supplierList: [],
      userList: [],
      stats: { total: 0, pending: 0, approved: 0 },
      pagination: { page: 1, pageSize: 10, total: 0 },
      showDetailModal: false,
      detailSupplier: {},
      showFormModal: false,
      formMode: 'create',
      supplierForm: { code: '', name: '', category: '', contact: '', phone: '', email: '', address: '' },
      showApproveModal: false,
      approveSupplier: {},
      rejectReason: ''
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
    canAdd() {
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      return roles.includes('admin') || roles.includes('departmentmanager') || roles.includes('projectmanager')
    }
  },
  mounted() {
    this.loadCurrentUser()
    this.loadUserList()
    this.loadSuppliers()
    this.loadStats()
  },
  methods: {
    loadCurrentUser() {
      const userInfo = localStorage.getItem('userInfo')
      if (userInfo) {
        try { this.currentUser = JSON.parse(userInfo) } catch (e) { this.currentUser = null }
      }
    },
    async loadUserList() {
      try {
        const res = await getUserList({ page: 1, size: 9999 })
        if (res.code === 0) {
          this.userList = (res.data && res.data.records) ? res.data.records : []
        }
      } catch (e) {}
    },
    async loadSuppliers() {
      this.loading = true
      try {
        const params = { page: this.pagination.page, size: this.pagination.pageSize }
        if (this.searchForm.name) params.name = this.searchForm.name
        if (this.searchForm.status) params.status = this.searchForm.status
        const res = await getSupplierPage(params)
        if (res.code === 0) {
          this.supplierList = res.data.records || []
          this.pagination.total = res.data.total || 0
        }
      } catch (e) {}
      this.loading = false
    },
    async loadStats() {
      try {
        const [totalRes, pendingRes, approvedRes] = await Promise.all([
          getSupplierPage({ page: 1, size: 1 }),
          getSupplierPage({ page: 1, size: 1, status: '待审批' }),
          getSupplierPage({ page: 1, size: 1, status: '已通过' })
        ])
        this.stats.total = totalRes.code === 0 ? totalRes.data.total : 0
        this.stats.pending = pendingRes.code === 0 ? pendingRes.data.total : 0
        this.stats.approved = approvedRes.code === 0 ? approvedRes.data.total : 0
      } catch (e) {}
    },
    handleSearch() {
      this.pagination.page = 1
      this.loadSuppliers()
    },
    resetSearch() {
      this.searchForm = { name: '', status: '' }
      this.pagination.page = 1
      this.loadSuppliers()
    },
    filterByStatus(status) {
      this.searchForm.status = status
      this.pagination.page = 1
      this.loadSuppliers()
    },
    refreshData() {
      this.loadSuppliers()
      this.loadStats()
    },
    goToPage(page) {
      if (page >= 1 && page <= this.totalPages) {
        this.pagination.page = page
        this.loadSuppliers()
      }
    },
    handlePageSizeChange() {
      this.pagination.page = 1
      this.loadSuppliers()
    },
    openDetailModal(item) {
      this.detailSupplier = item
      this.showDetailModal = true
    },
    openCreateModal() {
      this.formMode = 'create'
      this.supplierForm = { code: '自动生成', name: '', category: '', contact: '', phone: '', email: '', address: '' }
      this.showFormModal = true
    },
    openEditModal(item) {
      this.formMode = 'edit'
      this.supplierForm = { ...item }
      this.showFormModal = true
    },
    openApproveModal(item) {
      this.approveSupplier = item
      this.rejectReason = ''
      this.showApproveModal = true
    },
    async handleFormSubmit() {
      if (!this.supplierForm.name) {
        this.$message.warning('请输入供应商名称')
        return
      }
      this.submitting = true
      try {
        if (this.formMode === 'create') {
          const res = await createSupplier(this.supplierForm)
          if (res.code === 0) {
            this.$message.success('供应商添加成功，等待审批')
            this.showFormModal = false
            this.loadSuppliers()
            this.loadStats()
          } else {
            this.$message.error(res.message || '添加失败')
          }
        } else {
          const res = await updateSupplier(this.supplierForm)
          if (res.code === 0) {
            this.$message.success('保存成功')
            this.showFormModal = false
            this.loadSuppliers()
          } else {
            this.$message.error(res.message || '保存失败')
          }
        }
      } catch (e) {
        this.$message.error(this.formMode === 'create' ? '添加失败' : '保存失败')
      }
      this.submitting = false
    },
    async handleApprove(approved) {
      this.submitting = true
      try {
        const res = await approveSupplier(this.approveSupplier.id, { approved, reason: this.rejectReason })
        if (res.code === 0) {
          this.$message.success(approved ? '审批通过' : '审批拒绝')
          this.showApproveModal = false
          this.loadSuppliers()
          this.loadStats()
        } else {
          this.$message.error(res.message || '操作失败')
        }
      } catch (e) {
        this.$message.error('操作失败')
      }
      this.submitting = false
    },
    async handleResubmit(item) {
      try {
        await this.$confirm('确认重新提交该供应商进行审批？', '提示', { type: 'info' })
        const res = await resubmitSupplier(item.id)
        if (res.code === 0) {
          this.$message.success('已重新提交')
          this.loadSuppliers()
          this.loadStats()
        }
      } catch (e) {}
    },
    async handleDelete(item) {
      try {
        await this.$confirm('确定要删除该供应商吗？', '提示', { type: 'warning' })
        const res = await deleteSupplier(item.id)
        if (res.code === 0) {
          this.$message.success('删除成功')
          this.loadSuppliers()
          this.loadStats()
        } else {
          this.$message.error(res.message || '删除失败')
        }
      } catch (e) {}
    },
    canApprove(item) {
      if (item.status !== '待审批') return false
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      return roles.includes('admin') || roles.includes('departmentmanager')
    },
    canEdit(item) {
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      if (roles.includes('admin') || roles.includes('departmentmanager')) {
        return true
      }
      if (roles.includes('projectmanager')) {
        return item.createBy === this.currentUser.id
      }
      return false
    },
    canResubmit(item) {
      if (item.status !== '已拒绝') return false
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      if (roles.includes('admin') || roles.includes('departmentmanager')) {
        return true
      }
      if (roles.includes('projectmanager')) {
        return item.createBy === this.currentUser.id
      }
      return false
    },
    canDelete(item) {
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      return roles.includes('admin') || roles.includes('departmentmanager')
    },
    getStatusClass(status) {
      if (status === '已通过') return 'success'
      if (status === '待审批') return 'warning'
      if (status === '已拒绝') return 'danger'
      return 'info'
    },
    getUserName(userId) {
      if (!userId) return '-'
      const user = this.userList.find(u => u.id === userId)
      return user ? user.name : '-'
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
.stat-card-icon.orange { background: rgba(255, 152, 0, 0.1); }
.stat-card-icon.blue { background: rgba(33, 150, 243, 0.1); }
.stat-card-num { font-size: 24px; font-weight: 600; color: var(--text-color); }
.stat-card-label { font-size: 13px; color: var(--text-muted); }

.search-bar { display: flex; gap: 10px; align-items: center; margin-bottom: 16px; flex-wrap: wrap; }

.text-primary { color: var(--primary); cursor: pointer; }
.text-success { color: #4caf50; cursor: pointer; }
.text-warning { color: #ff9800; cursor: pointer; }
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
.page-size-select { padding: 6px 12px; border: 1px solid var(--border-color); border-radius: 4px; background: #fff; color: var(--text-color); font-size: 14px; cursor: pointer; outline: none; }
.pagination-controls { display: flex; align-items: center; gap: 4px; }
.page-btn { min-width: 36px; height: 36px; padding: 0 8px; border: 1px solid var(--border-color); border-radius: 6px; background: #fff; color: var(--text-color); font-size: 14px; cursor: pointer; display: flex; align-items: center; justify-content: center; }
.page-btn:hover:not(:disabled) { border-color: var(--primary); color: var(--primary); }
.page-btn.active { background: var(--primary); border-color: var(--primary); color: #fff; }
.page-btn:disabled { opacity: 0.4; cursor: not-allowed; }

.approve-info-card {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 16px;
  border: 1px solid #e9ecef;
}

.approve-info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px dashed #dee2e6;
}

.approve-info-row:last-child {
  border-bottom: none;
}

.approve-label {
  color: var(--text-muted);
  font-size: 14px;
}

.approve-value {
  color: var(--text-color);
  font-size: 14px;
  font-weight: 500;
}

.approve-value.highlight {
  color: var(--primary);
  font-weight: 600;
}

.layui-btn-success {
  background: #52c41a;
  border-color: #52c41a;
  color: #fff;
}

.layui-btn-success:hover {
  background: #73d13d;
  border-color: #73d13d;
}

.reject-reason-section {
  margin-top: 20px;
}

.reject-label {
  display: block;
  font-size: 14px;
  color: var(--text-color);
  margin-bottom: 8px;
  font-weight: 500;
}

.reject-textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius);
  font-size: 14px;
  resize: vertical;
  min-height: 80px;
  box-sizing: border-box;
}
</style>
