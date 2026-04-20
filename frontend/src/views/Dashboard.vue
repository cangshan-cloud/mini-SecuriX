<template>
  <div>
    <div class="sx-page-header">
      <h2>SecuriX 证券交易系统</h2>
      <p>欢迎使用 SecuriX，选择下方功能开始操作</p>
    </div>

    <div class="bento-grid bento-grid-3" style="margin-bottom: var(--sx-gap)">
      <!-- Fund Overview -->
      <div class="bento-card">
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px">
          <span style="font-size: 14px; color: var(--sx-text-secondary)">资金概览</span>
          <div style="display: flex; gap: 8px; align-items: center">
            <el-input
              v-model="overviewCustCode"
              placeholder="输入客户代码"
              size="small"
              style="width: 140px"
              @keyup.enter="loadOverview"
            />
            <el-button type="primary" size="small" @click="loadOverview">查询</el-button>
          </div>
        </div>
        <template v-if="overview">
          <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 16px">
            <div>
              <div class="stat-label">总余额</div>
              <div class="stat-value">{{ formatMoney(overview.balance) }}</div>
            </div>
            <div>
              <div class="stat-label">可用余额</div>
              <div class="stat-value" style="color: var(--sx-primary)">{{ formatMoney(overview.availableBal) }}</div>
            </div>
            <div>
              <div class="stat-label">冻结金额</div>
              <div class="stat-value" style="color: var(--sx-sell)">{{ formatMoney(overview.frozenAmt) }}</div>
            </div>
            <div>
              <div class="stat-label">总市值</div>
              <div class="stat-value">{{ formatMoney(overview.totalMarketValue) }}</div>
            </div>
          </div>
          <div style="margin-top: 12px; font-size: 12px; color: var(--sx-text-secondary)">
            资金账户: {{ overview.fundAcct }}
          </div>
        </template>
        <template v-else>
          <div class="sx-skeleton" style="height: 120px; display: flex; align-items: center; justify-content: center; color: var(--sx-text-secondary); font-size: 13px; background: transparent; border: 1px dashed var(--sx-border); animation: none">
            输入客户代码查看资金概览
          </div>
        </template>
      </div>

      <!-- Quick Actions -->
      <div class="bento-card" style="display: flex; flex-direction: column; gap: 10px">
        <span style="font-size: 14px; color: var(--sx-text-secondary); margin-bottom: 4px">快捷操作</span>
        <div class="quick-action" v-for="item in quickActions" :key="item.path" @click="$router.push(item.path)">
          <div class="quick-action-icon">{{ item.icon }}</div>
          <div class="quick-action-text">
            <h4>{{ item.title }}</h4>
            <p>{{ item.desc }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- Recent Orders -->
    <div class="bento-card">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px">
        <span style="font-size: 14px; color: var(--sx-text-secondary)">今日委托概要</span>
        <el-button type="primary" link size="small" @click="$router.push('/order-match')">查看全部</el-button>
      </div>
      <el-table :data="recentOrders" class="sx-table" style="width: 100%" empty-text="暂无数据">
        <el-table-column prop="orderId" label="委托编号" />
        <el-table-column prop="stkCode" label="证券代码" />
        <el-table-column prop="stkName" label="证券名称" />
        <el-table-column prop="trdId" label="方向" width="80">
          <template #default="{ row }">
            <span :class="row.trdId === 'B' ? 'tag-buy' : 'tag-sell'">
              {{ row.trdId === 'B' ? '买入' : '卖出' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="orderPrice" label="委托价格" width="100" />
        <el-table-column prop="orderQty" label="委托数量" width="100" />
        <el-table-column prop="orderStatus" label="状态" width="80">
          <template #default="{ row }">{{ statusMap[row.orderStatus] || row.orderStatus }}</template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { queryFundAndPosition, queryOrderHistory } from '../api/query'

const overviewCustCode = ref('')
const overview = ref(null)
const recentOrders = ref([])

const quickActions = [
  { path: '/account-opening', icon: '+', title: '客户开户', desc: '新开证券账户' },
  { path: '/place-order', icon: 'B', title: '委托下单', desc: '买入 / 卖出证券' },
  { path: '/cancel-order', icon: 'X', title: '撤单', desc: '取消未成交委托' },
  { path: '/match-trade', icon: 'M', title: '成交', desc: '执行委托成交' }
]

const statusMap = {
  '2': '已报', '5': '部撤', '6': '已撤', '7': '部成', '8': '已成', '9': '废单'
}

function formatMoney(val) {
  if (val == null) return '--'
  return Number(val).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

async function loadOverview() {
  if (!overviewCustCode.value) {
    overview.value = null
    recentOrders.value = []
    return
  }
  try {
    overview.value = await queryFundAndPosition(overviewCustCode.value)
  } catch {
    overview.value = null
  }
  try {
    const today = new Date().toISOString().slice(0, 10)
    const orders = await queryOrderHistory({ custCode: overviewCustCode.value, startDate: today, endDate: today })
    recentOrders.value = orders.slice(0, 3)
  } catch {
    recentOrders.value = []
  }
}
</script>
