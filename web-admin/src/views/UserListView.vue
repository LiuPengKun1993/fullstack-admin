<script setup lang="ts">
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import {
  createUserApi,
  deleteUserApi,
  listUsersApi,
  updateUserApi
} from '@/api/user'
import { useAuthStore } from '@/stores/auth'
import type { Role, UpdateUserPayload, User, UserStatus } from '@/types'
import { formatDateTime, ROLE_LABEL, USER_STATUS_LABEL } from '@/utils/format'

type DialogMode = 'create' | 'edit'

const auth = useAuthStore()

const loading = ref(false)
const users = ref<User[]>([])
const total = ref(0)
const query = reactive<{
  keyword: string
  role: Role | ''
  page: number
  size: number
}>({
  keyword: '',
  role: '',
  page: 1,
  size: 10
})

const dialogVisible = ref(false)
const dialogMode = ref<DialogMode>('create')
const editingId = ref<number | null>(null)
const submitting = ref(false)
const formRef = ref<FormInstance>()

const form = reactive<{
  username: string
  password: string
  nickname: string
  email: string
  role: Role
  status: UserStatus
}>({
  username: '',
  password: '',
  nickname: '',
  email: '',
  role: 'USER',
  status: 'ACTIVE'
})

const isEditingSelf = computed(
  () => dialogMode.value === 'edit' && editingId.value === auth.user?.id
)

const dialogTitle = computed(() => (dialogMode.value === 'create' ? '新建用户' : '编辑用户'))

const rules = computed<FormRules>(() => ({
  username:
    dialogMode.value === 'create'
      ? [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          {
            pattern: /^[a-zA-Z0-9_]{3,50}$/,
            message: '用户名为 3-50 位字母、数字或下划线',
            trigger: 'blur'
          }
        ]
      : [],
  password: [
    {
      validator: (_rule: unknown, value: string, callback: (error?: Error) => void) => {
        if (dialogMode.value === 'create' && !value) {
          callback(new Error('请输入初始密码'))
          return
        }
        if (value && (value.length < 6 || value.length > 100)) {
          callback(new Error('密码长度必须为 6-100'))
          return
        }
        callback()
      },
      trigger: 'blur'
    }
  ],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ]
}))

function roleLabel(role: Role): string {
  return ROLE_LABEL[role]
}

function userStatusLabel(status: UserStatus): string {
  return USER_STATUS_LABEL[status]
}

async function loadUsers() {
  loading.value = true
  try {
    const result = await listUsersApi({
      keyword: query.keyword.trim() || undefined,
      role: query.role || undefined,
      page: query.page - 1,
      size: query.size
    })
    users.value = result.items
    total.value = result.total
  } catch {
    // 错误提示由 axios 拦截器统一处理
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.page = 1
  loadUsers()
}

function handleReset() {
  query.keyword = ''
  query.role = ''
  query.page = 1
  loadUsers()
}

function handleSizeChange() {
  query.page = 1
  loadUsers()
}

function resetForm() {
  form.username = ''
  form.password = ''
  form.nickname = ''
  form.email = ''
  form.role = 'USER'
  form.status = 'ACTIVE'
}

function openCreateDialog() {
  dialogMode.value = 'create'
  editingId.value = null
  resetForm()
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

function openEditDialog(row: User) {
  dialogMode.value = 'edit'
  editingId.value = row.id
  form.username = row.username
  form.password = ''
  form.nickname = row.nickname
  form.email = row.email
  form.role = row.role
  form.status = row.status
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

async function submitForm() {
  if (!formRef.value) {
    return
  }
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  submitting.value = true
  try {
    if (dialogMode.value === 'create') {
      await createUserApi({
        username: form.username.trim(),
        password: form.password,
        nickname: form.nickname.trim(),
        email: form.email.trim(),
        role: form.role
      })
      ElMessage.success('用户创建成功')
    } else if (editingId.value !== null) {
      const payload: UpdateUserPayload = {
        nickname: form.nickname.trim(),
        email: form.email.trim(),
        role: form.role,
        status: form.status
      }
      if (form.password) {
        payload.password = form.password
      }
      await updateUserApi(editingId.value, payload)
      ElMessage.success('用户信息已更新')
      if (editingId.value === auth.user?.id) {
        await auth.fetchMe()
      }
    }
    dialogVisible.value = false
    await loadUsers()
  } catch {
    // 已由拦截器提示
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row: User) {
  if (row.id === auth.user?.id) {
    return
  }
  try {
    await ElMessageBox.confirm(`确定删除用户「${row.username}」吗？删除后不可恢复。`, '删除用户', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await deleteUserApi(row.id)
    ElMessage.success('用户已删除')
    if (users.value.length === 1 && query.page > 1) {
      query.page -= 1
    }
    await loadUsers()
  } catch {
    // 已由拦截器提示
  }
}

onMounted(loadUsers)
</script>

<template>
  <div>
    <div class="page-header">
      <div>
        <h2 class="page-title">用户管理</h2>
        <p class="page-subtitle">仅管理员可访问，支持搜索、分页、新建、编辑、禁用和删除</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreateDialog">新建用户</el-button>
    </div>

    <el-card class="page-card" shadow="never">
      <div class="filter-bar">
        <el-input
          v-model="query.keyword"
          placeholder="搜索用户名 / 昵称 / 邮箱"
          clearable
          style="width: 260px"
          @keyup.enter="handleSearch"
        />
        <el-select v-model="query.role" placeholder="全部角色" clearable style="width: 150px">
          <el-option label="管理员" value="ADMIN" />
          <el-option label="普通用户" value="USER" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
        <el-button :icon="Refresh" @click="handleReset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="users" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" min-width="130" />
        <el-table-column prop="nickname" label="昵称" min-width="130" />
        <el-table-column prop="email" label="邮箱" min-width="200" show-overflow-tooltip />
        <el-table-column label="角色" width="110">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'" effect="light">
              {{ roleLabel(row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'warning'" effect="light">
              {{ userStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="180">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEditDialog(row as User)">编辑</el-button>
            <el-button
              link
              type="danger"
              :disabled="row.id === auth.user?.id"
              @click="handleDelete(row as User)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无用户数据" />
        </template>
      </el-table>

      <div class="pagination-bar">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="loadUsers"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="520px"
      :close-on-click-modal="false"
    >
      <el-alert
        v-if="isEditingSelf"
        title="正在编辑当前登录账号，不能修改自己的角色和状态"
        type="info"
        :closable="false"
        class="self-alert"
      />
      <el-form ref="formRef" :model="form" :rules="rules" label-width="92px">
        <el-form-item v-if="dialogMode === 'create'" label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="3-50 位字母、数字或下划线" maxlength="50" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            :placeholder="dialogMode === 'create' ? '请输入初始密码（至少 6 位）' : '留空表示不修改密码'"
            maxlength="100"
          />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" maxlength="50" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="name@example.com" maxlength="100" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" :disabled="isEditingSelf" style="width: 100%">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="普通用户" value="USER" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="dialogMode === 'edit'" label="状态">
          <el-radio-group v-model="form.status" :disabled="isEditingSelf">
            <el-radio value="ACTIVE">启用</el-radio>
            <el-radio value="DISABLED">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">
          {{ dialogMode === 'create' ? '创建' : '保存' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.self-alert {
  margin-bottom: 16px;
}
</style>
