<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">通知中心</h1>
      <div class="page-actions">
        <button class="layui-btn layui-btn-sm layui-btn-primary" @click="markAllRead" :disabled="unreadCount === 0">
          全部已读
        </button>
        <button class="layui-btn layui-btn-sm" @click="refreshData" :disabled="loading">
          <span v-if="loading">加载中...</span>
          <span v-else>刷新</span>
        </button>
      </div>
    </div>

    <div class="stat-cards" style="grid-template-columns: repeat(3, 1fr);">
      <div class="stat-card hover-card">
        <div class="stat-card-icon teal">🔔</div>
        <div class="stat-card-info"><div class="stat-card-num">{{ pagination.total }}</div><div class="stat-card-label">全部通知</div></div>
      </div>
      <div class="stat-card hover-card">
        <div class="stat-card-icon orange">📬</div>
        <div class="stat-card-info"><div class="stat-card-num">{{ unreadCount }}</div><div class="stat-card-label">未读通知</div></div>
      </div>
      <div class="stat-card hover-card">
        <div class="stat-card-icon blue">📢</div>
        <div class="stat-card-info"><div class="stat-card-num">{{ announcementCount }}</div><div class="stat-card-label">系统公告</div></div>
      </div>
    </div>

    <div class="layui-card">
      <div class="layui-card-body">
        <div class="search-bar">
          <select v-model="filterType" class="layui-input" style="width: 140px;" @change="handleSearch">
            <option value="">全部类型</option>
            <option value="purchase">采购通知</option>
            <option value="system">系统通知</option>
            <option value="announcement">系统公告</option>
          </select>
          <select v-model="filterRead" class="layui-input" style="width: 120px;" @change="handleSearch">
            <option value="">全部状态</option>
            <option value="unread">未读</option>
            <option value="read">已读</option>
          </select>
          <button class="layui-btn layui-btn-primary" @click="handleSearch">筛选</button>
          <button class="layui-btn layui-btn-primary" @click="resetSearch">重置</button>
        </div>
        <div class="layui-table-wrap">
          <table class="layui-table">
            <thead>
              <tr>
                <th style="width: 50px;">状态</th>
                <th style="width: 60px;">类型</th>
                <th>标题</th>
                <th>内容</th>
                <th style="width: 160px;">时间</th>
                <th style="width: 100px;">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in notificationList" :key="item.id" :class="getRowClass(item)">
                <td>
                  <span v-if="!item.isRead" class="unread-dot"></span>
                  <span v-else class="read-dot"></span>
                </td>
                <td>
                  <span class="type-badge" :class="'type-' + item.type">
                    {{ getTypeIcon(item.type) }}
                  </span>
                </td>
                <td>
                  <span class="notification-title" :class="{ 'font-bold': !item.isRead }">{{ item.title }}</span>
                </td>
                <td>
                  <span class="notification-content">{{ truncateContent(item.content) }}</span>
                </td>
                <td>{{ formatTime(item.createTime) }}</td>
                <td>
                  <a class="text-primary" @click="openDetail(item)">查看</a>
                  <template v-if="!item.isRead">
                    <span class="text-muted"> | </span>
                    <a class="text-success" @click="markRead(item)">标为已读</a>
                  </template>
                </td>
              </tr>
              <tr v-if="notificationList.length === 0 && !loading">
                <td colspan="6" class="empty-tip">暂无通知</td>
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
      <div class="modal" style="width:560px">
        <div class="modal-header">
          <span>{{ currentNotification.title }}</span>
          <button class="modal-close" @click="showDetailModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="detail-info">
            <div class="detail-row">
              <span class="detail-label">类型：</span>
              <span class="type-badge" :class="'type-' + currentNotification.type">
                {{ getTypeName(currentNotification.type) }}
              </span>
            </div>
            <div class="detail-row">
              <span class="detail-label">时间：</span>
              <span>{{ formatTime(currentNotification.createTime) }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">状态：</span>
              <span :class="currentNotification.isRead ? 'text-muted' : 'text-success'">
                {{ currentNotification.isRead ? '已读' : '未读' }}
              </span>
            </div>
          </div>
          <div class="detail-content">
            <div class="detail-content-label">通知内容</div>
            <div class="detail-content-text">{{ currentNotification.content }}</div>
          </div>
        </div>
        <div class="modal-footer">
          <template v-if="currentNotification.type === 'purchase' && currentNotification.relatedId">
            <button class="layui-btn" @click="goToPurchase">查看采购单</button>
          </template>
          <button class="layui-btn layui-btn-primary" @click="showDetailModal = false">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapState } from 'vuex'
import {
  getNotificationPage,
  getNotificationUnread,
  markNotificationRead,
  markAllNotificationRead,
  getAnnouncementPage,
  markAnnouncementRead,
  markAllAnnouncementRead
} from '@/api'

export default {
  name: 'Notification',
  data() {
    return {
      loading: false,
      notificationList: [],
      pagination: { page: 1, pageSize: 10, total: 0 },
      filterType: '',
      filterRead: '',
      unreadCount: 0,
      announcementCount: 0,
      showDetailModal: false,
      currentNotification: {}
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
    }
  },
  mounted() {
    this.loadData()
    this.loadUnreadCount()
  },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const params = {
          page: this.pagination.page,
          size: this.pagination.pageSize
        }
        const [notifyRes, announceRes] = await Promise.all([
          getNotificationPage(params),
          getAnnouncementPage(params)
        ])
        let notifications = (notifyRes.code === 0 ? notifyRes.data.records : []) || []
        let announcements = (announceRes.code === 0 ? announceRes.data.records : []) || []
        announcements = announcements.map(a => ({
          ...a,
          type: 'announcement',
          isRead: a.isRead || false,
          createTime: a.publishTime
        }))
        let allList = [...notifications, ...announcements]
        if (this.filterType) {
          allList = allList.filter(item => item.type === this.filterType)
        }
        if (this.filterRead === 'unread') {
          allList = allList.filter(item => !item.isRead)
        } else if (this.filterRead === 'read') {
          allList = allList.filter(item => item.isRead)
        }
        allList.sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
        this.notificationList = allList.slice(0, this.pagination.pageSize)
        this.pagination.total = (notifyRes.code === 0 ? notifyRes.data.total : 0) + (announceRes.code === 0 ? announceRes.data.total : 0)
        this.announcementCount = (announceRes.code === 0 ? announceRes.data.total : 0) || 0
      } catch (error) {
        console.error('加载通知失败:', error)
      }
      this.loading = false
    },
    async loadUnreadCount() {
      try {
        const res = await getNotificationUnread()
        if (res.code === 0) {
          this.unreadCount = (res.data || []).length
        }
      } catch (error) {
        console.error('加载未读数量失败:', error)
      }
    },
    handleSearch() {
      this.pagination.page = 1
      this.loadData()
    },
    resetSearch() {
      this.filterType = ''
      this.filterRead = ''
      this.pagination.page = 1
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
    refreshData() {
      this.loadData()
      this.loadUnreadCount()
    },
    openDetail(item) {
      this.currentNotification = item
      this.showDetailModal = true
      if (!item.isRead) {
        this.markRead(item)
      }
    },
    async markRead(item) {
      try {
        if (item.type === 'announcement') {
          await markAnnouncementRead(item.id)
        } else {
          await markNotificationRead(item.id)
        }
        item.isRead = true
        this.unreadCount = Math.max(0, this.unreadCount - 1)
      } catch (error) {
        console.error('标记已读失败:', error)
      }
    },
    async markAllRead() {
      try {
        await Promise.all([
          markAllNotificationRead(),
          markAllAnnouncementRead()
        ])
        this.notificationList.forEach(item => item.isRead = true)
        this.unreadCount = 0
        this.$message.success('已全部标记为已读')
      } catch (error) {
        this.$message.error('操作失败')
      }
    },
    goToPurchase() {
      this.showDetailModal = false
      this.$router.push('/material/purchase')
    },
    getTypeIcon(type) {
      const icons = {
        'purchase': '📦',
        'system': '🔔',
        'announcement': '📢'
      }
      return icons[type] || '🔔'
    },
    getTypeName(type) {
      const names = {
        'purchase': '采购通知',
        'system': '系统通知',
        'announcement': '系统公告'
      }
      return names[type] || '通知'
    },
    truncateContent(content) {
      if (!content) return '-'
      return content.length > 40 ? content.substring(0, 40) + '...' : content
    },
    getRowClass(item) {
      const classes = []
      if (!item.isRead) classes.push('row-unread')
      if (item.color === 'danger') classes.push('row-danger')
      else if (item.color === 'warning') classes.push('row-warning')
      return classes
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
.stat-cards {
  display: grid;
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
  transition: all 0.2s;
}

.hover-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.12);
}

.stat-card-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  color: #fff;
}

.stat-card-icon.teal { background: var(--primary); }
.stat-card-icon.blue { background: #2196f3; }
.stat-card-icon.orange { background: #ff9800; }

.stat-card-info { flex: 1; }
.stat-card-num { font-size: 24px; font-weight: 700; color: var(--text-color); }
.stat-card-label { font-size: 13px; color: var(--text-muted); margin-top: 2px; }

.search-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  align-items: center;
}

.row-unread {
  background: rgba(0, 150, 136, 0.03);
}

.row-danger {
  background: rgba(255, 87, 34, 0.08) !important;
}

.row-warning {
  background: rgba(255, 152, 0, 0.08) !important;
}

.unread-dot {
  display: inline-block;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--primary);
}

.read-dot {
  display: inline-block;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #ddd;
}

.type-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 8px;
  font-size: 16px;
}

.type-purchase { background: #e3f2fd; }
.type-system { background: #fff3e0; }
.type-announcement { background: #e8f5e9; }

.notification-title {
  color: var(--text-color);
}

.font-bold {
  font-weight: 600;
}

.notification-content {
  color: var(--text-muted);
  font-size: 13px;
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

.modal-close:hover { color: var(--text-color); }

.modal-body {
  padding: 20px;
}

.modal-footer {
  padding: 16px 20px;
  border-top: 1px solid var(--border-color);
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.detail-info {
  margin-bottom: 20px;
}

.detail-row {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  font-size: 14px;
}

.detail-label {
  color: var(--text-muted);
  width: 60px;
}

.detail-content {
  background: #f9f9f9;
  border-radius: 8px;
  padding: 16px;
}

.detail-content-label {
  font-size: 13px;
  color: var(--text-muted);
  margin-bottom: 8px;
}

.detail-content-text {
  font-size: 14px;
  color: var(--text-color);
  line-height: 1.8;
}

.text-primary { color: var(--primary); }
.text-success { color: #5fb878; }
.text-muted { color: #999; }
.text-warning { color: #ffb800; }

.empty-tip {
  text-align: center;
  color: var(--text-muted);
  padding: 40px;
}
</style>
