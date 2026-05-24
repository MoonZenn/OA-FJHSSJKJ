<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">已完成任务</h1>
      <div class="page-actions">
        <button class="layui-btn layui-btn-sm" @click="refreshData" :disabled="loading">
          <span v-if="loading">加载中...</span>
          <span v-else>🔄 刷新</span>
        </button>
      </div>
    </div>

    <div v-loading="loading">
      <div class="search-bar">
        <input v-model="searchText" placeholder="搜索任务标题..." class="layui-input" style="width: 300px;" @input="handleSearch" />
      </div>

      <div v-if="filteredTasks.length === 0" class="empty-state">
        <div class="empty-state-icon">✅</div>
        <div class="empty-state-text">暂无已完成任务</div>
      </div>

      <div class="layui-card" v-else>
        <div class="layui-card-body">
          <div class="layui-table-wrap">
            <table class="layui-table">
              <thead>
                <tr>
                  <th>任务标题</th>
                  <th>项目</th>
                  <th>优先级</th>
                  <th>完成时间</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="item in filteredTasks" :key="item.id">
                  <td>{{ item.title }}</td>
                  <td>{{ item.projectName || '-' }}</td>
                  <td><span class="layui-badge" :class="'layui-badge-' + getPriorityClass(item.priority)">{{ item.priority || '普通' }}</span></td>
                  <td>{{ formatDate(item.completeTime) }}</td>
                  <td>
                    <button class="layui-btn layui-btn-xs" @click="handleEdit(item)">编辑</button>
                    <span class="button-gap"></span>
                    <button class="layui-btn layui-btn-xs layui-btn-danger" @click="handleDelete(item)">删除</button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>

    <div class="notice-modal-mask" v-if="showEditDialog" @click="showEditDialog = false">
      <div class="notice-modal" @click.stop style="width: 480px;">
        <div class="notice-modal-header">
          <span>编辑任务</span>
          <button class="notice-modal-close" @click="showEditDialog = false">✕</button>
        </div>
        <div class="notice-modal-body">
          <div class="form-group">
            <label>任务标题</label>
            <input v-model="editTask.title" class="layui-input" placeholder="请输入任务标题" />
          </div>
          <div class="form-group">
            <label>优先级</label>
            <select v-model="editTask.priority" class="layui-input">
              <option value="普通">普通</option>
              <option value="重要">重要</option>
              <option value="紧急">紧急</option>
            </select>
          </div>
          <div class="form-group">
            <label>截止日期</label>
            <input v-model="editTask.deadline" type="date" class="layui-input" />
          </div>
          <div class="form-group">
            <label>任务描述</label>
            <textarea v-model="editTask.description" class="layui-textarea" placeholder="请输入任务描述" rows="3"></textarea>
          </div>
          <div style="text-align: right; margin-top: 16px;">
            <button class="layui-btn layui-btn-primary" @click="showEditDialog = false">取消</button>
            <button class="layui-btn" @click="handleSave" :disabled="!editTask.title">保存</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getCompletedTasks, updateTask, deleteTask } from '@/api'

export default {
  name: 'CompletedTasks',
  data() {
    return {
      loading: false,
      tasks: [],
      searchText: '',
      showEditDialog: false,
      editTask: {
        id: null,
        title: '',
        priority: '普通',
        deadline: '',
        description: ''
      }
    }
  },
  computed: {
    filteredTasks() {
      if (!this.searchText) return this.tasks
      const search = this.searchText.toLowerCase()
      return this.tasks.filter(t => t.title && t.title.toLowerCase().includes(search))
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const res = await getCompletedTasks()
        if (res.code === 0) {
          this.tasks = res.data || []
        }
      } catch (error) {
        console.error('加载已完成任务失败:', error)
      }
      this.loading = false
    },
    async refreshData() {
      await this.loadData()
    },
    handleSearch() {
    },
    handleEdit(task) {
      this.editTask = {
        id: task.id,
        title: task.title || '',
        priority: task.priority || '普通',
        deadline: task.deadline || '',
        description: task.description || ''
      }
      this.showEditDialog = true
    },
    async handleSave() {
      if (!this.editTask.title) {
        this.$message.warning('请输入任务标题')
        return
      }
      try {
        await updateTask(this.editTask.id, this.editTask)
        this.showEditDialog = false
        await this.loadData()
        this.$message.success('保存成功')
      } catch (error) {
        this.$message.error('保存失败')
      }
    },
    async handleDelete(task) {
      try {
        await this.$confirm('确定要删除这个任务吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteTask(task.id)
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
      if (typeof date === 'string') return date
      const d = new Date(date)
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
    },
    getPriorityClass(priority) {
      const map = {
        '紧急': 'danger',
        '重要': 'warning',
        '普通': 'info'
      }
      return map[priority] || 'info'
    }
  }
}
</script>

<style scoped>
.search-bar {
  margin-bottom: 16px;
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
  width: 520px;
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

.layui-textarea {
  width: 100%;
  min-height: 80px;
  max-height: 200px;
  resize: vertical;
}
</style>
