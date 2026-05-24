<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">
        <span v-if="fromProject" class="back-link">
          <router-link :to="{ path: '/project/tracking', query: { highlight: fromProject } }" class="back-btn">← 项目追踪</router-link>
          <span class="separator">/</span>
        </span>
        成本追踪
      </h1>
      <div class="page-actions">
        <button class="layui-btn layui-btn-sm" @click="refreshData" :disabled="loading">
          <span v-if="loading">加载中...</span>
          <span v-else>🔄 刷新</span>
        </button>
        <button class="layui-btn" v-if="canAdd" @click="openModal('add')">+ 新增成本</button>
        <button class="layui-btn" v-if="canExport" @click="handleExport">📥 导出</button>
      </div>
    </div>

    <div class="stat-cards" style="grid-template-columns: repeat(3, 1fr);">
      <div class="stat-card">
        <div class="stat-card-icon teal">💵</div>
        <div class="stat-card-info">
          <div class="stat-card-num">¥{{ formatMoney(stats.totalBudget) }}</div>
          <div class="stat-card-label">总预算</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-card-icon orange">📊</div>
        <div class="stat-card-info">
          <div class="stat-card-num">¥{{ formatMoney(stats.totalActual) }}</div>
          <div class="stat-card-label">已支出</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-card-icon" :class="stats.rate > 100 ? 'red' : 'green'">📈</div>
        <div class="stat-card-info">
          <div class="stat-card-num">{{ stats.rate }}%</div>
          <div class="stat-card-label">预算执行率</div>
        </div>
      </div>
    </div>

    <div class="layui-card">
      <div class="layui-card-header"><span>成本明细</span></div>
      <div class="layui-card-body">
        <div class="search-bar">
          <select v-model="searchForm.projectName" class="layui-input" @change="handleSearch">
            <option value="">全部项目</option>
            <option v-for="p in projectList" :key="p.id" :value="p.name">{{ p.name }}</option>
          </select>
          <select v-model="searchForm.type" class="layui-input" @change="handleSearch">
            <option value="">全部类型</option>
            <option value="人工成本">人工成本</option>
            <option value="设备成本">设备成本</option>
            <option value="材料成本">材料成本</option>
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
                <th>项目名称</th>
                <th>项目负责人</th>
                <th>成本类型</th>
                <th>预算金额</th>
                <th>实际支出</th>
                <th>差异</th>
                <th>执行率</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in tableData" :key="item.id" :class="{ 'highlight-row': highlightProject && item.projectName === highlightProject }">
                <td>
                  <span class="project-name">{{ item.projectName }}</span>
                  <router-link :to="{ path: '/project/tracking', query: { highlight: item.projectName } }" class="quick-link">[项目]</router-link>
                </td>
                <td>{{ getLeaderName(item.projectId) }}</td>
                <td>{{ item.type }}</td>
                <td>¥{{ (item.budget || 0).toLocaleString() }}</td>
                <td>¥{{ (item.actual || 0).toLocaleString() }}</td>
                <td :class="item.diff > 0 ? 'text-danger' : 'text-success'">
                  {{ item.diff > 0 ? '+' : '' }}¥{{ (item.diff || 0).toLocaleString() }}
                </td>
                <td>
                  <div class="progress-bar-inline">
                    <div class="progress-bar">
                      <div class="progress-value" :style="{width: Math.min(item.rate || 0, 100) + '%', background: item.rate > 100 ? '#d9534f' : item.rate > 90 ? '#f0ad4e' : ''}"></div>
                    </div>
                    <span>{{ item.rate || 0 }}%</span>
                  </div>
                </td>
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

    <div class="modal-mask" v-if="showModal" @click.self="showModal = false">
      <div class="modal" @click.stop>
        <div class="modal-header">
          <span>{{ modalTitle }}</span>
          <button class="modal-close" @click="showModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="layui-form-item" v-if="modalType !== 'view'">
            <label class="layui-form-label">项目 <span class="required">*</span></label>
            <div class="layui-form-input">
              <select v-model="form.projectId" class="layui-input">
                <option :value="null">请选择项目</option>
                <option v-for="p in filteredProjectList" :key="p.id" :value="p.id">{{ p.name }}</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item" v-if="modalType !== 'view'">
            <label class="layui-form-label">成本类型 <span class="required">*</span></label>
            <div class="layui-form-input">
              <select v-model="form.type" class="layui-input">
                <option value="人工成本">人工成本</option>
                <option value="设备成本">设备成本</option>
                <option value="材料成本">材料成本</option>
                <option value="其他">其他</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item" v-if="modalType !== 'view'">
            <label class="layui-form-label">预算金额</label>
            <div class="layui-form-input">
              <div v-if="budgetInfo.hasBudget" class="budget-display">
                <span class="budget-value">¥{{ (budgetInfo.budgetAmount || 0).toLocaleString() }}</span>
                <span class="budget-tip">（从预算制定获取，类型: {{ form.type }}）</span>
                <div class="remaining-info">
                  <span>已支出: ¥{{ (budgetInfo.totalActual || 0).toLocaleString() }}</span>
                  <span> | </span>
                  <span :class="{ 'warning': budgetInfo.remainingBudget <= 0 }">剩余预算: ¥{{ (budgetInfo.remainingBudget || 0).toLocaleString() }}</span>
                </div>
              </div>
              <div v-else class="budget-warning">
                <span class="warning-icon">⚠️</span>
                <span>该项目该类型暂无已通过的预算，请先在"预算制定"中添加</span>
              </div>
            </div>
          </div>
          <div class="layui-form-item" v-if="modalType !== 'view'">
            <label class="layui-form-label">实际支出 <span class="required">*</span></label>
            <div class="layui-form-input">
              <input v-model.number="form.actual" type="number" class="layui-input" placeholder="请输入实际支出" />
            </div>
          </div>
          <div class="layui-form-item" v-if="modalType !== 'view'">
            <label class="layui-form-label">月份</label>
            <div class="layui-form-input">
              <input v-model="form.month" type="month" class="layui-input" />
            </div>
          </div>
          <div class="layui-form-item" v-if="modalType !== 'view'">
            <label class="layui-form-label">备注</label>
            <div class="layui-form-input">
              <textarea v-model="form.remark" class="layui-textarea" rows="3" placeholder="请输入备注"></textarea>
            </div>
          </div>
          <template v-if="modalType === 'view'">
            <div class="detail-row">
              <span class="detail-label">项目名称：</span>
              <span class="detail-value">{{ getProjectName(form.projectId) }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">成本类型：</span>
              <span class="detail-value">{{ form.type }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">预算金额：</span>
              <span class="detail-value">¥{{ (form.budget || 0).toLocaleString() }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">实际支出：</span>
              <span class="detail-value">¥{{ (form.actual || 0).toLocaleString() }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">差异：</span>
              <span class="detail-value" :class="form.diff > 0 ? 'text-danger' : 'text-success'">
                {{ form.diff > 0 ? '+' : '' }}¥{{ (form.diff || 0).toLocaleString() }}
              </span>
            </div>
            <div class="detail-row">
              <span class="detail-label">执行率：</span>
              <span class="detail-value">{{ form.rate || 0 }}%</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">月份：</span>
              <span class="detail-value">{{ form.month || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">备注：</span>
              <span class="detail-value">{{ form.remark || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">创建人：</span>
              <span class="detail-value">{{ form.creator || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">创建时间：</span>
              <span class="detail-value">{{ form.createTime || '-' }}</span>
            </div>
          </template>
        </div>
        <div class="modal-footer">
          <button class="layui-btn layui-btn-primary" @click="showModal = false">取消</button>
          <button class="layui-btn" v-if="modalType !== 'view'" @click="handleSubmit" :disabled="formSubmitting">
            {{ formSubmitting ? '保存中...' : '保存' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapState } from 'vuex'
import { getCostStats, getCostPage, getProjectList, getUserList, getCostBudgetByType, createCost, updateCost, deleteCost } from '@/api'
import * as XLSX from 'xlsx'

export default {
  name: 'CostTracking',
  data() {
    return {
      loading: false,
      searchForm: { projectName: '', type: '', creator: '' },
      tableData: [],
      pagination: {
        page: 1,
        pageSize: 10,
        total: 0
      },
      stats: { totalBudget: 0, totalActual: 0, rate: 0 },
      fromProject: '',
      highlightProject: '',
      projectList: [],
      userList: [],
      creatorList: [],
      showModal: false,
      modalType: 'add',
      formSubmitting: false,
      budgetInfo: {
        budgetAmount: 0,
        contractAmount: 0,
        hasBudget: false,
        totalActual: 0,
        remainingBudget: 0
      },
      form: {
        id: null,
        projectId: null,
        type: '人工成本',
        budget: '',
        actual: '',
        month: '',
        remark: ''
      }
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
    canExport() {
      return this.userRole === 'admin' || this.userRole === 'departmentmanager' || this.userRole === 'projectmanager'
    },
    canAdd() {
      return true
    },
    filteredProjectList() {
      if (this.userRole === 'admin' || this.userRole === 'departmentmanager') {
        return this.projectList
      }
      return this.projectList.filter(p => Number(p.leaderId) === Number(this.userInfo?.id))
    },
    modalTitle() {
      const titles = { add: '新增成本', edit: '编辑成本', view: '成本详情' }
      return titles[this.modalType]
    }
  },
  mounted() {
    this.checkQueryParams()
    this.loadData()
    this.loadProjectList()
    this.loadUserList()
  },
  watch: {
    '$route.query.project'(val) {
      this.checkQueryParams()
      this.loadData()
    },
    'form.projectId'(val) {
      if (this.showModal && val && this.form.type) {
        this.loadBudgetByType(val, this.form.type)
      }
    },
    'form.type'(val) {
      if (this.showModal && this.form.projectId && val) {
        this.loadBudgetByType(this.form.projectId, val)
      }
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
    canView(item) {
      if (this.userRole === 'admin') return true
      if (this.userRole === 'departmentmanager') return true
      if (this.userRole === 'projectmanager') return true
      if (this.userRole === 'staff') {
        const project = this.projectList.find(p => Number(p.id) === Number(item.projectId))
        if (!project) return false
        return Number(project.leaderId) === Number(this.userInfo?.id)
      }
      return false
    },
    getLeaderName(projectId) {
      const project = this.projectList.find(p => p.id === projectId)
      if (!project || !project.leaderId) return '-'
      const user = this.userList.find(u => u.id === project.leaderId)
      return user ? user.name : '-'
    },
    getProjectName(projectId) {
      if (!projectId) return '-'
      const project = this.projectList.find(p => p.id === projectId)
      return project ? project.name : '-'
    },
    openModal(type, item) {
      this.modalType = type
      this.budgetInfo = { budgetAmount: 0, contractAmount: 0, hasBudget: false, totalActual: 0, remainingBudget: 0 }
      if (type === 'add') {
        this.form = {
          id: null,
          projectId: null,
          type: '人工成本',
          budget: '',
          actual: '',
          month: '',
          remark: ''
        }
      } else if (type === 'edit' || type === 'view') {
        this.form = {
          id: item.id,
          projectId: item.projectId,
          type: item.type,
          budget: item.budget,
          actual: item.actual,
          diff: item.diff,
          rate: item.rate,
          month: item.month ? item.month.substring(0, 7) : '',
          remark: item.remark || '',
          creator: item.creator,
          createTime: item.createTime
        }
        if (item.projectId && item.type) {
          this.loadBudgetByType(item.projectId, item.type)
        }
      }
      this.showModal = true
    },
    async loadBudgetByType(projectId, type) {
      if (!projectId || !type) {
        this.budgetInfo = { budgetAmount: 0, contractAmount: 0, hasBudget: false, totalActual: 0, remainingBudget: 0 }
        return
      }
      try {
        const res = await getCostBudgetByType({ projectId, type })
        if (res.code === 0) {
          this.budgetInfo = res.data
          this.form.budget = res.data.budgetAmount || 0
        }
      } catch (error) {
        console.error('获取预算失败:', error)
      }
    },
    async handleSubmit() {
      if (!this.form.projectId || !this.form.type) {
        this.$message.warning('请选择项目和成本类型')
        return
      }
      const budgetValue = Number(this.form.budget)
      const actualValue = Number(this.form.actual)
      if (isNaN(budgetValue) || isNaN(actualValue)) {
        this.$message.warning('预算金额和实际支出必须为有效数字')
        return
      }
      this.formSubmitting = true
      try {
        const data = {
          projectId: this.form.projectId,
          type: this.form.type,
          budget: budgetValue,
          actual: actualValue,
          remark: this.form.remark || ''
        }
        if (this.form.month) {
          data.month = this.form.month + '-01'
        }
        if (this.modalType === 'add') {
          const { createCost } = await import('@/api')
          await createCost(data)
        } else {
          const { updateCost } = await import('@/api')
          data.id = this.form.id
          await updateCost(this.form.id, data)
        }
        this.showModal = false
        this.loadData()
        this.$message.success('保存成功')
      } catch (error) {
        console.error('保存失败:', error)
        this.$message.error('操作失败')
      }
      this.formSubmitting = false
    },
    async handleDelete(item) {
      try {
        await this.$confirm(`确定要删除该成本记录吗？`, '提示')
        const { deleteCost } = await import('@/api')
        await deleteCost(item.id)
        this.loadData()
        this.$message.success('删除成功')
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败')
        }
      }
    },
    handleExport() {
      const data = this.tableData.map(item => ({
        '项目名称': item.projectName,
        '项目负责人': this.getLeaderName(item.projectId),
        '成本类型': item.type,
        '预算金额': item.budget,
        '实际支出': item.actual,
        '差异': item.diff,
        '执行率(%)': item.rate
      }))
      const ws = XLSX.utils.json_to_sheet(data)
      const wb = XLSX.utils.book_new()
      XLSX.utils.book_append_sheet(wb, ws, '成本追踪')
      XLSX.writeFile(wb, `成本追踪_${new Date().toISOString().slice(0, 10)}.xlsx`)
      this.$message.success('导出成功')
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
        if (this.searchForm.type) params.type = this.searchForm.type
        if (this.searchForm.creator) params.createBy = this.searchForm.creator
        const [statsRes, listRes] = await Promise.all([
          getCostStats(),
          getCostPage(params)
        ])
        if (statsRes.code === 0) this.stats = statsRes.data
        if (listRes.code === 0) {
          this.tableData = listRes.data.records || []
          this.pagination.total = listRes.data.total || 0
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
    async loadUserList() {
      try {
        const res = await getUserList({ page: 1, size: 9999 })
        if (res.code === 0) {
          this.userList = (res.data && res.data.records) ? res.data.records : []
          this.creatorList = this.userList
        }
      } catch (error) {
        console.error('加载用户列表失败:', error)
      }
    },
    handleSearch() {
      this.pagination.page = 1
      this.loadData()
    },
    resetSearch() {
      this.searchForm = { projectName: '', type: '', creator: '' }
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
    formatMoney(value) {
      if (!value) return '0'
      if (value >= 10000) {
        return (value / 10000).toFixed(1) + '万'
      }
      return value.toLocaleString()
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

.stat-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border-radius: var(--radius);
  padding: 20px;
  box-shadow: var(--shadow);
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-card-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.stat-card-icon.teal { background: var(--primary); }
.stat-card-icon.orange { background: #ff9800; }
.stat-card-icon.green { background: #4caf50; }
.stat-card-icon.red { background: #f44336; }

.stat-card-info { flex: 1; }
.stat-card-num { font-size: 24px; font-weight: 700; color: var(--text-color); }
.stat-card-label { font-size: 13px; color: var(--text-muted); margin-top: 2px; }

.progress-bar-inline { display: flex; align-items: center; gap: 8px; }
.progress-bar-inline .progress-bar { width: 80px; }
.progress-bar-inline span { font-size: 12px; min-width: 40px; }

.progress-bar {
  height: 6px;
  background: #e9ecef;
  border-radius: 3px;
  overflow: hidden;
}

.progress-value {
  height: 100%;
  background: var(--primary);
  border-radius: 3px;
}

.text-danger { color: var(--danger); }
.text-success { color: var(--success); }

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

.highlight-row {
  background: rgba(0, 150, 136, 0.1) !important;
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

.budget-display {
  padding: 10px 12px;
  background: #f0f9f8;
  border-radius: 4px;
  border: 1px solid #b2dfdb;
}

.budget-value {
  font-size: 16px;
  font-weight: 600;
  color: #009688;
}

.budget-tip {
  font-size: 12px;
  color: #666;
  margin-left: 8px;
}

.remaining-info {
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px dashed #b2dfdb;
  font-size: 12px;
  color: #666;
}

.remaining-info .warning {
  color: #ff5722;
  font-weight: 500;
}

.budget-warning {
  padding: 10px 12px;
  background: #fff7e6;
  border-radius: 4px;
  border: 1px solid #ffd591;
  color: #fa8c16;
  font-size: 13px;
}

.warning-icon {
  margin-right: 6px;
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

.layui-textarea {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius);
  font-size: 14px;
  resize: vertical;
}

.required {
  color: #ff5722;
}
</style>
