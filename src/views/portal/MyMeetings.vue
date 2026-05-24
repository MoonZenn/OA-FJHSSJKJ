<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">我的会议</h1>
      <div class="page-actions">
        <button class="layui-btn layui-btn-sm" @click="refreshData" :disabled="loading">
          <span v-if="loading">加载中...</span>
          <span v-else>🔄 刷新</span>
        </button>
        <button class="layui-btn" @click="handleAdd">+ 新增会议</button>
      </div>
    </div>

    <div v-loading="loading">
      <div class="search-bar">
        <select v-model="statusFilter" class="layui-input" style="width: 140px;" @change="handleFilterChange">
          <option value="">全部状态</option>
          <option value="待召开">待召开</option>
          <option value="进行中">进行中</option>
          <option value="已完成">已完成</option>
        </select>
        <input v-model="searchText" placeholder="搜索会议标题..." class="layui-input" style="width: 200px;" @input="handleSearch" />
        <button class="layui-btn layui-btn-primary" @click="resetFilter">重置</button>
      </div>

      <div v-if="meetings.length === 0" class="empty-state">
        <div class="empty-state-icon">📅</div>
        <div class="empty-state-text">暂无会议</div>
      </div>

      <div class="layui-card" v-else>
        <div class="layui-card-body">
          <div class="layui-table-wrap">
            <table class="layui-table">
              <thead>
                <tr>
                  <th>会议标题</th>
                  <th>项目</th>
                  <th>会议时间</th>
                  <th>状态</th>
                  <th>我的状态</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="item in meetings" :key="item.id">
                  <td>{{ item.title }}</td>
                  <td>{{ item.projectName || '-' }}</td>
                  <td>{{ formatDate(item.meetingTime) }}</td>
                  <td><span class="layui-badge" :class="'layui-bg-' + item.statusClass">{{ item.status }}</span></td>
                  <td>
                    <input type="checkbox" :checked="item.completed" @change="handleToggleComplete(item)" style="width:16px;height:16px;cursor:pointer;accent-color:var(--primary);" />
                    <span :style="{ color: item.completed ? '#5fb878' : '#999', fontSize: '12px', marginLeft: '4px' }">{{ item.completed ? '已完成' : '未完成' }}</span>
                  </td>
                  <td>
                    <button class="layui-btn layui-btn-xs" @click="handleView(item)">查看</button>
                    <span class="button-gap"></span>
                    <button class="layui-btn layui-btn-xs" @click="handleEdit(item)">编辑</button>
                    <span class="button-gap"></span>
                    <button class="layui-btn layui-btn-xs layui-btn-danger" @click="handleDelete(item)">删除</button>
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
    </div>

    <div class="notice-modal-mask" v-if="showDialog" @click="showDialog = false">
      <div class="notice-modal" @click.stop style="width: 560px;">
        <div class="notice-modal-header">
          <span>{{ dialogMode === 'view' ? '会议详情' : (dialogMode === 'edit' ? '编辑会议' : '新增会议') }}</span>
          <button class="notice-modal-close" @click="showDialog = false">✕</button>
        </div>
        <div class="notice-modal-body">
          <div class="form-group">
            <label>会议标题 <span class="required">*</span></label>
            <input v-model="editMeeting.title" class="layui-input" placeholder="请输入会议标题" :disabled="dialogMode === 'view'" />
          </div>
          <div class="form-group">
            <label>关联项目</label>
            <select v-model="editMeeting.projectId" class="layui-input" :disabled="dialogMode === 'view'" @change="onProjectChange">
              <option :value="null">无</option>
              <option v-for="p in projectList" :key="p.id" :value="p.id">{{ p.name }}</option>
            </select>
          </div>
          <div class="form-row">
            <div class="form-group" style="flex: 1;">
              <label>会议时间 <span class="required">*</span></label>
              <input v-model="editMeeting.meetingTime" type="datetime-local" class="layui-input" :disabled="dialogMode === 'view'" />
            </div>
            <div class="form-group" style="flex: 1;">
              <label>会议地点</label>
              <input v-model="editMeeting.location" class="layui-input" placeholder="请输入会议地点" :disabled="dialogMode === 'view'" />
            </div>
          </div>
          <div class="form-group">
            <label>参与人</label>
            <div class="tag-picker" @click="openParticipantPicker">
              <div class="tag-picker-display">
                <span class="tag-chip" v-for="name in selectedParticipantNames" :key="name">
                  {{ name }}
                </span>
                <span class="tag-placeholder" v-if="selectedParticipantNames.length === 0">选择参与人...</span>
              </div>
              <span class="tag-arrow">▼</span>
            </div>
          </div>
          <div class="form-group">
            <label>会议内容</label>
            <textarea v-model="editMeeting.content" class="layui-textarea" placeholder="请输入会议内容摘要" rows="3" :disabled="dialogMode === 'view'"></textarea>
          </div>
          <div class="form-group" v-if="dialogMode !== 'add'">
            <label>会议状态</label>
            <select v-model="editMeeting.status" class="layui-input" :disabled="dialogMode === 'view'">
              <option value="待召开">待召开</option>
              <option value="进行中">进行中</option>
              <option value="已完成">已完成</option>
            </select>
          </div>
          <div class="form-group">
            <label>会议结论/纪要</label>
            <textarea v-model="editMeeting.conclusion" class="layui-textarea" placeholder="请输入会议结论或纪要" rows="3" :disabled="dialogMode === 'view'"></textarea>
          </div>
          <div style="text-align: right; margin-top: 16px;">
            <button class="layui-btn layui-btn-primary" @click="showDialog = false">关闭</button>
            <button class="layui-btn" v-if="dialogMode !== 'view'" @click="handleSave" :disabled="!editMeeting.title || !editMeeting.meetingTime">保存</button>
          </div>
        </div>
      </div>
    </div>

    <div class="notice-modal-mask participant-modal-mask" v-if="showParticipantPicker" @click="closeParticipantPicker">
      <div class="notice-modal participant-modal" @click.stop style="width: 360px;">
        <div class="notice-modal-header">
          <span>选择参与人</span>
          <button class="notice-modal-close" @click="closeParticipantPicker">✕</button>
        </div>
        <div class="notice-modal-body" style="padding: 12px; max-height: 320px; overflow-y: auto;">
          <label class="tag-option" v-for="u in currentParticipantOptions" :key="u.id">
            <input type="checkbox" :checked="tempSelectedParticipants.includes(u.name)" @change="toggleTempParticipant(u.name)" :disabled="dialogMode === 'view'" />
            {{ u.name }}
          </label>
          <div class="tag-dropdown-empty" v-if="currentParticipantOptions.length === 0" style="padding: 20px; text-align: center; color: #999;">暂无可选人员</div>
        </div>
        <div style="padding: 12px 16px; border-top: 1px solid var(--border-color); display: flex; justify-content: flex-end; gap: 8px;">
          <button class="layui-btn layui-btn-primary layui-btn-sm" @click="closeParticipantPicker">关闭</button>
          <button class="layui-btn layui-btn-sm" @click="confirmParticipantSelection" :disabled="dialogMode === 'view'">确定</button>
        </div>
      </div>
  </div>
</template>

<script>
import { getMeetingPage, getMeetingById, addMeeting, updateMeeting, deleteMeeting, getProjectList, getMeetingDeptUsers, toggleMeetingComplete, getProjectMembers } from '@/api'
import eventBus from '@/utils/eventBus'

export default {
  name: 'MyMeetings',
  data() {
    return {
      loading: false,
      meetings: [],
      projectList: [],
      searchText: '',
      statusFilter: '',
      pagination: {
        page: 1,
        pageSize: 10,
        total: 0
      },
      showDialog: false,
      dialogMode: 'view',
      showParticipantPicker: false,
      tempSelectedParticipants: [],
      deptUsers: [],
      projectMemberUsers: [],
      editMeeting: {
        id: null,
        title: '',
        projectId: null,
        content: '',
        meetingTime: '',
        location: '',
        participants: '',
        hostId: null,
        status: '待召开',
        conclusion: ''
      }
    }
  },
  computed: {
    totalPages() {
      return Math.ceil(this.pagination.total / this.pagination.pageSize) || 1
    },
    selectedParticipantNames() {
      if (!this.editMeeting.participants) return []
      return this.editMeeting.participants.split('；').filter(n => n.trim())
    },
    currentParticipantOptions() {
      if (this.editMeeting.projectId && this.projectMemberUsers.length > 0) {
        return this.projectMemberUsers
      }
      return this.deptUsers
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
    this.loadProjects()
    this.loadDeptUsers()
    eventBus.$on('meeting-complete-toggled', this.handleMeetingCompleteToggled)
  },
  beforeDestroy() {
    eventBus.$off('meeting-complete-toggled', this.handleMeetingCompleteToggled)
  },
  methods: {
    async loadDeptUsers() {
      try {
        const res = await getMeetingDeptUsers()
        if (res.code === 0) {
          this.deptUsers = res.data || []
        }
      } catch (error) {
        console.error('加载部门用户失败:', error)
      }
    },
    toggleParticipant(name) {
      const names = this.selectedParticipantNames
      const idx = names.indexOf(name)
      if (idx >= 0) {
        names.splice(idx, 1)
      } else {
        names.push(name)
      }
      this.editMeeting.participants = names.join('；')
    },
    openParticipantPicker() {
      this.tempSelectedParticipants = [...this.selectedParticipantNames]
      this.showParticipantPicker = true
    },
    closeParticipantPicker() {
      this.showParticipantPicker = false
    },
    toggleTempParticipant(name) {
      const idx = this.tempSelectedParticipants.indexOf(name)
      if (idx >= 0) {
        this.tempSelectedParticipants.splice(idx, 1)
      } else {
        this.tempSelectedParticipants.push(name)
      }
    },
    confirmParticipantSelection() {
      this.editMeeting.participants = this.tempSelectedParticipants.join('；')
      this.showParticipantPicker = false
    },
    handleMeetingCompleteToggled({ meetingId, completed }) {
      const meeting = this.meetings.find(m => m.id === meetingId)
      if (meeting) {
        meeting.completed = completed
      }
    },
    async handleToggleComplete(meeting) {
      const prevCompleted = meeting.completed
      meeting.completed = !meeting.completed
      try {
        await toggleMeetingComplete(meeting.id)
        eventBus.$emit('meeting-complete-toggled', { meetingId: meeting.id, completed: meeting.completed })
      } catch (error) {
        meeting.completed = prevCompleted
      }
    },
    async loadProjectMembers(projectId) {
      try {
        const res = await getProjectMembers(projectId)
        if (res.code === 0) {
          this.projectMemberUsers = res.data || []
        }
      } catch (error) {
        console.error('加载项目成员失败:', error)
      }
    },
    onProjectChange() {
      if (this.editMeeting.projectId) {
        this.loadProjectMembers(this.editMeeting.projectId)
      } else {
        this.projectMemberUsers = []
      }
      this.editMeeting.participants = ''
    },
    async loadData() {
      this.loading = true
      try {
        const params = {
          page: this.pagination.page,
          size: this.pagination.pageSize
        }
        if (this.statusFilter) {
          params.status = this.statusFilter
        }
        const res = await getMeetingPage(params)
        if (res.code === 0) {
          this.meetings = res.data.records || []
          this.pagination.total = res.data.total || 0
        }
      } catch (error) {
        console.error('加载会议列表失败:', error)
      }
      this.loading = false
    },
    async loadProjects() {
      try {
        const res = await getProjectList()
        if (res.code === 0) {
          this.projectList = res.data || []
        }
      } catch (error) {
        console.error('加载项目列表失败:', error)
      }
    },
    handleSearch() {
      this.pagination.page = 1
      this.loadData()
    },
    handleFilterChange() {
      this.pagination.page = 1
      this.loadData()
    },
    resetFilter() {
      this.statusFilter = ''
      this.searchText = ''
      this.pagination.page = 1
      this.loadData()
    },
    async refreshData() {
      await this.loadData()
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
    handleAdd() {
      this.dialogMode = 'add'
      this.editMeeting = {
        id: null,
        title: '',
        projectId: null,
        content: '',
        meetingTime: '',
        location: '',
        participants: '',
        hostId: null,
        status: '待召开',
        conclusion: ''
      }
      this.projectMemberUsers = []
      this.showDialog = true
    },
    handleView(meeting) {
      this.dialogMode = 'view'
      this.editMeeting = {
        id: meeting.id,
        title: meeting.title,
        projectId: meeting.projectId,
        content: meeting.content,
        meetingTime: meeting.meetingTime ? this.formatDateTimeInput(meeting.meetingTime) : '',
        location: meeting.location,
        participants: meeting.participants,
        hostId: meeting.hostId,
        status: meeting.status,
        conclusion: meeting.conclusion
      }
      this.showDialog = true
    },
    handleEdit(meeting) {
      this.dialogMode = 'edit'
      this.editMeeting = {
        id: meeting.id,
        title: meeting.title,
        projectId: meeting.projectId,
        content: meeting.content,
        meetingTime: meeting.meetingTime ? this.formatDateTimeInput(meeting.meetingTime) : '',
        location: meeting.location,
        participants: meeting.participants,
        hostId: meeting.hostId,
        status: meeting.status,
        conclusion: meeting.conclusion
      }
      if (meeting.projectId) {
        this.loadProjectMembers(meeting.projectId)
      } else {
        this.projectMemberUsers = []
      }
      this.showDialog = true
    },
    async handleSave() {
      if (!this.editMeeting.title) {
        this.$message.warning('请输入会议标题')
        return
      }
      if (!this.editMeeting.meetingTime) {
        this.$message.warning('请选择会议时间')
        return
      }
      try {
        const data = {
          ...this.editMeeting,
          meetingTime: this.editMeeting.meetingTime ? new Date(this.editMeeting.meetingTime).toISOString() : null
        }
        if (this.dialogMode === 'add') {
          await addMeeting(data)
          this.$message.success('新增成功')
        } else {
          await updateMeeting(data)
          this.$message.success('保存成功')
        }
        this.showDialog = false
        await this.loadData()
      } catch (error) {
        this.$message.error(this.dialogMode === 'add' ? '新增失败' : '保存失败')
      }
    },
    async handleDelete(meeting) {
      try {
        await this.$confirm('确定要删除这个会议吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteMeeting(meeting.id)
        await this.loadData()
        this.$message.success('删除成功')
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败')
        }
      }
    },
    formatDate(date) {
      if (!date) return '-'
      if (typeof date === 'string') date = new Date(date)
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
    },
    formatDateTimeInput(date) {
      if (!date) return ''
      if (typeof date === 'string') date = new Date(date)
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}T${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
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

.button-gap {
  display: inline-block;
  width: 8px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: var(--text-muted);
}

.empty-state-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.empty-state-text {
  font-size: 14px;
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

.participant-modal-mask {
  z-index: 2000 !important;
}

.participant-modal {
  z-index: 2001 !important;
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
  max-height: 70vh;
  overflow-y: auto;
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

.form-row {
  display: flex;
  gap: 16px;
}

.tag-picker {
  position: relative;
  display: flex;
  align-items: center;
  min-height: 38px;
  padding: 4px 8px;
  border: 1px solid var(--border-color, #e6e6e6);
  border-radius: 2px;
  background: #fff;
  cursor: pointer;
  transition: border-color 0.2s;
}

.tag-picker:hover {
  border-color: var(--primary, #009688);
}

.tag-picker-display {
  flex: 1;
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  align-items: center;
}

.tag-chip {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  padding: 2px 8px;
  background: var(--primary, #009688);
  color: #fff;
  border-radius: 12px;
  font-size: 12px;
}

.tag-remove {
  cursor: pointer;
  font-size: 14px;
  margin-left: 2px;
}

.tag-remove:hover {
  color: #ffcdd2;
}

.tag-placeholder {
  color: #999;
  font-size: 14px;
}

.tag-arrow {
  font-size: 10px;
  color: #999;
  margin-left: 8px;
}

.tag-dropdown {
  max-height: 200px;
  overflow-y: auto;
  background: #fff;
  border: 1px solid var(--border-color, #e6e6e6);
  border-radius: 4px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
  padding: 4px 0;
}

.tag-option {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  cursor: pointer;
  font-size: 14px;
  transition: background 0.15s;
}

.tag-option:hover {
  background: #f5f5f5;
}

.tag-option input[type="checkbox"] {
  margin: 0;
}

.tag-dropdown-empty {
  padding: 12px;
  text-align: center;
  color: #999;
  font-size: 13px;
}

.layui-textarea {
  width: 100%;
  min-height: 80px;
  max-height: 200px;
  resize: vertical;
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
</style>
