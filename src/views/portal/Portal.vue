<template>
  <div class="portal-page">
    <div class="page-header">
      <h1 class="page-title">门户首页</h1>
      <div class="page-actions">
        <button class="layui-btn layui-btn-sm" @click="refreshData" :disabled="loading">
          <span v-if="loading">加载中...</span>
          <span v-else>🔄 刷新</span>
        </button>
      </div>
    </div>

    <div class="layui-tab-title">
      <li :class="{ active: activeTab === 'personal' }" @click="switchTab('personal')">
        个人门户
      </li>
      <li :class="{ active: activeTab === 'department' }" @click="switchTab('department')" v-if="isDepartmentManager">
        部门门户
      </li>
      <li :class="{ active: activeTab === 'admin' }" @click="switchTab('admin')" v-if="isAdmin">
        管理员门户
      </li>
      <li :class="{ active: activeTab === 'completed' }" @click="switchTab('completed')">
        已完成任务
      </li>
      <li :class="{ active: activeTab === 'meetings' }" @click="switchTab('meetings')" v-if="true">
        我的会议
      </li>
      <li :class="{ active: activeTab === 'activities' }" @click="switchTab('activities')">
        所有动态
      </li>
    </div>

    <div v-if="activeTab === 'personal'" v-loading="loading">
      <div class="stat-cards">
        <div class="stat-card" @click="filterByStat('project')">
          <div class="stat-card-icon teal">📊</div>
          <div class="stat-card-info">
            <div class="stat-card-num">{{ personalStats.runningProjects }}</div>
            <div class="stat-card-label">进行中项目</div>
          </div>
        </div>
        <div class="stat-card" @click="filterByStat('task'),switchTab('completed')">
          <div class="stat-card-icon blue">✅</div>
          <div class="stat-card-info">
            <div class="stat-card-num">{{ personalStats.completedTasks }}</div>
            <div class="stat-card-label">已完成任务</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-card-icon orange">📝</div>
          <div class="stat-card-info">
            <div class="stat-card-num">{{ personalStats.pendingTasks }}</div>
            <div class="stat-card-label">待办事项</div>
          </div>
        </div>
        <div class="stat-card meeting-stat-card" @click="switchTab('meetings')">
          <div class="stat-card-icon green">📅</div>
          <div class="stat-card-info">
            <div class="stat-card-num">{{ meetingMonthStats.total }}</div>
            <div class="stat-card-label">本月会议</div>
          </div>
          <div class="stat-card-badge completed" v-if="meetingMonthStats.completed > 0">
            <span class="badge-icon">✅</span>
            <span class="badge-num">{{ meetingMonthStats.completed }}</span>
          </div>
        </div>
      </div>

      <div class="portal-grid">
        <div class="layui-card">
          <div class="layui-card-header">
            <span>我的项目<span class="header-badge" v-if="projectOverflowCount > 0">+{{ projectOverflowCount }}</span></span>
            <div class="header-actions">
              <select v-model="projectFilter" class="layui-input layui-input-sm" style="width: 100px;">
                <option value="">全部</option>
                <option value="进行中">进行中</option>
                <option value="已完成">已完成</option>
                <option value="已暂停">已暂停</option>
              </select>
              <router-link to="/project/ledger" class="layui-btn layui-btn-sm">查看全部</router-link>
            </div>
          </div>
          <div class="layui-card-body">
            <div v-if="visibleProjects.length === 0" class="empty-state">
              <div class="empty-state-icon">📋</div>
              <div class="empty-state-text">暂无项目</div>
            </div>
            <div class="project-list" v-else>
              <div class="project-item" v-for="item in visibleProjects" :key="item.id" @click="goToProject(item)">
                <div class="project-name">{{ item.name }}</div>
                <div class="project-progress">
                  <div class="progress-bar">
                    <div class="progress-value" :style="{ width: (item.progress || 0) + '%' }"></div>
                  </div>
                  <span class="progress-text">{{ item.progress || 0 }}%</span>
                </div>
                <span class="layui-badge" :class="'layui-badge-' + getStatusClass(item.status)">{{ item.status || '未知' }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="layui-card">
          <div class="layui-card-header">
            <span>待办任务</span>
            <div class="header-actions">
              <button class="layui-btn layui-btn-sm" @click="handleOpenAddTask">+ 添加待办</button>
              <select v-model="taskFilter" class="layui-input layui-input-sm" style="width: 100px;">
                <option value="">全部</option>
                <option value="紧急">紧急</option>
                <option value="重要">重要</option>
                <option value="普通">普通</option>
              </select>
            </div>
          </div>
          <div class="layui-card-body">
            <div v-if="filteredTasks.length === 0" class="empty-state">
              <div class="empty-state-icon">✅</div>
              <div class="empty-state-text">暂无待办任务</div>
            </div>
            <div class="task-list" v-else>
              <div class="task-item" v-for="item in filteredTasks" :key="item.id" :class="{ completed: item.status === '已完成' }">
                <div class="task-check">
                  <input type="checkbox" :checked="item.status === '已完成'" @change="handleToggleTask(item)" />
                </div>
                <div class="task-content" @click="handleTaskClick(item)">
                  <div class="task-title">{{ item.title }}</div>
                  <div class="task-meta">{{ item.projectName || '项目' }} · {{ formatDate(item.deadline) }}</div>
                  <div class="task-description" v-if="item.description">{{ item.description }}</div>
                </div>
                <span class="layui-badge" :class="'layui-badge-' + getPriorityClass(item.priority)">{{ item.priority || '普通' }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="layui-card">
          <div class="layui-card-header">
            <span>本月会议<span class="header-badge" v-if="meetingOverflowCount > 0">+{{ meetingOverflowCount }}</span></span>
            <div class="header-actions" v-if="isProjectManager">
              <button class="layui-btn layui-btn-sm" @click="handleAddMeetingFromCard">+ 新增会议</button>
            </div>
          </div>
          <div class="layui-card-body">
            <div v-if="visibleMonthMeetingsLimited.length === 0" class="empty-state">
              <div class="empty-state-icon">📅</div>
              <div class="empty-state-text">暂无本月会议</div>
            </div>
            <div class="task-list" v-else>
              <div class="task-item" v-for="item in visibleMonthMeetingsLimited" :key="item.id" :class="{ completed: item.completed }">
                <div class="task-check">
                  <input type="checkbox" :checked="item.completed" @change="handleToggleMeeting(item)" />
                </div>
                <div class="task-content">
                  <div class="task-title" :class="{ 'text-strikethrough': item.completed }">{{ item.title }}</div>
                  <div class="task-meta">{{ item.projectName || '独立会议' }} · {{ formatDate(item.meetingTime) }}</div>
                </div>
                <span class="layui-badge" :class="'layui-bg-' + item.statusClass">{{ item.status }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="layui-card">
          <div class="layui-card-header">
            <span>通知消息<span class="header-badge" v-if="notificationOverflowCount > 0">+{{ notificationOverflowCount }}</span></span>
            <div class="header-actions">
              <router-link to="/settings/notification" class="layui-btn layui-btn-sm">查看全部</router-link>
              <button class="layui-btn layui-btn-sm layui-btn-primary" v-if="notifications.length > 0" @click="markAllRead">全部已读</button>
            </div>
          </div>
          <div class="layui-card-body">
            <div v-if="visibleNotifications.length === 0" class="empty-state">
              <div class="empty-state-icon">🔔</div>
              <div class="empty-state-text">暂无通知</div>
            </div>
            <div class="notification-list" v-else>
              <div class="notification-item" v-for="item in visibleNotifications" :key="item.id" :class="['notification-item', { unread: !item.isRead }, item.color === 'danger' ? 'notif-danger' : '', item.color === 'warning' ? 'notif-warning' : '']" @click="handleNotificationClick(item)">
                <div class="notification-icon">{{ item.type === 'purchase' ? '📦' : '🔔' }}</div>
                <div class="notification-content">
                  <div class="notification-title">{{ item.title }}</div>
                  <div class="notification-text">{{ item.content }}</div>
                  <div class="notification-time">{{ formatTime(item.createTime) }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="layui-card">
          <div class="layui-card-header">
            <span>最近动态<span class="header-badge" v-if="announcementOverflowCount > 0">+{{ announcementOverflowCount }}</span></span>
            <div class="header-actions">
              <button class="layui-btn layui-btn-sm" @click="switchTab('activities')">查看全部</button>
            </div>
          </div>
          <div class="layui-card-body">
            <div v-if="visibleAnnouncements.length === 0" class="empty-state">
              <div class="empty-state-icon">📢</div>
              <div class="empty-state-text">暂无动态</div>
            </div>
            <div class="activity-list" v-else>
              <div class="activity-item" v-for="item in visibleAnnouncements" :key="item.id" @click="showAnnouncementDetail(item)">
                <div class="activity-avatar">📢</div>
                <div class="activity-content">
                  <div class="activity-text">
                    <span class="activity-title">{{ item.title }}</span>
                  </div>
                  <div class="activity-time">{{ formatTime(item.publishTime) }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="layui-card">
          <div class="layui-card-header">
            <span>快捷入口</span>
          </div>
          <div class="layui-card-body">
            <div class="quick-links">
              <div class="quick-link" @click="$router.push('/project/ledger')">
                <div class="quick-icon">📋</div>
                <div class="quick-text">项目台账</div>
              </div>
              <div class="quick-link" @click="$router.push('/document/category')">
                <div class="quick-icon">📁</div>
                <div class="quick-text">文档管理</div>
              </div>
              <div class="quick-link" @click="$router.push('/customer/demand')">
                <div class="quick-icon">📞</div>
                <div class="quick-text">客户需求</div>
              </div>
              <div class="quick-link" @click="$router.push('/cost/first-payment')">
                <div class="quick-icon">💳</div>
                <div class="quick-text">收款管理</div>
              </div>
              <div class="quick-link" @click="$router.push('/material/purchase')">
                <div class="quick-icon">📦</div>
                <div class="quick-text">物资采购</div>
              </div>
              <div class="quick-link" @click="$router.push('/project/tracking')">
                <div class="quick-icon">🎯</div>
                <div class="quick-text">项目追踪</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="activeTab === 'completed'" v-loading="loading">
      <div class="completed-header">
        <h3 class="completed-title">已完成任务</h3>
        <div class="completed-actions">
          <input v-model="completedSearch" placeholder="搜索任务..." class="layui-input" style="width: 200px;" @input="onCompletedSearch" />
        </div>
      </div>
      <div v-if="completedTasks.length === 0 && !completedSearch" class="empty-state">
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
                <tr v-for="item in filteredCompletedTasks" :key="item.id">
                  <td>{{ item.title }}</td>
                  <td>{{ item.projectName || '-' }}</td>
                  <td><span class="layui-badge" :class="'layui-badge-' + getPriorityClass(item.priority)">{{ item.priority || '普通' }}</span></td>
                  <td>{{ formatDate(item.completeTime) }}</td>
                  <td>
                    <button class="layui-btn layui-btn-xs" @click="handleEditCompletedTask(item)">编辑</button>
                    <span class="ct-gap"></span>
                    <button class="layui-btn layui-btn-xs layui-btn-danger" @click="handleDeleteCompletedTask(item)">删除</button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>

    <div class="notice-modal-mask" v-if="showCompletedTaskDialog" @click="showCompletedTaskDialog = false">
      <div class="notice-modal" @click.stop style="width: 480px;">
        <div class="notice-modal-header">
          <span>编辑已完成任务</span>
          <button class="notice-modal-close" @click="showCompletedTaskDialog = false">✕</button>
        </div>
        <div class="notice-modal-body">
          <div class="form-group">
            <label>任务标题</label>
            <input v-model="editCompletedTask.title" class="layui-input" placeholder="请输入任务标题" />
          </div>
          <div class="form-group">
            <label>优先级</label>
            <select v-model="editCompletedTask.priority" class="layui-input">
              <option value="普通">普通</option>
              <option value="重要">重要</option>
              <option value="紧急">紧急</option>
            </select>
          </div>
          <div class="form-group">
            <label>截止日期</label>
            <input v-model="editCompletedTask.deadline" type="date" class="layui-input" />
          </div>
          <div class="form-group">
            <label>任务描述</label>
            <textarea v-model="editCompletedTask.description" class="layui-textarea task-description-textarea" placeholder="请输入任务描述" rows="3"></textarea>
          </div>
          <div style="text-align: right; margin-top: 16px;">
            <button class="layui-btn layui-btn-primary" @click="showCompletedTaskDialog = false">取消</button>
            <button class="layui-btn" @click="handleSaveCompletedTask" :disabled="!editCompletedTask.title">保存</button>
          </div>
        </div>
      </div>
    </div>

    <div v-if="activeTab === 'meetings'" v-loading="loading">
      <div class="completed-header">
        <h3 class="completed-title">我的会议</h3>
        <div class="completed-actions">
          <select v-model="meetingStatusFilter" class="layui-input" style="width: 120px;" @change="handleMeetingFilterChange">
            <option value="">全部状态</option>
            <option value="待召开">待召开</option>
            <option value="进行中">进行中</option>
            <option value="已完成">已完成</option>
          </select>
          <input v-model="meetingSearch" placeholder="搜索会议标题..." class="layui-input" style="width: 180px;" @input="handleMeetingSearch" />
          <button class="layui-btn layui-btn-sm" @click="handleAddMeeting">+ 新增会议</button>
        </div>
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
                    <input type="checkbox" :checked="item.completed" @change="handleToggleMeetingInTable(item)" style="width:16px;height:16px;cursor:pointer;accent-color:var(--primary);" />
                    <span :style="{ color: item.completed ? '#5fb878' : '#999', fontSize: '12px', marginLeft: '4px' }">{{ item.completed ? '已完成' : '未完成' }}</span>
                  </td>
                  <td>
                    <button class="layui-btn layui-btn-xs" @click="showMeetingDetail(item)">查看</button>
                    <span class="ct-gap"></span>
                    <button class="layui-btn layui-btn-xs" @click="handleMeetingEdit(item)">编辑</button>
                    <span class="ct-gap"></span>
                    <button class="layui-btn layui-btn-xs layui-btn-danger" @click="handleMeetingDelete(item)">删除</button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>

          <div class="custom-pagination" v-if="meetingPagination.total > 0">
            <div class="pagination-info">
              共 <span class="text-primary">{{ meetingPagination.total }}</span> 条记录，每页
              <select class="page-size-select" v-model="meetingPagination.pageSize" @change="handleMeetingPageSizeChange">
                <option :value="10">10</option>
              </select>
              条
            </div>
            <div class="pagination-controls">
              <button class="page-btn" :disabled="meetingPagination.page <= 1" @click="goToMeetingPage(1)">«</button>
              <button class="page-btn" :disabled="meetingPagination.page <= 1" @click="goToMeetingPage(meetingPagination.page - 1)">‹</button>
              <button
                v-for="p in meetingVisiblePages"
                :key="p"
                class="page-btn"
                :class="{ active: p === meetingPagination.page, ellipsis: p === '...' }"
                :disabled="p === '...'"
                @click="p !== '...' && goToMeetingPage(p)">
                {{ p }}
              </button>
              <button class="page-btn" :disabled="meetingPagination.page >= meetingTotalPages" @click="goToMeetingPage(meetingPagination.page + 1)">›</button>
              <button class="page-btn" :disabled="meetingPagination.page >= meetingTotalPages" @click="goToMeetingPage(meetingTotalPages)">»</button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="activeTab === 'activities'" v-loading="loading">
      <div class="completed-header">
        <h3 class="completed-title">所有动态</h3>
        <div class="completed-actions">
          <input v-model="activitySearch" placeholder="搜索公告标题..." class="layui-input" style="width: 180px;" @input="handleActivitySearch" />
          <button class="layui-btn layui-btn-sm" @click="openPublishAnnouncementModal" v-if="isDepartmentManager">发布公告</button>
        </div>
      </div>
      <div v-if="allAnnouncements.length === 0" class="empty-state">
        <div class="empty-state-icon">📢</div>
        <div class="empty-state-text">暂无动态</div>
      </div>
      <div class="layui-card" v-else>
        <div class="layui-card-body">
          <div class="layui-table-wrap">
            <table class="layui-table">
              <thead>
                <tr>
                  <th>公告标题</th>
                  <th>发布时间</th>
                  <th>优先级</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="item in filteredAnnouncements" :key="item.id">
                  <td>{{ item.title }}</td>
                  <td>{{ formatTime(item.publishTime) }}</td>
                  <td><span class="layui-badge" :class="item.priority >= 2 ? 'layui-badge-danger' : (item.priority === 1 ? 'layui-badge-warning' : 'layui-badge-info')">{{ item.priority >= 2 ? '重要' : (item.priority === 1 ? '普通' : '一般') }}</span></td>
                  <td>
                    <button class="layui-btn layui-btn-xs" @click="showAnnouncementDetail(item)">查看</button>
                    <span class="ct-gap"></span>
                    <button class="layui-btn layui-btn-xs" @click="openEditAnnouncementModal(item)" v-if="isDepartmentManager">编辑</button>
                    <span class="ct-gap" v-if="isDepartmentManager"></span>
                    <button class="layui-btn layui-btn-xs layui-btn-danger" @click="handleDeleteAnnouncement(item)" v-if="isAdmin">删除</button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>

          <div class="custom-pagination" v-if="activityPagination.total > 0">
            <div class="pagination-info">
              共 <span class="text-primary">{{ activityPagination.total }}</span> 条记录，每页
              <select class="page-size-select" v-model="activityPagination.pageSize" @change="handleActivityPageSizeChange">
                <option :value="10">10</option>
                <option :value="20">20</option>
              </select>
              条
            </div>
            <div class="pagination-controls">
              <button class="page-btn" :disabled="activityPagination.page <= 1" @click="goToActivityPage(1)">«</button>
              <button class="page-btn" :disabled="activityPagination.page <= 1" @click="goToActivityPage(activityPagination.page - 1)">‹</button>
              <button
                v-for="p in activityVisiblePages"
                :key="p"
                class="page-btn"
                :class="{ active: p === activityPagination.page, ellipsis: p === '...' }"
                :disabled="p === '...'"
                @click="p !== '...' && goToActivityPage(p)">
                {{ p }}
              </button>
              <button class="page-btn" :disabled="activityPagination.page >= activityTotalPages" @click="goToActivityPage(activityPagination.page + 1)">›</button>
              <button class="page-btn" :disabled="activityPagination.page >= activityTotalPages" @click="goToActivityPage(activityTotalPages)">»</button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="activeTab === 'department'" v-loading="loading">
      <div class="stat-cards">
        <div class="stat-card">
          <div class="stat-card-icon teal">👥</div>
          <div class="stat-card-info">
            <div class="stat-card-num">{{ departmentStats.members }}</div>
            <div class="stat-card-label">部门成员</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-card-icon blue">📁</div>
          <div class="stat-card-info">
            <div class="stat-card-num">{{ departmentStats.runningProjects }}</div>
            <div class="stat-card-label">在运行项目</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-card-icon orange">💰</div>
          <div class="stat-card-info">
            <div class="stat-card-num">¥{{ formatMoney(departmentStats.monthBudget) }}</div>
            <div class="stat-card-label">本月预算</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-card-icon green">📈</div>
          <div class="stat-card-info">
            <div class="stat-card-num">{{ departmentStats.completionRate }}%</div>
            <div class="stat-card-label">项目完成率</div>
          </div>
        </div>
      </div>

      <div class="portal-grid">
        <div class="layui-card">
          <div class="layui-card-header">
            <span>部门项目概览</span>
            <div class="header-actions">
              <select v-model="deptProjectFilter" class="layui-input layui-input-sm" style="width: 100px;">
                <option value="">全部状态</option>
                <option value="进行中">进行中</option>
                <option value="已完成">已完成</option>
                <option value="已暂停">已暂停</option>
              </select>
            </div>
          </div>
          <div class="layui-card-body">
            <div v-if="filteredDeptProjects.length === 0" class="empty-state">
              <div class="empty-state-icon">📋</div>
              <div class="empty-state-text">暂无项目</div>
            </div>
            <div class="layui-table-wrap" v-else>
              <table class="layui-table">
                <thead>
                  <tr>
                    <th>项目名称</th>
                    <th>负责人</th>
                    <th>进度</th>
                    <th>状态</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="item in filteredDeptProjects" :key="item.id" @click="goToProject(item)" style="cursor: pointer;">
                    <td>{{ item.name }}</td>
                    <td>{{ item.leaderName || '-' }}</td>
                    <td>
                      <div class="progress-bar-inline">
                        <div class="progress-bar">
                          <div class="progress-value" :style="{ width: (item.progress || 0) + '%' }"></div>
                        </div>
                        <span>{{ item.progress || 0 }}%</span>
                      </div>
                    </td>
                    <td><span class="layui-badge" :class="'layui-badge-' + getStatusClass(item.status)">{{ item.status || '未知' }}</span></td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>

        <div class="layui-card">
          <div class="layui-card-header">
            <span>部门公告</span>
            <div class="header-actions">
              <button class="layui-btn layui-btn-sm" @click="openPublishAnnouncementModal" v-if="isDepartmentManager">发布公告</button>
            </div>
          </div>
          <div class="layui-card-body">
            <div v-if="notices.length === 0" class="empty-state">
              <div class="empty-state-icon">📢</div>
              <div class="empty-state-text">暂无公告</div>
            </div>
            <div class="notice-list" v-else>
              <div class="notice-item" v-for="item in notices" :key="item.id" @click="showNoticeDetail(item)">
                <div class="notice-icon" v-if="item.important">⭐</div>
                <div class="notice-content">
                  <div class="notice-title">{{ item.title }}</div>
                  <div class="notice-meta">
                    <span>{{ item.publishByName || '系统' }}</span>
                    <span>{{ formatTime(item.publishTime) }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="activeTab === 'admin'" v-loading="loading">
      <div class="stat-cards">
        <div class="stat-card">
          <div class="stat-card-icon teal">👥</div>
          <div class="stat-card-info">
            <div class="stat-card-num">{{ adminStats.totalUsers }}</div>
            <div class="stat-card-label">总用户数</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-card-icon blue">📁</div>
          <div class="stat-card-info">
            <div class="stat-card-num">{{ adminStats.totalProjects }}</div>
            <div class="stat-card-label">总项目数</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-card-icon orange">🏢</div>
          <div class="stat-card-info">
            <div class="stat-card-num">{{ adminStats.totalDepartments }}</div>
            <div class="stat-card-label">部门数量</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-card-icon green">📈</div>
          <div class="stat-card-info">
            <div class="stat-card-num">{{ adminStats.runningProjects }}</div>
            <div class="stat-card-label">进行中项目</div>
          </div>
        </div>
      </div>

      <div class="portal-grid">
        <div class="layui-card">
          <div class="layui-card-header">
            <span>全部项目</span>
            <router-link to="/project/ledger" class="layui-btn layui-btn-sm">查看全部</router-link>
          </div>
          <div class="layui-card-body">
            <div v-if="adminProjects.length === 0" class="empty-state">
              <div class="empty-state-icon">📋</div>
              <div class="empty-state-text">暂无项目</div>
            </div>
            <div class="layui-table-wrap" v-else>
              <table class="layui-table">
                <thead>
                  <tr>
                    <th>项目名称</th>
                    <th>部门</th>
                    <th>进度</th>
                    <th>状态</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="item in adminProjects" :key="item.id" @click="goToProject(item)" style="cursor: pointer;">
                    <td>{{ item.name }}</td>
                    <td>{{ item.deptName || '-' }}</td>
                    <td>
                      <div class="progress-bar-inline">
                        <div class="progress-bar">
                          <div class="progress-value" :style="{ width: (item.progress || 0) + '%' }"></div>
                        </div>
                        <span>{{ item.progress || 0 }}%</span>
                      </div>
                    </td>
                    <td><span class="layui-badge" :class="'layui-badge-' + getStatusClass(item.status)">{{ item.status || '未知' }}</span></td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>

        <div class="layui-card">
          <div class="layui-card-header">
            <span>部门概览</span>
            <router-link to="/settings/dept" class="layui-btn layui-btn-sm">管理部门</router-link>
          </div>
          <div class="layui-card-body">
            <div v-if="adminDepartments.length === 0" class="empty-state">
              <div class="empty-state-icon">🏢</div>
              <div class="empty-state-text">暂无部门</div>
            </div>
            <div class="dept-list" v-else>
              <div class="dept-item" v-for="item in adminDepartments" :key="item.id">
                <div class="dept-info">
                  <div class="dept-name">{{ item.name }}</div>
                  <div class="dept-code">{{ item.code }}</div>
                </div>
                <div class="dept-stats">
                  <div class="dept-stat">
                    <span class="dept-stat-num">{{ item.members }}</span>
                    <span class="dept-stat-label">成员</span>
                  </div>
                  <div class="dept-stat">
                    <span class="dept-stat-num">{{ item.projects }}</span>
                    <span class="dept-stat-label">项目</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="notice-modal-mask" v-if="showNoticeModal" @click="showNoticeModal = false">
      <div class="notice-modal" @click.stop>
        <div class="notice-modal-header">
          <span>{{ currentNotice.title }}</span>
          <button class="notice-modal-close" @click="showNoticeModal = false">✕</button>
        </div>
        <div class="notice-modal-body">
          <div class="notice-modal-meta">
            <span>发布部门：{{ currentNotice.publishByName || '系统' }}</span>
            <span>发布时间：{{ formatTime(currentNotice.publishTime) }}</span>
          </div>
          <div class="notice-modal-content">
            <p>{{ currentNotice.content }}</p>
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
            <input type="checkbox" :checked="tempSelectedParticipants.includes(u.name)" @change="toggleTempParticipant(u.name)" />
            {{ u.name }}
          </label>
          <div class="tag-dropdown-empty" v-if="currentParticipantOptions.length === 0" style="padding: 20px; text-align: center; color: #999;">暂无可选人员</div>
        </div>
        <div style="padding: 12px 16px; border-top: 1px solid var(--border-color); display: flex; justify-content: flex-end; gap: 8px;">
          <button class="layui-btn layui-btn-primary layui-btn-sm" @click="closeParticipantPicker">关闭</button>
          <button class="layui-btn layui-btn-sm" @click="confirmParticipantSelection">确定</button>
        </div>
      </div>
    </div>

    <div class="notice-modal-mask" v-if="showAddTaskDialog" @click="showAddTaskDialog = false">
      <div class="notice-modal" @click.stop style="width: 480px;">
        <div class="notice-modal-header">
          <span>添加待办任务</span>
          <button class="notice-modal-close" @click="showAddTaskDialog = false">✕</button>
        </div>
        <div class="notice-modal-body">
          <div class="form-group">
            <label>任务标题</label>
            <input v-model="newTask.title" class="layui-input" placeholder="请输入任务标题" />
          </div>
          <div class="form-group">
            <label>优先级</label>
            <select v-model="newTask.priority" class="layui-input">
              <option value="普通">普通</option>
              <option value="重要">重要</option>
              <option value="紧急">紧急</option>
            </select>
          </div>
          <div class="form-group">
            <label>截止日期</label>
            <input v-model="newTask.deadline" type="date" class="layui-input" />
          </div>
          <div class="form-group">
            <label>关联项目</label>
            <select v-model="newTask.projectId" class="layui-input">
              <option :value="null">无</option>
              <option v-for="p in allProjects" :key="p.id" :value="p.id">{{ p.name }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>任务描述</label>
            <textarea v-model="newTask.description" class="layui-textarea task-description-textarea" placeholder="请输入任务描述" rows="3"></textarea>
          </div>
          <div style="text-align: right; margin-top: 16px;">
            <button class="layui-btn layui-btn-primary" @click="showAddTaskDialog = false">取消</button>
            <button class="layui-btn" @click="handleAddTask" :disabled="!newTask.title">确定</button>
          </div>
        </div>
      </div>
    </div>

    <div class="notice-modal-mask" v-if="showEditTaskDialog" @click="showEditTaskDialog = false">
      <div class="notice-modal" @click.stop style="width: 480px;">
        <div class="notice-modal-header">
          <span>修改任务</span>
          <button class="notice-modal-close" @click="showEditTaskDialog = false">✕</button>
        </div>
        <div class="notice-modal-body">
          <div class="form-group">
            <label>任务标题</label>
            <input v-model="editTask.title" class="layui-input" placeholder="请输入任务标题" />
          </div>
          <div class="form-group">
            <label>状态</label>
            <select v-model="editTask.status" class="layui-input">
              <option value="待处理">待处理</option>
              <option value="进行中">进行中</option>
              <option value="已完成">已完成</option>
            </select>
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
            <label>关联项目</label>
            <select v-model="editTask.projectId" class="layui-input">
              <option :value="null">无</option>
              <option v-for="p in allProjects" :key="p.id" :value="p.id">{{ p.name }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>任务描述</label>
            <textarea v-model="editTask.description" class="layui-textarea task-description-textarea" placeholder="请输入任务描述" rows="3"></textarea>
          </div>
          <div style="text-align: right; margin-top: 16px;">
            <button class="layui-btn layui-btn-danger" @click="handleDeleteTask" style="float: left;">删除</button>
            <button class="layui-btn layui-btn-primary" @click="showEditTaskDialog = false">取消</button>
            <button class="layui-btn" @click="handleUpdateTask" :disabled="!editTask.title">保存</button>
          </div>
        </div>
      </div>
    </div>

    <div class="notice-modal-mask" v-if="showMeetingDialog" @click="handleCloseMeetingDialog">
      <div class="notice-modal" @click.stop style="width: 560px;">
        <div class="notice-modal-header">
          <span>{{ currentMeeting ? '会议详情' : '新增会议' }}</span>
          <button class="notice-modal-close" @click="handleCloseMeetingDialog">✕</button>
        </div>
        <div class="notice-modal-body">
          <div class="form-group">
            <label>会议标题 <span class="required">*</span></label>
            <input v-model="meetingForm.title" class="layui-input" placeholder="请输入会议标题" />
          </div>
          <div class="form-group">
            <label>关联项目</label>
            <select v-model="meetingForm.projectId" class="layui-input" @change="onMeetingProjectChange">
              <option :value="null">无</option>
              <option v-for="p in allProjects" :key="p.id" :value="p.id">{{ p.name }}</option>
            </select>
          </div>
          <div class="form-row">
            <div class="form-group" style="flex: 1;">
              <label>会议时间 <span class="required">*</span></label>
              <input v-model="meetingForm.meetingTime" type="datetime-local" class="layui-input" />
            </div>
            <div class="form-group" style="flex: 1;">
              <label>会议地点</label>
              <input v-model="meetingForm.location" class="layui-input" placeholder="请输入会议地点" />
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
            <textarea v-model="meetingForm.content" class="layui-textarea task-description-textarea" placeholder="请输入会议内容摘要" rows="3"></textarea>
          </div>
          <div class="form-group" v-if="currentMeeting">
            <label>会议状态</label>
            <select v-model="meetingForm.status" class="layui-input">
              <option value="待召开">待召开</option>
              <option value="进行中">进行中</option>
              <option value="已完成">已完成</option>
            </select>
          </div>
          <div class="form-group">
            <label>会议结论/纪要</label>
            <textarea v-model="meetingForm.conclusion" class="layui-textarea task-description-textarea" placeholder="请输入会议结论或纪要" rows="3"></textarea>
          </div>
          <div style="text-align: right; margin-top: 16px;">
            <button class="layui-btn layui-btn-danger" v-if="currentMeeting" @click="handleDeleteMeeting" style="float: left;">删除</button>
            <button class="layui-btn layui-btn-primary" @click="handleCloseMeetingDialog">关闭</button>
            <button class="layui-btn" @click="handleSaveMeeting" :disabled="!meetingForm.title || !meetingForm.meetingTime">保存</button>
          </div>
        </div>
      </div>
    </div>

    <div class="notice-modal-mask" v-if="showAnnouncementModal" @click="showAnnouncementModal = false">
      <div class="notice-modal" @click.stop style="width: 560px;">
        <div class="notice-modal-header">
          <span>{{ announcementForm.id ? '编辑公告' : '发布公告' }}</span>
          <button class="notice-modal-close" @click="showAnnouncementModal = false">✕</button>
        </div>
        <div class="notice-modal-body">
          <div class="form-group">
            <label>公告标题 <span class="required">*</span></label>
            <input v-model="announcementForm.title" class="layui-input" placeholder="请输入公告标题" />
          </div>
          <div class="form-group">
            <label>公告内容 <span class="required">*</span></label>
            <textarea v-model="announcementForm.content" class="layui-textarea task-description-textarea" placeholder="请输入公告内容" rows="5"></textarea>
          </div>
          <div class="form-row">
            <div class="form-group" style="flex: 1;">
              <label>优先级</label>
              <select v-model="announcementForm.priority" class="layui-input">
                <option :value="0">一般</option>
                <option :value="1">普通</option>
                <option :value="2">重要</option>
              </select>
            </div>
            <div class="form-group" style="flex: 1;">
              <label>公告类型</label>
              <select v-model="announcementForm.type" class="layui-input">
                <option value="通知">通知</option>
                <option value="公告">公告</option>
                <option value="制度">制度</option>
              </select>
            </div>
          </div>
          <div style="text-align: right; margin-top: 16px;">
            <button class="layui-btn layui-btn-primary" @click="showAnnouncementModal = false">取消</button>
            <button class="layui-btn" @click="handleSaveAnnouncement" :disabled="!announcementForm.title || !announcementForm.content">保存</button>
          </div>
        </div>
      </div>
    </div>

    <div class="notice-modal-mask" v-if="showAnnouncementDetailModal" @click="showAnnouncementDetailModal = false">
      <div class="notice-modal" @click.stop style="width: 560px;">
        <div class="notice-modal-header">
          <span>{{ currentAnnouncementDetail.title }}</span>
          <button class="notice-modal-close" @click="showAnnouncementDetailModal = false">✕</button>
        </div>
        <div class="notice-modal-body">
          <div class="notice-modal-meta">
            <span>发布时间：{{ formatTime(currentAnnouncementDetail.publishTime) }}</span>
            <span>优先级：{{ currentAnnouncementDetail.priority >= 2 ? '重要' : (currentAnnouncementDetail.priority === 1 ? '普通' : '一般') }}</span>
          </div>
          <div class="notice-modal-content">
            <p>{{ currentAnnouncementDetail.content }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapState } from 'vuex'
import eventBus from '@/utils/eventBus'
import {
  getPersonalStats,
  getPersonalProjects,
  getPersonalTasks,
  getCompletedTasks,
  getDepartmentStats,
  getDepartmentProjects,
  getNotices,
  toggleTask,
  addTask,
  updateTask,
  deleteTask,
  getAdminStats,
  getAdminProjects,
  getAdminDepartments,
  getMeetingPage,
  getCompletedMeetings,
  getMeetingById,
  addMeeting,
  updateMeeting,
  deleteMeeting,
  getProjectList,
  getMonthActiveMeetings,
  getMeetingMonthStats,
  getMeetingDeptUsers,
  toggleMeetingComplete,
  getProjectMembers,
  getNotificationUnread,
  markNotificationRead,
  markAllNotificationRead,
  getAnnouncementPage,
  createAnnouncement,
  updateAnnouncement,
  deleteAnnouncement
} from '@/api'

export default {
  name: 'Portal',
  data() {
    return {
      activeTab: 'personal',
      loading: false,
      projectFilter: '',
      taskFilter: '',
      deptProjectFilter: '',
      completedSearch: '',
      completedTasks: [],
      showCompletedTaskDialog: false,
      editCompletedTask: {
        id: null,
        title: '',
        priority: '普通',
        deadline: '',
        description: ''
      },
      showNoticeModal: false,
      currentNotice: {},
      showAddTaskDialog: false,
      showEditTaskDialog: false,
      editTask: {
        id: null,
        title: '',
        description: '',
        priority: '普通',
        status: '待处理',
        deadline: '',
        projectId: null
      },
      newTask: {
        title: '',
        priority: '普通',
        deadline: '',
        projectId: null,
        description: ''
      },
      personalStats: {
        runningProjects: 0,
        completedTasks: 0,
        pendingTasks: 0,
        meetings: 0
      },
      personalProjects: [],
      personalTasks: [],
      activities: [],
      notifications: [],
      departmentStats: {
        members: 0,
        runningProjects: 0,
        monthBudget: 0,
        completionRate: 0
      },
      departmentProjects: [],
      notices: [],
      adminStats: {
        totalUsers: 0,
        totalProjects: 0,
        totalDepartments: 0,
        runningProjects: 0,
        pendingTasks: 0
      },
      adminProjects: [],
      adminDepartments: [],
      meetingSearch: '',
      meetingStatusFilter: '',
      meetings: [],
      meetingPagination: { page: 1, pageSize: 10, total: 0 },
      allProjects: [],
      meetingMonthStats: { total: 0, completed: 0 },
      monthActiveMeetings: [],
      showMeetingDialog: false,
      currentMeeting: null,
      showParticipantPicker: false,
      tempSelectedParticipants: [],
      deptUsers: [],
      projectMemberUsers: [],
      meetingForm: {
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
      },
      announcements: [],
      allAnnouncements: [],
      activitySearch: '',
      activityPagination: { page: 1, pageSize: 10, total: 0 },
      showAnnouncementModal: false,
      showAnnouncementDetailModal: false,
      currentAnnouncementDetail: {},
      announcementForm: {
        id: null,
        title: '',
        content: '',
        type: '公告',
        priority: 1,
        important: 0
      }
    }
  },
  computed: {
    ...mapState('user', ['userInfo']),
    userRole() {
      return this.userInfo?.roles?.[0] || 'staff'
    },
    isAdmin() {
      return this.userRole === 'admin'
    },
    isDepartmentManager() {
      return this.userRole === 'departmentmanager' || this.userRole === 'admin'
    },
    isProjectManager() {
      return this.userRole === 'projectmanager' || this.userRole === 'departmentmanager' || this.userRole === 'admin'
    },
    filteredProjects() {
      if (!this.projectFilter) return this.personalProjects
      return this.personalProjects.filter(p => p.status === this.projectFilter)
    },
    visibleProjects() {
      return this.filteredProjects.slice(0, 5)
    },
    projectOverflowCount() {
      return Math.max(0, this.filteredProjects.length - 5)
    },
    visibleMonthMeetings() {
      return this.monthActiveMeetings
    },
    visibleMonthMeetingsLimited() {
      return this.monthActiveMeetings.slice(0, 5)
    },
    meetingOverflowCount() {
      return Math.max(0, this.monthActiveMeetings.length - 5)
    },
    visibleNotifications() {
      return this.notifications.slice(0, 5)
    },
    notificationOverflowCount() {
      return Math.max(0, this.notifications.length - 5)
    },
    visibleAnnouncements() {
      return this.announcements.slice(0, 5)
    },
    announcementOverflowCount() {
      return Math.max(0, this.announcements.length - 5)
    },
    filteredTasks() {
      if (!this.taskFilter) return this.personalTasks
      return this.personalTasks.filter(t => t.priority === this.taskFilter)
    },
    filteredDeptProjects() {
      if (!this.deptProjectFilter) return this.departmentProjects
      return this.departmentProjects.filter(p => p.status === this.deptProjectFilter)
    },
    filteredCompletedTasks() {
      if (!this.completedSearch) return this.completedTasks
      const search = this.completedSearch.toLowerCase()
      return this.completedTasks.filter(t =>
        t.title && t.title.toLowerCase().includes(search)
      )
    },
    filteredMeetings() {
      if (!this.meetingSearch) return this.meetings
      const search = this.meetingSearch.toLowerCase()
      return this.meetings.filter(m =>
        m.title && m.title.toLowerCase().includes(search)
      )
    },
    selectedParticipantNames() {
      if (!this.meetingForm.participants) return []
      return this.meetingForm.participants.split('；').filter(n => n.trim())
    },
    currentParticipantOptions() {
      if (this.meetingForm.projectId && this.projectMemberUsers.length > 0) {
        return this.projectMemberUsers
      }
      return this.deptUsers
    },
    meetingTotalPages() {
      return Math.ceil(this.meetingPagination.total / this.meetingPagination.pageSize) || 1
    },
    meetingVisiblePages() {
      const total = this.meetingTotalPages
      const current = this.meetingPagination.page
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
    filteredAnnouncements() {
      if (!this.activitySearch) return this.allAnnouncements
      const search = this.activitySearch.toLowerCase()
      return this.allAnnouncements.filter(a =>
        a.title && a.title.toLowerCase().includes(search)
      )
    },
    activityTotalPages() {
      return Math.ceil(this.activityPagination.total / this.activityPagination.pageSize) || 1
    },
    activityVisiblePages() {
      const total = this.activityTotalPages
      const current = this.activityPagination.page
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
    this.loadNotifications()
    this.loadAnnouncements()
    eventBus.$on('meeting-complete-toggled', this.handleMeetingCompleteToggled)
  },
  beforeDestroy() {
    eventBus.$off('meeting-complete-toggled', this.handleMeetingCompleteToggled)
  },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const [statsRes, projectsRes, tasksRes, meetingStatsRes, monthMeetingsRes] = await Promise.all([
          getPersonalStats(),
          getPersonalProjects(),
          getPersonalTasks(),
          getMeetingMonthStats(),
          getMonthActiveMeetings({ page: 1, size: 50 })
        ])
        if (statsRes.code === 0) this.personalStats = statsRes.data || {}
        if (projectsRes.code === 0) this.personalProjects = projectsRes.data || []
        if (tasksRes.code === 0) this.personalTasks = tasksRes.data || []
        if (meetingStatsRes.code === 0) this.meetingMonthStats = meetingStatsRes.data || { total: 0, completed: 0 }
        if (monthMeetingsRes.code === 0) this.monthActiveMeetings = monthMeetingsRes.data.records || []
      } catch (error) {
        console.error('加载个人门户数据失败:', error)
      }
      this.loading = false
    },
    async loadAnnouncements() {
      try {
        const res = await getAnnouncementPage({ page: 1, size: 100 })
        if (res.code === 0) {
          this.announcements = res.data.records || []
        }
      } catch (error) {
        console.error('加载公告失败:', error)
      }
    },
    async loadDepartmentData() {
      this.loading = true
      try {
        const [statsRes, projectsRes, noticesRes] = await Promise.all([
          getDepartmentStats(),
          getDepartmentProjects(),
          getNotices()
        ])
        if (statsRes.code === 0) this.departmentStats = statsRes.data || {}
        if (projectsRes.code === 0) this.departmentProjects = projectsRes.data || []
        if (noticesRes.code === 0) {
          this.notices = (noticesRes.data || []).map(a => ({
            id: a.id,
            title: a.title,
            content: a.content,
            important: a.important || 0,
            publishTime: a.publishTime,
            publishByName: '系统'
          }))
        }
      } catch (error) {
        console.error('加载部门门户数据失败:', error)
      }
      this.loading = false
    },
    async loadAdminData() {
      if (!this.isAdmin) {
        this.$message.error('权限不足，仅管理员可访问')
        this.activeTab = 'personal'
        return
      }
      this.loading = true
      try {
        const [statsRes, projectsRes, deptsRes] = await Promise.all([
          getAdminStats(),
          getAdminProjects(),
          getAdminDepartments()
        ])
        if (statsRes.code === 0) this.adminStats = statsRes.data || {}
        if (projectsRes.code === 0) this.adminProjects = projectsRes.data || []
        if (deptsRes.code === 0) this.adminDepartments = deptsRes.data || []
      } catch (error) {
        console.error('加载管理员门户数据失败:', error)
      }
      this.loading = false
    },
    async switchTab(tab) {
      if (tab === 'admin' && !this.isAdmin) {
        this.$message.error('权限不足，仅管理员可访问')
        return
      }
      if (tab === 'department' && !this.isDepartmentManager) {
        this.$message.error('权限不足，仅部门主管及以上可访问')
        return
      }
      this.activeTab = tab
      if (tab === 'department' && this.departmentStats.members === 0) {
        await this.loadDepartmentData()
      }
      if (tab === 'admin' && this.adminStats.totalProjects === 0) {
        await this.loadAdminData()
      }
      if (tab === 'completed' && this.completedTasks.length === 0) {
        await this.loadCompletedTasks()
      }
      if (tab === 'meetings') {
        await this.loadMeetings()
        if (this.allProjects.length === 0) {
          await this.loadAllProjects()
        }
        if (this.deptUsers.length === 0) {
          await this.loadDeptUsers()
        }
      }
      if (tab === 'activities') {
        await this.loadActivityPage()
      }
    },
    async loadCompletedTasks() {
      this.loading = true
      try {
        const res = await getCompletedTasks()
        if (res.code === 0) {
          this.completedTasks = res.data || []
        }
      } catch (error) {
        console.error('加载已完成任务失败:', error)
      }
      this.loading = false
    },
    async refreshData() {
      if (this.activeTab === 'personal') {
        await this.loadData()
      } else if (this.activeTab === 'department') {
        await this.loadDepartmentData()
      } else if (this.activeTab === 'admin') {
        await this.loadAdminData()
      } else if (this.activeTab === 'completed') {
        await this.loadCompletedTasks()
      } else if (this.activeTab === 'meetings') {
        await this.loadMeetings()
      }
    },
    async handleToggleTask(task) {
      const originalStatus = task.status
      task.status = task.status === '已完成' ? '进行中' : '已完成'
      try {
        await toggleTask(task.id)
      } catch (error) {
        task.status = originalStatus
        this.$message.error('操作失败')
      }
    },
    async handleAddMeetingFromCard() {
      if (this.allProjects.length === 0) {
        await this.loadAllProjects()
      }
      if (this.deptUsers.length === 0) {
        await this.loadDeptUsers()
      }
      this.currentMeeting = null
      this.meetingForm = {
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
      this.showMeetingDialog = true
    },
    handleMeetingCompleteToggled({ meetingId, completed }) {
      const monthMeeting = this.monthActiveMeetings.find(m => m.id === meetingId)
      if (monthMeeting) {
        monthMeeting.completed = completed
      }
      const tabMeeting = this.meetings.find(m => m.id === meetingId)
      if (tabMeeting) {
        tabMeeting.completed = completed
      }
    },
    async handleToggleMeeting(meeting) {
      const prevCompleted = meeting.completed
      meeting.completed = !meeting.completed
      try {
        await toggleMeetingComplete(meeting.id)
        eventBus.$emit('meeting-complete-toggled', { meetingId: meeting.id, completed: meeting.completed })
      } catch (error) {
        meeting.completed = prevCompleted
      }
    },
    async handleToggleMeetingInTable(meeting) {
      const prevCompleted = meeting.completed
      meeting.completed = !meeting.completed
      try {
        await toggleMeetingComplete(meeting.id)
        eventBus.$emit('meeting-complete-toggled', { meetingId: meeting.id, completed: meeting.completed })
        this.$message.success(meeting.completed ? '会议标记为已完成' : '已取消完成标记')
      } catch (error) {
        meeting.completed = prevCompleted
      }
    },
    async refreshMeetingData() {
      try {
        const [statsRes, meetingsRes] = await Promise.all([
          getMeetingMonthStats(),
          getMonthActiveMeetings({ page: 1, size: 50 })
        ])
        if (statsRes.code === 0) this.meetingMonthStats = statsRes.data || { total: 0, completed: 0 }
        if (meetingsRes.code === 0) this.monthActiveMeetings = meetingsRes.data.records || []
      } catch (error) {
        console.error('刷新会议数据失败:', error)
      }
    },
    async handleOpenAddTask() {
      if (this.allProjects.length === 0) {
        await this.loadAllProjects()
      }
      this.showAddTaskDialog = true
    },
    async handleAddTask() {
      if (!this.newTask.title) {
        this.$message.warning('请输入任务标题')
        return
      }
      try {
        await addTask(this.newTask)
        this.showAddTaskDialog = false
        this.newTask = {
          title: '',
          priority: '普通',
          deadline: '',
          projectId: null,
          description: ''
        }
        await this.loadData()
        this.$message.success('添加成功')
      } catch (error) {
        this.$message.error('添加失败')
      }
    },
    filterByStat(type) {
      if (type === 'project') {
        this.activeTab = 'personal'
      } else if (type === 'task') {
        this.activeTab = 'personal'
      }
    },
    goToProject(project) {
      this.$router.push('/project/ledger')
    },
    handleEditCompletedTask(task) {
      this.editCompletedTask = {
        id: task.id,
        title: task.title || '',
        priority: task.priority || '普通',
        deadline: task.deadline || '',
        description: task.description || ''
      }
      this.showCompletedTaskDialog = true
    },
    async handleSaveCompletedTask() {
      if (!this.editCompletedTask.title) {
        this.$message.warning('请输入任务标题')
        return
      }
      try {
        await updateTask(this.editCompletedTask.id, this.editCompletedTask)
        this.showCompletedTaskDialog = false
        await this.loadCompletedTasks()
        this.$message.success('保存成功')
      } catch (error) {
        this.$message.error('保存失败')
      }
    },
    async handleDeleteCompletedTask(task) {
      try {
        await this.$confirm('确定要删除这个任务吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteTask(task.id)
        await this.loadCompletedTasks()
        this.$message.success('删除成功')
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败')
        }
      }
    },
    onCompletedSearch() {
    },
    async handleTaskClick(task) {
      if (this.allProjects.length === 0) {
        await this.loadAllProjects()
      }
      this.editTask = {
        id: task.id,
        title: task.title || '',
        description: task.description || '',
        priority: task.priority || '普通',
        status: task.status || '待处理',
        deadline: task.deadline || '',
        projectId: task.projectId || null
      }
      this.showEditTaskDialog = true
    },
    async handleUpdateTask() {
      if (!this.editTask.title) {
        this.$message.warning('请输入任务标题')
        return
      }
      try {
        await updateTask(this.editTask.id, this.editTask)
        this.showEditTaskDialog = false
        await this.loadData()
        this.$message.success('更新成功')
      } catch (error) {
        this.$message.error('更新失败')
      }
    },
    async handleDeleteTask() {
      try {
        await this.$confirm('确定要删除这个任务吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteTask(this.editTask.id)
        this.showEditTaskDialog = false
        await this.loadData()
        this.$message.success('删除成功')
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败')
        }
      }
    },
    showNoticeDetail(notice) {
      this.currentNotice = notice
      this.showNoticeModal = true
    },
    formatMoney(value) {
      if (!value) return '0'
      if (value >= 10000) {
        return (value / 10000).toFixed(1) + '万'
      }
      return value.toLocaleString()
    },
    formatDate(date) {
      if (!date) return '-'
      if (typeof date === 'string') return date
      const d = new Date(date)
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
    },
    formatTime(time) {
      if (!time) return '-'
      if (typeof time === 'string') return time
      const d = new Date(time)
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
    },
    async loadNotifications() {
      try {
        const notifyRes = await getNotificationUnread()
        this.notifications = (notifyRes.code === 0 ? notifyRes.data : []) || []
      } catch (e) {
        console.error('加载通知失败:', e)
      }
    },
    async handleNotificationClick(item) {
      if (!item.isRead) {
        try {
          await markNotificationRead(item.id)
          item.isRead = true
        } catch (e) {}
      }
      if (item.type === 'purchase' && item.relatedId) {
        this.$router.push('/material/purchase')
      }
    },
    async markAllRead() {
      try {
        await markAllNotificationRead()
        this.notifications.forEach(n => n.isRead = true)
        this.$message.success('已全部标记为已读')
      } catch (e) {
        this.$message.error('操作失败')
      }
    },
    async loadActivityPage() {
      this.loading = true
      try {
        const res = await getAnnouncementPage({
          page: this.activityPagination.page,
          size: this.activityPagination.pageSize
        })
        if (res.code === 0) {
          this.allAnnouncements = res.data.records || []
          this.activityPagination.total = res.data.total || 0
        }
      } catch (error) {
        console.error('加载公告列表失败:', error)
      }
      this.loading = false
    },
    goToActivityPage(page) {
      if (page >= 1 && page <= this.activityTotalPages) {
        this.activityPagination.page = page
        this.loadActivityPage()
      }
    },
    handleActivityPageSizeChange() {
      this.activityPagination.page = 1
      this.loadActivityPage()
    },
    handleActivitySearch() {
      this.activityPagination.page = 1
      this.loadActivityPage()
    },
    openPublishAnnouncementModal() {
      this.announcementForm = {
        id: null,
        title: '',
        content: '',
        type: '公告',
        priority: 1,
        important: 0
      }
      this.showAnnouncementModal = true
    },
    openEditAnnouncementModal(item) {
      this.announcementForm = {
        id: item.id,
        title: item.title,
        content: item.content,
        type: item.type || '公告',
        priority: item.priority || 1,
        important: item.important || 0
      }
      this.showAnnouncementModal = true
    },
    showAnnouncementDetail(item) {
      this.currentAnnouncementDetail = item
      this.showAnnouncementDetailModal = true
    },
    async handleSaveAnnouncement() {
      if (!this.announcementForm.title || !this.announcementForm.content) {
        this.$message.warning('请填写完整信息')
        return
      }
      try {
        const data = {
          ...this.announcementForm,
          publishTime: new Date().toISOString()
        }
        if (this.announcementForm.id) {
          await updateAnnouncement(data)
          this.$message.success('修改成功')
        } else {
          await createAnnouncement(data)
          this.$message.success('发布成功')
        }
        this.showAnnouncementModal = false
        await this.loadAnnouncements()
        if (this.activeTab === 'activities') {
          await this.loadActivityPage()
        }
      } catch (error) {
        this.$message.error(this.announcementForm.id ? '修改失败' : '发布失败')
      }
    },
    async handleDeleteAnnouncement(item) {
      try {
        await this.$confirm('确定要删除这条公告吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteAnnouncement(item.id)
        this.$message.success('删除成功')
        await this.loadAnnouncements()
        if (this.activeTab === 'activities') {
          await this.loadActivityPage()
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败')
        }
      }
    },
    getStatusClass(status) {
      const statusMap = {
        '进行中': 'primary',
        '已完成': 'success',
        '已暂停': 'warn',
        '已终止': 'danger'
      }
      return statusMap[status] || 'info'
    },
    async loadMeetings() {
      this.loading = true
      try {
        const params = {
          page: this.meetingPagination.page,
          size: this.meetingPagination.pageSize
        }
        if (this.meetingStatusFilter) {
          params.status = this.meetingStatusFilter
        }
        const res = await getMeetingPage(params)
        if (res.code === 0) {
          this.meetings = res.data.records || []
          this.meetingPagination.total = res.data.total || 0
        }
      } catch (error) {
        console.error('加载会议列表失败:', error)
      }
      this.loading = false
    },
    goToMeetingPage(page) {
      if (page >= 1 && page <= this.meetingTotalPages) {
        this.meetingPagination.page = page
        this.loadMeetings()
      }
    },
    handleMeetingPageSizeChange() {
      this.meetingPagination.page = 1
      this.loadMeetings()
    },
    handleMeetingFilterChange() {
      this.meetingPagination.page = 1
      this.loadMeetings()
    },
    handleMeetingSearch() {
      this.meetingPagination.page = 1
      this.loadMeetings()
    },
    handleMeetingEdit(item) {
      this.currentMeeting = item
      if (this.deptUsers.length === 0) {
        this.loadDeptUsers()
      }
      this.meetingForm = {
        id: item.id,
        title: item.title,
        projectId: item.projectId,
        content: item.content,
        meetingTime: item.meetingTime ? this.formatDateTimeInput(item.meetingTime) : '',
        location: item.location,
        participants: item.participants,
        hostId: item.hostId,
        status: item.status,
        conclusion: item.conclusion
      }
      if (this.meetingForm.projectId) {
        this.loadProjectMembers(this.meetingForm.projectId)
      } else {
        this.projectMemberUsers = []
      }
      this.showMeetingDialog = true
    },
    async handleMeetingDelete(item) {
      try {
        await this.$confirm('确定要删除这个会议吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteMeeting(item.id)
        await this.loadMeetings()
        this.$message.success('删除成功')
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败')
        }
      }
    },
    async toggleParticipant(name) {
      const names = this.selectedParticipantNames
      const idx = names.indexOf(name)
      if (idx >= 0) {
        names.splice(idx, 1)
      } else {
        names.push(name)
      }
      this.meetingForm.participants = names.join('；')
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
      this.meetingForm.participants = this.tempSelectedParticipants.join('；')
      this.showParticipantPicker = false
    },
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
    onMeetingProjectChange() {
      if (this.meetingForm.projectId) {
        this.loadProjectMembers(this.meetingForm.projectId)
      } else {
        this.projectMemberUsers = []
      }
      this.meetingForm.participants = ''
    },
    async loadAllProjects() {
      try {
        const res = await getProjectList()
        if (res.code === 0) {
          this.allProjects = res.data || []
        }
      } catch (error) {
        console.error('加载项目列表失败:', error)
      }
    },
    showMeetingDetail(meeting) {
      this.currentMeeting = meeting
      this.meetingForm = {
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
      this.showMeetingDialog = true
      this.showParticipantDropdown = false
    },
    async handleAddMeeting() {
      this.currentMeeting = null
      if (this.deptUsers.length === 0) {
        await this.loadDeptUsers()
      }
      this.meetingForm = {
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
      this.showMeetingDialog = true
    },
    async handleSaveMeeting() {
      if (!this.meetingForm.title) {
        this.$message.warning('请输入会议标题')
        return
      }
      if (!this.meetingForm.meetingTime) {
        this.$message.warning('请选择会议时间')
        return
      }
      try {
        const data = {
          ...this.meetingForm,
          meetingTime: this.meetingForm.meetingTime ? new Date(this.meetingForm.meetingTime).toISOString() : null
        }
        if (this.meetingForm.id) {
          await updateMeeting(data)
          this.$message.success('保存成功')
        } else {
          await addMeeting(data)
          this.$message.success('新增成功')
        }
        this.showMeetingDialog = false
        await this.loadMeetings()
      } catch (error) {
        this.$message.error(this.meetingForm.id ? '保存失败' : '新增失败')
      }
    },
    async handleDeleteMeeting() {
      try {
        await this.$confirm('确定要删除这个会议吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteMeeting(this.meetingForm.id)
        this.showMeetingDialog = false
        await this.loadMeetings()
        this.$message.success('删除成功')
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败')
        }
      }
    },
    handleCloseMeetingDialog() {
      this.showMeetingDialog = false
      this.currentMeeting = null
    },
    formatDateTimeInput(date) {
      if (!date) return ''
      if (typeof date === 'string') date = new Date(date)
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}T${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
    },
    getPriorityClass(priority) {
      const priorityMap = {
        '紧急': 'danger',
        '重要': 'warning',
        '普通': 'info'
      }
      return priorityMap[priority] || 'info'
    }
  }
}
</script>

<style scoped>
.portal-page {
  padding-bottom: 40px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-color);
}

.header-actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

.portal-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.stat-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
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
  cursor: pointer;
  transition: all 0.2s;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.12);
}

.stat-card-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #fff;
}

.stat-card-icon.teal { background: var(--primary); }
.stat-card-icon.blue { background: #2196f3; }
.stat-card-icon.orange { background: #ff9800; }
.stat-card-icon.green { background: #4caf50; }

.stat-card-info { flex: 1; }
.stat-card-num { font-size: 26px; font-weight: 700; color: var(--text-color); }
.stat-card-label { font-size: 13px; color: var(--text-muted); margin-top: 2px; }

.meeting-stat-card {
  position: relative;
}

.stat-card-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  display: flex;
  align-items: center;
  gap: 2px;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.stat-card-badge.completed {
  background: #e8f5e9;
  color: #388e3c;
}

.badge-icon {
  font-size: 11px;
}

.badge-num {
  font-size: 13px;
}

.text-strikethrough {
  text-decoration: line-through;
  color: var(--text-muted);
}

.project-list, .task-list, .activity-list, .notice-list, .dept-list, .notification-list {
  display: flex;
  flex-direction: column;
}

.project-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid var(--border-color);
  cursor: pointer;
  transition: background 0.2s;
}

.project-item:hover {
  background: var(--primary-light);
  margin: 0 -20px;
  padding: 12px 20px;
}

.project-item:last-child { border-bottom: none; }

.project-name {
  flex: 1;
  font-size: 14px;
  color: var(--text-color);
}

.project-progress {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 120px;
}

.progress-bar {
  flex: 1;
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

.progress-text {
  font-size: 12px;
  color: var(--text-muted);
  width: 35px;
  text-align: right;
}

.progress-bar-inline {
  display: flex;
  align-items: center;
  gap: 8px;
}

.progress-bar-inline .progress-bar {
  width: 80px;
}

.progress-bar-inline span {
  font-size: 12px;
}

.task-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid var(--border-color);
  transition: opacity 0.2s;
}

.task-item:last-child { border-bottom: none; }

.task-item.completed {
  opacity: 0.6;
}

.task-item.completed .task-title {
  text-decoration: line-through;
  color: var(--text-muted);
}

.task-check input {
  width: 18px;
  height: 18px;
  cursor: pointer;
  accent-color: var(--primary);
}

.task-content {
  flex: 1;
  cursor: pointer;
}

.task-title {
  font-size: 14px;
  color: var(--text-color);
  transition: all 0.2s;
}

.task-meta {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 2px;
}

.task-description {
  font-size: 12px;
  color: var(--text-color);
  margin-top: 4px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.task-description-textarea {
  width: 100%;
  min-height: 80px;
  max-height: 200px;
  resize: vertical;
  overflow-x: hidden;
}

.completed-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.completed-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-color);
}

.completed-actions {
  display: flex;
  gap: 12px;
}

.completed-task-list {
  background: #fff;
  border-radius: var(--radius);
  box-shadow: var(--shadow);
}

.completed-task-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-color);
  cursor: pointer;
  transition: background 0.2s;
}

.completed-task-item:hover {
  background: var(--primary-light);
}

.completed-task-item:last-child {
  border-bottom: none;
}

.completed-task-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #e8f5e9;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
}

.completed-task-content {
  flex: 1;
}

.completed-task-title {
  font-size: 14px;
  color: var(--text-color);
}

.completed-task-meta {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 2px;
}

.activity-item {
  display: flex;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid var(--border-color);
}

.activity-item:last-child { border-bottom: none; }

.notification-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  border-radius: 6px;
  cursor: pointer;
  transition: background 0.2s;
}
.notification-item:hover { background: #f5f5f5; }
.notification-item.unread { background: rgba(0, 150, 136, 0.05); }
.notification-item.unread:hover { background: rgba(0, 150, 136, 0.1); }
.notification-item.notif-danger { background: rgba(255, 87, 34, 0.08) !important; }
.notification-item.notif-danger:hover { background: rgba(255, 87, 34, 0.14) !important; }
.notification-item.notif-warning { background: rgba(255, 152, 0, 0.08) !important; }
.notification-item.notif-warning:hover { background: rgba(255, 152, 0, 0.14) !important; }
.notification-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  background: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
}
.notification-content { flex: 1; min-width: 0; }
.notification-title { font-size: 14px; font-weight: 600; color: var(--text-color); margin-bottom: 4px; }
.notification-text { font-size: 13px; color: var(--text-muted); margin-bottom: 4px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.notification-time { font-size: 12px; color: #999; }

.activity-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: var(--primary);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  flex-shrink: 0;
}

.activity-content { flex: 1; }

.activity-text {
  font-size: 13px;
  color: var(--text-color);
}

.activity-user {
  font-weight: 600;
  color: var(--primary);
}

.activity-target {
  color: var(--primary);
}

.activity-time {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 2px;
}

.quick-links {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.quick-link {
  text-align: center;
  padding: 16px 8px;
  border-radius: var(--radius);
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid var(--border-color);
}

.quick-link:hover {
  background: var(--primary-light);
  border-color: var(--primary);
}

.quick-icon {
  font-size: 24px;
  margin-bottom: 8px;
}

.quick-text {
  font-size: 13px;
  color: var(--text-color);
}

.notice-item {
  display: flex;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid var(--border-color);
  cursor: pointer;
  transition: background 0.2s;
}

.notice-item:hover {
  background: var(--primary-light);
  margin: 0 -20px;
  padding: 12px 20px;
}

.notice-item:last-child { border-bottom: none; }

.notice-icon {
  font-size: 16px;
  margin-top: 2px;
}

.notice-content { flex: 1; }

.notice-title {
  font-size: 14px;
  color: var(--text-color);
  margin-bottom: 4px;
}

.notice-meta {
  font-size: 12px;
  color: var(--text-muted);
  display: flex;
  gap: 12px;
}

.dept-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid var(--border-color);
}

.dept-item:last-child { border-bottom: none; }

.dept-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-color);
}

.dept-code {
  font-size: 12px;
  color: var(--text-muted);
}

.dept-stats {
  display: flex;
  gap: 16px;
}

.dept-stat {
  text-align: center;
}

.dept-stat-num {
  font-size: 18px;
  font-weight: 600;
  color: var(--primary);
}

.dept-stat-label {
  font-size: 12px;
  color: var(--text-muted);
}

.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: var(--text-muted);
}

.empty-state-icon {
  font-size: 36px;
  margin-bottom: 8px;
}

.empty-state-text {
  font-size: 13px;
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

.participant-modal-mask {
  z-index: 2000;
}

.participant-modal {
  z-index: 2001;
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

.notice-modal-close:hover { color: var(--text-color); }

.notice-modal-body {
  padding: 20px;
}

.notice-modal-meta {
  display: flex;
  gap: 20px;
  font-size: 13px;
  color: var(--text-muted);
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px dashed var(--border-color);
}

.notice-modal-content {
  font-size: 14px;
  line-height: 1.8;
  color: var(--text-color);
}

.layui-card-header .layui-btn-sm {
  padding: 0 12px;
  height: 28px;
  line-height: 28px;
}

.form-row {
  display: flex;
  gap: 16px;
}

.form-row .form-group {
  flex: 1;
}

.required {
  color: #ff5722;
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

.layui-bg-success { background-color: #5fb878 !important; }
.layui-bg-primary { background-color: #1e9fff !important; }
.layui-bg-warning { background-color: #ffb800 !important; }
.layui-bg-danger { background-color: #ff5722 !important; }

.ct-gap {
  display: inline-block;
  width: 8px;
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

.header-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 20px;
  height: 20px;
  padding: 0 6px;
  margin-left: 8px;
  background: var(--primary);
  color: #fff;
  border-radius: 10px;
  font-size: 12px;
  font-weight: 600;
}

.activity-title {
  font-weight: 500;
  color: var(--text-color);
}
</style>
