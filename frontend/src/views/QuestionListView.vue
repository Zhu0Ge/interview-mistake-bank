<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-select v-model="moduleId" placeholder="全部模块" clearable style="width: 160px" @change="load">
          <el-option v-for="m in modules" :key="m.id" :label="m.name" :value="m.id" />
        </el-select>
        <el-button type="primary" @click="dialogVisible = true">新增题目</el-button>
      </div>

      <el-table :data="list" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="题型" width="80">
          <template #default="{ row }">{{ { 1: '单选', 2: '判断', 3: '多选' }[row.type] }}</template>
        </el-table-column>
        <el-table-column prop="stem" label="题干" show-overflow-tooltip />
        <el-table-column label="难度" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="['success', 'warning', 'danger'][row.difficulty - 1]">
              {{ { 1: '简单', 2: '中等', 3: '困难' }[row.difficulty] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-popconfirm title="确认删除该题？" @confirm="remove(row.id)">
              <template #reference>
                <el-button size="small" type="danger" link>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="page"
        :page-size="size"
        :total="total"
        layout="total, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end"
        @current-change="load"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" title="新增题目" width="640px">
      <el-form :model="form" label-width="70px">
        <el-form-item label="模块">
          <el-select v-model="form.moduleId" style="width: 100%">
            <el-option v-for="m in modules" :key="m.id" :label="m.name" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="题型">
          <el-radio-group v-model="form.type">
            <el-radio :value="1">单选</el-radio>
            <el-radio :value="2">判断</el-radio>
            <el-radio :value="3">多选</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="题干">
          <el-input v-model="form.stem" type="textarea" :rows="3" placeholder="请输入题干" />
        </el-form-item>
        <el-form-item v-if="form.type !== 2" label="选项">
          <div style="width: 100%">
            <el-input v-for="k in ['A', 'B', 'C', 'D']" :key="k" v-model="options[k]" :placeholder="`选项 ${k}`" style="margin-bottom: 8px" />
          </div>
        </el-form-item>
        <el-form-item label="答案">
          <el-input v-model="form.answer" :placeholder="form.type === 2 ? 'T 正确 / F 错误' : form.type === 3 ? '多选如：AB' : '如：A'" style="width: 200px" />
        </el-form-item>
        <el-form-item label="解析">
          <el-input v-model="form.analysis" type="textarea" :rows="2" placeholder="答案解析（选填）" />
        </el-form-item>
        <el-form-item label="难度">
          <el-radio-group v-model="form.difficulty">
            <el-radio :value="1">简单</el-radio>
            <el-radio :value="2">中等</el-radio>
            <el-radio :value="3">困难</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="add">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../api'

const modules = ref([])
const list = ref([])
const moduleId = ref(null)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const options = reactive({ A: '', B: '', C: '', D: '' })
const form = reactive({ moduleId: null, type: 1, stem: '', answer: '', analysis: '', difficulty: 1 })

onMounted(async () => {
  const res = await request.get('/modules')
  modules.value = res.data
  load()
})

async function load() {
  const res = await request.get('/questions', {
    params: { moduleId: moduleId.value, page: page.value, size: size.value }
  })
  list.value = res.data.records
  total.value = Number(res.data.total)
}

async function add() {
  if (!form.moduleId || !form.stem || !form.answer) {
    ElMessage.warning('请填写模块、题干和答案')
    return
  }
  const payload = { ...form }
  if (form.type !== 2) {
    const opts = {}
    for (const k of ['A', 'B', 'C', 'D']) {
      if (options[k]) opts[k] = options[k]
    }
    payload.options = JSON.stringify(opts)
  }
  await request.post('/questions', payload)
  ElMessage.success('添加成功')
  dialogVisible.value = false
  Object.keys(options).forEach((k) => (options[k] = ''))
  form.moduleId = null; form.type = 1; form.stem = ''; form.answer = ''; form.analysis = ''; form.difficulty = 1
  load()
}

async function remove(id) {
  await request.delete(`/questions/${id}`)
  ElMessage.success('删除成功')
  load()
}
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
}
</style>
