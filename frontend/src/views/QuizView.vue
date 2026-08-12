<template>
  <div>
    <el-card v-if="!current">
      <h3>选择模块开始刷题</h3>
      <el-radio-group v-model="moduleId">
        <el-radio-button v-for="m in modules" :key="m.id" :value="m.id">
          {{ m.name }}
        </el-radio-button>
      </el-radio-group>
      <div style="margin-top: 20px">
        <el-button type="primary" :disabled="!moduleId" @click="nextQuestion">随机出题</el-button>
      </div>
    </el-card>

    <el-card v-else>
      <template #header>
        <div class="q-header">
          <span>
            <el-tag size="small" type="info">{{ current.moduleName }}</el-tag>
            <el-tag size="small" :type="typeTag" style="margin-left: 6px">{{ typeText }}</el-tag>
            <el-tag size="small" :type="diffTag" style="margin-left: 6px">{{ diffText }}</el-tag>
          </span>
          <el-button size="small" @click="nextQuestion">换一题</el-button>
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
        <el-button v-if="answered" type="success" @click="nextQuestion">下一题</el-button>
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

const modules = ref([])
const moduleId = ref(null)
const current = ref(null)
const userAnswer = ref('')
const multiAnswer = ref([])
const answered = ref(false)
const result = ref(null)

onMounted(async () => {
  const res = await request.get('/modules')
  modules.value = res.data
  if (modules.value.length > 0) {
    moduleId.value = modules.value[0].id
  }
})

const typeText = computed(() => ({ 1: '单选', 2: '判断', 3: '多选' }[current.value?.type]))
const typeTag = computed(() => ({ 1: 'primary', 2: 'warning', 3: 'success' }[current.value?.type]))
const diffText = computed(() => ({ 1: '简单', 2: '中等', 3: '困难' }[current.value?.difficulty]))
const diffTag = computed(() => ({ 1: 'success', 2: 'warning', 3: 'danger' }[current.value?.difficulty]))

async function nextQuestion() {
  const res = await request.get('/quiz/random', { params: { moduleId: moduleId.value } })
  current.value = res.data
  userAnswer.value = ''
  multiAnswer.value = []
  answered.value = false
  result.value = null
}

async function submit() {
  let answer = userAnswer.value
  if (current.value.type === 3) {
    answer = multiAnswer.value.sort().join('')
  }
  const res = await request.post('/quiz/submit', { questionId: current.value.id, userAnswer: answer })
  result.value = res.data
  answered.value = true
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
