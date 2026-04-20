<template>
  <div>
    <div class="sx-page-header">
      <h2>成交</h2>
      <p>对可成交的委托执行成交操作</p>
    </div>

    <div class="bento-card">
      <el-form :inline="true" style="margin-bottom: 16px">
        <el-form-item label="客户代码">
          <el-input v-model="custCode" placeholder="请输入客户代码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadOrders" class="btn-micro">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="orders" class="sx-table" style="width: 100%" empty-text="暂无可成交委托">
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
        <el-table-column label="剩余数量" width="100">
          <template #default="{ row }">{{ row.orderQty - row.matchedQty }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="openMatchDialog(row)" class="btn-micro">成交</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- Match Dialog -->
    <el-dialog v-model="dialogVisible" title="执行成交" width="420px" :style="{ '--el-dialog-bg-color': 'rgba(30, 33, 40, 0.92)' }">
      <el-form :model="matchForm" label-position="top">
        <el-form-item label="成交价格">
          <el-input-number v-model="matchForm.matchPrice" :min="0" :precision="3" :step="0.001" style="width: 100%" />
          <div style="color: var(--sx-text-secondary); font-size: 12px; margin-top: 4px">
            涨停: {{ limitUp }} / 跌停: {{ limitDown }}
          </div>
        </el-form-item>
        <el-form-item label="成交数量">
          <el-input-number v-model="matchForm.matchQty" :min="100" :max="maxMatchQty" :step="100" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="executeMatch" class="btn-micro">确认成交</el-button>
      </template>
    </el-dialog>

    <!-- Result Dialog -->
    <el-dialog v-model="resultVisible" title="成交成功" width="420px" :style="{ '--el-dialog-bg-color': 'rgba(30, 33, 40, 0.92)' }">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="成交编号">{{ matchResult.matchId }}</el-descriptions-item>
        <el-descriptions-item label="成交金额">{{ matchResult.matchAmt }}</el-descriptions-item>
        <el-descriptions-item label="实际佣金">{{ matchResult.actualCommission }}</el-descriptions-item>
        <el-descriptions-item label="实际印花税">{{ matchResult.actualStampTax }}</el-descriptions-item>
        <el-descriptions-item label="实际总费用">{{ matchResult.actualTotalFee }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button type="primary" @click="resultVisible = false">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { getAvailableForMatch } from '../api/order'
import { matchOrder } from '../api/match'
import { queryMarketQuote } from '../api/query'

const custCode = ref('')
const orders = ref([])
const dialogVisible = ref(false)
const resultVisible = ref(false)
const matchResult = ref({})
const maxMatchQty = ref(0)
const currentOrderId = ref('')
const limitUp = ref(0)
const limitDown = ref(0)

const matchForm = reactive({
  matchPrice: 0,
  matchQty: 100
})

async function loadOrders() {
  if (!custCode.value) {
    ElMessage.warning('请输入客户代码')
    return
  }
  try {
    orders.value = await getAvailableForMatch(custCode.value)
  } catch (e) {
    // error handled by interceptor
  }
}

async function openMatchDialog(row) {
  currentOrderId.value = row.orderId
  matchForm.matchPrice = row.orderPrice
  matchForm.matchQty = row.orderQty - row.matchedQty
  maxMatchQty.value = row.orderQty - row.matchedQty
  try {
    const quote = await queryMarketQuote(row.stkCode)
    limitUp.value = quote.limitUp
    limitDown.value = quote.limitDown
  } catch {
    limitUp.value = 0
    limitDown.value = 0
  }
  dialogVisible.value = true
}

async function executeMatch() {
  if (matchForm.matchPrice <= 0) {
    ElMessage.error('成交价格必须大于0')
    return
  }
  if (matchForm.matchPrice > limitUp.value || matchForm.matchPrice < limitDown.value) {
    ElMessage.error('成交价格超出涨跌停范围')
    return
  }
  try {
    const data = await matchOrder({
      orderId: currentOrderId.value,
      matchPrice: matchForm.matchPrice,
      matchQty: matchForm.matchQty
    })
    matchResult.value = data
    dialogVisible.value = false
    resultVisible.value = true
    ElMessage.success('成交成功')
    loadOrders()
  } catch (e) {
    // error handled by interceptor
  }
}
</script>
