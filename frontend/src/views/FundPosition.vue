<template>
  <div>
    <div class="sx-page-header">
      <h2>资金持仓查询</h2>
      <p>查询客户资金账户和持仓信息</p>
    </div>

    <div class="bento-card" style="margin-bottom: var(--sx-gap)">
      <el-form :inline="true">
        <el-form-item label="客户代码">
          <el-input v-model="custCode" placeholder="请输入客户代码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="queryData" class="btn-micro">查询</el-button>
        </el-form-item>
      </el-form>
    </div>

    <template v-if="data">
      <!-- Summary Cards -->
      <div class="bento-grid bento-grid-4" style="margin-bottom: var(--sx-gap)">
        <div class="stat-card">
          <div class="stat-label">资金账户</div>
          <div class="stat-value" style="font-size: 16px">{{ data.fundAcct }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-label">总余额</div>
          <div class="stat-value">{{ formatMoney(data.balance) }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-label">可用余额</div>
          <div class="stat-value" style="color: var(--sx-primary)">{{ formatMoney(data.availableBal) }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-label">总市值</div>
          <div class="stat-value">{{ formatMoney(data.totalMarketValue) }}</div>
        </div>
      </div>

      <!-- Position Table -->
      <div class="bento-card">
        <div style="font-size: 14px; color: var(--sx-text-secondary); margin-bottom: 16px">持仓明细</div>
        <el-table :data="data.positions" class="sx-table" style="width: 100%" empty-text="暂无持仓">
          <el-table-column prop="stkCode" label="证券代码" />
          <el-table-column prop="stkName" label="证券名称" />
          <el-table-column prop="market" label="市场">
            <template #default="{ row }">{{ row.market === '0' ? '深交所' : '上交所' }}</template>
          </el-table-column>
          <el-table-column prop="totalQty" label="总数量" />
          <el-table-column prop="availableQty" label="可用数量" />
          <el-table-column prop="frozenQty" label="冻结数量" />
          <el-table-column label="市值">
            <template #default="{ row }">
              {{ row.marketValue != null ? formatMoney(row.marketValue) : '--' }}
            </template>
          </el-table-column>
        </el-table>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { queryFundAndPosition } from '../api/query'

const custCode = ref('')
const data = ref(null)

function formatMoney(val) {
  if (val == null) return '--'
  return Number(val).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

async function queryData() {
  if (!custCode.value) {
    ElMessage.warning('请输入客户代码')
    return
  }
  try {
    data.value = await queryFundAndPosition(custCode.value)
  } catch {
    data.value = null
  }
}
</script>
