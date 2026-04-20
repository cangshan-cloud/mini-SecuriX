import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Dashboard',
    component: () => import('../views/Dashboard.vue')
  },
  {
    path: '/account-opening',
    name: 'AccountOpening',
    component: () => import('../views/AccountOpening.vue')
  },
  {
    path: '/place-order',
    name: 'PlaceOrder',
    component: () => import('../views/PlaceOrder.vue')
  },
  {
    path: '/cancel-order',
    name: 'CancelOrder',
    component: () => import('../views/CancelOrder.vue')
  },
  {
    path: '/match-trade',
    name: 'MatchTrade',
    component: () => import('../views/MatchTrade.vue')
  },
  {
    path: '/customer-profile',
    name: 'CustomerProfile',
    component: () => import('../views/CustomerProfile.vue')
  },
  {
    path: '/fund-position',
    name: 'FundPosition',
    component: () => import('../views/FundPosition.vue')
  },
  {
    path: '/order-match',
    name: 'OrderMatch',
    component: () => import('../views/OrderMatch.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
