<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Lock, User } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import type { LoginRequest } from '@/types'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()

const formRef = ref<FormInstance>()
const loading = ref(false)
const form = reactive<LoginRequest>({
  username: 'admin',
  password: 'Admin@123456'
})

const rules: FormRules<LoginRequest> = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function fillAccount(username: string, password: string) {
  form.username = username
  form.password = password
}

async function submit() {
  if (!formRef.value) {
    return
  }
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  loading.value = true
  try {
    await auth.login({ username: form.username.trim(), password: form.password })
    ElMessage.success('登录成功')
    const rawRedirect = route.query.redirect
    const redirect =
      typeof rawRedirect === 'string' && rawRedirect.startsWith('/') && !rawRedirect.startsWith('//')
        ? rawRedirect
        : '/dashboard'
    await router.replace(redirect)
  } catch {
    // 错误提示由 axios 拦截器统一处理
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-panel">
      <section class="brand-section">
        <div class="brand-badge">FULL STACK ADMIN</div>
        <h1>全栈管理后台</h1>
        <p class="brand-desc">
          Spring Boot 3 + MySQL + Redis + JWT + Vue 3 + TypeScript + Element Plus
        </p>
        <ul class="feature-list">
          <li>Vue 3 前端：Vite + Pinia + Vue Router + Axios 封装</li>
          <li>用户服务：登录认证、BCrypt 密码、JWT 签发、用户管理</li>
          <li>订单服务：JWT 校验、订单状态机、Redis 缓存、MySQL 持久化</li>
          <li>部署：Docker Compose + Nginx 反向代理</li>
        </ul>
      </section>

      <section class="form-section">
        <h2>欢迎登录</h2>
        <p class="form-tip">使用下方初始账号登录管理后台</p>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          size="large"
          @keyup.enter="submit"
        >
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" :prefix-icon="User" placeholder="请输入用户名" clearable />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              :prefix-icon="Lock"
              type="password"
              placeholder="请输入密码"
              show-password
            />
          </el-form-item>
          <el-button type="primary" class="submit-btn" :loading="loading" @click="submit">
            登录
          </el-button>
        </el-form>

        <div class="account-box">
          <div class="account-title">初始账号（点击填充）</div>
          <div class="account-actions">
            <button type="button" class="account-item" @click="fillAccount('admin', 'Admin@123456')">
              <span>管理员</span>
              <code>admin / Admin@123456</code>
            </button>
            <button type="button" class="account-item" @click="fillAccount('demo', 'Demo@123456')">
              <span>普通用户</span>
              <code>demo / Demo@123456</code>
            </button>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 32px;
  background:
    radial-gradient(circle at 10% 10%, rgba(64, 158, 255, 0.35), transparent 35%),
    radial-gradient(circle at 90% 90%, rgba(103, 194, 58, 0.22), transparent 30%),
    linear-gradient(135deg, #0f172a 0%, #1e293b 55%, #172554 100%);
}

.login-panel {
  width: 980px;
  max-width: 100%;
  min-height: 580px;
  display: grid;
  grid-template-columns: 1.05fr 0.95fr;
  overflow: hidden;
  border-radius: 20px;
  background: #ffffff;
  box-shadow: 0 30px 80px rgba(2, 6, 23, 0.45);
}

.brand-section {
  padding: 56px 48px;
  color: #e2e8f0;
  background:
    linear-gradient(160deg, rgba(37, 99, 235, 0.92), rgba(15, 23, 42, 0.96)),
    #0f172a;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.brand-badge {
  display: inline-block;
  width: fit-content;
  padding: 6px 12px;
  margin-bottom: 22px;
  border: 1px solid rgba(147, 197, 253, 0.5);
  border-radius: 999px;
  font-size: 11px;
  letter-spacing: 0.14em;
  color: #bfdbfe;
}

.brand-section h1 {
  margin: 0 0 16px;
  font-size: 36px;
  letter-spacing: 0.02em;
}

.brand-desc {
  margin: 0 0 28px;
  font-size: 14px;
  line-height: 1.8;
  color: #cbd5e1;
}

.feature-list {
  margin: 0;
  padding-left: 18px;
  color: #dbeafe;
  font-size: 13px;
  line-height: 2;
}

.form-section {
  padding: 56px 48px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.form-section h2 {
  margin: 0;
  font-size: 26px;
  color: #0f172a;
}

.form-tip {
  margin: 8px 0 28px;
  font-size: 13px;
  color: #64748b;
}

.submit-btn {
  width: 100%;
  margin-top: 4px;
  font-weight: 600;
}

.account-box {
  margin-top: 28px;
  padding-top: 20px;
  border-top: 1px dashed #e2e8f0;
}

.account-title {
  margin-bottom: 10px;
  font-size: 12px;
  color: #94a3b8;
}

.account-actions {
  display: grid;
  gap: 10px;
}

.account-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  width: 100%;
  padding: 10px 14px;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  background: #f8fafc;
  color: #334155;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.account-item:hover {
  border-color: #93c5fd;
  background: #eff6ff;
  color: #1d4ed8;
}

.account-item code {
  font-size: 11px;
  color: #64748b;
}

@media (max-width: 900px) {
  .login-panel {
    grid-template-columns: 1fr;
  }

  .brand-section {
    display: none;
  }
}
</style>
