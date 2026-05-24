<template>
  <div class="sidebar" :class="{ collapsed: sidebarCollapsed }">
    <div class="sidebar-logo">
      <span class="logo-icon">PMS</span>
      <span class="logo-text" v-if="!sidebarCollapsed">项目管理系统</span>
    </div>
    <div class="sidebar-menu">
      <template v-for="route in menuRoutes">
        <div class="menu-item" :key="route.path">
          <router-link v-if="!route.children || route.children.length === 0" :to="route.path" class="menu-link">
            <i class="menu-icon" :class="route.meta.icon"></i>
            <span class="menu-text" v-if="!sidebarCollapsed">{{ route.meta.title }}</span>
          </router-link>
          <div v-else class="menu-group">
            <div class="menu-link" @click="toggleMenu(route)">
              <i class="menu-icon" :class="route.meta.icon"></i>
              <span class="menu-text" v-if="!sidebarCollapsed">{{ route.meta.title }}</span>
              <i class="menu-arrow" :class="{ expanded: expandedMenus.includes(route.path) }" v-if="!sidebarCollapsed">▸</i>
            </div>
            <div class="submenu" v-if="expandedMenus.includes(route.path) && !sidebarCollapsed">
              <router-link
                v-for="child in getVisibleChildren(route.children)"
                :key="child.path"
                :to="route.path + '/' + child.path"
                class="submenu-link"
                active-class="active"
              >
                <span class="submenu-text">{{ child.meta.title }}</span>
              </router-link>
            </div>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<script>
import { mapState } from 'vuex'

export default {
  name: 'LayoutSidebar',
  data() {
    return {
      expandedMenus: []
    }
  },
  computed: {
    ...mapState('app', ['sidebarCollapsed']),
    ...mapState('permission', ['routes']),
    menuRoutes() {
      const rootRoute = this.routes.find(r => r.path === '/')
      if (rootRoute && rootRoute.children) {
        return rootRoute.children.filter(r => r.meta && !r.meta.hidden)
      }
      return []
    }
  },
  mounted() {
    this.updateExpandedMenu()
  },
  watch: {
    $route() {
      this.updateExpandedMenu()
    }
  },
  methods: {
    toggleMenu(route) {
      const path = route.path
      const index = this.expandedMenus.indexOf(path)
      if (index > -1) {
        this.expandedMenus.splice(index, 1)
      } else {
        this.expandedMenus.push(path)
      }
    },
    updateExpandedMenu() {
      const matched = this.$route.matched
      if (matched.length > 1) {
        const parentPath = matched[matched.length - 2].path
        if (!this.expandedMenus.includes(parentPath)) {
          this.expandedMenus.push(parentPath)
        }
      }
    },
    getVisibleChildren(children) {
      if (!children) return []
      return children.filter(c => c.meta && !c.meta.hidden)
    }
  }
}
</script>

<style scoped>
.sidebar {
  position: fixed;
  top: 0;
  left: 0;
  height: 100vh;
  width: 230px;
  background: var(--sidebar-bg);
  transition: width 0.3s;
  z-index: 100;
  overflow-x: hidden;
}

.sidebar.collapsed {
  width: 60px;
}

.sidebar-logo {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  background: rgba(0, 0, 0, 0.15);
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.logo-icon {
  width: 36px;
  height: 36px;
  background: var(--primary);
  color: #fff;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 14px;
}

.logo-text {
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  white-space: nowrap;
}

.sidebar-menu {
  padding: 12px 0;
  overflow-y: auto;
  height: calc(100vh - 56px);
}

.menu-link {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  color: rgba(255, 255, 255, 0.7);
  cursor: pointer;
  transition: all 0.2s;
  text-decoration: none;
}

.menu-link:hover {
  background: var(--sidebar-hover);
  color: #fff;
}

.menu-icon {
  width: 24px;
  font-size: 16px;
  margin-right: 12px;
}

.layui-icon-home:before { content: "🏠"; }
.layui-icon-money:before { content: "💰"; }
.layui-icon-file:before { content: "📄"; }
.layui-icon-project:before { content: "📊"; }
.layui-icon-goods:before { content: "📦"; }
.layui-icon-user:before { content: "👤"; }
.layui-icon-set:before { content: "⚙️"; }

.menu-text {
  flex: 1;
  font-size: 14px;
  white-space: nowrap;
}

.menu-arrow {
  font-size: 12px;
  transition: transform 0.2s;
}

.menu-arrow.expanded {
  transform: rotate(90deg);
}

.submenu {
  background: rgba(0, 0, 0, 0.1);
}

.submenu-link {
  display: block;
  padding: 10px 20px 10px 56px;
  color: rgba(255, 255, 255, 0.6);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
  text-decoration: none;
}

.submenu-link:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.05);
}

.submenu-link.active {
  color: var(--primary);
  background: rgba(0, 150, 136, 0.15);
  border-left: 3px solid var(--primary);
  padding-left: 53px;
}

.collapsed .menu-link {
  padding: 12px 18px;
  justify-content: center;
}

.collapsed .menu-icon {
  margin-right: 0;
}
</style>
