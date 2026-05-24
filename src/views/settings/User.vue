<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">用户管理</h1>
      <div class="page-actions">
        <button class="layui-btn layui-btn-sm" @click="refreshData" :disabled="loading">
          <span v-if="loading">加载中...</span>
          <span v-else>刷新</span>
        </button>
        <button class="layui-btn" @click="openCreateModal" v-if="canManage">+ 新增用户</button>
      </div>
    </div>

    <div class="layui-card">
      <div class="layui-card-body">
        <div class="search-bar">
          <input type="text" v-model="searchForm.keyword" placeholder="用户名/姓名" class="layui-input" style="width: 180px;" @keyup.enter="handleSearch" />
          <select v-model="searchForm.status" class="layui-input" style="width: 120px;" @change="handleSearch">
            <option value="">全部状态</option>
            <option value="1">启用</option>
            <option value="0">禁用</option>
          </select>
          <button class="layui-btn layui-btn-primary" @click="handleSearch">搜索</button>
          <button class="layui-btn layui-btn-primary" @click="resetSearch">重置</button>
        </div>
        <div class="layui-table-wrap">
          <table class="layui-table">
            <thead>
              <tr>
                <th>用户名</th>
                <th>姓名</th>
                <th>职位</th>
                <th>手机号</th>
                <th>邮箱</th>
                <th>状态</th>
                <th>创建时间</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in userList" :key="item.id">
                <td>{{ item.username }}</td>
                <td>{{ item.name }}</td>
                <td>{{ item.position || '-' }}</td>
                <td>{{ item.phone || '-' }}</td>
                <td>{{ item.email || '-' }}</td>
                <td><span class="layui-badge" :class="item.status === 1 ? 'layui-badge-success' : 'layui-badge-default'">{{ item.status === 1 ? '启用' : '禁用' }}</span></td>
                <td>{{ formatTime(item.createTime) }}</td>
                <td>
                  <template v-if="canManage">
                    <a class="text-primary" @click="openEditModal(item)">编辑</a>
                    <span class="text-muted"> | </span>
                    <a :class="item.status === 1 ? 'text-warning' : 'text-success'" @click="handleToggleStatus(item)">{{ item.status === 1 ? '禁用' : '启用' }}</a>
                    <span class="text-muted"> | </span>
                    <a class="text-danger" @click="handleDelete(item)">删除</a>
                  </template>
                  <template v-else>
                    <span class="text-muted">-</span>
                  </template>
                </td>
              </tr>
              <tr v-if="userList.length === 0 && !loading">
                <td colspan="8" class="empty-tip">暂无数据</td>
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

    <div class="modal-mask" v-if="showFormModal" @click.self="showFormModal = false">
      <div class="modal" style="width:600px">
        <div class="modal-header">
          <span>{{ formMode === 'create' ? '新增用户' : '编辑用户' }}</span>
          <button class="modal-close" @click="showFormModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="layui-form-item">
            <label class="layui-form-label">用户名 <span class="required">*</span></label>
            <div class="layui-input-block">
              <input v-model="userForm.username" class="layui-input" :disabled="formMode === 'edit'" placeholder="请输入用户名" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">姓名 <span class="required">*</span></label>
            <div class="layui-input-block">
              <input v-model="userForm.name" class="layui-input" placeholder="请输入姓名" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">职位</label>
            <div class="layui-input-block">
              <input v-model="userForm.position" class="layui-input" placeholder="请输入职位" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">手机号</label>
            <div class="layui-input-block">
              <input v-model="userForm.phone" class="layui-input" placeholder="请输入手机号" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">邮箱</label>
            <div class="layui-input-block">
              <input v-model="userForm.email" class="layui-input" placeholder="请输入邮箱" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">状态</label>
            <div class="layui-input-block">
              <select v-model="userForm.status" class="layui-input">
                <option :value="1">启用</option>
                <option :value="0">禁用</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item" v-if="formMode === 'create'">
            <label class="layui-form-label">初始密码</label>
            <div class="layui-input-block">
              <input class="layui-input" disabled value="123456" />
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="layui-btn layui-btn-primary" @click="showFormModal = false">取消</button>
          <button class="layui-btn" @click="handleFormSubmit" :disabled="submitting || !userForm.username || !userForm.name">{{ submitting ? '提交中...' : '提交' }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getUserList, createUser, updateUser, deleteUser } from '@/api'

export default {
  name: 'UserManagement',
  data() {
    return {
      loading: false,
      submitting: false,
      currentUser: null,
      searchForm: { keyword: '', status: '' },
      userList: [],
      pagination: { page: 1, pageSize: 10, total: 0 },
      showFormModal: false,
      formMode: 'create',
      userForm: { username: '', name: '', position: '', phone: '', email: '', status: 1 }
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
    canManage() {
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      return roles.includes('admin')
    }
  },
  mounted() {
    this.loadCurrentUser()
    this.loadUsers()
  },
  methods: {
    loadCurrentUser() {
      const userInfo = localStorage.getItem('userInfo')
      if (userInfo) {
        try { this.currentUser = JSON.parse(userInfo) } catch (e) { this.currentUser = null }
      }
    },
    async loadUsers() {
      this.loading = true
      try {
        const params = { page: this.pagination.page, size: this.pagination.pageSize }
        if (this.searchForm.keyword) params.keyword = this.searchForm.keyword
        const res = await getUserList(params)
        if (res.code === 0) {
          let records = res.data.records || []
          if (this.searchForm.status !== '') {
            const statusVal = parseInt(this.searchForm.status)
            records = records.filter(u => u.status === statusVal)
          }
          this.userList = records
          this.pagination.total = res.data.total || 0
        }
      } catch (e) {}
      this.loading = false
    },
    handleSearch() {
      this.pagination.page = 1
      this.loadUsers()
    },
    resetSearch() {
      this.searchForm = { keyword: '', status: '' }
      this.pagination.page = 1
      this.loadUsers()
    },
    refreshData() {
      this.loadUsers()
    },
    goToPage(page) {
      if (page >= 1 && page <= this.totalPages) {
        this.pagination.page = page
        this.loadUsers()
      }
    },
    handlePageSizeChange() {
      this.pagination.page = 1
      this.loadUsers()
    },
    openCreateModal() {
      this.formMode = 'create'
      this.userForm = { username: '', name: '', position: '', phone: '', email: '', status: 1 }
      this.showFormModal = true
    },
    openEditModal(item) {
      this.formMode = 'edit'
      this.userForm = { ...item }
      this.showFormModal = true
    },
    async handleFormSubmit() {
      if (!this.userForm.username) {
        this.$message.warning('请输入用户名')
        return
      }
      if (!this.userForm.name) {
        this.$message.warning('请输入姓名')
        return
      }
      this.submitting = true
      try {
        if (this.formMode === 'create') {
          const res = await createUser(this.userForm)
          if (res.code === 0) {
            this.$message.success('添加成功，初始密码为 123456')
            this.showFormModal = false
            this.loadUsers()
          } else {
            this.$message.error(res.message || '添加失败')
          }
        } else {
          const res = await updateUser(this.userForm)
          if (res.code === 0) {
            this.$message.success('保存成功')
            this.showFormModal = false
            this.loadUsers()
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
        await this.$confirm('确定要删除该用户吗？', '提示', { type: 'warning' })
        const res = await deleteUser(item.id)
        if (res.code === 0) {
          this.$message.success('删除成功')
          this.loadUsers()
        } else {
          this.$message.error(res.message || '删除失败')
        }
      } catch (e) {}
    },
    async handleToggleStatus(item) {
      const newStatus = item.status === 1 ? 0 : 1
      const statusText = newStatus === 1 ? '启用' : '禁用'
      try {
        await this.$confirm(`确定要${statusText}该用户吗？`, '提示', { type: 'warning' })
        const res = await updateUser({ id: item.id, status: newStatus })
        if (res.code === 0) {
          this.$message.success(`${statusText}成功`)
          this.loadUsers()
        } else {
          this.$message.error(res.message || `${statusText}失败`)
        }
      } catch (e) {}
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
.text-warning { color: #ff9800; cursor: pointer; }
.text-success { color: #4caf50; cursor: pointer; }
.text-muted { color: var(--text-muted); }
.empty-tip { text-align: center; color: var(--text-muted); padding: 20px; }

.modal-mask { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.4); z-index: 1000; display: flex; align-items: center; justify-content: center; }
.modal { background: #fff; border-radius: 8px; max-width: 90vw; box-shadow: 0 8px 32px rgba(0,0,0,0.16); }
.modal-header { padding: 16px 20px; border-bottom: 1px solid var(--border-color); font-size: 16px; font-weight: 600; display: flex; justify-content: space-between; align-items: center; }
.modal-body { padding: 20px; max-height: 60vh; overflow-y: auto; }
.modal-footer { padding: 12px 20px; border-top: 1px solid var(--border-color); display: flex; justify-content: flex-end; gap: 8px; }
.modal-close { background: none; border: none; font-size: 18px; cursor: pointer; color: var(--text-muted); }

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
