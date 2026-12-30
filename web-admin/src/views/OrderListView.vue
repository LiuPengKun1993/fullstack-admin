<script setup lang="ts">
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import {
  createOrderApi,
  deleteOrderApi,
  listOrdersApi,
  updateOrderStatusApi
} from '@/api/order'
import { useAuthStore } from '@/stores/auth'
import type { CreateOrderPayload, Order, OrderStatus } from '@/types'
import {
  formatDateTime,
  formatMoney,
  ORDER_NEXT_STATUS,
  ORDER_STATUS_LABEL,
  ORDER_STATUS_OPTIONS,
  ORDER_STATUS_TAG
} from '@/utils/format'

const auth = useAuthStore()

const loading = ref(false)
const orders = ref<Order[]>([])
const total = ref(0)
const query = reactive<{
  keyword: string
  status: OrderStatus | ''
  page: number
  size: number
}>({
  keyword: '',
  status: '',
  page: 1,
  size: 10
})

const createVisible = ref(false)
const creating = ref(false)
const createFormRef = ref<FormInstance>()
const createForm = reactive<{
  productName: string
  amount: number
  userId?: number
}>({
  productName: '',
  amount: 99,
  userId: undefined
})

const createRules: FormRules = {
  productName: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  amount: [{ required: true, message: '请输入订单金额', trigger: 'change' }]
}

const statusVisible = ref(false)
const statusSubmitting = ref(false)
const statusOrder = ref<Order | null>(null)
const targetStatus = ref<OrderStatus | ''>('')

const nextStatusOptions = computed(() => {
  if (!statusOrder.value) {
    return []
  }
  return ORDER_NEXT_STATUS[statusOrder.value.status].map((status) => ({
    label: ORDER_STATUS_LABEL[status],
    value: status
  }))
})

function statusLabel(status: OrderStatus): string {
  return ORDER_STATUS_LABEL[status]
}

function statusTag(status: OrderStatus) {
  return ORDER_STATUS_TAG[status]
}

function canUpdateStatus(status: OrderStatus): boolean {
  return ORDER_NEXT_STATUS[status].length > 0
}

async function loadOrders() {
  loading.value = true
  try {
    const result = await listOrdersApi({
      keyword: query.keyword.trim() || undefined,
      status: query.status || undefined,
      page: query.page - 1,
      size: query.size
    })
    orders.value = result.items
    total.value = result.total
  } catch {
    // 错误提示由 axios 拦截器统一处理
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.page = 1
  loadOrders()
}

function handleReset() {
  query.keyword = ''
  query.status = ''
  query.page = 1
  loadOrders()
}

function handleSizeChange() {
  query.page = 1
  loadOrders()
}

function openCreateDialog() {
  createForm.productName = ''
  createForm.amount = 99
  createForm.userId = undefined
  createVisible.value = true
  nextTick(() => createFormRef.value?.clearValidate())
}

async function submitCreate() {
  if (!createFormRef.value) {
    return
  }
  const valid = await createFormRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  creating.value = true
  try {
    const payload: CreateOrderPayload = {
      productName: createForm.productName.trim(),
      amount: createForm.amount
    }
    if (createForm.userId) {
      payload.userId = createForm.userId
    }
    await createOrderApi(payload)
    ElMessage.success('订单创建成功')
    createVisible.value = false
    query.page = 1
    await loadOrders()
  } catch {
    // 已由拦截器提示
  } finally {
    creating.value = false
  }
}

function openStatusDialog(row: Order) {
  statusOrder.value = row
  targetStatus.value = ORDER_NEXT_STATUS[row.status][0] ?? ''
  statusVisible.value = true
}

async function submitStatus() {
  if (!statusOrder.value || !targetStatus.value) {
    ElMessage.warning('请选择目标状态')
    return
  }
  statusSubmitting.value = true
  try {
    await updateOrderStatusApi(statusOrder.value.id, targetStatus.value as OrderStatus)
    ElMessage.success('订单状态已更新')
    statusVisible.value = false
    await loadOrders()
  } catch {
    // 已由拦截器提示
  } finally {
    statusSubmitting.value = false
  }
}

async function handleDelete(row: Order) {
  try {
    await ElMessageBox.confirm(`确定删除订单 ${row.orderNo} 吗？删除后不可恢复。`, '删除订单', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await deleteOrderApi(row.id)
    ElMessage.success('订单已删除')
    if (orders.value.length === 1 && query.page > 1) {
      query.page -= 1
    }
    await loadOrders()
  } catch {
    // 已由拦截器提示
  }
}

onMounted(loadOrders)
</script>

<template>
  <div>
    <div class="page-header">
      <div>
        <h2 class="page-title">订单管理</h2>
        <p class="page-subtitle">支持条件查询、分页、创建订单、状态流转与删除</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreateDialog">创建订单</el-button>
    </div>

    <el-card class="page-card" shadow="never">
      <div class="filter-bar">
        <el-input
          v-model="query.keyword"
          placeholder="搜索订单号 / 商品名称"
          clearable
          style="width: 240px"
          @keyup.enter="handleSearch"
        />
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 150px">
          <el-option
            v-for="item in ORDER_STATUS_OPTIONS"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
        <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
        <el-button :icon="Refresh" @click="handleReset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="orders" stripe>
        <el-table-column prop="orderNo" label="订单号" width="130" />
        <el-table-column prop="productName" label="商品名称" min-width="180" show-overflow-tooltip />
        <el-table-column label="订单金额" width="130">
          <template #default="{ row }">{{ formatMoney(row.amount) }}</template>
        </el-table-column>
        <el-table-column prop="userId" label="用户 ID" width="100" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" effect="light">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="180">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="更新时间" width="180">
          <template #default="{ row }">{{ formatDateTime(row.updatedAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <template v-if="auth.isAdmin">
              <el-button
                link
                type="primary"
                :disabled="!canUpdateStatus(row.status)"
                @click="openStatusDialog(row as Order)"
              >
                更新状态
              </el-button>
              <el-button link type="danger" @click="handleDelete(row as Order)">删除</el-button>
            </template>
            <span v-else class="readonly-tip">普通用户只读</span>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无订单数据" />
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
          @current-change="loadOrders"
        />
      </div>
    </el-card>

    <el-dialog v-model="createVisible" title="创建订单" width="500px" :close-on-click-modal="false">
      <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-width="96px">
        <el-form-item label="商品名称" prop="productName">
          <el-input
            v-model="createForm.productName"
            placeholder="例如：iPhone 17"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="订单金额" prop="amount">
          <el-input-number
            v-model="createForm.amount"
            :min="0.01"
            :max="9999999999.99"
            :precision="2"
            :step="10"
            controls-position="right"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="用户 ID">
          <el-input-number
            v-model="createForm.userId"
            :min="1"
            :step="1"
            :controls="false"
            placeholder="留空则使用当前登录用户"
            style="width: 100%"
          />
          <div class="form-hint">不填时后端使用当前登录用户的 ID（{{ auth.user?.id }}）</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="submitCreate">创建</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="statusVisible" title="更新订单状态" width="420px" :close-on-click-modal="false">
      <div v-if="statusOrder" class="status-dialog-body">
        <div class="status-row">
          <span class="status-label">订单号</span>
          <span>{{ statusOrder.orderNo }}</span>
        </div>
        <div class="status-row">
          <span class="status-label">当前状态</span>
          <el-tag :type="statusTag(statusOrder.status)" effect="light">
            {{ statusLabel(statusOrder.status) }}
          </el-tag>
        </div>
        <div class="status-row">
          <span class="status-label">目标状态</span>
          <el-select v-model="targetStatus" placeholder="请选择目标状态" style="width: 200px">
            <el-option
              v-for="item in nextStatusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </div>
      </div>
      <template #footer>
        <el-button @click="statusVisible = false">取消</el-button>
        <el-button type="primary" :loading="statusSubmitting" @click="submitStatus">确认更新</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.readonly-tip {
  color: #9ca3af;
  font-size: 12px;
}

.form-hint {
  width: 100%;
  margin-top: 4px;
  font-size: 12px;
  line-height: 1.6;
  color: #9ca3af;
}

.status-dialog-body {
  display: grid;
  gap: 16px;
  padding: 4px 0;
}

.status-row {
  display: flex;
  align-items: center;
  gap: 16px;
  font-size: 14px;
  color: #374151;
}

.status-label {
  width: 72px;
  color: #6b7280;
}
</style>
