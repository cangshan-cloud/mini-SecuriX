<template>
  <div>
    <div class="sx-page-header">
      <h2>客户开户</h2>
      <p>填写客户信息开通新的证券账户</p>
    </div>

    <div class="bento-card" style="max-width: 680px">
      <el-form :model="form" :rules="rules" ref="formRef" label-position="top">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="客户姓名" prop="custName">
              <el-input v-model="form.custName" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="账户类别" prop="cuacctCls">
              <el-select v-model="form.cuacctCls" placeholder="请选择" style="width: 100%">
                <el-option label="散户" value="0" />
                <el-option label="中户" value="1" />
                <el-option label="大户" value="2" />
                <el-option label="机构" value="3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="证件类型" prop="idType">
              <el-select v-model="form.idType" placeholder="请选择" style="width: 100%">
                <el-option label="身份证" value="00" />
                <el-option label="护照" value="01" />
                <el-option label="军官证" value="02" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="证件号码" prop="idNo">
              <el-input v-model="form.idNo" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="上海股东账号" prop="shAcct">
              <el-input v-model="form.shAcct" placeholder="A + 9位数字" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="深圳股东账号" prop="szAcct">
              <el-input v-model="form.szAcct" placeholder="0 + 9位数字" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="初始资金" prop="initialBalance">
              <el-input-number v-model="form.initialBalance" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <div style="display: flex; gap: 12px; margin-top: 8px">
          <el-button type="primary" @click="submitForm" size="large" class="btn-micro" style="flex: 1">提交开户</el-button>
          <el-button @click="resetForm" size="large">重置</el-button>
        </div>
      </el-form>

      <el-dialog v-model="dialogVisible" title="开户成功" width="420px" :style="{ '--el-dialog-bg-color': 'rgba(30, 33, 40, 0.92)' }">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="客户代码">{{ result.custCode }}</el-descriptions-item>
          <el-descriptions-item label="资金账户">{{ result.fundAcct }}</el-descriptions-item>
        </el-descriptions>
        <template #footer>
          <el-button type="primary" @click="dialogVisible = false">确定</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { openCustomer } from '../api/customer'

const formRef = ref()
const dialogVisible = ref(false)
const result = ref({})

const form = reactive({
  custName: '',
  idType: '',
  idNo: '',
  cuacctCls: '',
  shAcct: '',
  szAcct: '',
  initialBalance: 100000
})

const rules = {
  custName: [{ required: true, message: '请输入客户姓名', trigger: 'blur' }],
  idType: [{ required: true, message: '请选择证件类型', trigger: 'change' }],
  idNo: [{ required: true, message: '请输入证件号码', trigger: 'blur' }],
  cuacctCls: [{ required: true, message: '请选择账户类别', trigger: 'change' }],
  shAcct: [{ required: true, message: '请输入上海股东账号', trigger: 'blur' }],
  szAcct: [{ required: true, message: '请输入深圳股东账号', trigger: 'blur' }],
  initialBalance: [{ required: true, message: '请输入初始资金', trigger: 'blur' }]
}

async function submitForm() {
  await formRef.value.validate()
  try {
    const data = await openCustomer(form)
    result.value = data
    dialogVisible.value = true
    ElMessage.success('开户成功')
    resetForm()
  } catch (e) {
    // error handled by interceptor
  }
}

function resetForm() {
  formRef.value?.resetFields()
}
</script>
