<template>
  <div>
    <div class="sx-page-header">
      <h2>撤单</h2>
      <p>查询并取消未成交的委托</p>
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

      <el-table :data="orders" class="sx-table" style="width: 100%" empty-text="暂无可撤委托">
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
        <el-table-column label="可撤数量" width="100">
          <template #default="{ row }">{{ row.orderQty - row.matchedQty }}</template>
        </el-table-column>
        <el-table-column prop="orderStatus" label="状态" width="80">
          <template #default="{ row }">{{ statusMap[row.orderStatus] || row.orderStatus }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="danger" size="small" @click="handleCancel(row)" class="btn-micro">撤单</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAvailableForCancel, cancelOrder } from '../api/order'

const custCode = ref('')
const orders = ref([])

const statusMap = {
  '2': '已报', '5': '部撤', '6': '已撤', '7': '部成', '8': '已成', '9': '废单'
}

async function loadOrders() {
  if (!custCode.value) {
    ElMessage.warning('请输入客户代码')
    return
  }
  try {
    orders.value = await getAvailableForCancel(custCode.value)
  } catch (e) {
    // error handled by interceptor
  }
}

async function handleCancel(row) {
  try {
    await ElMessageBox.confirm('确定要撤单吗？', '确认', { type: 'warning' })
    await cancelOrder(row.orderId)
    ElMessage.success('撤单成功')
    loadOrders()
  } catch (e) {
    if (e !== 'cancel') {
      // error handled by interceptor
    }
  }
}
</script>
