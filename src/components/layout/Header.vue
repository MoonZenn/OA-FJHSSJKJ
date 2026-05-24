<template>
  <div class="header">
    <div class="header-left">
      <div class="toggle-btn" @click="toggleSidebar">
        <span v-if="sidebarCollapsed">☰</span>
        <span v-else>✕</span>
      </div>
    </div>
    <div class="header-right">
      <div class="header-user">
        <div class="user-info" @click="showUserMenu = !showUserMenu">
          <div class="avatar">{{ userAvatar }}</div>
          <span class="user-name">{{ userInfo ? userInfo.name : '用户' }}</span>
          <span class="user-arrow">▾</span>
        </div>
        <div class="user-dropdown" v-if="showUserMenu" @click="showUserMenu = false">
          <div class="dropdown-item" @click="handleProfile">
            <span>个人中心</span>
          </div>
          <div class="dropdown-item" @click="handleSettings">
            <span>系统设置</span>
          </div>
          <div class="dropdown-divider"></div>
          <div class="dropdown-item" @click="handleLogout">
            <span>退出登录</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapState, mapActions } from 'vuex'

export default {
  name: 'LayoutHeader',
  data() {
    return {
      showUserMenu: false
    }
  },
  computed: {
    ...mapState('app', ['sidebarCollapsed']),
    ...mapState('user', ['userInfo']),
    userAvatar() {
      if (this.userInfo && this.userInfo.name) {
        return this.userInfo.name.charAt(0)
      }
      return 'U'
    }
  },
  methods: {
    ...mapActions('app', ['toggleSidebar']),
    ...mapActions('user', ['logout']),
    handleProfile() {
      this.$router.push('/profile')
    },
    handleSettings() {
      this.$router.push('/settings/user')
    },
    async handleLogout() {
      await this.logout()
      this.$router.push('/login')
    }
  },
  mounted() {
    document.addEventListener('click', (e) => {
      if (!this.$el.contains(e.target)) {
        this.showUserMenu = false
      }
    })
  }
}
</script>

<style scoped>
.header {
  height: 56px;
  background: var(--header-bg);
  border-bottom: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
}

.toggle-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  border-radius: var(--radius);
  color: var(--text-secondary);
  font-size: 16px;
}

.toggle-btn:hover {
  background: var(--primary-light);
  color: var(--primary);
}

.header-right {
  display: flex;
  align-items: center;
}

.header-user {
  position: relative;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  border-radius: var(--radius);
  cursor: pointer;
  transition: background 0.2s;
}

.user-info:hover {
  background: var(--primary-light);
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: var(--primary);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
}

.user-name {
  font-size: 14px;
  color: var(--text-color);
}

.user-arrow {
  font-size: 10px;
  color: var(--text-muted);
}

.user-dropdown {
  position: absolute;
  top: 100%;
  right: 0;
  margin-top: 8px;
  min-width: 140px;
  background: #fff;
  border-radius: var(--radius);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  z-index: 1000;
  padding: 4px 0;
}

.dropdown-item {
  padding: 10px 16px;
  font-size: 13px;
  color: var(--text-color);
  cursor: pointer;
  transition: background 0.2s;
}

.dropdown-item:hover {
  background: var(--primary-light);
}

.dropdown-divider {
  height: 1px;
  background: var(--border-color);
  margin: 4px 0;
}
</style>
