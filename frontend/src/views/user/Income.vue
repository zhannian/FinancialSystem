<template>
  <div>
    <el-card>
      <el-form :model="query" inline size="small">
        <el-form-item label="类型"><el-input v-model="query.incomeType" clearable placeholder="精确" style="width:120px" /></el-form-item>
        <el-form-item label="来源"><el-input v-model="query.incomeSource" clearable placeholder="精确" style="width:120px" /></el-form-item>
        <el-form-item label="时间"><el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始" end-placeholder="结束" value-format="YYYY-MM-DD HH:mm:ss" style="width:260px" /></el-form-item>
        <el-form-item><el-button type="primary" @click="search">查询</el-button><el-button @click="reset">重置</el-button></el-form-item>
      </el-form>
    </el-card>
    <el-card style="margin-top:16px">
      <div style="margin-bottom:12px"><el-button type="primary" @click="openAdd">新增收入</el-button></div>
      <el-table :data="records" stripe v-loading="loading" border>
        <el-table-column prop="incomeId" label="ID" width="60" />
        <el-table-column prop="incomeAmount" label="金额" width="100"><template #default="{row}">¥{{ row.incomeAmount }}</template></el-table-column>
        <el-table-column prop="incomeType" label="类型" width="100" />
        <el-table-column prop="incomeSource" label="来源" width="120" />
        <el-table-column prop="incomeTime" label="收入时间" width="170" />
        <el-table-column label="附件" width="60">
          <template #default="{row}">
            <el-button v-if="row.attachmentPath" link type="primary" @click="viewAttachment(row.attachmentPath)">
              <el-icon><Paperclip /></el-icon>
            </el-button>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{row}">
            <el-tag v-if="row.status==='pending'" type="warning" size="small">待审批</el-tag>
            <el-tag v-else-if="row.status==='approved'" type="success" size="small">已通过</el-tag>
            <el-tag v-else-if="row.status==='rejected'" type="danger" size="small">已驳回</el-tag>
            <el-tag v-else type="info" size="small">-</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="120" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{row}">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.incomeId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-if="total>0" v-model:page="query.page" :page-size="query.pageSize" :total="total" layout="total, prev, pager, next" style="margin-top:16px;justify-content:flex-end" @current-change="loadData" />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit?'编辑收入':'新增收入'" width="530px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="收入金额" prop="incomeAmount"><el-input-number v-model="form.incomeAmount" :min="0.01" :precision="2" style="width:100%" /></el-form-item>
        <el-form-item label="收入类型" prop="incomeType"><el-input v-model="form.incomeType" /></el-form-item>
        <el-form-item label="收入来源" prop="incomeSource"><el-input v-model="form.incomeSource" /></el-form-item>
        <el-form-item label="收入时间" prop="incomeTime"><el-date-picker v-model="form.incomeTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" /></el-form-item>
        <el-form-item label="上传凭证">
          <el-upload
            ref="uploadRef"
            :headers="uploadHeaders"
            :action="uploadAction"
            :limit="1"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :on-remove="handleUploadRemove"
            accept="image/*,.pdf"
          >
            <el-button size="small" type="primary">选择文件</el-button>
            <template #tip><span class="el-upload__tip">支持图片或PDF</span></template>
          </el-upload>
        </el-form-item>
        <el-form-item label="备注" prop="remark"><el-input v-model="form.remark" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="previewVisible" title="附件预览" width="600px">
      <img v-if="previewUrl" :src="previewUrl" style="max-width:100%;display:block;margin:0 auto" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules, UploadInstance } from 'element-plus'
import { Paperclip } from '@element-plus/icons-vue'
import { addIncome, deleteIncome, getIncomesPage, getIncomeById, updateIncome } from '@/api/income'

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const userId = userInfo.userId
const token = localStorage.getItem('token') || ''

const uploadRef = ref<UploadInstance>()
const uploadAction = '/api/upload'
const uploadHeaders = { token }

const query = reactive({ page: 1, pageSize: 10, userId, incomeType: '', incomeSource: '' })
const dateRange = ref<[string, string] | null>(null)
const records = ref<any[]>([])
const total = ref(0)
const loading = ref(false)

const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref<number | null>(null)
const saving = ref(false)
const formRef = ref<FormInstance>()
const form = reactive({ incomeAmount: 0, incomeType: '', incomeSource: '', incomeTime: '', remark: '', attachmentPath: '' })

const previewVisible = ref(false)
const previewUrl = ref('')

const rules: FormRules = {
  incomeAmount: [{ required: true, message: '请输入金额', trigger: 'blur' }],
  incomeType: [{ required: true, message: '请输入收入类型', trigger: 'blur' }],
  incomeTime: [{ required: true, message: '请选择时间', trigger: 'change' }]
}

async function loadData() {
  loading.value = true
  try {
    const params: any = { page: query.page, pageSize: query.pageSize, userId }
    if (query.incomeType) params.incomeType = query.incomeType
    if (query.incomeSource) params.incomeSource = query.incomeSource
    if (dateRange.value) { params.beginTime = dateRange.value[0]; params.endTime = dateRange.value[1] }
    const res = await getIncomesPage(params)
    records.value = res.data.records
    total.value = res.data.total
  } catch {} finally { loading.value = false }
}

function search() { query.page = 1; loadData() }
function reset() { query.incomeType = ''; query.incomeSource = ''; dateRange.value = null; query.page = 1; loadData() }

function openAdd() {
  isEdit.value = false; editId.value = null
  form.incomeAmount = 0; form.incomeType = ''; form.incomeSource = ''; form.incomeTime = ''; form.remark = ''; form.attachmentPath = ''
  if (uploadRef.value) uploadRef.value.clearFiles()
  dialogVisible.value = true
}

async function openEdit(row: any) {
  isEdit.value = true; editId.value = row.incomeId
  const res = await getIncomeById(row.incomeId)
  const d = res.data
  form.incomeAmount = d.incomeAmount
  form.incomeType = d.incomeType
  form.incomeSource = d.incomeSource
  form.incomeTime = d.incomeTime
  form.remark = d.remark
  form.attachmentPath = d.attachmentPath || ''
  if (uploadRef.value) uploadRef.value.clearFiles()
  dialogVisible.value = true
}

async function handleDelete(id: number) {
  try {
    await ElMessageBox.confirm('确认删除该收入记录？', '提示', { type: 'warning' })
    await deleteIncome(id)
    ElMessage.success('删除成功')
    loadData()
  } catch {}
}

function handleUploadSuccess(response: any) {
  if (response.code === 1 && response.data) {
    form.attachmentPath = response.data
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.msg || '上传失败')
  }
}

function handleUploadError() {
  ElMessage.error('上传失败，请重试')
}

function handleUploadRemove() {
  form.attachmentPath = ''
}

function viewAttachment(path: string) {
  previewUrl.value = `/api/file/${path}`
  previewVisible.value = true
}

async function handleSave() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (isEdit.value && editId.value) {
      await updateIncome({ incomeId: editId.value, ...form })
      ElMessage.success('更新成功')
    } else {
      await addIncome({ ...form, userId })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch {} finally { saving.value = false }
}

onMounted(loadData)
</script>