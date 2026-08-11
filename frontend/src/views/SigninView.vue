<template>
  <div>
    <el-card>
      <template #header>
        <div class="card-header">
          <span>📅 每日签到</span>
          <el-tag :type="today ? 'success' : 'info'" size="small">
            {{ today ? '今日已签到' : '今日未签到' }}
          </el-tag>
        </div>
      </template>

      <div class="stats">
        <el-statistic title="本月累计签到" :value="count" suffix="天" />
        <el-statistic title="连续签到" :value="continuous" suffix="天" />
      </div>

      <div class="sign-btn">
        <el-button type="primary" size="large" :disabled="today || loading" :loading="loading" @click="sign">
          {{ today ? '今日已签到' : '立即签到' }}
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../api'

const today = ref(false) // 今日是否已签
const count = ref(0) // 本月累计
const continuous = ref(0) // 连续天数
const loading = ref(false)

async function loadStats() {
  const [t, c, con] = await Promise.all([
    request.get('/sign/today'),
    request.get('/sign/count'),
    request.get('/sign/continuous')
  ])
  today.value = t.data
  count.value = c.data
  continuous.value = con.data
}

async function sign() {
  loading.value = true
  try {
    await request.post('/sign')
    ElMessage.success('签到成功')
    loadStats()
  } finally {
    loading.value = false
  }
}

onMounted(loadStats)
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.stats {
  display: flex;
  gap: 80px;
  padding: 10px 0 20px;
}
.sign-btn {
  text-align: center;
  padding: 10px 0;
}
</style>
