# SecuriX — Frontend Guidelines

## Tech Stack

- Vue 3.4.21 (Composition API with `<script setup>`)
- Element Plus 2.7.1
- Vue Router 4.3.0
- Pinia 2.1.7
- Axios 1.7.2
- Vite 5.2.8
- Plain JavaScript (no TypeScript)

## Project Structure

```
frontend/
├── public/
├── src/
│   ├── api/              # Axios API modules
│   │   ├── customer.js
│   │   ├── order.js
│   │   ├── match.js
│   │   ├── stock.js
│   │   └── request.js   # Axios instance config
│   ├── assets/           # Static assets
│   ├── components/       # Reusable components
│   │   ├── StockInfoCard.vue
│   │   ├── FundSummary.vue
│   │   └── OrderTable.vue
│   ├── router/           # Vue Router config
│   │   └── index.js
│   ├── stores/           # Pinia stores
│   │   └── customer.js
│   ├── views/            # Page-level components
│   │   ├── Dashboard.vue
│   │   ├── customer/
│   │   │   └── AccountOpening.vue
│   │   ├── trading/
│   │   │   ├── PlaceOrder.vue
│   │   │   ├── CancelOrder.vue
│   │   │   └── MatchTrade.vue
│   │   └── query/
│   │       ├── CustomerProfile.vue
│   │       ├── FundPosition.vue
│   │       └── OrderMatch.vue
│   ├── App.vue
│   └── main.js
├── index.html
├── vite.config.js
└── package.json
```

## Naming Conventions

| Item | Convention | Example |
|------|-----------|---------|
| Vue components | PascalCase | `PlaceOrder.vue` |
| JS modules | camelCase | `customerApi.js` |
| Pinia stores | camelCase | `useCustomerStore` |
| CSS classes | kebab-case with `sx-` prefix | `sx-order-form` |
| API endpoints | match backend paths | `/api/customer/open` |

## Component Patterns

### Composition API with `<script setup>`

All components use the Composition API. No Options API.

```vue
<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'

const form = ref({
  custName: '',
  idType: '00',
  // ...
})

const rules = {
  custName: [{ required: true, message: '请输入客户名称', trigger: 'blur' }]
}

const handleSubmit = async () => {
  // ...
}
</script>
```

### API Module Pattern

Each API domain gets its own module. All modules import a shared Axios instance.

```js
// api/request.js
import axios from 'axios'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.response.use(
  (response) => {
    if (response.data.code !== 'SUCCESS') {
      ElMessage.error(response.data.message)
      return Promise.reject(response.data)
    }
    return response.data.data
  },
  (error) => {
    ElMessage.error('Network error')
    return Promise.reject(error)
  }
)

export default request
```

```js
// api/customer.js
import request from './request'

export function openCustomer(data) {
  return request.post('/customer/open', data)
}

export function getCustomer(custCode) {
  return request.get(`/customer/${custCode}`)
}
```

## Routing

```js
// router/index.js
const routes = [
  { path: '/', name: 'Dashboard', component: () => import('@/views/Dashboard.vue') },
  { path: '/customer/open', name: 'AccountOpening', component: () => import('@/views/customer/AccountOpening.vue') },
  { path: '/trading/place', name: 'PlaceOrder', component: () => import('@/views/trading/PlaceOrder.vue') },
  { path: '/trading/cancel', name: 'CancelOrder', component: () => import('@/views/trading/CancelOrder.vue') },
  { path: '/trading/match', name: 'MatchTrade', component: () => import('@/views/trading/MatchTrade.vue') },
  { path: '/query/profile', name: 'CustomerProfile', component: () => import('@/views/query/CustomerProfile.vue') },
  { path: '/query/fund', name: 'FundPosition', component: () => import('@/views/query/FundPosition.vue') },
  { path: '/query/orders', name: 'OrderMatch', component: () => import('@/views/query/OrderMatch.vue') },
]
```

All routes use lazy loading via dynamic `import()`.

## State Management (Pinia)

Only use Pinia for state shared across multiple views. For single-view state, use `ref()`/`reactive()`.

```js
// stores/customer.js
import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useCustomerStore = defineStore('customer', () => {
  const currentCustomer = ref(null)
  const fundAccount = ref(null)

  function setCustomer(data) {
    currentCustomer.value = data
  }

  return { currentCustomer, fundAccount, setCustomer }
})
```

## Element Plus Usage

### Forms

- Use `el-form` with `:rules` for all input forms
- Use `el-form-item` with `prop` binding for validation messages
- Use `el-select` for dropdowns (ID type, account class, direction)
- Use `el-input-number` for price and quantity inputs

### Tables

- Use `el-table` for all data tables
- Use `el-table-column` with `prop` binding
- Use scoped slots for action buttons

### Feedback

- `ElMessage.success()` for success notifications
- `ElMessage.error()` for error notifications
- `ElMessageBox.confirm()` for destructive action confirmations (cancel order, etc.)
- `ElDialog` for modal forms (match trade entry)

## Styling

- Use Element Plus built-in styles as base
- Custom styles go in component `<style scoped>` blocks
- Custom utility classes prefixed with `sx-`
- Layout: sidebar + content area using Element Plus `el-container`
- Font: system default (no custom font loading)
- Colors: Element Plus default theme, no custom theme overrides for MVP

## Error Handling

- API interceptor catches all HTTP errors and shows `ElMessage.error()`
- Backend error codes map to Chinese messages via a translation map in `api/request.js`
- Form validation errors shown inline via Element Plus form validation

## Build Configuration

```js
// vite.config.js
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': '/src'
    }
  },
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
```
