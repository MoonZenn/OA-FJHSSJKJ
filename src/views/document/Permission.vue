<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">文档权限管理</h1>
      <button class="layui-btn layui-btn-sm" @click="refreshData" :disabled="loading">
        <span v-if="loading">加载中...</span>
        <span v-else>🔄 刷新</span>
      </button>
    </div>

    <div class="layui-card">
      <div class="layui-card-header"><span>文档/文件夹列表</span></div>
      <div class="layui-card-body">
        <div class="search-bar">
          <input type="text" v-model="searchForm.name" placeholder="文档/文件夹名称" class="layui-input" @keyup.enter="handleSearch" />
          <select v-model="searchForm.type" class="layui-input" @change="handleSearch">
            <option value="">全部类型</option>
            <option value="folder">文件夹</option>
            <option value="document">文档</option>
          </select>
          <input type="date" v-model="searchForm.startDate" class="layui-input" placeholder="开始日期" />
          <input type="date" v-model="searchForm.endDate" class="layui-input" placeholder="结束日期" />
          <button class="layui-btn layui-btn-primary" @click="handleSearch">搜索</button>
          <button class="layui-btn layui-btn-primary" @click="resetSearch">重置</button>
        </div>
        <div class="layui-table-wrap">
          <table class="layui-table">
            <thead>
              <tr>
                <th style="width: 40px;"></th>
                <th>文档/文件夹</th>
                <th>类型</th>
                <th>上传人</th>
                <th>上传时间</th>
                <th>可见范围</th>
                <th>可编辑</th>
                <th>可下载</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="doc in rootDocuments" :key="'root-' + doc.id" class="main-row">
                <td style="width: 40px; text-align: center;"></td>
                <td>
                  <span class="file-icon">📄</span>
                  {{ doc.name }}
                </td>
                <td><span :class="'layui-badge layui-badge-' + getFileTypeClass(doc.fileType)">{{ getFileTypeName(doc.fileType) }}</span></td>
                <td>{{ doc.uploader || '-' }}</td>
                <td>{{ formatDate(doc.createTime) }}</td>
                <td>{{ getVisibleRangeName(doc.visibleRange) }}</td>
                <td><span class="text-success">✓</span></td>
                <td><span class="text-success">✓</span></td>
                <td class="action-cell">
                  <a class="text-primary" @click="handleView(doc)">详情</a>
                  <a class="text-warning" @click="handleEdit(doc)">编辑</a>
                  <a class="text-danger" @click="handleDelete(doc)">删除</a>
                </td>
              </tr>
              <tr v-if="rootDocuments.length > 0 && tableData.length > 0" class="divider-row">
                <td colspan="9"></td>
              </tr>
              <template v-for="item in tableData">
                <tr :key="'row-' + item.id" class="main-row" :class="{ expanded: expandedIds.includes(item.id) }">
                  <td style="width: 40px; text-align: center;" @click="toggleExpand(item.id)">
                    <span v-if="item.type === 'folder'" class="expand-icon">
                      {{ expandedIds.includes(item.id) ? '▼' : '▶' }}
                    </span>
                  </td>
                  <td>
                    <span class="file-icon">{{ item.type === 'folder' ? '📁' : '📄' }}</span>
                    {{ item.name }}
                  </td>
                  <td><span class="layui-badge" :class="item.type === 'folder' ? 'layui-badge-primary' : 'layui-badge-info'">{{ item.type === 'folder' ? '文件夹' : '文档' }}</span></td>
                  <td>{{ item.uploader || '-' }}</td>
                  <td>{{ formatDate(item.createTime) }}</td>
                  <td>{{ getVisibleRangeName(item.visibleRange) }}</td>
                  <td><span class="text-success">✓</span></td>
                  <td><span class="text-success">✓</span></td>
                  <td class="action-cell">
                    <a class="text-primary" @click="handleView(item)">详情</a>
                    <a class="text-warning" @click="handleEdit(item)">编辑</a>
                    <a class="text-danger" @click="handleDelete(item)">删除</a>
                  </td>
                </tr>
                <tr v-if="item.type === 'folder' && expandedIds.includes(item.id)" :key="'child-' + item.id" class="child-row">
                  <td colspan="9">
                    <transition name="fade">
                      <div class="child-table-wrap" v-if="expandedIds.includes(item.id)">
                      <table class="layui-table child-table">
                        <thead>
                          <tr>
                            <th>文档名称</th>
                            <th>文件类型</th>
                            <th>上传人</th>
                            <th>上传时间</th>
                            <th>可见范围</th>
                            <th>可编辑</th>
                            <th>可下载</th>
                            <th>操作</th>
                          </tr>
                        </thead>
                        <tbody>
                          <tr v-for="child in item.children" :key="'doc-' + child.id">
                            <td>
                              <span class="file-icon">📄</span>
                              {{ child.name }}
                            </td>
                            <td><span :class="'layui-badge layui-badge-' + getFileTypeClass(child.fileType)">{{ getFileTypeName(child.fileType) }}</span></td>
                            <td>{{ child.uploader || '-' }}</td>
                            <td>{{ formatDate(child.createTime) }}</td>
                            <td>{{ getVisibleRangeName(child.visibleRange) }}</td>
                            <td><span class="text-success">✓</span></td>
                            <td><span class="text-success">✓</span></td>
                            <td class="action-cell">
                              <a class="text-primary" @click="handleView(child)">详情</a>
                              <a class="text-warning" @click="handleEdit(child)">编辑</a>
                              <a class="text-danger" @click="handleDelete(child)">删除</a>
                            </td>
                          </tr>
                          <tr v-if="!item.children || item.children.length === 0">
                            <td colspan="8" class="empty-child">该文件夹暂无文档</td>
                          </tr>
                        </tbody>
                      </table>
                    </div>
                    </transition>
                  </td>
                </tr>
              </template>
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
          <template v-if="modalType === 'view'">
            <div class="detail-row">
              <span class="detail-label">名称：</span>
              <span class="detail-value">{{ currentItem.name }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">类型：</span>
              <span class="detail-value">
                <span v-if="currentItem.type === 'folder'" class="layui-badge layui-badge-primary">文件夹</span>
                <span v-else :class="'layui-badge layui-badge-' + getFileTypeClass(currentItem.fileType)">{{ getFileTypeName(currentItem.fileType) }}</span>
              </span>
            </div>
            <div class="detail-row">
              <span class="detail-label">上传人：</span>
              <span class="detail-value">{{ currentItem.uploader || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">上传时间：</span>
              <span class="detail-value">{{ formatDate(currentItem.createTime) }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">可见范围：</span>
              <span class="detail-value">{{ getVisibleRangeName(currentItem.visibleRange) }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">可编辑：</span>
              <span class="detail-value text-success">✓</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">可下载：</span>
              <span class="detail-value text-success">✓</span>
            </div>
          </template>

          <template v-if="modalType === 'edit'">
            <div class="form-group">
              <label>名称 <span class="required">*</span></label>
              <input v-model="editForm.name" class="layui-input" placeholder="文档/文件夹名称" />
            </div>
            <div class="form-group" v-if="editForm.type !== 'folder'">
              <label>文件类型</label>
              <select v-model="editForm.fileType" class="layui-input">
                <option v-for="ft in fileTypeOptions" :key="ft.value" :value="ft.value">{{ ft.label }}</option>
              </select>
            </div>
            <div class="form-group">
              <label>可见范围</label>
              <select v-model="editForm.visibleRange" class="layui-input">
                <option value="all">全体成员</option>
                <option v-for="role in roleList" :key="role.id" :value="role.code">{{ role.name }}</option>
              </select>
            </div>
            <div class="form-group" v-if="editForm.type !== 'folder'">
              <label>上传人</label>
              <select v-model="editForm.uploaderId" class="layui-input">
                <option v-for="user in userList" :key="user.id" :value="user.id">{{ user.name }} ({{ user.username }})</option>
              </select>
            </div>
            <div class="form-group" v-if="editForm.type !== 'folder'">
              <label>上传时间</label>
              <input type="date" v-model="editForm.uploadTime" class="layui-input" />
            </div>
          </template>
        </div>
        <div class="modal-footer">
          <button class="layui-btn layui-btn-primary" @click="showModal = false">取消</button>
          <button v-if="modalType === 'edit'" class="layui-btn" @click="handleSaveEdit">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getDocumentPage, getDocumentList, getDocumentCategoryList, getRoleList, getUserList, updateDocument, updateDocumentCategory, deleteDocument, deleteDocumentCategory } from '@/api'
import eventBus from '@/utils/eventBus'

export default {
  name: 'DocumentPermission',
  data() {
    return {
      loading: false,
      searchForm: {
        name: '',
        type: '',
        startDate: '',
        endDate: ''
      },
      tableData: [],
      rootDocuments: [],
      categories: [],
      expandedIds: [],
      roleList: [],
      userList: [],
      pagination: {
        page: 1,
        pageSize: 10,
        total: 0
      },
      showModal: false,
      modalType: 'view',
      currentItem: {},
      editForm: {
        name: '',
        fileType: '',
        visibleRange: '',
        uploaderId: null,
        uploadTime: '',
        type: 'document'
      },
      fileTypeOptions: [
        { value: 'pdf', label: 'PDF' },
        { value: 'doc', label: '文档（Word）' },
        { value: 'docx', label: '文档（Word）' },
        { value: 'xls', label: '表格（Excel）' },
        { value: 'xlsx', label: '表格（Excel）' },
        { value: 'ppt', label: '演示文稿（PPT）' },
        { value: 'pptx', label: '演示文稿（PPT）' },
        { value: 'jpg', label: '图片（JPG）' },
        { value: 'jpeg', label: '图片（JPEG）' },
        { value: 'png', label: '图片（PNG）' },
        { value: 'gif', label: '图片（GIF）' },
        { value: 'txt', label: '文本' },
        { value: 'zip', label: '压缩包（ZIP）' },
        { value: 'rar', label: '压缩包（RAR）' },
        { value: 'mp4', label: '视频' },
        { value: 'mp3', label: '音频' }
      ]
    }
  },
  computed: {
    modalTitle() {
      if (this.modalType === 'view') return '详情'
      if (this.modalType === 'edit') return '编辑'
      return ''
    },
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
    this.loadData()
    this.loadRoles()
    this.loadUsers()
    this.onDocChanged = () => { this.loadData() }
    eventBus.$on('document-changed', this.onDocChanged)
    window.addEventListener('storage', this.onStorageChange)
  },
  beforeDestroy() {
    eventBus.$off('document-changed', this.onDocChanged)
    window.removeEventListener('storage', this.onStorageChange)
  },
  methods: {
    async loadRoles() {
      try {
        const res = await getRoleList()
        if (res.code === 0) {
          this.roleList = res.data || []
        }
      } catch (error) {
        console.error('加载角色列表失败:', error)
      }
    },
    async loadUsers() {
      try {
        const res = await getUserList({ page: 1, size: 1000 })
        if (res.code === 0) {
          this.userList = res.data?.records || []
        }
      } catch (error) {
        console.error('加载用户列表失败:', error)
      }
    },
    async loadData() {
      this.loading = true
      try {
        const [categoryRes, docRes] = await Promise.all([
          getDocumentCategoryList(),
          getDocumentPage({
            page: this.pagination.page,
            size: this.pagination.pageSize,
            title: this.searchForm.name || undefined,
            startDate: this.searchForm.startDate || undefined,
            endDate: this.searchForm.endDate || undefined
          })
        ])

        if (categoryRes.code === 0) {
          this.categories = categoryRes.data || []
        }

        if (docRes.code === 0) {
          const docs = docRes.data?.records || []
          this.pagination.total = docRes.data?.total || 0

          const rootDocs = docs.filter(doc => !doc.categoryId).map(doc => ({
            id: doc.id,
            type: 'document',
            name: doc.name,
            fileType: doc.fileType,
            visibleRange: doc.visibleRange,
            uploader: doc.uploader || '-',
            uploaderId: doc.uploadBy,
            createTime: doc.createTime
          }))
          this.rootDocuments = rootDocs

          this.buildTableData(docs)
        }
      } catch (error) {
        console.error('加载数据失败:', error)
      }
      this.loading = false
    },
    buildTableData(docs) {
      const folderMap = {}

      this.categories.forEach(cat => {
        folderMap[cat.id] = {
          id: cat.id,
          type: 'folder',
          name: cat.name,
          uploader: '-',
          createTime: cat.createTime,
          visibleRange: cat.visibleRange || 'all',
          children: []
        }
      })

      docs.forEach(doc => {
        if (doc.categoryId && folderMap[doc.categoryId]) {
          folderMap[doc.categoryId].children.push({
            id: doc.id,
            type: 'document',
            name: doc.name,
            fileType: doc.fileType,
            visibleRange: doc.visibleRange,
            uploader: doc.uploader || '-',
            uploaderId: doc.uploadBy,
            createTime: doc.createTime
          })
        }
      })

      this.tableData = Object.values(folderMap)
    },
    async loadChildrenForFolder(folderId) {
      try {
        const res = await getDocumentList({ categoryId: folderId })
        if (res.code === 0) {
          const folder = this.tableData.find(item => item.id === folderId)
          if (folder) {
            folder.children = (res.data || []).map(doc => ({
              id: doc.id,
              type: 'document',
              name: doc.name,
              fileType: doc.fileType,
              visibleRange: doc.visibleRange,
              uploader: doc.uploader || '-',
              uploaderId: doc.uploadBy,
              createTime: doc.createTime
            }))
          }
        }
      } catch (error) {
        console.error('加载子文档失败:', error)
      }
    },
    toggleExpand(id) {
      const index = this.expandedIds.indexOf(id)
      if (index > -1) {
        this.expandedIds.splice(index, 1)
      } else {
        this.expandedIds.push(id)
        const folder = this.tableData.find(item => item.id === id)
        if (folder && (!folder.children || folder.children.length === 0)) {
          this.loadChildrenForFolder(id)
        }
      }
    },
    handleSearch() {
      this.pagination.page = 1
      this.expandedIds = []
      this.loadData()
    },
    resetSearch() {
      this.searchForm = { name: '', type: '', startDate: '', endDate: '' }
      this.pagination.page = 1
      this.expandedIds = []
      this.loadData()
    },
    goToPage(page) {
      if (page >= 1 && page <= this.totalPages) {
        this.pagination.page = page
        this.expandedIds = []
        this.loadData()
      }
    },
    handlePageSizeChange() {
      this.pagination.page = 1
      this.expandedIds = []
      this.loadData()
    },
    refreshData() {
      this.loadData()
    },
    notifyDocumentChange() {
      eventBus.$emit('document-changed')
      localStorage.setItem('doc-refresh-trigger', Date.now().toString())
    },
    onStorageChange(e) {
      if (e.key === 'doc-refresh-trigger') {
        this.loadData()
      }
    },
    handleView(item) {
      this.currentItem = item
      this.modalType = 'view'
      this.showModal = true
    },
    handleEdit(item) {
      this.currentItem = item
      this.modalType = 'edit'
      this.editForm = {
        id: item.id,
        type: item.type || 'document',
        name: item.name || '',
        fileType: item.fileType || '',
        visibleRange: item.visibleRange || 'all',
        uploaderId: item.uploaderId || null,
        uploadTime: item.createTime ? this.formatDate(item.createTime) : ''
      }
      this.showModal = true
    },
    async handleSaveEdit() {
      try {
        if (this.editForm.type === 'folder') {
          await updateDocumentCategory({
            id: this.editForm.id,
            name: this.editForm.name,
            visibleRange: this.editForm.visibleRange
          })
          this.$message.success('文件夹修改成功')
        } else {
          await updateDocument({
            id: this.editForm.id,
            name: this.editForm.name,
            fileType: this.editForm.fileType,
            visibleRange: this.editForm.visibleRange,
            uploadBy: this.editForm.uploaderId
          })
          this.$message.success('文档修改成功')
        }
        this.showModal = false
        this.loadData()
        this.notifyDocumentChange()
      } catch (error) {
        this.$message.error('修改失败')
      }
    },
    async handleDelete(item) {
      const isFolder = item.type === 'folder'
      const message = isFolder
        ? `【重要警告】确定要删除文件夹"${item.name}"吗？\n\n删除文件夹将同时删除该文件夹内的所有文件，此操作不可撤销！`
        : `确定要删除"${item.name}"吗？`

      try {
        await this.$confirm(message, isFolder ? '重大警告' : '提示', {
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          type: isFolder ? 'error' : 'warning'
        })

        if (isFolder) {
          await deleteDocumentCategory(item.id)
        } else {
          await deleteDocument(item.id)
        }
        this.$message.success('删除成功')
        this.loadData()
        this.notifyDocumentChange()
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败')
        }
      }
    },
    getVisibleRangeName(code) {
      if (!code || code === 'all') return '全体成员'
      if (code === 'admin') return '管理员'
      const role = this.roleList.find(r => r.code === code)
      return role ? role.name : code
    },
    getFileTypeName(fileType) {
      const typeMap = {
        jpg: '图片', jpeg: '图片', png: '图片', gif: '图片', bmp: '图片', svg: '图片', webp: '图片',
        pdf: 'PDF',
        doc: '文档', docx: '文档',
        xls: '表格', xlsx: '表格',
        ppt: '演示文稿', pptx: '演示文稿',
        txt: '文本',
        zip: '压缩包', rar: '压缩包', '7z': '压缩包',
        mp4: '视频', avi: '视频', mov: '视频', mkv: '视频',
        mp3: '音频', wav: '音频', flac: '音频'
      }
      return typeMap[fileType?.toLowerCase()] || '文件'
    },
    getFileTypeClass(fileType) {
      const classMap = {
        jpg: 'green', jpeg: 'green', png: 'green', gif: 'green', bmp: 'green', svg: 'green', webp: 'green',
        pdf: 'red',
        doc: 'blue', docx: 'blue',
        xls: 'orange', xlsx: 'orange',
        ppt: 'pink', pptx: 'pink',
        txt: 'gray',
        zip: 'purple', rar: 'purple', '7z': 'purple',
        mp4: 'cyan', avi: 'cyan', mov: 'cyan', mkv: 'cyan',
        mp3: 'orange', wav: 'orange', flac: 'orange'
      }
      return classMap[fileType?.toLowerCase()] || 'default'
    },
    formatDate(date) {
      if (!date) return '-'
      if (typeof date === 'string') date = new Date(date)
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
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

.search-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.search-bar .layui-input {
  width: 140px;
}

.search-bar input[type="date"] {
  width: 130px;
}

.file-icon {
  margin-right: 6px;
}

.expand-icon {
  cursor: pointer;
  color: var(--primary);
  font-size: 12px;
}

.main-row:hover {
  background: #fafafa;
}

.main-row.expanded {
  background: #f0f9f8;
}

.child-row {
  background: #f9f9f9;
}

.child-row:hover {
  background: #f5f5f5;
}

.child-table-wrap {
  padding: 12px 20px 12px 50px;
}

.fade-enter-active {
  transition: opacity 0.3s ease;
}

.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.child-table {
  margin-bottom: 0;
  background: #fff;
}

.child-table th {
  background: #f5f5f5;
}

.empty-child {
  text-align: center;
  color: var(--text-muted);
  padding: 16px !important;
}

.action-cell {
  white-space: nowrap;
}

.action-cell a {
  margin: 0 4px;
  font-size: 14px;
}

.text-success {
  color: var(--success);
}

.text-primary {
  color: var(--primary);
}

.text-warning {
  color: #f5a623;
}

.text-danger {
  color: #ff5722 !important;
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

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  margin-bottom: 6px;
  font-size: 14px;
  color: var(--text-color);
}

.form-group .required {
  color: #ff5722;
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