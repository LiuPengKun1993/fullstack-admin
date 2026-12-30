<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Refresh, Wallet, ShoppingCart, Tickets, User as UserIcon } from '@element-plus/icons-vue'
import { getOrderStatsApi, listOrdersApi } from '@/api/order'
import { listUsersApi } from '@/api/user'
import { useAuthStore } from '@/stores/auth'
import type { Order, OrderStats } from '@/types'
import {
  formatDateTime,
  formatMoney,
  ORDER_STATUS_LABEL,
  ORDER_STATUS_TAG
} from '@/utils/format'

const router = useRouter()
const auth = useAuthStore()

const loading = ref(false)
const stats = ref<OrderStats | null>(null)
const recentOrders = ref<Order[]>([])
const userTotal = ref<number | null>(null)

async function loadDashboard() {
  loading.value = true
  try {
    const tasks: Promise<void>[] = [
      getOrderStatsApi().then((value) => {
        stats.value = value
      }),
      listOrdersApi({ page: 0, size: 5 }).then((page) => {
        recentOrders.value = page.items
      })
    ]
    if (auth.isAdmin) {
      tasks.push(
        listUsersApi({ page: 0, size: 1 }).then((page) => {
          userTotal.value = page.total
        })
      )
    }
    await Promise.all(tasks)
  } finally {
    loading.value = false
  }
}

onMounted(loadDashboard)
</script>

<template>
  <div v-loading="loading">
    <div class="page-header">
      <div>
        <h2 class="page-title">你好，{{ auth.user?.nickname || auth.user?.username }}</h2>
        <p class="page-subtitle">这里展示订单与用户的核心业务数据</p>
      </div>
      <el-button :icon="Refresh" @click="loadDashboard">刷新数据</el-button>
    </div>

    <div class="stat-grid">
      <div class="stat-card">
        <div class="stat-icon blue"><el-icon><Tickets /></el-icon></div>
        <div class="stat-content">
          <div class="stat-label">订单总数</div>
          <div class="stat-value">{{ stats?.totalOrders ?? 0 }}</div>
          <div class="stat-desc">已取消 {{ stats?.cancelled ?? 0 }} 笔</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon orange"><el-icon><ShoppingCart /></el-icon></div>
        <div class="stat-content">
          <div class="stat-label">待支付订单</div>
          <div class="stat-value">{{ stats?.created ?? 0 }}</div>
          <div class="stat-desc">已支付 {{ stats?.paid ?? 0 }} · 已发货 {{ stats?.shipped ?? 0 }}</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon green"><el-icon><Wallet /></el-icon></div>
        <div class="stat-content">
          <div class="stat-label">有效订单金额</div>
          <div class="stat-value money">{{ formatMoney(stats?.totalAmount ?? 0) }}</div>
          <div class="stat-desc">不含已取消订单</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon purple"><el-icon><UserIcon /></el-icon></div>
        <div class="stat-content">
          <div class="stat-label">{{ auth.isAdmin ? '系统用户数' : '当前账号角色' }}</div>
          <div class="stat-value">{{ auth.isAdmin ? (userTotal ?? '-') : '普通用户' }}</div>
          <div class="stat-desc">
            {{ auth.isAdmin ? '含管理员与普通用户' : '可查看和创建订单' }}
          </div>
        </div>
      </div>
    </div>

    <el-card class="page-card recent-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span class="card-title">最近订单</span>
          <el-button link type="primary" @click="router.push('/orders')">查看全部</el-button>
        </div>
      </template>

      <el-table :data="recentOrders" stripe>
        <el-table-column prop="orderNo" label="订单号" width="130" />
        <el-table-column prop="productName" label="商品名称" min-width="180" show-overflow-tooltip />
        <el-table-column label="金额" width="130">
          <template #default="{ row }">{{ formatMoney(row.amount) }}</template>
        </el-table-column>
        <el-table-column prop="userId" label="用户 ID" width="100" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="ORDER_STATUS_TAG[row.status as keyof typeof ORDER_STATUS_TAG]" effect="light">
              {{ ORDER_STATUS_LABEL[row.status as keyof typeof ORDER_STATUS_LABEL] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="180">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无订单，去订单管理创建一笔吧" />
        </template>
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 22px 20px;
  border-radius: 12px;
  background: #ffffff;
  box-shadow: 0 2px 12px rgba(15, 23, 42, 0.04);
}

.stat-icon {
  flex: none;
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  font-size: 22px;
}

.stat-icon.blue {
  color: #2563eb;
  background: #eff6ff;
}

.stat-icon.orange {
  color: #d97706;
  background: #fffbeb;
}

.stat-icon.green {
  color: #16a34a;
  background: #f0fdf4;
}

.stat-icon.purple {
  color: #7c3aed;
  background: #f5f3ff;
}

.stat-content {
  min-width: 0;
}

.stat-label {
  font-size: 13px;
  color: #6b7280;
}

.stat-value {
  margin: 6px 0 4px;
  font-size: 24px;
  font-weight: 700;
  color: #111827;
  white-space: nowrap;
}

.stat-value.money {
  font-size: 21px;
}

.stat-desc {
  font-size: 12px;
  color: #9ca3af;
}

.recent-card :deep(.el-card__header) {
  padding: 16px 20px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #111827;
}

@media (max-width: 1280px) {
  .stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
