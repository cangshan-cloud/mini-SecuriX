<template>
  <div>
    <div class="sx-page-header">
      <h2>委托成交查询</h2>
      <p>查询历史委托和成交记录</p>
    </div>

    <div class="bento-card" style="margin-bottom: var(--sx-gap)">
      <el-form :inline="true">
        <el-form-item label="查询类型">
          <el-select v-model="queryType" style="width: 140px">
            <el-option label="客户代码" value="custCode" />
            <el-option label="资金账户" value="fundAcct" />
            <el-option label="证券账户" value="stkexAcct" />
          </el-select>
        </el-form-item>
        <el-form-item label="查询值">
          <el-input v-model="queryValue" :placeholder="queryPlaceholder" />
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker v-model="date" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="queryOrders" class="btn-micro">查询委托</el-button>
          <el-button type="primary" @click="queryMatches" class="btn-micro">查询成交</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="bento-card">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="委托记录" name="orders">
          <el-table :data="orders" class="sx-table" style="width: 100%" empty-text="暂无委托记录">
            <el-table-column prop="orderId" label="委托编号" width="160" />
            <el-table-column prop="stkCode" label="证券代码" width="100" />
            <el-table-column prop="stkName" label="证券名称" width="120" />
            <el-table-column prop="trdId" label="方向" width="80">
              <template #default="{ row }">
                <span :class="row.trdId === 'B' ? 'tag-buy' : 'tag-sell'">
                  {{ row.trdId === 'B' ? '买入' : '卖出' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="orderPrice" label="委托价格" width="100" />
            <el-table-column prop="orderQty" label="委托数量" width="100" />
            <el-table-column prop="matchedQty" label="已成数量" width="100" />
            <el-table-column prop="orderStatus" label="状态" width="80">
              <template #default="{ row }">{{ statusMap[row.orderStatus] || row.orderStatus }}</template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="成交记录" name="matches">
          <el-table :data="matches" class="sx-table" style="width: 100%" empty-text="暂无成交记录">
            <el-table-column prop="matchId" label="成交编号" width="160" />
            <el-table-column prop="orderId" label="委托编号" width="160" />
            <el-table-column prop="stkCode" label="证券代码" width="100" />
            <el-table-column prop="stkName" label="证券名称" width="120" />
            <el-table-column prop="trdId" label="方向" width="80">
              <template #default="{ row }">
                <span :class="row.trdId === 'B' ? 'tag-buy' : 'tag-sell'">
                  {{ row.trdId === 'B' ? '买入' : '卖出' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="matchPrice" label="成交价格" width="100" />
            <el-table-column prop="matchQty" label="成交数量" width="100" />
            <el-table-column prop="matchAmt" label="成交金额" width="120" />
            <el-table-column prop="actualTotalFee" label="总费用" width="100" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { queryOrderHistory, queryMatchHistory } from '../api/query'

const queryType = ref('custCode')
const queryValue = ref('')
const date = ref('')
const activeTab = ref('orders')
const orders = ref([])
const matches = ref([])

const statusMap = {
  '2': '已报', '5': '部撤', '6': '已撤', '7': '部成', '8': '已成', '9': '废单'
}

const queryPlaceholder = computed(() => {
  const map = { custCode: '请输入客户代码', fundAcct: '请输入资金账户', stkexAcct: '请输入证券账户' }
  return map[queryType.value] || '请输入'
})

async function queryOrders() {
  if (!queryValue.value) {
    ElMessage.warning('请输入查询值')
    return
  }
  const params = { startDate: date.value, endDate: date.value }
  params[queryType.value] = queryValue.value
  try {
    orders.value = await queryOrderHistory(params)
  } catch {
    orders.value = []
  }
}

async function queryMatches() {
  if (!queryValue.value) {
    ElMessage.warning('请输入查询值')
    return
  }
  const params = { matchDate: date.value }
  params[queryType.value] = queryValue.value
  try {
    matches.value = await queryMatchHistory(params)
  } catch {
    matches.value = []
  }
}
</script>
