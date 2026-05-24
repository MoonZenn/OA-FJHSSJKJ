<template>
  <div class="main-layout">
    <layout-sidebar />
    <div class="layout-main" :class="{ 'sidebar-collapsed': sidebarCollapsed }">
      <layout-header />
      <div class="layout-content">
        <div class="layout-breadcrumb">
          <span class="breadcrumb-item" v-for="(item, index) in breadcrumb" :key="index">
            <span v-if="index > 0" class="breadcrumb-separator">/</span>
            <router-link v-if="item.path && index < breadcrumb.length - 1" :to="item.path">{{ item.title }}</router-link>
            <span v-else class="breadcrumb-current">{{ item.title }}</span>
          </span>
        </div>
        <div class="layout-page">
          <router-view />
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapState } from 'vuex'
import LayoutSidebar from './Sidebar.vue'
import LayoutHeader from './Header.vue'

export default {
  name: 'MainLayout',
  components: { LayoutSidebar, LayoutHeader },
  computed: {
    ...mapState('app', ['sidebarCollapsed']),
    ...mapState('permission', ['routes']),
    breadcrumb() {
      const matched = this.$route.matched.filter(item => item.meta && item.meta.title)
      const breadcrumb = matched.map(item => ({
        path: item.path,
        title: item.meta.title
      }))
      if (breadcrumb.length === 0) {
        return [{ path: '/', title: '首页' }]
      }
      return breadcrumb
    }
  }
}
</script>

<style scoped>
.main-layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.layout-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  margin-left: 230px;
  transition: margin-left 0.3s;
}

.layout-main.sidebar-collapsed {
  margin-left: 60px;
}

.layout-content {
  flex: 1;
  overflow-y: auto;
  background: var(--bg-color);
  padding: 0 20px 20px;
}

.layout-breadcrumb {
  padding: 14px 0;
  font-size: 13px;
  color: var(--text-muted);
}

.breadcrumb-separator {
  margin: 0 8px;
  color: var(--text-muted);
}

.breadcrumb-item a {
  color: var(--text-secondary);
}

.breadcrumb-item a:hover {
  color: var(--primary);
}

.breadcrumb-current {
  color: var(--text-color);
}

.layout-page {
  min-height: calc(100vh - 120px);
}
</style>
