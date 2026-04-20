<template>
  <div>
    <div class="sx-page-header">
      <h2>委托下单</h2>
      <p>输入客户代码和证券信息进行买入或卖出操作</p>
    </div>

    <div class="bento-grid bento-grid-3">
      <!-- Main Form -->
      <div class="bento-card">
        <el-form :model="form" :rules="rules" ref="formRef" label-position="top">
          <el-form-item label="客户代码" prop="custCode">
            <div style="display: flex; gap: 8px; width: 100%">
              <el-input v-model="form.custCode" placeholder="请输入客户代码" @keyup.enter="onCustCodeQuery" style="flex: 1" />
              <el-button type="primary" @click="onCustCodeQuery">查询</el-button>
            </div>
          </el-form-item>

          <el-form-item label="资金账户" prop="fundAcct">
            <el-input v-model="form.fundAcct" placeholder="请输入资金账户" />
          </el-form-item>

          <div v-if="fundInfo" style="display: flex; gap: 24px; margin-bottom: 16px; padding: 12px; background: rgba(64, 158, 255, 0.06); border-radius: 8px">
            <div>
              <div class="stat-label">可用余额</div>
              <div style="font-size: 16px; font-weight: 600; color: var(--sx-primary)">{{ formatMoney(fundInfo.availableBal) }}</div>
            </div>
            <div>
              <div class="stat-label">冻结金额</div>
              <div style="font-size: 16px; font-weight: 600; color: var(--sx-sell)">{{ formatMoney(fundInfo.frozenAmt) }}</div>
            </div>
          </div>

          <el-form-item label="证券代码" prop="stkCode">
            <div style="display: flex; gap: 8px; width: 100%">
              <el-input v-model="form.stkCode" placeholder="请输入证券代码" @keyup.enter="onStkCodeQuery" style="flex: 1" />
              <el-button type="primary" @click="onStkCodeQuery">查询</el-button>
            </div>
          </el-form-item>

          <div v-if="stockName" style="margin-bottom: 16px; font-size: 14px; color: var(--sx-text-secondary)">
            证券名称: <span style="color: var(--sx-text-primary)">{{ stockName }}</span>
          </div>

          <!-- Buy / Sell Tabs -->
          <el-tabs v-model="form.trdId" class="sx-order-tabs" style="margin-bottom: 16px">
            <el-tab-pane label="买入" name="B" />
            <el-tab-pane label="卖出" name="S" />
          </el-tabs>

          <el-form-item label="委托价格" prop="orderPrice">
            <el-input-number v-model="form.orderPrice" :min="0" :precision="3" :step="0.001" style="width: 100%" />
          </el-form-item>

          <el-form-item label="委托数量" prop="orderQty">
            <div class="qty-buttons" style="margin-bottom: 8px">
              <button type="button" class="qty-btn" :class="{ active: form.orderQty === 100 }" @click="form.orderQty = 100">100</button>
              <button type="button" class="qty-btn" :class="{ active: form.orderQty === 200 }" @click="form.orderQty = 200">200</button>
              <button type="button" class="qty-btn" :class="{ active: form.orderQty === 500 }" @click="form.orderQty = 500">500</button>
              <button type="button" class="qty-btn" :class="{ active: form.orderQty === 1000 }" @click="form.orderQty = 1000">1000</button>
            </div>
            <el-input-number v-model="form.orderQty" :min="100" :step="100" style="width: 100%" />
          </el-form-item>

          <div style="display: flex; gap: 12px; margin-top: 8px">
            <el-button type="primary" @click="submitForm" size="large" class="btn-micro" style="flex: 1">
              {{ form.trdId === 'B' ? '买入下单' : '卖出下单' }}
            </el-button>
            <el-button @click="resetForm" size="large">重置</el-button>
          </div>
        </el-form>
      </div>

      <!-- Right Column: Quote + Fee Estimate -->
      <div style="display: flex; flex-direction: column; gap: var(--sx-gap)">
        <!-- Market Quote Card -->
        <div class="quote-card" v-if="quote">
          <div style="font-size: 13px; color: var(--sx-text-secondary); margin-bottom: 12px">行情信息</div>
          <div class="quote-price">{{ quote.currentPrice }}</div>
          <div style="margin-top: 12px">
            <div class="quote-row">
              <span>涨停价</span>
              <span style="color: var(--sx-sell)">{{ quote.limitUp }}</span>
            </div>
            <div class="quote-row">
              <span>跌停价</span>
              <span style="color: var(--sx-buy)">{{ quote.limitDown }}</span>
            </div>
          </div>
        </div>
        <div class="quote-card" v-else style="display: flex; align-items: center; justify-content: center; min-height: 160px; color: var(--sx-text-secondary); font-size: 13px; border: 1px dashed var(--sx-border); background: transparent">
          输入证券代码查看行情
        </div>

        <!-- Fee Estimate Card -->
        <div class="fee-card" v-if="form.orderPrice > 0 && form.orderQty > 0">
          <div class="fee-card-title">费用预估</div>
          <div class="fee-row">
            <span>委托金额</span>
            <span>{{ formatMoney(form.orderPrice * form.orderQty) }}</span>
          </div>
          <div class="fee-row">
            <span>佣金 ({{ commissionRate }}%)</span>
            <span>{{ formatMoney(commission) }}</span>
          </div>
          <div class="fee-row" v-if="form.trdId === 'S'">
            <span>印花税 (0.1%)</span>
            <span>{{ formatMoney(stampTax) }}</span>
          </div>
          <div class="fee-row fee-total">
            <span>总费用</span>
            <span>{{ formatMoney(totalFee) }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Success Dialog -->
    <el-dialog v-model="dialogVisible" title="下单成功" width="420px" class="sx-success-dialog" :style="{ '--el-dialog-bg-color': 'rgba(30, 33, 40, 0.92)' }">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="委托编号">{{ result.orderId }}</el-descriptions-item>
        <el-descriptions-item label="委托金额">{{ result.orderAmt }}</el-descriptions-item>
        <el-descriptions-item label="佣金">{{ result.commission }}</el-descriptions-item>
        <el-descriptions-item label="印花税">{{ result.stampTax }}</el-descriptions-item>
        <el-descriptions-item label="总费用">{{ result.totalFee }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button type="primary" @click="dialogVisible = false">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { placeOrder } from '../api/order'
import { getStockInfo, getMarketQuote } from '../api/stock'
import { queryFundAndPosition } from '../api/query'

const formRef = ref()
const dialogVisible = ref(false)
const result = ref({})
const stockName = ref('')
const quote = ref(null)
const fundInfo = ref(null)

const form = reactive({
  custCode: '',
  fundAcct: '',
  stkCode: '',
  trdId: 'B',
  orderPrice: 0,
  orderQty: 100
})

const rules = {
  custCode: [{ required: true, message: '请输入客户代码', trigger: 'blur' }],
  fundAcct: [{ required: true, message: '请输入资金账户', trigger: 'blur' }],
  stkCode: [{ required: true, message: '请输入证券代码', trigger: 'blur' }],
  orderPrice: [{ required: true, message: '请输入委托价格', trigger: 'blur' }],
  orderQty: [{ required: true, message: '请输入委托数量', trigger: 'blur' }]
}

const commissionRate = computed(() => {
  // Simplified: default 0.03%
  return 0.03
})

const commission = computed(() => {
  return Math.max(form.orderPrice * form.orderQty * 0.0003, 5)
})

const stampTax = computed(() => {
  if (form.trdId !== 'S') return 0
  return form.orderPrice * form.orderQty * 0.001
})

const totalFee = computed(() => {
  return commission.value + stampTax.value
})

function formatMoney(val) {
  if (val == null) return '--'
  return Number(val).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

async function onCustCodeQuery() {
  if (!form.custCode) return
  try {
    fundInfo.value = await queryFundAndPosition(form.custCode)
    if (fundInfo.value.fundAcct) {
      form.fundAcct = fundInfo.value.fundAcct
    }
  } catch {
    fundInfo.value = null
    form.fundAcct = ''
    ElMessage.warning('未找到该客户代码')
  }
}

async function onStkCodeQuery() {
  if (!form.stkCode) return
  try {
    const info = await getStockInfo(form.stkCode)
    stockName.value = info.stkName
    const q = await getMarketQuote(form.stkCode)
    quote.value = q
    form.orderPrice = q.currentPrice
  } catch {
    stockName.value = ''
    quote.value = null
    form.orderPrice = 0
    ElMessage.warning('未找到该证券代码')
  }
}

async function submitForm() {
  await formRef.value.validate()
  try {
    const data = await placeOrder(form)
    result.value = data
    dialogVisible.value = true
    ElMessage.success('下单成功')
  } catch (e) {
    // error handled by interceptor
  }
}

function resetForm() {
  formRef.value?.resetFields()
  stockName.value = ''
  quote.value = null
  fundInfo.value = null
}
</script>

<style scoped>
.sx-order-tabs :deep(.el-tabs__header) {
  margin-bottom: 0;
}

.sx-order-tabs :deep(.el-tabs__item) {
  font-size: 15px;
  font-weight: 500;
}

.sx-order-tabs :deep(.el-tabs__item.is-active) {
  color: var(--sx-primary);
}
</style>
