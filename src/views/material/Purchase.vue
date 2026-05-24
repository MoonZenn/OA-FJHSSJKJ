<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">物资采购</h1>
      <div class="page-actions">
        <button class="layui-btn layui-btn-sm" @click="refreshData" :disabled="loading">
          <span v-if="loading">加载中...</span>
          <span v-else>刷新</span>
        </button>
        <button class="layui-btn" @click="openCreateModal">+ 新建采购</button>
      </div>
    </div>

    <div class="stat-cards" style="grid-template-columns: repeat(3, 1fr);">
      <div class="stat-card hover-card" @click="filterByStatus('')">
        <div class="stat-card-icon teal">📦</div>
        <div class="stat-card-info"><div class="stat-card-num">{{ stats.total || 0 }}</div><div class="stat-card-label">采购单数</div></div>
      </div>
      <div class="stat-card hover-card" @click="filterByStatus('待审批')">
        <div class="stat-card-icon orange">⏳</div>
        <div class="stat-card-info"><div class="stat-card-num">{{ stats.pending || 0 }}</div><div class="stat-card-label">待审批</div></div>
      </div>
      <div class="stat-card hover-card" @click="filterByStatus('采购中')">
        <div class="stat-card-icon blue">🚚</div>
        <div class="stat-card-info"><div class="stat-card-num">{{ stats.purchasing || 0 }}</div><div class="stat-card-label">采购中</div></div>
      </div>
    </div>

    <div class="layui-card">
      <div class="layui-card-body">
        <div class="search-bar">
          <input type="text" v-model="searchForm.keyword" placeholder="采购单号/物资名称" class="layui-input" style="width: 180px;" @keyup.enter="handleSearch" />
          <select v-model="searchForm.status" class="layui-input" style="width: 120px;" @change="handleSearch">
            <option value="">全部状态</option>
            <option value="待审批">待审批</option>
            <option value="采购中">采购中</option>
            <option value="已入库">已入库</option>
            <option value="已拒绝">已拒绝</option>
          </select>
          <button class="layui-btn layui-btn-primary" @click="handleSearch">搜索</button>
          <button class="layui-btn layui-btn-primary" @click="resetSearch">重置</button>
        </div>
        <div class="layui-table-wrap">
          <table class="layui-table">
            <thead>
              <tr>
                <th>采购单号</th>
                <th>物资名称</th>
                <th>采购数量</th>
                <th>采购单价</th>
                <th>采购金额</th>
                <th>供应商</th>
                <th>项目名称</th>
                <th>发起人</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in purchaseList" :key="item.id">
                <td>{{ item.code }}</td>
                <td>{{ item.itemName }}</td>
                <td>{{ item.quantity }}</td>
                <td>¥{{ formatAmount(item.price) }}</td>
                <td>¥{{ formatAmount(item.totalAmount) }}</td>
                <td>{{ getSupplierName(item.supplierId) }}</td>
                <td>{{ getProjectName(item.projectId) }}</td>
                <td>{{ getUserName(item.createBy) }}</td>
                <td><span class="layui-badge" :class="'layui-badge-' + getStatusClass(item.status)">{{ item.status }}</span></td>
                <td>
                  <a class="text-primary" @click="openDetailModal(item)">详情</a>
                  <template v-if="canEdit(item)">
                    <span class="text-muted"> | </span>
                    <a class="text-primary" @click="openEditModal(item)">编辑</a>
                  </template>
                  <template v-if="canApprove(item)">
                    <span class="text-muted"> | </span>
                    <a class="text-success" @click="openApproveModal(item)">审批</a>
                  </template>
                  <template v-if="item._canReceive">
                    <span class="text-muted"> | </span>
                    <a class="text-primary" @click="handleReceive(item)">入库</a>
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
              <tr v-if="purchaseList.length === 0 && !loading">
                <td colspan="10" class="empty-tip">暂无数据</td>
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
          <span>采购详情</span>
          <button class="modal-close" @click="showDetailModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="detail-grid">
            <div class="detail-item"><label>采购单号</label><span>{{ detailPurchase.code }}</span></div>
            <div class="detail-item"><label>物资名称</label><span>{{ detailPurchase.itemName }}</span></div>
            <div class="detail-item"><label>采购数量</label><span>{{ detailPurchase.quantity }}</span></div>
            <div class="detail-item"><label>采购单价</label><span>¥{{ formatAmount(detailPurchase.price) }}</span></div>
            <div class="detail-item"><label>采购金额</label><span>¥{{ formatAmount(detailPurchase.totalAmount) }}</span></div>
            <div class="detail-item"><label>供应商</label><span>{{ getSupplierName(detailPurchase.supplierId) }}</span></div>
            <div class="detail-item"><label>关联项目</label><span>{{ getProjectName(detailPurchase.projectId) }}</span></div>
            <div class="detail-item"><label>发起人</label><span>{{ getUserName(detailPurchase.createBy) }}</span></div>
            <div class="detail-item"><label>采购日期</label><span>{{ formatDate(detailPurchase.purchaseDate) }}</span></div>
            <div class="detail-item"><label>状态</label><span class="layui-badge" :class="'layui-badge-' + getStatusClass(detailPurchase.status)">{{ detailPurchase.status }}</span></div>
            <div class="detail-item full-width"><label>备注</label><span>{{ detailPurchase.remark || '-' }}</span></div>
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
          <span>{{ isEditMode ? '编辑采购' : '新建采购' }}</span>
          <button class="modal-close" @click="showFormModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="layui-form-item">
            <label class="layui-form-label">采购单号</label>
            <div class="layui-input-block">
              <input v-model="purchaseForm.code" class="layui-input" disabled placeholder="自动生成" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">物资名称 <span class="required">*</span></label>
            <div class="layui-input-block">
              <input v-model="purchaseForm.itemName" class="layui-input" placeholder="请输入物资名称" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">采购数量 <span class="required">*</span></label>
            <div class="layui-input-block">
              <input v-model.number="purchaseForm.quantity" type="number" min="1" class="layui-input" placeholder="请输入数量" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">采购单价 <span class="required">*</span></label>
            <div class="layui-input-block">
              <input v-model.number="purchaseForm.price" type="number" min="0" class="layui-input" placeholder="请输入单价" @input="calcTotal" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">采购金额</label>
            <div class="layui-input-block">
              <input :value="formatAmount(purchaseForm.totalAmount)" class="layui-input" disabled />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">供应商</label>
            <div class="layui-input-block">
              <select v-model="purchaseForm.supplierId" class="layui-input">
                <option :value="null">请选择供应商</option>
                <option v-for="s in supplierList" :key="s.id" :value="s.id">{{ s.name }}</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">关联项目</label>
            <div class="layui-input-block">
              <select v-model="purchaseForm.projectId" class="layui-input">
                <option :value="null">请选择项目</option>
                <option v-for="p in projectList" :key="p.id" :value="p.id">{{ p.name }}</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">采购日期</label>
            <div class="layui-input-block">
              <input v-model="purchaseForm.purchaseDate" type="date" class="layui-input" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">备注</label>
            <div class="layui-input-block">
              <textarea v-model="purchaseForm.remark" class="layui-textarea" rows="2" placeholder="请输入备注"></textarea>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="layui-btn" @click="handleCreateSubmit" :disabled="submitting">{{ submitting ? '提交中...' : '提交' }}</button>
          <button class="layui-btn layui-btn-primary" @click="showFormModal = false">取消</button>
        </div>
      </div>
    </div>

    <div class="modal-mask" v-if="showApproveModal" @click.self="showApproveModal = false">
      <div class="modal" style="width:480px">
        <div class="modal-header">
          <span>审批采购单</span>
          <button class="modal-close" @click="showApproveModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="approve-info-card">
            <div class="approve-info-row">
              <span class="approve-label">采购单号</span>
              <span class="approve-value">{{ approvePurchase.code }}</span>
            </div>
            <div class="approve-info-row">
              <span class="approve-label">物资名称</span>
              <span class="approve-value">{{ approvePurchase.itemName }}</span>
            </div>
            <div class="approve-info-row">
              <span class="approve-label">采购数量</span>
              <span class="approve-value">{{ approvePurchase.quantity }}</span>
            </div>
            <div class="approve-info-row">
              <span class="approve-label">采购金额</span>
              <span class="approve-value highlight">¥{{ formatAmount(approvePurchase.totalAmount) }}</span>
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
import { getPurchasePage, getPurchaseStat, createPurchase, updatePurchase, approvePurchase, receivePurchase, resubmitPurchase, deletePurchase, getUserList, getProjectList, getSupplierList, getProjectMembers } from '@/api'

export default {
  name: 'MaterialPurchase',
  data() {
    return {
      loading: false,
      submitting: false,
      currentUser: null,
      searchForm: { keyword: '', status: '' },
      purchaseList: [],
      userList: [],
      projectList: [],
      supplierList: [],
      stats: { total: 0, pending: 0, purchasing: 0, received: 0 },
      pagination: { page: 1, pageSize: 10, total: 0 },
      projectMemberCache: {},
      showDetailModal: false,
      detailPurchase: {},
      showFormModal: false,
      isEditMode: false,
      editPurchaseId: null,
      purchaseForm: { code: '', itemName: '', quantity: 1, price: 0, totalAmount: 0, supplierId: null, projectId: null, purchaseDate: '', remark: '' },
      showApproveModal: false,
      approvePurchase: {},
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
    }
  },
  mounted() {
    this.loadCurrentUser()
    this.loadDropdownData()
    this.loadPurchases()
    this.loadStats()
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
        const [userRes, projRes, supplierRes] = await Promise.all([
          getUserList({ page: 1, size: 9999 }),
          getProjectList(),
          getSupplierList()
        ])
        if (userRes.code === 0) this.userList = (userRes.data && userRes.data.records) ? userRes.data.records : []
        if (projRes.code === 0) this.projectList = projRes.data || []
        if (supplierRes.code === 0) this.supplierList = supplierRes.data || []
      } catch (e) {}
    },
    async loadPurchases() {
      this.loading = true
      try {
        const params = { page: this.pagination.page, size: this.pagination.pageSize }
        if (this.searchForm.keyword) params.keyword = this.searchForm.keyword
        if (this.searchForm.status) params.status = this.searchForm.status
        const res = await getPurchasePage(params)
        if (res.code === 0) {
          this.purchaseList = res.data.records || []
          this.pagination.total = res.data.total || 0
          await this.calculateReceivePermissions()
        }
      } catch (e) {}
      this.loading = false
    },
    async calculateReceivePermissions() {
      const roles = this.currentUser?.roles || []
      const isAdmin = roles.includes('admin') || roles.includes('departmentmanager')
      
      for (const item of this.purchaseList) {
        if (item.status !== '采购中') {
          item._canReceive = false
          continue
        }
        if (isAdmin) {
          item._canReceive = true
          continue
        }
        if (roles.includes('projectmanager') || roles.includes('staff')) {
          item._canReceive = item.createBy === this.currentUser.id
        } else {
          item._canReceive = false
        }
      }
    },
    async loadStats() {
      try {
        const res = await getPurchaseStat()
        if (res.code === 0) this.stats = res.data
      } catch (e) {}
    },
    handleSearch() {
      this.pagination.page = 1
      this.loadPurchases()
    },
    resetSearch() {
      this.searchForm = { keyword: '', status: '' }
      this.pagination.page = 1
      this.loadPurchases()
    },
    filterByStatus(status) {
      this.searchForm.status = status
      this.pagination.page = 1
      this.loadPurchases()
    },
    refreshData() {
      this.loadPurchases()
      this.loadStats()
    },
    goToPage(page) {
      if (page >= 1 && page <= this.totalPages) {
        this.pagination.page = page
        this.loadPurchases()
      }
    },
    handlePageSizeChange() {
      this.pagination.page = 1
      this.loadPurchases()
    },
    openDetailModal(item) {
      this.detailPurchase = item
      this.showDetailModal = true
    },
    openCreateModal() {
      this.isEditMode = false
      this.editPurchaseId = null
      this.purchaseForm = { code: '自动生成', itemName: '', quantity: 1, price: 0, totalAmount: 0, supplierId: null, projectId: null, purchaseDate: '', remark: '' }
      this.showFormModal = true
    },
    openEditModal(item) {
      this.isEditMode = true
      this.editPurchaseId = item.id
      this.purchaseForm = {
        code: item.code,
        itemName: item.itemName,
        quantity: item.quantity,
        price: item.price,
        totalAmount: item.totalAmount,
        supplierId: item.supplierId,
        projectId: item.projectId,
        purchaseDate: item.purchaseDate ? this.formatDateForInput(item.purchaseDate) : '',
        remark: item.remark || ''
      }
      this.showFormModal = true
    },
    formatDateForInput(date) {
      if (!date) return ''
      if (typeof date === 'string') return date
      if (Array.isArray(date)) {
        const [y, m, d] = date
        return `${y}-${String(m).padStart(2, '0')}-${String(d).padStart(2, '0')}`
      }
      return ''
    },
    openApproveModal(item) {
      this.approvePurchase = item
      this.rejectReason = ''
      this.showApproveModal = true
    },
    calcTotal() {
      this.purchaseForm.totalAmount = (this.purchaseForm.quantity || 0) * (this.purchaseForm.price || 0)
    },
    async handleCreateSubmit() {
      if (!this.purchaseForm.itemName.trim()) { this.$message.warning('请输入物资名称'); return }
      if (!this.purchaseForm.quantity || this.purchaseForm.quantity < 1) { this.$message.warning('请输入有效数量'); return }
      if (!this.purchaseForm.price || this.purchaseForm.price < 0) { this.$message.warning('请输入有效单价'); return }
      this.submitting = true
      try {
        let res
        if (this.isEditMode) {
          const updateData = {
            id: this.editPurchaseId,
            code: this.purchaseForm.code,
            itemName: this.purchaseForm.itemName,
            quantity: this.purchaseForm.quantity,
            price: this.purchaseForm.price,
            totalAmount: this.purchaseForm.totalAmount,
            supplierId: this.purchaseForm.supplierId,
            projectId: this.purchaseForm.projectId,
            purchaseDate: this.purchaseForm.purchaseDate,
            remark: this.purchaseForm.remark
          }
          res = await updatePurchase(updateData)
        } else {
          res = await createPurchase(this.purchaseForm)
        }
        if (res.code === 0) {
          this.$message.success(this.isEditMode ? '采购单修改成功' : '采购单创建成功，等待审批')
          this.showFormModal = false
          this.loadPurchases()
          this.loadStats()
        } else {
          this.$message.error(res.message || '操作失败')
        }
      } catch (e) {
        this.$message.error('操作失败')
      }
      this.submitting = false
    },
    async handleApprove(approved) {
      this.submitting = true
      try {
        const res = await approvePurchase(this.approvePurchase.id, { approved, reason: this.rejectReason })
        if (res.code === 0) {
          this.$message.success(approved ? '审批通过' : '审批拒绝')
          this.showApproveModal = false
          this.loadPurchases()
          this.loadStats()
        } else {
          this.$message.error(res.message || '操作失败')
        }
      } catch (e) {
        this.$message.error('操作失败')
      }
      this.submitting = false
    },
    async handleReceive(item) {
      try {
        await this.$confirm('确认该采购单物资已入库？', '提示', { type: 'info' })
        const res = await receivePurchase(item.id)
        if (res.code === 0) {
          this.$message.success('已标记入库')
          this.loadPurchases()
          this.loadStats()
        }
      } catch (e) {}
    },
    async handleResubmit(item) {
      try {
        await this.$confirm('确认重新提交该采购单进行审批？', '提示', { type: 'info' })
        const res = await resubmitPurchase(item.id)
        if (res.code === 0) {
          this.$message.success('已重新提交')
          this.loadPurchases()
          this.loadStats()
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
      if (item.status !== '待审批') return false
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      if (roles.includes('admin') || roles.includes('departmentmanager')) {
        return true
      }
      if (roles.includes('projectmanager') || roles.includes('staff')) {
        return item.createBy === this.currentUser.id
      }
      return false
    },
    async checkProjectMember(projectId) {
      if (!projectId) return false
      if (this.projectMemberCache[projectId] !== undefined) {
        return this.projectMemberCache[projectId]
      }
      try {
        const res = await getProjectMembers(projectId)
        if (res.code === 0) {
          const members = res.data || []
          const isMember = members.some(m => m.id === this.currentUser.id)
          this.projectMemberCache[projectId] = isMember
          return isMember
        }
      } catch (e) {
        console.error('检查项目成员失败:', e)
      }
      return false
    },
    canResubmit(item) {
      if (item.status !== '已拒绝') return false
      if (!this.currentUser) return false
      return item.createBy === this.currentUser.id
    },
    canDelete(item) {
      if (!this.currentUser) return false
      const roles = this.currentUser.roles || []
      if (roles.includes('admin') || roles.includes('departmentmanager')) {
        return true
      }
      if (roles.includes('projectmanager') || roles.includes('staff')) {
        return item.createBy === this.currentUser.id
      }
      return false
    },
    async handleDelete(item) {
      try {
        await this.$confirm('确定要删除该采购单吗？', '提示', { type: 'warning' })
        const res = await deletePurchase(item.id)
        if (res.code === 0) {
          this.$message.success('删除成功')
          this.loadPurchases()
          this.loadStats()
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
    getProjectName(projectId) {
      if (!projectId) return '-'
      const project = this.projectList.find(p => p.id === projectId)
      return project ? project.name : '-'
    },
    getSupplierName(supplierId) {
      if (!supplierId) return '-'
      const supplier = this.supplierList.find(s => s.id === supplierId)
      return supplier ? supplier.name : '-'
    },
    formatAmount(amount) {
      if (amount == null) return '0'
      return Number(amount).toLocaleString()
    },
    formatDate(date) {
      if (!date) return '-'
      if (typeof date === 'string') return date
      if (Array.isArray(date)) {
        const [y, m, d] = date
        return `${y}-${String(m).padStart(2, '0')}-${String(d).padStart(2, '0')}`
      }
      return '-'
    },
    getStatusClass(status) {
      if (status === '采购中') return 'primary'
      if (status === '已入库') return 'success'
      if (status === '待审批') return 'warning'
      if (status === '已拒绝') return 'danger'
      return ''
    }
  }
}
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-title { font-size: 18px; font-weight: 600; }
.page-actions { display: flex; gap: 10px; }

.stat-cards { display: grid; gap: 16px; margin-bottom: 16px; }
.stat-card { display: flex; align-items: center; gap: 16px; padding: 20px; background: #fff; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.stat-card.hover-card { transition: all 0.3s ease; cursor: default; }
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
