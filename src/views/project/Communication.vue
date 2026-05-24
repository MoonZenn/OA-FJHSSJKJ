<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">项目沟通协作</h1>
    </div>

    <div class="communication-layout">
      <div class="comm-left">
        <div class="comm-toolbar">
          <select v-model="selectedProjectId" class="layui-input project-select" @change="loadDiscussions">
            <option :value="null">全部项目</option>
            <option v-for="p in projectList" :key="p.id" :value="p.id">{{ p.name }}</option>
          </select>
          <button class="layui-btn layui-btn-sm layui-btn-primary" @click="showCreateModal = true">发起讨论</button>
        </div>
        <div class="discussion-list" v-if="discussions.length > 0">
          <div
            class="discussion-item"
            :class="{ active: currentDiscussion && currentDiscussion.id === d.id }"
            v-for="d in discussions"
            :key="d.id"
            @click="selectDiscussion(d)"
          >
            <div class="disc-item-title">{{ d.title }}</div>
            <div class="disc-item-meta">
              <span>{{ d.userName }}</span>
              <span>{{ formatTime(d.createTime) }}</span>
            </div>
            <div class="disc-item-reply-count" v-if="d.replyCount > 0">{{ d.replyCount }} 条回复</div>
            <div class="disc-item-delete" v-if="canDeleteMsg(d)">
              <a class="text-danger" @click.stop="handleDelete(d)">删除</a>
            </div>
          </div>
        </div>
        <div class="discussion-empty" v-else>
          <p>暂无讨论</p>
          <p class="text-muted">选择一个项目，点击"发起讨论"开始</p>
        </div>
      </div>

      <div class="comm-right">
        <div v-if="!currentDiscussion" class="comm-placeholder">
          <p>请从左侧列表选择一个讨论</p>
        </div>
        <div v-else class="discussion-detail">
          <h2 class="detail-title">{{ currentDiscussion.title }}</h2>
          <div class="detail-meta">
            <span class="detail-author">{{ currentDiscussion.userName }}</span>
            <span class="detail-time">{{ formatTime(currentDiscussion.createTime) }}</span>
            <a v-if="canDeleteMsg(currentDiscussion)" class="text-danger" @click="handleDelete(currentDiscussion)">删除</a>
          </div>
          <div class="detail-content">{{ currentDiscussion.content }}</div>
          <div class="detail-files" v-if="currentDiscussion.files && currentDiscussion.files.length">
            <div class="file-item" v-for="f in currentDiscussion.files" :key="f.id">
              📎 <a class="file-download" @click="downloadFile(f)">{{ f.fileName }}</a>
            </div>
          </div>
          <div class="detail-actions">
            <a class="text-primary" @click="toggleReplyForm(currentDiscussion.id)">回复</a>
            <a v-if="canDeleteMsg(currentDiscussion)" class="text-danger" @click="handleDelete(currentDiscussion)">删除</a>
          </div>
          <div class="reply-form" v-if="replyingTo !== null">
            <textarea v-model="replyContent" class="layui-textarea" rows="3" placeholder="输入回复内容..."></textarea>
            <div class="reply-form-actions">
              <div class="file-upload-area-sm" @click="$refs.replyFileInput.click()">
                <input type="file" ref="replyFileInput" style="display:none" @change="onReplyFileSelect" />
                <span v-if="!replyFile">📎 点击上传附件</span>
                <span v-else class="file-name">{{ replyFile.name }}</span>
              </div>
              <button class="layui-btn layui-btn-sm" @click="submitReply(replyingTo)">提交回复</button>
              <button class="layui-btn layui-btn-sm layui-btn-primary" @click="cancelReply">取消</button>
            </div>
          </div>

          <div class="replies-section" v-if="replies.length > 0">
            <div class="replies-title">全部回复（{{ replies.length }}）</div>
            <reply-item
              v-for="reply in topLevelReplies"
              :key="reply.id"
              :reply="reply"
              :all-replies="replies"
              :depth="0"
              :can-delete-msg="canDeleteMsg"
              :format-time="formatTime"
              @reply="toggleReplyForm"
              @delete="handleDelete"
              @download="downloadFile"
            />
          </div>
        </div>
      </div>
    </div>

    <div class="modal-mask" v-if="showCreateModal" @click.self="showCreateModal = false">
      <div class="modal" style="width:600px">
        <div class="modal-header">
          <span>发起讨论</span>
          <button class="modal-close" @click="showCreateModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="layui-form-item">
            <label class="layui-form-label">所属项目</label>
            <div class="layui-input-block">
              <select v-model="createForm.projectId" class="layui-input">
                <option :value="null">请选择项目</option>
                <option v-for="p in projectList" :key="p.id" :value="p.id">{{ p.name }}</option>
              </select>
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">标题</label>
            <div class="layui-input-block">
              <input v-model="createForm.title" class="layui-input" placeholder="请输入讨论标题" />
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">内容</label>
            <div class="layui-input-block">
              <textarea v-model="createForm.content" class="discussion-textarea" rows="6" placeholder="请输入讨论内容..."></textarea>
            </div>
          </div>
          <div class="layui-form-item">
            <label class="layui-form-label">附件</label>
            <div class="layui-input-block">
              <div class="file-upload-area" @click="$refs.createFileInput.click()">
                <input type="file" ref="createFileInput" style="display:none" @change="onCreateFileSelect" />
                <div v-if="!createFile" class="upload-placeholder">
                  <div class="upload-icon">⬆️</div>
                  <div class="upload-text">点击选择文件或将文件拖拽到此处</div>
                  <div class="upload-hint">支持所有文件格式</div>
                </div>
                <div v-else class="selected-file">
                  <div class="file-icon">📄</div>
                  <span class="file-name">{{ createFile.name }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div class="modal-footer" style="text-align:right;padding:12px 20px;border-top:1px solid var(--border-color);">
          <button class="layui-btn" @click="submitDiscussion" :disabled="creating">发起</button>
          <button class="layui-btn layui-btn-primary" @click="showCreateModal = false">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getProjectList, getDiscussionList, getDiscussionReplies, createDiscussion, deleteDiscussion, uploadDiscussionFile } from '@/api'
import ReplyItem from './ReplyItem.vue'

export default {
  name: 'ProjectCommunication',
  components: { ReplyItem },
  data() {
    return {
      projectList: [],
      selectedProjectId: null,
      discussions: [],
      currentDiscussion: null,
      replies: [],
      showCreateModal: false,
      creating: false,
      createForm: { projectId: null, title: '', content: '' },
      createFile: null,
      replyingTo: null,
      replyContent: '',
      replyFile: null,
      currentUserId: null
    }
  },
  computed: {
    topLevelReplies() {
      if (!this.currentDiscussion) return []
      return this.replies.filter(r => r.parentId == this.currentDiscussion.id)
    }
  },
  mounted() {
    this.loadProjects()
    this.loadDiscussions()
    const userInfo = localStorage.getItem('userInfo')
    if (userInfo) {
      try { this.currentUserId = JSON.parse(userInfo).id } catch (e) {}
    }
  },
  methods: {
    async loadProjects() {
      try {
        const res = await getProjectList()
        if (res.code === 0) this.projectList = res.data || []
      } catch (e) { console.error(e) }
    },
    async loadDiscussions() {
      try {
        const params = {}
        if (this.selectedProjectId) params.projectId = this.selectedProjectId
        const res = await getDiscussionList(params)
        if (res.code === 0) {
          const list = res.data || []
          for (const d of list) {
            try {
              const r = await getDiscussionReplies(d.id)
              d.replyCount = (r.code === 0 && r.data) ? r.data.length : 0
            } catch (e) { d.replyCount = 0 }
          }
          this.discussions = list
        }
      } catch (e) { console.error(e) }
    },
    async selectDiscussion(d) {
      this.currentDiscussion = d
      this.replyingTo = null
      this.replyContent = ''
      this.replyFile = null
      try {
        const res = await getDiscussionReplies(d.id)
        if (res.code === 0) {
          this.replies = res.data || []
        }
      } catch (e) {
        this.replies = []
      }
    },
    onCreateFileSelect(e) {
      this.createFile = e.target.files[0] || null
    },
    onReplyFileSelect(e) {
      this.replyFile = e.target.files[0] || null
    },
    async submitDiscussion() {
      if (!this.createForm.projectId) { this.$message.warning('请选择项目'); return }
      if (!this.createForm.title.trim()) { this.$message.warning('请输入标题'); return }
      if (!this.createForm.content.trim()) { this.$message.warning('请输入内容'); return }
      this.creating = true
      try {
        const res = await createDiscussion({
          projectId: this.createForm.projectId,
          title: this.createForm.title,
          content: this.createForm.content,
          parentId: null
        })
        if (res.code === 0) {
          const msgId = res.data.id
          if (this.createFile) {
            const formData = new FormData()
            formData.append('file', this.createFile)
            formData.append('messageId', msgId)
            await uploadDiscussionFile(formData)
          }
          this.$message.success('讨论发布成功')
          this.showCreateModal = false
          this.createForm = { projectId: null, title: '', content: '' }
          this.createFile = null
          if (this.$refs.createFileInput) this.$refs.createFileInput.value = ''
          await this.loadDiscussions()
          const newDisc = this.discussions.find(d => d.id === msgId)
          if (newDisc) this.selectDiscussion(newDisc)
        }
      } catch (e) { this.$message.error('发布失败') }
      this.creating = false
    },
    toggleReplyForm(parentId) {
      if (this.replyingTo === parentId) {
        this.cancelReply()
      } else {
        this.replyingTo = parentId
        this.replyContent = ''
        this.replyFile = null
        if (this.$refs.replyFileInput) this.$refs.replyFileInput.value = ''
      }
    },
    cancelReply() {
      this.replyingTo = null
      this.replyContent = ''
      this.replyFile = null
      if (this.$refs.replyFileInput) this.$refs.replyFileInput.value = ''
    },
    async submitReply(parentId) {
      if (!this.replyContent.trim()) { this.$message.warning('请输入回复内容'); return }
      try {
        const res = await createDiscussion({
          projectId: this.currentDiscussion.projectId,
          title: null,
          content: this.replyContent,
          parentId: parentId
        })
        if (res.code === 0) {
          const msgId = res.data.id
          if (this.replyFile) {
            const formData = new FormData()
            formData.append('file', this.replyFile)
            formData.append('messageId', msgId)
            await uploadDiscussionFile(formData)
          }
          this.$message.success('回复成功')
          this.cancelReply()
          await this.selectDiscussion(this.currentDiscussion)
          const d = this.discussions.find(d => d.id === this.currentDiscussion.id)
          if (d) d.replyCount = this.replies.length
        }
      } catch (e) { this.$message.error('回复失败') }
    },
    async handleDelete(msg) {
      const isDiscussion = !msg.parentId
      const tip = isDiscussion ? '确定要删除该讨论及其所有回复吗？' : '确定要删除该回复吗？'
      try {
        await this.$confirm(tip, '提示', { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' })
        const res = await deleteDiscussion(msg.id)
        if (res.code === 0) {
          this.$message.success('删除成功')
          if (isDiscussion) {
            this.currentDiscussion = null
            this.replies = []
          }
          await this.loadDiscussions()
          if (this.currentDiscussion) await this.selectDiscussion(this.currentDiscussion)
        }
      } catch (e) {}
    },
    async downloadFile(file) {
      try {
        const baseUrl = process.env.VUE_APP_API_BASE_URL || ''
        const url = `${baseUrl}/api/project/message/file/download/${file.id}`
        const res = await fetch(url)
        const blob = await res.blob()
        const blobUrl = URL.createObjectURL(blob)
        const a = document.createElement('a')
        a.href = blobUrl
        a.download = file.fileName
        document.body.appendChild(a)
        a.click()
        document.body.removeChild(a)
        URL.revokeObjectURL(blobUrl)
      } catch (e) { this.$message.error('下载失败') }
    },
    canDeleteMsg(msg) {
      if (!msg) return false
      const userInfo = localStorage.getItem('userInfo')
      let role = ''
      let uid = null
      if (userInfo) {
        try {
          const u = JSON.parse(userInfo)
          role = u.role || ''
          uid = u.id
        } catch (e) {}
      }
      if (role === 'admin') return true
      return uid && uid === msg.userId
    },
    formatTime(t) {
      if (!t) return ''
      return t.replace('T', ' ').substring(0, 19)
    }
  }
}
</script>

<style scoped>
.communication-layout { display: flex; gap: 0; height: calc(100vh - 180px); border: 1px solid var(--border-color); border-radius: 4px; overflow: hidden; background: #fff; }
.comm-left { width: 35%; min-width: 280px; border-right: 1px solid var(--border-color); display: flex; flex-direction: column; }
.comm-toolbar { padding: 12px; border-bottom: 1px solid var(--border-color); display: flex; gap: 8px; align-items: center; }
.project-select { flex: 1; height: 32px; font-size: 13px; }
.discussion-list { flex: 1; overflow-y: auto; }
.discussion-item { padding: 14px 16px; border-bottom: 1px solid #f0f0f0; cursor: pointer; transition: background 0.15s; }
.discussion-item:hover { background: #f9f9f9; }
.discussion-item.active { background: #e8f4ff; border-left: 3px solid var(--primary); }
.disc-item-title { font-size: 14px; font-weight: 600; color: var(--text-color); margin-bottom: 4px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.disc-item-meta { font-size: 12px; color: var(--text-muted); display: flex; gap: 12px; }
.disc-item-reply-count { font-size: 12px; color: var(--primary); margin-top: 4px; }
.disc-item-delete { text-align: right; margin-top: 4px; }
.disc-item-delete a { font-size: 11px; cursor: pointer; }
.discussion-empty { flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: center; color: var(--text-muted); }
.comm-right { width: 65%; overflow-y: auto; }
.comm-placeholder { display: flex; align-items: center; justify-content: center; height: 100%; color: var(--text-muted); font-size: 15px; }
.discussion-detail { padding: 24px; }
.detail-title { font-size: 20px; font-weight: 700; color: var(--text-color); margin-bottom: 10px; }
.detail-meta { font-size: 13px; color: var(--text-muted); margin-bottom: 16px; display: flex; gap: 16px; align-items: center; }
.detail-author { font-weight: 500; color: var(--text-color); }
.detail-content { font-size: 16px; line-height: 1.9; color: #222; margin-bottom: 16px; white-space: pre-wrap; padding: 16px 18px; background: #fafbfc; border-left: 4px solid var(--primary); border-radius: 0 6px 6px 0; }
.detail-files { margin-bottom: 12px; }
.file-item { font-size: 13px; color: var(--primary); margin-bottom: 4px; }
.file-download { margin-left: 6px; font-size: 12px; cursor: pointer; }
.detail-actions { margin-bottom: 16px; padding-bottom: 16px; border-bottom: 1px solid #f0f0f0; display: flex; justify-content: space-between; align-items: center; }
.detail-actions a { cursor: pointer; font-size: 13px; }
.reply-form { margin-bottom: 20px; padding: 12px; background: #fafafa; border-radius: 4px; }
.reply-form-actions { display: flex; gap: 8px; align-items: center; margin-top: 8px; }
.replies-section { border-top: 1px solid #f0f0f0; padding-top: 16px; }
.replies-title { font-size: 14px; font-weight: 600; margin-bottom: 12px; color: var(--text-color); }
.text-primary { color: var(--primary); cursor: pointer; }
.text-danger { color: #ff5722; cursor: pointer; }
.text-muted { color: var(--text-muted); }

.modal-mask { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.4); z-index: 1000; display: flex; align-items: center; justify-content: center; }
.modal { background: #fff; border-radius: 8px; width: 500px; max-width: 90vw; box-shadow: 0 8px 32px rgba(0,0,0,0.16); }
.modal-header { padding: 16px 20px; border-bottom: 1px solid var(--border-color); font-size: 16px; font-weight: 600; display: flex; justify-content: space-between; align-items: center; }
.modal-body { padding: 20px; max-height: 60vh; overflow-y: auto; }
.modal-close { background: none; border: none; font-size: 18px; cursor: pointer; color: var(--text-muted); }
.discussion-textarea { width: 180%; resize: none; max-height: 200px; overflow-y: auto; border: 1px solid var(--border-color); border-radius: 4px; padding: 10px 12px; font-size: 14px; line-height: 1.6; font-family: inherit; box-sizing: border-box; }

.file-upload-area { border: 2px dashed var(--border-color); border-radius: 8px; padding: 20px 12px; text-align: center; cursor: pointer; transition: border-color 0.2s; }
.file-upload-area:hover { border-color: var(--primary); }
.upload-placeholder { color: var(--text-muted); }
.upload-icon { font-size: 28px; margin-bottom: 6px; }
.upload-text { font-size: 13px; margin-bottom: 4px; }
.upload-hint { font-size: 11px; color: #aaa; }
.selected-file { display: flex; align-items: center; justify-content: center; gap: 6px; font-size: 13px; color: var(--primary); }
.file-upload-area-sm { border: 1px dashed var(--border-color); border-radius: 4px; padding: 6px 12px; cursor: pointer; font-size: 12px; color: var(--text-muted); transition: border-color 0.2s; flex: 1; }
.file-upload-area-sm:hover { border-color: var(--primary); }
.file-upload-area-sm .file-name { color: var(--primary); }
</style>