<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-logo">
        <h2>项目管理系统</h2>
        <p>Project Management System</p>
      </div>
      <div class="login-error" v-if="errorMsg">{{ errorMsg }}</div>
      <div class="login-form">
        <div class="layui-form-item">
          <label class="layui-form-label">用户名</label>
          <div class="layui-form-input">
            <input
              type="text"
              v-model="loginForm.username"
              placeholder="请输入用户名"
              class="layui-input"
              @keyup.enter="handleLogin"
            />
          </div>
        </div>
        <div class="layui-form-item">
          <label class="layui-form-label">密码</label>
          <div class="layui-form-input">
            <input
              type="password"
              v-model="loginForm.password"
              placeholder="请输入密码"
              class="layui-input"
              @keyup.enter="handleLogin"
            />
          </div>
        </div>
        <div class="layui-form-item">
          <button class="layui-btn" @click="handleLogin" :disabled="loading">
            {{ loading ? '登录中...' : '登 录' }}
          </button>
        </div>
        <div class="login-tips">
          <p>测试账号：admin / zhang / wu</p>
          <p>密码统一：123456</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapActions } from 'vuex'

export default {
  name: 'Login',
  data() {
    return {
      loginForm: {
        username: 'admin',
        password: 'admin123'
      },
      loading: false,
      errorMsg: ''
    }
  },
  methods: {
    ...mapActions('user', ['login', 'logout']),
    async handleLogin() {
      const { username, password } = this.loginForm
      console.log('前端发送登录请求:', { username, password })
      if (!username || !password) {
        this.errorMsg = '请输入用户名和密码'
        return
      }
      this.loading = true
      this.errorMsg = ''
      try {
        await this.logout()
        const res = await this.login(this.loginForm)
        if (res.code === 0) {
          const redirect = this.$route.query.redirect || '/'
          this.$router.push(redirect)
        } else {
          this.errorMsg = res.message || '登录失败'
        }
      } catch (error) {
        this.errorMsg = error.message || '登录异常，请重试'
        console.error('登录错误:', error)
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.login-tips {
  text-align: center;
  margin-top: 20px;
  color: var(--text-muted);
  font-size: 12px;
  line-height: 1.8;
}
</style>
