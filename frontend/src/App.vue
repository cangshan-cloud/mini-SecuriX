<template>
  <el-container style="height: 100vh">
    <aside class="sx-sidebar">
      <div class="sx-logo">SecuriX</div>
      <nav class="sx-menu">
        <div class="sx-menu-group">概览</div>
        <router-link to="/" class="sx-menu-item" :class="{ active: route.path === '/' }">首页</router-link>

        <div class="sx-menu-group" style="margin-top: 16px">交易操作</div>
        <router-link to="/account-opening" class="sx-menu-item" :class="{ active: route.path === '/account-opening' }">开户</router-link>
        <router-link to="/place-order" class="sx-menu-item" :class="{ active: route.path === '/place-order' }">委托下单</router-link>
        <router-link to="/cancel-order" class="sx-menu-item" :class="{ active: route.path === '/cancel-order' }">撤单</router-link>
        <router-link to="/match-trade" class="sx-menu-item" :class="{ active: route.path === '/match-trade' }">成交</router-link>

        <div class="sx-menu-group" style="margin-top: 16px">信息查询</div>
        <router-link to="/customer-profile" class="sx-menu-item" :class="{ active: route.path === '/customer-profile' }">客户资料</router-link>
        <router-link to="/fund-position" class="sx-menu-item" :class="{ active: route.path === '/fund-position' }">资金持仓</router-link>
        <router-link to="/order-match" class="sx-menu-item" :class="{ active: route.path === '/order-match' }">委托成交</router-link>
      </nav>
      <div class="sx-theme-toggle" @click="toggleTheme">
        <span>{{ isDark ? '☀' : '☾' }}</span>
        <span>{{ isDark ? '切换亮色' : '切换暗色' }}</span>
      </div>
    </aside>
    <el-main style="padding: 24px; background-color: var(--sx-bg-page); overflow-y: auto">
      <router-view v-slot="{ Component }">
        <transition name="fade-slide" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const isDark = ref(false)

function toggleTheme() {
  isDark.value = !isDark.value
  document.documentElement.classList.toggle('dark', isDark.value)
  localStorage.setItem('securix-theme', isDark.value ? 'dark' : 'light')
}

onMounted(() => {
  const saved = localStorage.getItem('securix-theme')
  if (saved === 'dark') {
    isDark.value = true
    document.documentElement.classList.add('dark')
  }
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
</style>
