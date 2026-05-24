<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">项目团队</h1>
      <div class="page-actions">
        <button class="layui-btn layui-btn-sm" @click="refreshData" :disabled="loading">
          <span v-if="loading">加载中...</span>
          <span v-else>刷新</span>
        </button>
        <button class="layui-btn" v-if="canAddMember" @click="openAddModal">+ 添加成员</button>
      </div>
    </div>

    <div class="layui-card">
      <div class="layui-card-body">
        <div class="search-bar">
          <select v-model="selectedProjectId" class="layui-input" style="width: 200px;" @change="handleProjectChange">
            <option value="">全部用户</option>
            <option v-for="p in projectList" :key="p.id" :value="p.id">{{ p.name }}</option>
          </select>
          <input type="text" v-model="searchKeyword" placeholder="成员姓名" class="layui-input" style="width: 160px;" @keyup.enter="handleSearch" />
          <button class="layui-btn layui-btn-primary" @click="handleSearch">搜索</button>
          <button class="layui-btn layui-btn-primary" @click="resetSearch">重置</button>
        </div>
        
        <div class="mode-indicator" v-if="selectedProjectId">
          <span class="layui-badge layui-badge-primary">项目模式：{{ getProjectName(selectedProjectId) }}</span>
          <span class="mode-hint">显示项目成员及项目内角色</span>
        </div>
        <div class="mode-indicator" v-else>
          <span class="layui-badge layui-badge-default">默认模式</span>
          <span class="mode-hint">显示所有用户及职位</span>
        </div>

        <div class="team-grid">
          <div class="team-card" v-for="item in displayList" :key="item.id">
            <div class="team-avatar">{{ (item.name || item.userName || '?').charAt(0) }}</div>
            <div class="team-name">{{ item.name || item.userName }}</div>
            <div class="team-role">
              <span class="layui-badge" :class="'layui-badge-' + getRoleClass(item)">{{ getRoleText(item) }}</span>
            </div>
            <div class="team-dept">{{ item.deptName || getDeptName(item.deptId) || '-' }}</div>
            <div class="team-phone">{{ item.phone || '-' }}</div>
            <div class="team-actions" v-if="canManageMember(item)">
              <a class="text-primary" @click="openEditModal(item)">编辑</a>
              <span class="text-muted"> | </span>
              <a class="text-danger" @click="handleDelete(item)">移除</a>
            </div>
          </div>
        </div>
        <div class="empty-tip" v-if="displayList.length === 0 && !loading">暂无数据</div>

        <div class="custom-pagination" v-if="!selectedProjectId && pagination.total > 0">
          <div class="pagination-info">
            共 <span class="text-primary">{{ pagination.total }}</span> 条记录
          </div>
          <div class="pagination-controls">
            <button class="page-btn" :disabled="pagination.page <= 1" @click="goToPage(pagination.page - 1)">‹</button>
            <button class="page-btn active">{{ pagination.page }}</button>
            <button class="page-btn" :disabled="pagination.page >= totalPages" @click="goToPage(pagination.page + 1)">›</button>
          </div>
        </div>
      </div>
    </div>

    <div class="modal-mask" v-if="showAddModal" @click.self="showAddModal = false">
      <div class="modal" style="width:500px">
        <div class="modal-header">
          <span>{{ addModalTitle }}</span>
          <button class="modal-close" @click="showAddModal = false">✕</button>
        </div>
        <div class="modal-body">
          <template v-if="!selectedProjectId">
            <div class="layui-form-item">
              <label class="layui-form-label">用户名 <span class="required">*</span></label>
              <div class="layui-input-block">
                <input v-model="userForm.username" class="layui-input" placeholder="请输入用户名" />
              </div>
            </div>
            <div class="layui-form-item">
              <label class="layui-form-label">姓名 <span class="required">*</span></label>
              <div class="layui-input-block">
                <input v-model="userForm.name" class="layui-input" placeholder="请输入姓名" />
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
              <label class="layui-form-label">部门</label>
              <div class="layui-input-block">
                <select v-model="userForm.deptId" class="layui-input">
                  <option :value="null">请选择部门</option>
                  <option v-for="d in deptList" :key="d.id" :value="d.id">{{ d.name }}</option>
                </select>
              </div>
            </div>
            <div class="layui-form-item">
              <label class="layui-form-label">职位</label>
              <div class="layui-input-block">
                <input v-model="userForm.position" class="layui-input" placeholder="请输入职位" />
              </div>
            </div>
          </template>
          <template v-else>
            <div class="layui-form-item">
              <label class="layui-form-label">选择成员 <span class="required">*</span></label>
              <div class="layui-input-block">
                <select v-model="memberForm.userId" class="layui-input">
                  <option :value="null">请选择成员</option>
                  <option v-for="u in availableUsers" :key="u.id" :value="u.id">{{ u.name }}</option>
                </select>
              </div>
            </div>
            <div class="layui-form-item">
              <label class="layui-form-label">项目角色</label>
              <div class="layui-input-block">
                <select v-model="memberForm.role" class="layui-input">
                  <option value="成员">成员</option>
                  <option value="负责人">负责人</option>
                  <option value="技术负责人">技术负责人</option>
                  <option value="产品经理">产品经理</option>
                  <option value="测试负责人">测试负责人</option>
                  <option value="UI设计师">UI设计师</option>
                  <option value="开发工程师">开发工程师</option>
                </select>
              </div>
            </div>
          </template>
        </div>
        <div class="modal-footer">
          <button class="layui-btn" @click="handleAddSubmit" :disabled="submitting">{{ submitting ? '保存中...' : '保存' }}</button>
          <button class="layui-btn layui-btn-primary" @click="showAddModal = false">取消</button>
        </div>
      </div>
    </div>

    <div class="modal-mask" v-if="showEditModal" @click.self="showEditModal = false">
      <div class="modal" style="width:500px">
        <div class="modal-header">
          <span>{{ editModalTitle }}</span>
          <button class="modal-close" @click="showEditModal = false">✕</button>
        </div>
        <div class="modal-body">
          <template v-if="!selectedProjectId">
            <div class="layui-form-item">
              <label class="layui-form-label">姓名 <span class="required">*</span></label>
              <div class="layui-input-block">
                <input v-model="userForm.name" class="layui-input" placeholder="请输入姓名" />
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
              <label class="layui-form-label">部门</label>
              <div class="layui-input-block">
                <select v-model="userForm.deptId" class="layui-input">
                  <option :value="null">请选择部门</option>
                  <option v-for="d in deptList" :key="d.id" :value="d.id">{{ d.name }}</option>
                </select>
              </div>
            </div>
            <div class="layui-form-item">
              <label class="layui-form-label">职位</label>
              <div class="layui-input-block">
                <input v-model="userForm.position" class="layui-input" placeholder="请输入职位" />
              </div>
            </div>
          </template>
          <template v-else>
            <div class="layui-form-item">
              <label class="layui-form-label">项目角色</label>
              <div class="layui-input-block">
                <select v-model="memberForm.role" class="layui-input">
                  <option value="成员">成员</option>
                  <option value="负责人">负责人</option>
                  <option value="技术负责人">技术负责人</option>
                  <option value="产品经理">产品经理</option>
                  <option value="测试负责人">测试负责人</option>
                  <option value="UI设计师">UI设计师</option>
                  <option value="开发工程师">开发工程师</option>
                </select>
              </div>
            </div>
          </template>
        </div>
        <div class="modal-footer">
          <button class="layui-btn" @click="handleEditSubmit" :disabled="submitting">{{ submitting ? '保存中...' : '保存' }}</button>
          <button class="layui-btn layui-btn-primary" @click="showEditModal = false">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getUserList, createUser, updateUser, deleteUser, getProjectList, getDepartmentList, getProjectMembers, saveProjectMembers } from '@/api'

export default {
  name: 'ProjectTeam',
  data() {
    return {
      loading: false,
      submitting: false,
      currentUser: null,
      selectedProjectId: '',
      searchKeyword: '',
      projectList: [],
      deptList: [],
      allUsers: [],
      projectMembers: [],
      pagination: { page: 1, pageSize: 20, total: 0 },
      showAddModal: false,
      showEditModal: false,
      userForm: { id: null, username: '', name: '', phone: '', email: '', deptId: null, position: '' },
      memberForm: { userId: null, role: '成员' },
      editItem: null
    }
  },
  computed: {
    totalPages() {
      return Math.ceil(this.pagination.total / this.pagination.pageSize) || 1
    },
    displayList() {
      if (this.selectedProjectId) {
        return this.projectMembers.filter(m => {
          if (!this.searchKeyword) return true
          return (m.userName || '').includes(this.searchKeyword)
        })
      }
      return this.allUsers
    },
    canAddMember() {
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      if (roles.includes('admin') || roles.includes('departmentmanager')) return true
      if (roles.includes('projectmanager')) {
        if (this.selectedProjectId) {
          const project = this.projectList.find(p => p.id === parseInt(this.selectedProjectId))
          if (project && project.leaderId === this.currentUser.id) return true
        }
        return false
      }
      return false
    },
    addModalTitle() {
      return this.selectedProjectId ? '添加项目成员' : '创建新用户'
    },
    editModalTitle() {
      return this.selectedProjectId ? '编辑项目角色' : '编辑用户'
    },
    availableUsers() {
      const existingIds = this.projectMembers.map(m => m.userId)
      return this.allUsers.filter(u => !existingIds.includes(u.id))
    }
  },
  mounted() {
    this.loadCurrentUser()
    this.loadDropdownData()
    this.loadUsers()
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
        const [projRes, deptRes] = await Promise.all([
          getProjectList(),
          getDepartmentList()
        ])
        if (projRes.code === 0) this.projectList = projRes.data || []
        if (deptRes.code === 0) this.deptList = deptRes.data || []
      } catch (e) {}
    },
    async loadUsers() {
      this.loading = true
      try {
        const res = await getUserList({ page: this.pagination.page, size: this.pagination.pageSize })
        if (res.code === 0) {
          this.allUsers = res.data.records || []
          this.pagination.total = res.data.total || 0
        }
      } catch (e) {}
      this.loading = false
    },
    async loadProjectMembers() {
      if (!this.selectedProjectId) {
        this.projectMembers = []
        return
      }
      this.loading = true
      try {
        const res = await getProjectMembers({ projectId: this.selectedProjectId })
        if (res.code === 0) {
          this.projectMembers = (res.data || []).map(m => {
            const user = this.allUsers.find(u => u.id === m.userId)
            return {
              ...m,
              userName: user ? user.name : '未知',
              phone: user ? user.phone : '',
              deptId: user ? user.deptId : null
            }
          })
        }
      } catch (e) {}
      this.loading = false
    },
    handleProjectChange() {
      if (this.selectedProjectId) {
        this.loadProjectMembers()
      } else {
        this.projectMembers = []
        this.loadUsers()
      }
    },
    handleSearch() {
      if (this.selectedProjectId) {
        return
      }
      this.pagination.page = 1
      this.loadUsers()
    },
    resetSearch() {
      this.searchKeyword = ''
      this.selectedProjectId = ''
      this.projectMembers = []
      this.pagination.page = 1
      this.loadUsers()
    },
    refreshData() {
      if (this.selectedProjectId) {
        this.loadProjectMembers()
      } else {
        this.loadUsers()
      }
    },
    goToPage(page) {
      if (page >= 1 && page <= this.totalPages) {
        this.pagination.page = page
        this.loadUsers()
      }
    },
    openAddModal() {
      if (this.selectedProjectId) {
        this.memberForm = { userId: null, role: '成员' }
      } else {
        this.userForm = { id: null, username: '', name: '', phone: '', email: '', deptId: null, position: '' }
      }
      this.showAddModal = true
    },
    openEditModal(item) {
      this.editItem = item
      if (this.selectedProjectId) {
        this.memberForm = { userId: item.userId, role: item.role || '成员' }
      } else {
        this.userForm = {
          id: item.id,
          name: item.name || '',
          phone: item.phone || '',
          email: item.email || '',
          deptId: item.deptId,
          position: item.position || ''
        }
      }
      this.showEditModal = true
    },
    async handleAddSubmit() {
      if (this.selectedProjectId) {
        if (!this.memberForm.userId) { this.$message.warning('请选择成员'); return }
        this.submitting = true
        try {
          const newMember = { userId: this.memberForm.userId, role: this.memberForm.role }
          const members = [...this.projectMembers.map(m => ({ userId: m.userId, role: m.role })), newMember]
          await saveProjectMembers({ projectId: parseInt(this.selectedProjectId), members })
          this.$message.success('添加成功')
          this.showAddModal = false
          this.loadProjectMembers()
        } catch (e) {
          this.$message.error('添加失败')
        }
        this.submitting = false
      } else {
        if (!this.userForm.username.trim()) { this.$message.warning('请输入用户名'); return }
        if (!this.userForm.name.trim()) { this.$message.warning('请输入姓名'); return }
        this.submitting = true
        try {
          const res = await createUser(this.userForm)
          if (res.code === 0) {
            this.$message.success('创建成功，默认密码：123456')
            this.showAddModal = false
            this.loadUsers()
          } else {
            this.$message.error(res.message || '创建失败')
          }
        } catch (e) {
          this.$message.error('创建失败')
        }
        this.submitting = false
      }
    },
    async handleEditSubmit() {
      if (this.selectedProjectId) {
        this.submitting = true
        try {
          const members = this.projectMembers.map(m => {
            if (m.userId === this.memberForm.userId) {
              return { userId: m.userId, role: this.memberForm.role }
            }
            return { userId: m.userId, role: m.role }
          })
          await saveProjectMembers({ projectId: parseInt(this.selectedProjectId), members })
          this.$message.success('更新成功')
          this.showEditModal = false
          this.loadProjectMembers()
        } catch (e) {
          this.$message.error('更新失败')
        }
        this.submitting = false
      } else {
        this.submitting = true
        try {
          const res = await updateUser(this.userForm)
          if (res.code === 0) {
            this.$message.success('更新成功')
            this.showEditModal = false
            this.loadUsers()
          } else {
            this.$message.error(res.message || '更新失败')
          }
        } catch (e) {
          this.$message.error('更新失败')
        }
        this.submitting = false
      }
    },
    async handleDelete(item) {
      try {
        const confirmMsg = this.selectedProjectId
          ? `确定要将「${item.userName}」从项目中移除吗？`
          : `确定要删除用户「${item.name}」吗？`
        await this.$confirm(confirmMsg, '提示', { type: 'warning' })
        
        if (this.selectedProjectId) {
          const members = this.projectMembers
            .filter(m => m.userId !== item.userId)
            .map(m => ({ userId: m.userId, role: m.role }))
          await saveProjectMembers({ projectId: parseInt(this.selectedProjectId), members })
          this.$message.success('移除成功')
          this.loadProjectMembers()
        } else {
          const res = await deleteUser(item.id)
          if (res.code === 0) {
            this.$message.success('删除成功')
            this.loadUsers()
          }
        }
      } catch (e) {}
    },
    canManageMember(item) {
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      if (roles.includes('admin') || roles.includes('departmentmanager')) return true
      if (roles.includes('projectmanager')) {
        if (this.selectedProjectId) {
          const project = this.projectList.find(p => p.id === parseInt(this.selectedProjectId))
          if (project && project.leaderId === this.currentUser.id) return true
        }
        return false
      }
      return false
    },
    getProjectName(projectId) {
      const project = this.projectList.find(p => p.id === projectId)
      return project ? project.name : ''
    },
    getDeptName(deptId) {
      if (!deptId) return ''
      const dept = this.deptList.find(d => d.id === deptId)
      return dept ? dept.name : ''
    },
    getRoleText(item) {
      if (this.selectedProjectId) {
        return item.role || '成员'
      }
      return item.position || '员工'
    },
    getRoleClass(item) {
      const role = this.getRoleText(item)
      if (role.includes('负责人') || role.includes('经理')) return 'danger'
      if (role.includes('主管')) return 'warning'
      if (role.includes('设计师')) return 'primary'
      if (role.includes('工程师')) return 'info'
      return 'default'
    }
  }
}
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-title { font-size: 18px; font-weight: 600; }
.page-actions { display: flex; gap: 10px; }

.search-bar { display: flex; gap: 10px; align-items: center; margin-bottom: 16px; flex-wrap: wrap; }

.mode-indicator { margin-bottom: 16px; display: flex; align-items: center; gap: 12px; }
.mode-hint { color: var(--text-muted); font-size: 13px; }

.team-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
.team-card { text-align: center; padding: 24px 16px; background: #fafafa; border-radius: var(--radius); }
.team-avatar { width: 64px; height: 64px; border-radius: 50%; background: var(--primary); color: #fff; display: flex; align-items: center; justify-content: center; font-size: 24px; margin: 0 auto 12px; }
.team-name { font-size: 16px; font-weight: 600; color: var(--text-color); margin-bottom: 8px; }
.team-role { margin-bottom: 8px; }
.team-dept { font-size: 13px; color: var(--text-muted); margin-bottom: 4px; }
.team-phone { font-size: 12px; color: var(--text-muted); margin-bottom: 8px; }
.team-actions { font-size: 13px; }

.text-primary { color: var(--primary); cursor: pointer; }
.text-danger { color: #ff5722; cursor: pointer; }
.text-muted { color: var(--text-muted); }
.empty-tip { text-align: center; color: var(--text-muted); padding: 40px; }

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

.custom-pagination { display: flex; justify-content: space-between; align-items: center; padding: 16px 0; }
.pagination-info { color: var(--text-muted); font-size: 14px; }
.pagination-info .text-primary { color: var(--primary); font-weight: 600; }
.pagination-controls { display: flex; align-items: center; gap: 4px; }
.page-btn { min-width: 36px; height: 36px; padding: 0 8px; border: 1px solid var(--border-color); border-radius: 6px; background: #fff; color: var(--text-color); font-size: 14px; cursor: pointer; display: flex; align-items: center; justify-content: center; }
.page-btn:hover:not(:disabled) { border-color: var(--primary); color: var(--primary); }
.page-btn.active { background: var(--primary); border-color: var(--primary); color: #fff; }
.page-btn:disabled { opacity: 0.4; cursor: not-allowed; }
</style>
