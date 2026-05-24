<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">项目追踪</h1>
      <div class="page-actions">
        <button class="layui-btn" @click="openCreateModal">+ 新建项目</button>
      </div>
    </div>

    <div class="stat-cards">
      <div class="stat-card" :class="{ active: searchForm.status === '' }" @click="filterByStatus('')">
        <div class="stat-card-icon teal">📊</div>
        <div class="stat-card-info"><div class="stat-card-num">{{ stats.total }}</div><div class="stat-card-label">全部项目</div></div>
      </div>
      <div class="stat-card" :class="{ active: searchForm.status === '进行中' }" @click="filterByStatus('进行中')">
        <div class="stat-card-icon blue">✅</div>
        <div class="stat-card-info"><div class="stat-card-num">{{ stats.running }}</div><div class="stat-card-label">进行中</div></div>
      </div>
      <div class="stat-card" :class="{ active: searchForm.status === '已完成' }" @click="filterByStatus('已完成')">
        <div class="stat-card-icon orange">⏳</div>
        <div class="stat-card-info"><div class="stat-card-num">{{ stats.completed }}</div><div class="stat-card-label">已完成</div></div>
      </div>
      <div class="stat-card" :class="{ active: searchForm.status === '已暂停' }" @click="filterByStatus('已暂停')">
        <div class="stat-card-icon red">⚠️</div>
        <div class="stat-card-info"><div class="stat-card-num">{{ stats.suspended }}</div><div class="stat-card-label">已暂停</div></div>
      </div>
    </div>

    <div class="layui-card">
      <div class="layui-card-body">
        <div class="search-bar">
          <input type="text" v-model="searchForm.name" placeholder="项目名称" class="layui-input" @keyup.enter="handleSearch" />
          <select v-model="searchForm.status" class="layui-input" @change="handleSearch">
            <option value="">全部状态</option>
            <option value="进行中">进行中</option>
            <option value="已完成">已完成</option>
            <option value="筹备中">筹备中</option>
            <option value="已暂停">已暂停</option>
          </select>
          <button class="layui-btn layui-btn-primary" @click="handleSearch">搜索</button>
          <button class="layui-btn layui-btn-primary" @click="resetSearch">重置</button>
        </div>
        <div class="layui-table-wrap">
          <table class="layui-table">
            <thead>
              <tr>
                <th>项目编号</th>
                <th>项目名称</th>
                <th>负责人</th>
                <th>参与成员</th>
                <th>开始日期</th>
                <th>结束日期</th>
                <th>进度</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in projects" :key="item.id" :class="{ 'highlight-row': highlightProject === item.name }">
                <td>{{ item.code }}</td>
                <td>
                  <span class="project-name">{{ item.name }}</span>
                  <router-link :to="{ path: '/cost/first-payment', query: { project: item.name } }" class="quick-link">[收款]</router-link>
                  <router-link :to="{ path: '/cost/cost-tracking', query: { project: item.name } }" class="quick-link">[成本]</router-link>
                  <router-link :to="{ path: '/document/category', query: { keyword: item.name } }" class="quick-link">[文档]</router-link>
                </td>
                <td>{{ getLeaderName(item.leaderId) }}</td>
                <td>{{ getMemberNames(item.id) }}</td>
                <td>{{ formatDate(item.startDate) }}</td>
                <td>{{ formatDate(item.endDate) }}</td>
                <td>
                  <div class="progress-bar-inline">
                    <div class="progress-bar"><div class="progress-value" :style="{width: getProgress(item) + '%', background: getProgress(item) < 50 ? '#ff9800' : ''}"></div></div>
                    <span>{{ getProgress(item) }}%</span>
                  </div>
                </td>
                <td><span class="layui-badge" :class="'layui-badge-' + getStatusClass(item)">{{ item.status }}</span></td>
                <td>
                  <a class="text-primary" @click="openDetailModal(item)">查看详情</a>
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
          <span>项目详情</span>
          <button class="modal-close" @click="showDetailModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="detail-grid">
            <div class="detail-item"><label>项目编号</label><span>{{ detailProject.code }}</span></div>
            <div class="detail-item"><label>项目名称</label><span>{{ detailProject.name }}</span></div>
            <div class="detail-item"><label>客户名称</label><span>{{ getCustomerName(detailProject.customerId) }}</span></div>
            <div class="detail-item"><label>所属部门</label><span>{{ getDeptName(detailProject.deptId) }}</span></div>
            <div class="detail-item"><label>负责人</label><span>{{ getLeaderName(detailProject.leaderId) }}</span></div>
            <div class="detail-item"><label>合同金额</label><span>¥{{ formatAmount(detailProject.contractAmount) }}</span></div>
            <div class="detail-item"><label>开始日期</label><span>{{ formatDate(detailProject.startDate) }}</span></div>
            <div class="detail-item"><label>结束日期</label><span>{{ formatDate(detailProject.endDate) }}</span></div>
            <div class="detail-item"><label>项目进度</label><span>{{ getProgress(detailProject) }}%</span></div>
            <div class="detail-item"><label>项目状态</label><span class="layui-badge" :class="'layui-badge-' + getStatusClass(detailProject)">{{ detailProject.status }}</span></div>
            <div class="detail-item full-width"><label>参与成员</label>
              <div class="member-tags">
                <span v-for="m in detailMembers" :key="m.userId" class="member-tag">{{ m.userName }}{{ m.role ? '(' + m.role + ')' : '' }}</span>
                <span v-if="!detailMembers || detailMembers.length === 0" class="text-muted">暂无成员</span>
              </div>
            </div>
            <div class="detail-item full-width"><label>项目描述</label><span>{{ detailProject.description || '暂无描述' }}</span></div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="layui-btn layui-btn-primary" @click="showDetailModal = false">关闭</button>
        </div>
      </div>
    </div>

    <div class="modal-mask" v-if="showFormModal" @click.self="showFormModal = false">
      <div class="modal" style="width:560px">
        <div class="modal-header">
          <span>{{ formMode === 'create' ? '新建项目' : '编辑项目' }}</span>
          <button class="modal-close" @click="showFormModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="layui-form-item">
            <label class="layui-form-label">项目编号</label>
            <div class="layui-input-block">
              <input v-model="projectForm.code" class="layui-input" disabled :title="formMode === 'create' ? '自动生成' : ''" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">项目名称 <span class="required">*</span></label>
            <div class="layui-input-block">
              <input v-model="projectForm.name" class="layui-input" placeholder="请输入项目名称" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">客户</label>
            <div class="layui-input-block">
              <select v-model="projectForm.customerId" class="layui-input">
                <option :value="null">请选择客户</option>
                <option v-for="c in customerList" :key="c.id" :value="c.id">{{ c.name }}</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">所属部门</label>
            <div class="layui-input-block">
              <select v-model="projectForm.deptId" class="layui-input">
                <option :value="null">请选择部门</option>
                <option v-for="d in departmentList" :key="d.id" :value="d.id">{{ d.name }}</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">负责人 <span class="required">*</span></label>
            <div class="layui-input-block">
              <select v-model="projectForm.leaderId" class="layui-input">
                <option :value="null">请选择负责人</option>
                <option v-for="u in userList" :key="u.id" :value="u.id">{{ u.name }}</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">参与成员</label>
            <div class="layui-input-block">
              <div class="member-selection-box" @click="openMemberPicker">
                <div class="selected-tags" v-if="tempSelectedMembers.length > 0">
                  <span v-for="m in tempSelectedMembers" :key="m.userId" class="selected-tag">
                    {{ m.userName }}
                    <span v-if="m.role" class="tag-role">({{ m.role }})</span>
                    <span class="tag-remove" @click.stop="removeMember(m.userId)">×</span>
                  </span>
                </div>
                <span v-else class="placeholder-text">点击选择参与成员</span>
              </div>
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">合同金额</label>
            <div class="layui-input-block">
              <input v-model.number="projectForm.contractAmount" type="number" class="layui-input" placeholder="请输入合同金额" step="0.01" />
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
            <label class="layui-form-label">项目状态</label>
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
              <textarea v-model="projectForm.description" class="layui-textarea" rows="4" placeholder="请输入项目描述"></textarea>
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

    <div class="modal-mask" v-if="showMemberPicker" @click.self="showMemberPicker = false">
      <div class="modal" style="width: 420px;">
        <div class="modal-header">
          <span>选择参与成员</span>
          <button class="modal-close" @click="showMemberPicker = false">✕</button>
        </div>
        <div class="modal-body" style="max-height: 400px; overflow-y: auto;">
          <div class="member-list">
            <div v-for="u in userList" :key="u.id" class="member-option">
              <label class="member-checkbox">
                <input type="checkbox" :checked="isMemberSelected(u.id)" @change="toggleMember(u)" />
                <span class="member-name">{{ u.name }} <span v-if="u.position" class="member-position">({{ u.position }})</span></span>
              </label>
              <div v-if="isMemberSelected(u.id)" class="member-role-input">
                <input type="text" v-model="editMemberRoles[u.id]" placeholder="角色(可选)" class="layui-input layui-input-sm" />
              </div>
            </div>
          </div>
          <div v-if="userList.length === 0" class="empty-tip">暂无可选人员</div>
        </div>
        <div class="modal-footer">
          <button class="layui-btn" @click="confirmMemberSelection">确定</button>
          <button class="layui-btn layui-btn-primary" @click="showMemberPicker = false">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import {
  getProjectStat,
  getProjectPage,
  getProjectList,
  createProject,
  updateProject,
  deleteProject,
  getCustomerList,
  getDepartmentList,
  getUserList,
  getProjectMembers,
  saveProjectMembers
} from '@/api'

export default {
  name: 'ProjectTracking',
  data() {
    return {
      searchForm: { name: '', status: '' },
      highlightProject: '',
      projects: [],
      stats: { total: 0, running: 0, completed: 0, suspended: 0 },
      pagination: { page: 1, pageSize: 10, total: 0 },
      customerList: [],
      departmentList: [],
      userList: [],
      showDetailModal: false,
      detailProject: {},
      detailMembers: [],
      showFormModal: false,
      formMode: 'create',
      formSubmitting: false,
      projectForm: {
        id: null,
        code: '',
        name: '',
        customerId: null,
        deptId: null,
        leaderId: null,
        contractAmount: null,
        startDate: '',
        endDate: '',
        status: '筹备中',
        description: ''
      },
      currentUser: null,
      projectMembersMap: {},
      showMemberPicker: false,
      tempSelectedMembers: [],
      currentParticipantOptions: [],
      editMemberRoles: {}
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
    this.loadStats()
    this.loadProjects()
    this.loadDropdownData()
    this.highlightProject = this.$route.query.highlight || ''
  },
  watch: {
    '$route.query.highlight'(val) {
      this.highlightProject = val || ''
    }
  },
  methods: {
    loadCurrentUser() {
      const userInfo = localStorage.getItem('userInfo')
      if (userInfo) {
        try { this.currentUser = JSON.parse(userInfo) } catch (e) { this.currentUser = null }
      }
    },
    async loadStats() {
      try {
        const res = await getProjectStat()
        if (res.code === 0 && res.data) {
          this.stats = res.data
        }
      } catch (e) {
        this.stats = { total: 0, running: 0, completed: 0, suspended: 0 }
      }
    },
    async loadProjects() {
      try {
        const params = { page: this.pagination.page, size: this.pagination.pageSize }
        if (this.searchForm.name) params.name = this.searchForm.name
        if (this.searchForm.status) params.status = this.searchForm.status
        const res = await getProjectPage(params)
        if (res.code === 0 && res.data) {
          this.projects = res.data.records || []
          this.pagination.total = res.data.total || 0
          await this.loadAllProjectMembers()
        }
      } catch (e) {}
    },
    async loadAllProjectMembers() {
      try {
        const projectIds = this.projects.map(p => p.id)
        const membersRes = await getProjectMembers({})
        if (membersRes.code === 0) {
          const members = membersRes.data || []
          this.projectMembersMap = {}
          members.forEach(m => {
            if (!this.projectMembersMap[m.projectId]) {
              this.projectMembersMap[m.projectId] = []
            }
            const user = this.userList.find(u => u.id === m.userId)
            this.projectMembersMap[m.projectId].push(user ? user.name : m.role || '成员')
          })
        }
      } catch (e) {
        console.error('加载项目成员失败:', e)
      }
    },
    async loadDropdownData() {
      try {
        const [custRes, deptRes, userRes] = await Promise.all([
          getCustomerList(),
          getDepartmentList(),
          getUserList({ page: 1, size: 9999 })
        ])
        if (custRes.code === 0) this.customerList = custRes.data || []
        if (deptRes.code === 0) this.departmentList = deptRes.data || []
        if (userRes.code === 0) this.userList = (userRes.data && userRes.data.records) ? userRes.data.records : []
      } catch (e) {}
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
    filterByStatus(status) {
      this.searchForm.status = status
      this.pagination.page = 1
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
    openDetailModal(item) {
      this.detailProject = item
      this.loadDetailMembers(item.id)
      this.showDetailModal = true
    },
    async loadDetailMembers(projectId) {
      try {
        const res = await getProjectMembers({ projectId })
        if (res.code === 0) {
          const members = res.data || []
          this.detailMembers = members.map(m => {
            const user = this.userList.find(u => u.id === m.userId)
            return {
              userId: m.userId,
              userName: user ? user.name : '未知',
              role: m.role
            }
          })
        }
      } catch (e) {
        this.detailMembers = []
      }
    },
    async generateCode() {
      const year = new Date().getFullYear()
      try {
        const res = await getProjectList()
        if (res.code === 0) {
          const allProjects = res.data || []
          const yearPrefix = 'PRJ-' + year + '-'
          let maxSeq = 0
          for (const p of allProjects) {
            if (p.code && p.code.startsWith(yearPrefix)) {
              const seq = parseInt(p.code.substring(yearPrefix.length)) || 0
              if (seq > maxSeq) maxSeq = seq
            }
          }
          return yearPrefix + String(maxSeq + 1).padStart(3, '0')
        }
      } catch (e) {}
      return 'PRJ-' + year + '-001'
    },
    async openCreateModal() {
      this.formMode = 'create'
      const code = await this.generateCode()
      this.projectForm = {
        id: null,
        code: code,
        name: '',
        customerId: null,
        deptId: null,
        leaderId: null,
        contractAmount: null,
        startDate: '',
        endDate: '',
        status: '筹备中',
        description: ''
      }
      this.tempSelectedMembers = []
      this.editMemberRoles = {}
      this.showFormModal = true
    },
    openEditModal(item) {
      this.formMode = 'edit'
      this.projectForm = {
        id: item.id,
        code: item.code || '',
        name: item.name || '',
        customerId: item.customerId,
        deptId: item.deptId,
        leaderId: item.leaderId,
        contractAmount: item.contractAmount,
        startDate: this.toDateInputValue(item.startDate),
        endDate: this.toDateInputValue(item.endDate),
        status: item.status || '筹备中',
        description: item.description || ''
      }
      this.loadProjectMembersForEdit(item.id)
      this.showFormModal = true
    },
    async loadProjectMembersForEdit(projectId) {
      try {
        const res = await getProjectMembers({ projectId })
        if (res.code === 0) {
          const members = res.data || []
          this.tempSelectedMembers = members.map(m => {
            const user = this.userList.find(u => u.id === m.userId)
            return {
              userId: m.userId,
              userName: user ? user.name : '未知',
              role: m.role || ''
            }
          })
          this.editMemberRoles = {}
          members.forEach(m => {
            if (m.role) {
              this.editMemberRoles[m.userId] = m.role
            }
          })
        }
      } catch (e) {
        this.tempSelectedMembers = []
        this.editMemberRoles = {}
      }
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
      if (!this.projectForm.leaderId) { this.$message.warning('请选择负责人'); return }
      this.formSubmitting = true
      try {
        const data = { ...this.projectForm }
        let projectId = this.projectForm.id
        const res = this.formMode === 'create'
          ? await createProject(data)
          : await updateProject(data)
        if (res.code === 0) {
          if (this.formMode === 'create' && res.data && res.data.id) {
            projectId = res.data.id
          }
          if (projectId) {
            try {
              await this.saveProjectMembers(projectId)
            } catch (memberErr) {
              console.error('保存成员失败:', memberErr)
              this.$message.warning('项目已保存，但成员信息保存失败')
            }
          }
          this.$message.success(this.formMode === 'create' ? '项目创建成功' : '项目更新成功')
          this.showFormModal = false
          this.loadStats()
          this.loadProjects()
        } else {
          this.$message.error(res.message || '操作失败')
        }
      } catch (e) {
        this.$message.error(this.formMode === 'create' ? '创建失败' : '更新失败')
      }
      this.formSubmitting = false
    },
    async saveProjectMembers(projectId) {
      const members = this.tempSelectedMembers.map(m => ({
        userId: m.userId,
        role: m.role || null
      }))
      console.log('保存项目成员:', { projectId, memberCount: members.length, members })
      const res = await saveProjectMembers({ projectId: projectId, members: members })
      console.log('保存成员响应:', res)
      return res
    },
    async handleDelete(item) {
      try {
        await this.$confirm('确定要删除该项目吗？此操作不可恢复。', '提示', {
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          type: 'warning'
        })
        const res = await deleteProject(item.id)
        if (res.code === 0) {
          this.$message.success('删除成功')
          this.loadStats()
          this.loadProjects()
        }
      } catch (e) {}
    },
    canEditProject(item) {
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      if (roles.includes('admin') || roles.includes('departmentmanager')) return true
      return item.leaderId === this.currentUser.id
    },
    canDeleteProject(item) {
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      if (roles.includes('admin') || roles.includes('departmentmanager')) return true
      return item.leaderId === this.currentUser.id
    },
    getLeaderName(leaderId) {
      if (!leaderId) return '-'
      const user = this.userList.find(u => u.id === leaderId)
      return user ? user.name : '-'
    },
    getMemberNames(projectId) {
      const members = this.projectMembersMap[projectId]
      if (!members || members.length === 0) return '-'
      if (members.length <= 2) return members.join('、')
      return members.slice(0, 2).join('、') + '...'
    },
    getCustomerName(customerId) {
      if (!customerId) return '-'
      const customer = this.customerList.find(c => c.id === customerId)
      return customer ? customer.name : '-'
    },
    getDeptName(deptId) {
      if (!deptId) return '-'
      const dept = this.departmentList.find(d => d.id === deptId)
      return dept ? dept.name : '-'
    },
    getProgress(item) {
      if (item.progress !== null && item.progress !== undefined) return item.progress
      if (!item.startDate || !item.endDate) return 0
      const start = this.parseDate(item.startDate)
      const end = this.parseDate(item.endDate)
      if (!start || !end) return 0
      const today = new Date()
      if (today >= end) return 100
      if (today <= start) return 0
      const total = end - start
      const elapsed = today - start
      return Math.round((elapsed / total) * 100)
    },
    parseDate(date) {
      if (!date) return null
      if (date instanceof Date) return date
      if (Array.isArray(date)) return new Date(date[0], date[1] - 1, date[2])
      return new Date(date)
    },
    getStatusClass(item) {
      const status = item.status || ''
      if (status === '进行中') return 'primary'
      if (status === '已完成') return 'success'
      if (status === '筹备中') return 'warning'
      if (status === '已暂停') return 'danger'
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
    formatAmount(amount) {
      if (amount === null || amount === undefined) return '-'
      return Number(amount).toLocaleString()
    },
    openMemberPicker() {
      this.currentParticipantOptions = this.userList.filter(u => u.id !== this.projectForm.leaderId)
      this.showMemberPicker = true
    },
    isMemberSelected(userId) {
      return this.tempSelectedMembers.some(m => m.userId === userId)
    },
    toggleMember(user) {
      const idx = this.tempSelectedMembers.findIndex(m => m.userId === user.id)
      if (idx >= 0) {
        this.tempSelectedMembers.splice(idx, 1)
        delete this.editMemberRoles[user.id]
      } else {
        this.tempSelectedMembers.push({
          userId: user.id,
          userName: user.name,
          role: this.editMemberRoles[user.id] || ''
        })
      }
    },
    removeMember(userId) {
      const idx = this.tempSelectedMembers.findIndex(m => m.userId === userId)
      if (idx >= 0) {
        this.tempSelectedMembers.splice(idx, 1)
        delete this.editMemberRoles[userId]
      }
    },
    confirmMemberSelection() {
      this.tempSelectedMembers = this.tempSelectedMembers.map(m => ({
        ...m,
        role: this.editMemberRoles[m.userId] || ''
      }))
      this.showMemberPicker = false
    }
  }
}
</script>

<style scoped>
.project-name { color: var(--text-color); }
.quick-link { color: var(--primary); text-decoration: underline; font-size: 12px; margin-left: 6px; cursor: pointer; }
.quick-link:hover { color: var(--primary-hover); }
.member-tags { display: flex; flex-wrap: wrap; gap: 6px; margin-top: 4px; }
.member-tag { display: inline-block; padding: 2px 8px; background: var(--primary-light); color: var(--primary); border-radius: 4px; font-size: 12px; }
.highlight-row { background: rgba(0, 150, 136, 0.1) !important; }
.progress-bar-inline { display: flex; align-items: center; gap: 8px; }
.progress-bar-inline .progress-bar { width: 80px; }

.stat-cards { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 20px; }
.stat-card { background: #fff; border-radius: var(--radius); padding: 20px; box-shadow: var(--shadow); display: flex; align-items: center; gap: 16px; cursor: pointer; transition: all 0.2s; }
.stat-card:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(0,0,0,0.12); }
.stat-card.active { border: 2px solid var(--primary); }
.stat-card-icon { width: 48px; height: 48px; border-radius: 10px; display: flex; align-items: center; justify-content: center; font-size: 22px; }
.stat-card-icon.teal { background: #e0f2f1; color: var(--primary); }
.stat-card-icon.blue { background: #e3f2fd; color: #2196f3; }
.stat-card-icon.orange { background: #fff3e0; color: #ff9800; }
.stat-card-icon.red { background: #fbe9e7; color: #ff5722; }
.stat-card-info { flex: 1; }
.stat-card-num { font-size: 28px; font-weight: 700; color: var(--text-color); }
.stat-card-label { font-size: 13px; color: var(--text-muted); margin-top: 2px; }

.search-bar { display: flex; gap: 10px; align-items: center; margin-bottom: 16px; }
.search-bar .layui-input { width: 200px; }
.page-actions { display: flex; gap: 10px; }

.text-primary { color: var(--primary); cursor: pointer; }
.text-danger { color: #ff5722; cursor: pointer; }
.text-muted { color: var(--text-muted); }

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
.detail-item.full-width { grid-column: 1 / -1; }

.layui-form-item { display: flex; align-items: flex-start; margin-bottom: 16px; }
.layui-form-label { width: 100px; padding: 8px 0 0 0; text-align: right; font-size: 14px; color: var(--text-color); flex-shrink: 0; }
.layui-input-block { flex: 1; }
.layui-textarea { min-height: 80px; }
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

.member-selection-box { min-height: 36px; border: 1px solid var(--border-color); border-radius: 4px; padding: 4px 8px; cursor: pointer; background: #fff; }
.member-selection-box:hover { border-color: var(--primary); }
.selected-tags { display: flex; flex-wrap: wrap; gap: 4px; }
.selected-tag { display: inline-flex; align-items: center; gap: 4px; padding: 2px 8px; background: var(--primary-light); color: var(--primary); border-radius: 4px; font-size: 13px; }
.tag-role { font-size: 12px; opacity: 0.8; }
.tag-remove { cursor: pointer; margin-left: 2px; font-weight: bold; }
.tag-remove:hover { color: #ff5722; }
.placeholder-text { color: var(--text-muted); font-size: 13px; }
.member-list { display: flex; flex-direction: column; gap: 8px; }
.member-option { display: flex; flex-direction: column; gap: 6px; padding: 8px; border: 1px solid var(--border-color); border-radius: 4px; }
.member-option:hover { background: #f9f9f9; }
.member-checkbox { display: flex; align-items: center; gap: 8px; cursor: pointer; }
.member-checkbox input { accent-color: var(--primary); }
.member-name { font-size: 14px; }
.member-position { color: var(--text-muted); font-size: 12px; }
.member-role-input { margin-left: 24px; }
.empty-tip { text-align: center; color: var(--text-muted); padding: 20px; }
</style>