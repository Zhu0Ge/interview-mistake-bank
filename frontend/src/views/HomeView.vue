<template>
  <el-container class="layout">
    <el-aside width="200px">
      <div class="logo">📖 面试错题本</div>
      <el-menu :default-active="activeMenu" router>
        <el-menu-item index="/quiz">刷题</el-menu-item>
        <el-menu-item index="/questions">题库</el-menu-item>
        <el-menu-item index="/review">今日复习</el-menu-item>
        <el-menu-item index="/signin">签到</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span>{{ currentTitle }}</span>
        <span v-if="hasToken()" class="user-area">
          <el-button link type="danger" @click="logout">退出登录</el-button>
        </span>
        <el-button v-else link type="primary" @click="router.push('/login')">登录</el-button>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta.title || '')

// 用函数而非 computed：localStorage 不是响应式数据，函数调用每次渲染都会重新读取
function hasToken() {
  return !!localStorage.getItem('token')
}

function logout() {
  localStorage.removeItem('token')
  router.push('/login')
}
</script>

<style scoped>
.layout {
  height: 100vh;
}
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  font-weight: bold;
  color: #409eff;
}
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #eee;
}
</style>
