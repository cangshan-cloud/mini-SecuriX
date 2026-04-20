import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useCustomerStore = defineStore('customer', () => {
  const currentCustCode = ref('')
  const currentFundAcct = ref('')

  function setCustomer(custCode, fundAcct) {
    currentCustCode.value = custCode
    currentFundAcct.value = fundAcct
  }

  function clearCustomer() {
    currentCustCode.value = ''
    currentFundAcct.value = ''
  }

  return { currentCustCode, currentFundAcct, setCustomer, clearCustomer }
})
