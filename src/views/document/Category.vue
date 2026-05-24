<template>
  <div class="document-manage">
    <div class="page-header">
      <h1 class="page-title">文档分类与管理</h1>
      <div class="page-actions">
        <button class="layui-btn" @click="showNewFolderDialog">+ 新建文件夹</button>
        <button class="layui-btn layui-btn-primary" @click="showUploadDialog">上传文档</button>
      </div>
    </div>

    <div class="document-container">
      <div class="folder-sidebar">
        <div class="folder-sidebar-header">
          <span>文件夹</span>
          <span class="folder-count">{{ categories.length }}</span>
        </div>
        <div
          class="folder-item"
          :class="{ active: selectedCategoryId === null }"
          @click="selectCategory(null)"
        >
          <span class="folder-icon">📂</span>
          <span class="folder-name">全部文件</span>
          <span class="folder-doc-count">{{ allDocCount }}</span>
        </div>
        <div
          v-for="cat in categories"
          :key="cat.id"
          class="folder-item"
          :class="{ active: selectedCategoryId === cat.id }"
          @click="selectCategory(cat.id)"
          @contextmenu.prevent="showContextMenu($event, cat)"
        >
          <span class="folder-icon">📁</span>
          <span class="folder-name">{{ cat.name }}</span>
          <span class="folder-doc-count">{{ getDocCount(cat.id) }}</span>
        </div>
      </div>

      <div class="document-main">
        <div class="keyword-banner" v-if="keyword">
          <span>🔍 正在查看项目：<strong>{{ keyword }}</strong> 的相关文档</span>
          <a class="keyword-clear" @click="clearKeyword">清除筛选</a>
        </div>
        <div class="search-bar">
          <input
            v-model="searchText"
            type="text"
            placeholder="搜索文档名称..."
            class="layui-input"
            style="width: 300px;"
            @input="handleSearch"
          />
        </div>

        <div v-if="documents.length === 0" class="empty-state">
          <div class="empty-icon">📄</div>
          <div class="empty-text">暂无文档</div>
        </div>

        <div v-else class="document-list">
          <div v-for="doc in documents" :key="doc.id" class="document-item" :class="{ 'doc-highlight': isDocHighlighted(doc) }">
            <div class="doc-icon">{{ getFileIcon(doc.fileType) }}</div>
            <div class="doc-info">
              <div class="doc-name">
                <span class="doc-name-text">{{ getFileNameWithoutExt(doc.name) }}</span>
                <span class="doc-ext">.{{ doc.fileType || getExtFromName(doc.name) }}</span>
              </div>
              <div class="doc-meta">
                <span>{{ formatFileSize(doc.fileSize) }}</span>
                <span>{{ formatDate(doc.createTime) }}</span>
                <span class="doc-folder-path">{{ getFolderName(doc.categoryId) }}</span>
              </div>
            </div>
            <div class="doc-actions">
              <a class="action-link" @click="handleDownload(doc)">下载</a>
              <template v-if="canDelete(doc)">
                <span class="text-muted"> | </span>
                <a class="action-link text-danger" @click="handleDelete(doc)">删除</a>
              </template>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="notice-modal-mask" v-if="showFolderDialog" @click="closeFolderDialog">
      <div class="notice-modal" @click.stop style="width: 400px;">
        <div class="notice-modal-header">
          <span>{{ editingFolder ? '编辑文件夹' : '新建文件夹' }}</span>
          <button class="notice-modal-close" @click="closeFolderDialog">✕</button>
        </div>
        <div class="notice-modal-body">
          <div class="form-group">
            <label>文件夹名称 <span class="required">*</span></label>
            <input v-model="folderForm.name" class="layui-input" placeholder="请输入文件夹名称" />
          </div>
        </div>
        <div style="padding: 12px 16px; border-top: 1px solid var(--border-color); display: flex; justify-content: flex-end; gap: 8px;">
          <button class="layui-btn layui-btn-primary layui-btn-sm" @click="closeFolderDialog">取消</button>
          <button class="layui-btn layui-btn-sm" @click="handleSaveFolder" :disabled="!folderForm.name">保存</button>
        </div>
      </div>
    </div>

    <div class="notice-modal-mask" v-if="showUploadD" @click="closeUploadDialog">
      <div class="notice-modal" @click.stop style="width: 480px;">
        <div class="notice-modal-header">
          <span>上传文档</span>
          <button class="notice-modal-close" @click="closeUploadDialog">✕</button>
        </div>
        <div class="notice-modal-body">
          <div class="form-group">
            <label>选择文件 <span class="required">*</span></label>
            <div class="file-upload-area" @click="triggerFileInput">
              <input
                type="file"
                ref="fileInput"
                style="display: none;"
                @change="handleFileSelect"
              />
              <div v-if="!uploadForm.file" class="upload-placeholder">
                <div class="upload-icon">⬆️</div>
                <div class="upload-text">点击选择文件或将文件拖拽到此处</div>
                <div class="upload-hint">支持所有文件格式</div>
              </div>
              <div v-else class="selected-file">
                <span class="file-icon">{{ getFileIcon(uploadForm.file.name.split('.').pop()) }}</span>
                <span class="file-name">{{ uploadForm.file.name }}</span>
                <span class="file-size">{{ formatFileSize(uploadForm.file.size) }}</span>
                <button class="remove-file" @click.stop="uploadForm.file = null">✕</button>
              </div>
            </div>
          </div>
          <div class="form-group">
            <label>保存到文件夹</label>
            <select v-model="uploadForm.categoryId" class="layui-input">
              <option :value="null">无（根目录）</option>
              <option v-for="cat in categories" :key="cat.id" :value="cat.id">{{ cat.name }}</option>
            </select>
          </div>
          <div class="form-group" v-if="uploadForm.categoryId">
            <label>
              <input type="checkbox" v-model="uploadForm.createNewFolder" @change="handleCreateNewToggle" />
              新建文件夹
            </label>
          </div>
          <div class="form-group" v-if="uploadForm.createNewFolder">
            <label>新文件夹名称</label>
            <input v-model="uploadForm.newFolderName" class="layui-input" placeholder="请输入新文件夹名称" />
          </div>
        </div>
        <div style="padding: 12px 16px; border-top: 1px solid var(--border-color); display: flex; justify-content: flex-end; gap: 8px;">
          <button class="layui-btn layui-btn-primary layui-btn-sm" @click="closeUploadDialog">取消</button>
          <button class="layui-btn layui-btn-sm" @click="handleUpload" :disabled="!uploadForm.file || uploading">
            {{ uploading ? '上传中...' : '上传' }}
          </button>
        </div>
      </div>
    </div>

    <div class="notice-modal-mask" v-if="showNameConflictDialog" @click="showNameConflictDialog = false">
      <div class="notice-modal" @click.stop style="width: 400px;">
        <div class="notice-modal-header">
          <span>文件名重复</span>
          <button class="notice-modal-close" @click="showNameConflictDialog = false">✕</button>
        </div>
        <div class="notice-modal-body">
          <p>文件名 <strong>{{ uploadForm.file?.name }}</strong> 已存在。</p>
          <p style="margin-top: 12px;">请选择操作：</p>
        </div>
        <div style="padding: 12px 16px; border-top: 1px solid var(--border-color); display: flex; justify-content: flex-end; gap: 8px;">
          <button class="layui-btn layui-btn-primary layui-btn-sm" @click="showNameConflictDialog = false; closeUploadDialog();">取消</button>
          <button class="layui-btn layui-btn-sm layui-btn-danger" @click="confirmOverwrite">覆盖</button>
          <button class="layui-btn layui-btn-sm" @click="confirmRename">继续上传（重命名）</button>
        </div>
      </div>
    </div>

    <div class="context-menu" v-if="contextMenu.visible" :style="{ top: contextMenu.y + 'px', left: contextMenu.x + 'px' }">
      <div class="context-menu-item" @click="handleEditFolder">编辑</div>
      <div class="context-menu-item text-danger" @click="handleDeleteFolder">删除</div>
    </div>
  </div>
</template>

<script>
import {
  getDocumentList,
  getDocumentCategoryList,
  addDocumentCategory,
  updateDocumentCategory,
  deleteDocumentCategory,
  uploadDocument,
  checkDocumentName,
  deleteDocument
} from '@/api'
import eventBus from '@/utils/eventBus'
import { mapState } from 'vuex'

export default {
  name: 'DocumentCategory',
  data() {
    return {
      categories: [],
      documents: [],
      allDocuments: [],
      selectedCategoryId: null,
      searchText: '',
      keyword: '',
      allDocCount: 0,
      docCountMap: {},
      showFolderDialog: false,
      editingFolder: null,
      folderForm: {
        name: ''
      },
      showUploadD: false,
      uploading: false,
      uploadForm: {
        file: null,
        categoryId: null,
        createNewFolder: false,
        newFolderName: ''
      },
      showNameConflictDialog: false,
      contextMenu: {
        visible: false,
        x: 0,
        y: 0,
        folder: null
      }
    }
  },
  computed: {
    ...mapState('user', ['userInfo']),
    userRole() {
      return this.userInfo?.roles?.[0] || 'staff'
    }
  },
  mounted() {
    this.keyword = this.$route.query.keyword || ''
    if (this.keyword) this.searchText = this.keyword
    this.loadCategories()
    this.loadDocuments()
    document.addEventListener('click', this.hideContextMenu)
    this.onDocChanged = () => {
      this.loadDocuments()
      this.loadCategories()
    }
    eventBus.$on('document-changed', this.onDocChanged)
    window.addEventListener('storage', this.onStorageChange)
  },
  beforeDestroy() {
    document.removeEventListener('click', this.hideContextMenu)
    eventBus.$off('document-changed', this.onDocChanged)
    window.removeEventListener('storage', this.onStorageChange)
  },
  watch: {
    '$route.query.keyword'(val) {
      this.keyword = val || ''
      if (this.keyword) {
        this.searchText = this.keyword
        this.filterDocuments()
      }
    }
  },
  methods: {
    canDelete(doc) {
      if (this.userRole === 'admin') return true
      return Number(doc.uploadBy) === Number(this.userInfo?.id)
    },
    async loadCategories() {
      try {
        const res = await getDocumentCategoryList()
        if (res.code === 0) {
          this.categories = res.data || []
        }
      } catch (error) {
        console.error('加载文件夹失败:', error)
      }
    },
    async loadDocuments() {
      try {
        const params = {}
        if (this.searchText) {
          params.title = this.searchText
        }
        const res = await getDocumentList(params)
        if (res.code === 0) {
          this.allDocuments = res.data || []
          this.calculateDocCounts()
          this.filterDocuments()
        }
      } catch (error) {
        console.error('加载文档失败:', error)
      }
    },
    calculateDocCounts() {
      this.allDocCount = this.allDocuments.length
      this.docCountMap = {}
      this.allDocuments.forEach(doc => {
        if (doc.categoryId) {
          this.docCountMap[doc.categoryId] = (this.docCountMap[doc.categoryId] || 0) + 1
        }
      })
    },
    filterDocuments() {
      let docs = this.allDocuments
      if (this.selectedCategoryId !== null) {
        docs = docs.filter(doc => doc.categoryId === this.selectedCategoryId)
      }
      if (this.searchText) {
        docs = docs.filter(doc => doc.name.toLowerCase().includes(this.searchText.toLowerCase()))
      }
      this.documents = docs
    },
    getDocCount(categoryId) {
      return this.docCountMap[categoryId] || 0
    },
    getFileNameWithoutExt(name) {
      if (!name) return ''
      const lastDot = name.lastIndexOf('.')
      if (lastDot === -1) return name
      return name.substring(0, lastDot)
    },
    getExtFromName(name) {
      if (!name) return ''
      const lastDot = name.lastIndexOf('.')
      if (lastDot === -1) return ''
      return name.substring(lastDot + 1)
    },
    selectCategory(categoryId) {
      this.selectedCategoryId = categoryId
      this.filterDocuments()
    },
    handleSearch() {
      this.filterDocuments()
    },
    notifyDocumentChange() {
      eventBus.$emit('document-changed')
      localStorage.setItem('doc-refresh-trigger', Date.now().toString())
    },
    onStorageChange(e) {
      if (e.key === 'doc-refresh-trigger') {
        this.loadDocuments()
        this.loadCategories()
      }
    },
    showNewFolderDialog() {
      this.editingFolder = null
      this.folderForm.name = ''
      this.showFolderDialog = true
    },
    closeFolderDialog() {
      this.showFolderDialog = false
      this.editingFolder = null
      this.folderForm.name = ''
    },
    async handleSaveFolder() {
      if (!this.folderForm.name) return
      try {
        if (this.editingFolder) {
          await updateDocumentCategory({ id: this.editingFolder.id, name: this.folderForm.name })
          this.$message.success('更新成功')
        } else {
          await addDocumentCategory({ name: this.folderForm.name, sort: 0, status: 1 })
          this.$message.success('创建成功')
        }
        this.closeFolderDialog()
        this.loadCategories()
        this.notifyDocumentChange()
      } catch (error) {
        this.$message.error('操作失败')
      }
    },
    showUploadDialog() {
      this.uploadForm = {
        file: null,
        categoryId: this.selectedCategoryId,
        createNewFolder: false,
        newFolderName: ''
      }
      this.showUploadD = true
    },
    closeUploadDialog() {
      this.showUploadD = false
      this.uploadForm.file = null
    },
    triggerFileInput() {
      this.$refs.fileInput.click()
    },
    handleFileSelect(event) {
      const file = event.target.files[0]
      if (file) {
        this.uploadForm.file = file
      }
    },
    handleCreateNewToggle() {
      if (this.uploadForm.createNewFolder) {
        this.uploadForm.categoryId = null
      }
    },
    async handleUpload() {
      if (!this.uploadForm.file) return
      this.uploading = true
      try {
        let categoryId = this.uploadForm.categoryId

        if (this.uploadForm.createNewFolder && this.uploadForm.newFolderName) {
          const catRes = await addDocumentCategory({
            name: this.uploadForm.newFolderName,
            sort: 0,
            status: 1
          })
          if (catRes.code === 0) {
            categoryId = catRes.data?.id || catRes.data
            await this.loadCategories()
          }
        }

        if (categoryId === null && this.uploadForm.createNewFolder && this.uploadForm.newFolderName) {
          categoryId = this.categories.find(c => c.name === this.uploadForm.newFolderName)?.id
        }

        const checkRes = await checkDocumentName({
          name: this.uploadForm.file.name,
          categoryId: categoryId
        })
        if (checkRes.code === 0 && checkRes.data) {
          this.showNameConflictDialog = true
          this.uploading = false
          return
        }

        await this.doUpload(categoryId)
      } catch (error) {
        this.$message.error('上传失败')
        this.uploading = false
      }
    },
    async doUpload(categoryId) {
      const formData = new FormData()
      formData.append('file', this.uploadForm.file)
      if (categoryId !== undefined && categoryId !== '' && categoryId !== null) {
        formData.append('categoryId', categoryId)
      }

      try {
        await uploadDocument(formData)
        this.$message.success('上传成功')
        this.closeUploadDialog()
        this.loadDocuments()
        this.loadCategories()
        this.notifyDocumentChange()
      } catch (error) {
        this.$message.error('上传失败')
      }
      this.uploading = false
    },
    async confirmOverwrite() {
      this.showNameConflictDialog = false
      let categoryId = this.uploadForm.categoryId
      if (this.uploadForm.createNewFolder && this.uploadForm.newFolderName) {
        categoryId = this.categories.find(c => c.name === this.uploadForm.newFolderName)?.id
      }
      await this.doUpload(categoryId)
    },
    async confirmRename() {
      this.showNameConflictDialog = false
      const originalName = this.uploadForm.file.name
      const ext = originalName.split('.').pop()
      const baseName = originalName.substring(0, originalName.lastIndexOf('.'))
      const timestamp = Date.now()
      const renamedFile = new File([this.uploadForm.file], `${baseName}_${timestamp}.${ext}`, {
        type: this.uploadForm.file.type
      })
      this.uploadForm.file = renamedFile
      let categoryId = this.uploadForm.categoryId
      if (this.uploadForm.createNewFolder && this.uploadForm.newFolderName) {
        categoryId = this.categories.find(c => c.name === this.uploadForm.newFolderName)?.id
      }
      await this.doUpload(categoryId)
    },
    async handleDelete(doc) {
      try {
        await this.$confirm('确定要删除这个文档吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteDocument(doc.id)
        this.$message.success('删除成功')
        this.loadDocuments()
        this.loadCategories()
        this.notifyDocumentChange()
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败，权限不足')
        }
      }
    },
    showContextMenu(event, folder) {
      this.contextMenu = {
        visible: true,
        x: event.clientX,
        y: event.clientY,
        folder: folder
      }
    },
    hideContextMenu() {
      this.contextMenu.visible = false
    },
    handleEditFolder() {
      this.editingFolder = this.contextMenu.folder
      this.folderForm.name = this.contextMenu.folder.name
      this.showFolderDialog = true
      this.hideContextMenu()
    },
    async handleDeleteFolder() {
      const folder = this.contextMenu.folder
      this.hideContextMenu()
      try {
        await this.$confirm(`确定要删除文件夹"${folder.name}"吗？文件夹内的文档不会被删除。`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteDocumentCategory(folder.id)
        this.$message.success('删除成功')
        if (this.selectedCategoryId === folder.id) {
          this.selectedCategoryId = null
        }
        this.loadCategories()
        this.loadDocuments()
        this.notifyDocumentChange()
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败')
        }
      }
    },
    getFileIcon(fileType) {
      const iconMap = {
        pdf: '📕',
        doc: '📘',
        docx: '📘',
        xls: '📗',
        xlsx: '📗',
        ppt: '📙',
        pptx: '📙',
        txt: '📄',
        jpg: '🖼️',
        jpeg: '🖼️',
        png: '🖼️',
        gif: '🖼️',
        zip: '📦',
        rar: '📦',
        '7z': '📦'
      }
      return iconMap[fileType?.toLowerCase()] || '📄'
    },
    formatFileSize(size) {
      if (!size) return '0 B'
      const units = ['B', 'KB', 'MB', 'GB']
      let index = 0
      let s = size
      while (s >= 1024 && index < units.length - 1) {
        s /= 1024
        index++
      }
      return s.toFixed(1) + ' ' + units[index]
    },
    formatDate(date) {
      if (!date) return '-'
      if (typeof date === 'string') date = new Date(date)
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
    },
    handleDownload(doc) {
      const url = this.getDownloadUrl(doc)
      const a = document.createElement('a')
      a.href = url
      a.download = doc.name
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
    },
    getDownloadUrl(doc) {
      return doc.fileUrl
    },
    isDocHighlighted(doc) {
      if (!this.keyword || !doc.name) return false
      return doc.name.toLowerCase().includes(this.keyword.toLowerCase())
    },
    getFolderName(categoryId) {
      if (!categoryId) return '根目录'
      const cat = this.categories.find(c => c.id === categoryId)
      return cat ? cat.name : '根目录'
    },
    clearKeyword() {
      this.keyword = ''
      this.searchText = ''
      this.filterDocuments()
    }
  }
}
</script>

<style scoped>
.document-manage {
  height: 100%;
  display: flex;
  flex-direction: column;
}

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

.page-actions {
  display: flex;
  gap: 10px;
}

.document-container {
  display: flex;
  gap: 16px;
  flex: 1;
  min-height: 0;
}

.folder-sidebar {
  width: 240px;
  background: #fff;
  border-radius: 8px;
  padding: 12px;
  flex-shrink: 0;
}

.folder-sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  font-size: 14px;
  font-weight: 600;
  color: var(--text-color);
  border-bottom: 1px solid var(--border-color);
  margin-bottom: 8px;
}

.folder-count {
  background: var(--primary-light);
  color: var(--primary);
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
}

.folder-item {
  display: flex;
  align-items: center;
  padding: 10px 12px;
  border-radius: 6px;
  cursor: pointer;
  transition: background 0.2s;
  gap: 8px;
}

.folder-item:hover {
  background: var(--primary-light);
}

.folder-item.active {
  background: var(--primary);
  color: #fff;
}

.folder-item.active .folder-doc-count {
  background: rgba(255,255,255,0.2);
  color: #fff;
}

.folder-icon {
  font-size: 18px;
}

.folder-name {
  flex: 1;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.folder-doc-count {
  font-size: 12px;
  color: var(--text-muted);
  background: #f0f0f0;
  padding: 2px 6px;
  border-radius: 8px;
}

.document-main {
  flex: 1;
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.search-bar {
  margin-bottom: 16px;
}

.keyword-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #e8f4ff;
  border: 1px solid #b3d9ff;
  border-radius: 6px;
  padding: 10px 16px;
  margin-bottom: 16px;
  font-size: 13px;
  color: var(--text-color);
}
.keyword-banner strong {
  color: var(--primary);
}
.keyword-clear {
  color: var(--primary);
  cursor: pointer;
  font-size: 12px;
}
.keyword-clear:hover {
  text-decoration: underline;
}

.empty-state {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: var(--text-muted);
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.empty-text {
  font-size: 16px;
}

.document-list {
  flex: 1;
  overflow-y: auto;
}

.document-item {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid var(--border-color);
  transition: background 0.2s;
}

.document-item:hover {
  background: #fafafa;
}

.document-item.doc-highlight {
  background: #fffbe6;
  border-left: 3px solid #ffc107;
}

.doc-icon {
  font-size: 32px;
  margin-right: 12px;
}

.doc-info {
  flex: 1;
  min-width: 0;
}

.doc-name {
  font-size: 14px;
  color: var(--text-color);
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.doc-name-text {
  color: var(--text-color);
}

.doc-ext {
  color: #999;
}

.doc-meta {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: var(--text-muted);
}

.doc-folder-path {
  color: #aaa;
  font-size: 11px;
}

.doc-actions {
  margin-left: 16px;
}

.action-link {
  color: var(--primary);
  cursor: pointer;
  font-size: 14px;
}

.action-link:hover {
  text-decoration: underline;
}

.text-danger {
  color: #ff5722 !important;
}

.text-muted {
  color: var(--text-muted);
}

.notice-modal-mask {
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

.notice-modal {
  background: #fff;
  border-radius: 8px;
  width: 560px;
  max-width: 90vw;
  box-shadow: 0 8px 32px rgba(0,0,0,0.16);
}

.notice-modal-header {
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-color);
  font-size: 16px;
  font-weight: 600;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.notice-modal-close {
  background: none;
  border: none;
  font-size: 18px;
  cursor: pointer;
  color: var(--text-muted);
}

.notice-modal-close:hover {
  color: var(--text-color);
}

.notice-modal-body {
  padding: 20px;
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

.file-upload-area {
  border: 2px dashed var(--border-color);
  border-radius: 8px;
  padding: 32px;
  text-align: center;
  cursor: pointer;
  transition: border-color 0.2s;
}

.file-upload-area:hover {
  border-color: var(--primary);
}

.upload-placeholder {
  color: var(--text-muted);
}

.upload-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.upload-text {
  font-size: 14px;
  margin-bottom: 4px;
}

.upload-hint {
  font-size: 12px;
}

.selected-file {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px;
  background: #f5f5f5;
  border-radius: 6px;
}

.selected-file .file-icon {
  font-size: 24px;
}

.selected-file .file-name {
  flex: 1;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.selected-file .file-size {
  font-size: 12px;
  color: var(--text-muted);
}

.remove-file {
  background: none;
  border: none;
  font-size: 16px;
  cursor: pointer;
  color: var(--text-muted);
  padding: 4px;
}

.remove-file:hover {
  color: #ff5722;
}

.context-menu {
  position: fixed;
  background: #fff;
  border-radius: 6px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
  padding: 4px 0;
  z-index: 9999;
  min-width: 120px;
}

.context-menu-item {
  padding: 8px 16px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.15s;
}

.context-menu-item:hover {
  background: #f5f5f5;
}

.context-menu-item.text-danger {
  color: #ff5722;
}
</style>
