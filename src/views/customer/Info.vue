<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">客户信息管理</h1>
      <div class="page-actions">
        <button class="layui-btn layui-btn-sm" @click="refreshData" :disabled="loading">
          <span v-if="loading">加载中...</span>
          <span v-else>刷新</span>
        </button>
        <button class="layui-btn" @click="openCreateModal" v-if="canAdd">+ 添加客户</button>
      </div>
    </div>

    <div class="layui-card">
      <div class="layui-card-body">
        <div class="search-bar">
          <input type="text" v-model="searchForm.name" placeholder="客户名称" class="layui-input" style="width: 180px;" @keyup.enter="handleSearch" />
          <select v-model="searchForm.level" class="layui-input" style="width: 150px;" @change="handleSearch">
            <option value="">全部等级</option>
            <option value="A">A级(重点客户)</option>
            <option value="B">B级(普通客户)</option>
            <option value="C">C级(潜在客户)</option>
          </select>
          <button class="layui-btn layui-btn-primary" @click="handleSearch">搜索</button>
          <button class="layui-btn layui-btn-primary" @click="resetSearch">重置</button>
        </div>
        <div class="layui-table-wrap">
          <table class="layui-table">
            <thead>
              <tr>
                <th>客户编号</th>
                <th>客户名称</th>
                <th>联系人</th>
                <th>联系电话</th>
                <th>邮箱</th>
                <th>等级</th>
                <th>行业</th>
                <th>创建人</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in customerList" :key="item.id">
                <td>{{ item.code }}</td>
                <td>{{ item.name }}</td>
                <td>{{ item.contact || '-' }}</td>
                <td>{{ item.phone || '-' }}</td>
                <td>{{ item.email || '-' }}</td>
                <td><span class="layui-badge" :class="'layui-badge-' + getLevelClass(item.level)">{{ getLevelText(item.level) }}</span></td>
                <td>{{ item.industry || '-' }}</td>
                <td>{{ getUserName(item.createBy) }}</td>
                <td>
                  <a class="text-primary" @click="openDetailModal(item)">详情</a>
                  <template v-if="canEdit">
                    <span class="text-muted"> | </span>
                    <a class="text-primary" @click="openEditModal(item)">编辑</a>
                  </template>
                  <template v-if="canDelete">
                    <span class="text-muted"> | </span>
                    <a class="text-danger" @click="handleDelete(item)">删除</a>
                  </template>
                </td>
              </tr>
              <tr v-if="customerList.length === 0 && !loading">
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
          <span>客户详情</span>
          <button class="modal-close" @click="showDetailModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="detail-grid">
            <div class="detail-item"><label>客户编号</label><span>{{ detailItem.code }}</span></div>
            <div class="detail-item"><label>客户名称</label><span>{{ detailItem.name }}</span></div>
            <div class="detail-item"><label>联系人</label><span>{{ detailItem.contact || '-' }}</span></div>
            <div class="detail-item"><label>联系电话</label><span>{{ detailItem.phone || '-' }}</span></div>
            <div class="detail-item"><label>邮箱</label><span>{{ detailItem.email || '-' }}</span></div>
            <div class="detail-item"><label>等级</label><span class="layui-badge" :class="'layui-badge-' + getLevelClass(detailItem.level)">{{ getLevelText(detailItem.level) }}</span></div>
            <div class="detail-item"><label>行业</label><span>{{ detailItem.industry || '-' }}</span></div>
            <div class="detail-item"><label>地址</label><span>{{ detailItem.address || '-' }}</span></div>
            <div class="detail-item"><label>创建人</label><span>{{ getUserName(detailItem.createBy) }}</span></div>
            <div class="detail-item"><label>创建时间</label><span>{{ formatTime(detailItem.createTime) }}</span></div>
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
          <span>{{ formMode === 'create' ? '添加客户' : '编辑客户' }}</span>
          <button class="modal-close" @click="showFormModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="layui-form-item">
            <label class="layui-form-label">客户编号</label>
            <div class="layui-input-block">
              <input v-model="customerForm.code" class="layui-input" disabled placeholder="自动生成" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">客户名称 <span class="required">*</span></label>
            <div class="layui-input-block">
              <input v-model="customerForm.name" class="layui-input" placeholder="请输入客户名称" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">联系人</label>
            <div class="layui-input-block">
              <input v-model="customerForm.contact" class="layui-input" placeholder="请输入联系人" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">联系电话</label>
            <div class="layui-input-block">
              <input v-model="customerForm.phone" class="layui-input" placeholder="请输入联系电话" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">邮箱</label>
            <div class="layui-input-block">
              <input v-model="customerForm.email" class="layui-input" placeholder="请输入邮箱" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">等级</label>
            <div class="layui-input-block">
              <select v-model="customerForm.level" class="layui-input">
                <option value="A">A级(重点客户)</option>
                <option value="B">B级(普通客户)</option>
                <option value="C">C级(潜在客户)</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">行业</label>
            <div class="layui-input-block">
              <input v-model="customerForm.industry" class="layui-input" placeholder="请输入行业" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">地址</label>
            <div class="layui-input-block">
              <input v-model="customerForm.address" class="layui-input" placeholder="请输入地址" />
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="layui-btn layui-btn-primary" @click="showFormModal = false">取消</button>
          <button class="layui-btn" @click="handleFormSubmit" :disabled="submitting || !customerForm.name">{{ submitting ? '提交中...' : '提交' }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getCustomerPage, getCustomerById, createCustomer, updateCustomer, deleteCustomer, getUserList } from '@/api'

export default {
  name: 'CustomerInfo',
  data() {
    return {
      loading: false,
      submitting: false,
      currentUser: null,
      searchForm: { name: '', level: '' },
      customerList: [],
      userList: [],
      pagination: { page: 1, pageSize: 10, total: 0 },
      showDetailModal: false,
      detailItem: {},
      showFormModal: false,
      formMode: 'create',
      customerForm: { code: '', name: '', contact: '', phone: '', email: '', level: 'B', industry: '', address: '' }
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
    },
    canEdit() {
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      return roles.includes('admin') || roles.includes('departmentmanager') || roles.includes('projectmanager')
    },
    canDelete() {
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      return roles.includes('admin') || roles.includes('departmentmanager') || roles.includes('projectmanager')
    }
  },
  mounted() {
    this.loadCurrentUser()
    this.loadCustomers()
    this.loadUsers()
  },
  methods: {
    loadCurrentUser() {
      const userInfo = localStorage.getItem('userInfo')
      if (userInfo) {
        try { this.currentUser = JSON.parse(userInfo) } catch (e) { this.currentUser = null }
      }
    },
    async loadCustomers() {
      this.loading = true
      try {
        const params = { page: this.pagination.page, size: this.pagination.pageSize }
        if (this.searchForm.name) params.name = this.searchForm.name
        if (this.searchForm.level) params.level = this.searchForm.level
        const res = await getCustomerPage(params)
        if (res.code === 0) {
          this.customerList = res.data.records || []
          this.pagination.total = res.data.total || 0
        }
      } catch (e) {}
      this.loading = false
    },
    async loadUsers() {
      try {
        const res = await getUserList({ page: 1, size: 999 })
        if (res.code === 0) {
          this.userList = res.data.records || []
        }
      } catch (e) {}
    },
    handleSearch() {
      this.pagination.page = 1
      this.loadCustomers()
    },
    resetSearch() {
      this.searchForm = { name: '', level: '' }
      this.pagination.page = 1
      this.loadCustomers()
    },
    refreshData() {
      this.loadCustomers()
    },
    goToPage(page) {
      if (page >= 1 && page <= this.totalPages) {
        this.pagination.page = page
        this.loadCustomers()
      }
    },
    handlePageSizeChange() {
      this.pagination.page = 1
      this.loadCustomers()
    },
    openDetailModal(item) {
      this.detailItem = item
      this.showDetailModal = true
    },
    openCreateModal() {
      this.formMode = 'create'
      this.customerForm = { code: '自动生成', name: '', contact: '', phone: '', email: '', level: 'B', industry: '', address: '' }
      this.showFormModal = true
    },
    openEditModal(item) {
      this.formMode = 'edit'
      this.customerForm = { ...item }
      this.showFormModal = true
    },
    async handleFormSubmit() {
      if (!this.customerForm.name) {
        this.$message.warning('请输入客户名称')
        return
      }
      this.submitting = true
      try {
        if (this.formMode === 'create') {
          const res = await createCustomer(this.customerForm)
          if (res.code === 0) {
            this.$message.success('添加成功')
            this.showFormModal = false
            this.loadCustomers()
          } else {
            this.$message.error(res.message || '添加失败')
          }
        } else {
          const res = await updateCustomer(this.customerForm)
          if (res.code === 0) {
            this.$message.success('保存成功')
            this.showFormModal = false
            this.loadCustomers()
          } else {
            this.$message.error(res.message || '保存失败')
          }
        }
      } catch (e) {
        this.$message.error(this.formMode === 'create' ? '添加失败' : '保存失败')
      }
      this.submitting = false
    },
    async handleDelete(item) {
      try {
        await this.$confirm('确定要删除该客户吗？', '提示', { type: 'warning' })
        const res = await deleteCustomer(item.id)
        if (res.code === 0) {
          this.$message.success('删除成功')
          this.loadCustomers()
        } else {
          this.$message.error(res.message || '删除失败')
        }
      } catch (e) {}
    },
    getUserName(userId) {
      if (!userId) return '-'
      const user = this.userList.find(u => u.id === userId)
      return user ? user.name : '-'
    },
    getLevelClass(level) {
      if (level === 'A') return 'danger'
      if (level === 'B') return 'warning'
      return 'info'
    },
    getLevelText(level) {
      if (level === 'A') return 'A级'
      if (level === 'B') return 'B级'
      if (level === 'C') return 'C级'
      return level || '-'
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

.search-bar { display: flex; gap: 10px; align-items: center; margin-bottom: 16px; flex-wrap: wrap; }

.text-primary { color: var(--primary); cursor: pointer; }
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
