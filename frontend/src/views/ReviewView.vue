<template>
  <div>
    <!-- 加载中 -->
    <el-skeleton v-if="!loaded" :rows="5" animated />

    <!-- 今日无复习任务 -->
    <el-empty v-else-if="list.length === 0" description="今日暂无复习任务，先去刷题吧" />

    <!-- 全部复习完成 -->
    <el-result v-else-if="finished" icon="success" title="今日复习完成！" sub-title="记得明天回来复习哦" />

    <!-- 逐题复习 -->
    <el-card v-else>
      <template #header>
        <div class="q-header">
          <span>
            <el-tag size="small" type="info">{{ current.moduleName }}</el-tag>
            <el-tag size="small" :type="typeTag" style="margin-left: 6px">{{ typeText }}</el-tag>
            <el-tag size="small" :type="diffTag" style="margin-left: 6px">{{ diffText }}</el-tag>
          </span>
          <span class="progress">第 {{ index + 1 }} / {{ list.length }} 题</span>
        </div>
      </template>

      <p class="stem">{{ current.stem }}</p>

      <!-- 单选 -->
      <el-radio-group v-if="current.type === 1" v-model="userAnswer" :disabled="answered">
        <el-radio v-for="(opt, key) in current.options" :key="key" :value="key" class="option">
          {{ key }}. {{ opt }}
        </el-radio>
      </el-radio-group>

      <!-- 多选 -->
      <el-checkbox-group v-else-if="current.type === 3" v-model="multiAnswer" :disabled="answered">
        <el-checkbox v-for="(opt, key) in current.options" :key="key" :value="key" class="option">
          {{ key }}. {{ opt }}
        </el-checkbox>
      </el-checkbox-group>

      <!-- 判断 -->
      <el-radio-group v-else v-model="userAnswer" :disabled="answered">
        <el-radio value="T" class="option">正确</el-radio>
        <el-radio value="F" class="option">错误</el-radio>
      </el-radio-group>

      <div style="margin-top: 24px">
        <el-button type="primary" :disabled="answered || (current.type === 3 ? multiAnswer.length === 0 : !userAnswer)" @click="submit">提交答案</el-button>
        <el-button v-if="answered" type="success" @click="next">下一题</el-button>
      </div>

      <el-alert v-if="result" :type="result.correct ? 'success' : 'error'" :closable="false" style="margin-top: 20px">
        <template #title>
          {{ result.correct ? '回答正确！' : '回答错误' }}
          <span v-if="!result.correct"> 正确答案：{{ result.correctAnswer }}</span>
        </template>
        <div v-if="result.analysis" style="margin-top: 8px">解析：{{ result.analysis }}</div>
      </el-alert>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import request from '../api'

const loaded = ref(false)
const list = ref([])
const index = ref(0)
const finished = ref(false)

const current = computed(() => list.value[index.value])
const userAnswer = ref('')
const multiAnswer = ref([])
const answered = ref(false)
const result = ref(null)

onMounted(async () => {
  const res = await request.get('/review/today')
  list.value = res.data || []
  loaded.value = true
})

const typeText = computed(() => ({ 1: '单选', 2: '判断', 3: '多选' }[current.value?.type]))
const typeTag = computed(() => ({ 1: 'primary', 2: 'warning', 3: 'success' }[current.value?.type]))
const diffText = computed(() => ({ 1: '简单', 2: '中等', 3: '困难' }[current.value?.difficulty]))
const diffTag = computed(() => ({ 1: 'success', 2: 'warning', 3: 'danger' }[current.value?.difficulty]))

async function submit() {
  let answer = userAnswer.value
  if (current.value.type === 3) {
    answer = multiAnswer.value.sort().join('')
  }
  const res = await request.post('/quiz/submit', { questionId: current.value.id, userAnswer: answer })
  result.value = res.data
  answered.value = true
}

function next() {
  if (index.value + 1 >= list.value.length) {
    finished.value = true
    return
  }
  index.value++
  userAnswer.value = ''
  multiAnswer.value = []
  answered.value = false
  result.value = null
}
</script>

<style scoped>
.q-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.stem {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
}
.option {
  display: block;
  margin: 10px 0;
}
</style>
