<template>
  <div>
    <div class="sx-page-header">
      <h2>客户资料查询</h2>
      <p>按客户代码查询详细资料信息</p>
    </div>

    <div class="bento-card">
      <el-form :inline="true" style="margin-bottom: 16px">
        <el-form-item label="客户代码">
          <el-input v-model="custCode" placeholder="请输入客户代码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="queryProfile" class="btn-micro">查询</el-button>
        </el-form-item>
      </el-form>

      <el-descriptions v-if="profile" :column="2" border class="sx-desc">
        <el-descriptions-item label="客户代码">{{ profile.custCode }}</el-descriptions-item>
        <el-descriptions-item label="客户姓名">{{ profile.custName }}</el-descriptions-item>
        <el-descriptions-item label="证件类型">{{ profile.idTypeName }}</el-descriptions-item>
        <el-descriptions-item label="证件号码">{{ profile.idNo }}</el-descriptions-item>
        <el-descriptions-item label="账户类别">{{ profile.cuacctClsName }}</el-descriptions-item>
        <el-descriptions-item label="开户日期">{{ profile.createDate }}</el-descriptions-item>
        <el-descriptions-item label="上海股东账号">{{ profile.shAcct }}</el-descriptions-item>
        <el-descriptions-item label="深圳股东账号">{{ profile.szAcct }}</el-descriptions-item>
      </el-descriptions>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { queryCustomerProfile } from '../api/query'

const custCode = ref('')
const profile = ref(null)

async function queryProfile() {
  if (!custCode.value) {
    ElMessage.warning('请输入客户代码')
    return
  }
  try {
    profile.value = await queryCustomerProfile(custCode.value)
  } catch {
    profile.value = null
  }
}
</script>

<style scoped>
.sx-desc :deep(.el-descriptions__label) {
  color: var(--sx-text-secondary);
}

.sx-desc :deep(.el-descriptions__content) {
  color: var(--sx-text-primary);
}

.sx-desc :deep(.el-descriptions__body) {
  background-color: var(--sx-bg-card);
}

.sx-desc :deep(.el-descriptions__table) {
  --el-descriptions-item-bordered-label-background: #2a2d35;
}
</style>
