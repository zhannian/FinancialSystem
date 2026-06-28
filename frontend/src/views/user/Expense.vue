<template>
  <div>
    <el-card>
      <el-form :model="query" inline size="small">
        <el-form-item label="类型"><el-input v-model="query.expenseType" clearable placeholder="精确" style="width:120px" /></el-form-item>
        <el-form-item label="支付方式"><el-input v-model="query.payWay" clearable placeholder="精确" style="width:120px" /></el-form-item>
        <el-form-item label="时间"><el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始" end-placeholder="结束" value-format="YYYY-MM-DD HH:mm:ss" style="width:260px" /></el-form-item>
        <el-form-item><el-button type="primary" @click="search">查询</el-button><el-button @click="reset">重置</el-button></el-form-item>
      </el-form>
    </el-card>
    <el-card style="margin-top:16px">
      <div style="margin-bottom:12px"><el-button type="primary" @click="openAdd">新增支出</el-button></div>
      <el-table :data="records" stripe v-loading="loading" border>
        <el-table-column prop="expenseId" label="ID" width="60" />
        <el-table-column prop="expenseAmount" label="金额" width="100"><template #default="{row}">¥{{ row.expenseAmount }}</template></el-table-column>
        <el-table-column prop="expenseType" label="类型" width="100" />
        <el-table-column prop="payWay" label="支付方式" width="100" />
        <el-table-column prop="expenseTime" label="支出时间" width="170" />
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
            <el-button size="small" type="danger" @click="handleDelete(row.expenseId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-if="total>0" v-model:page="query.page" :page-size="query.pageSize" :total="total" layout="total, prev, pager, next" style="margin-top:16px;justify-content:flex-end" @current-change="loadData" />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit?'编辑支出':'新增支出'" width="530px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="支出金额" prop="expenseAmount"><el-input-number v-model="form.expenseAmount" :min="0.01" :precision="2" style="width:100%" /></el-form-item>
        <el-form-item label="支出类型" prop="expenseType"><el-input v-model="form.expenseType" /></el-form-item>
        <el-form-item label="支付方式" prop="payWay">
          <el-select v-model="form.payWay" style="width:100%">
            <el-option label="微信支付" value="微信" /><el-option label="支付宝" value="支付宝" />
            <el-option label="银行卡" value="银行卡" /><el-option label="现金" value="现金" />
          </el-select>
        </el-form-item>
        <el-form-item label="支出时间" prop="expenseTime"><el-date-picker v-model="form.expenseTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" /></el-form-item>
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
      <iframe v-else :src="previewUrl" style="width:100%;height:500px" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules, UploadInstance } from 'element-plus'
import { Paperclip } from '@element-plus/icons-vue'
import { addExpense, deleteExpense, getExpensesPage, getExpenseById, updateExpense } from '@/api/expense'

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const userId = userInfo.userId
const token = localStorage.getItem('token') || ''

const uploadRef = ref<UploadInstance>()
const uploadAction = '/api/upload'
const uploadHeaders = { token }

const query = reactive({ page: 1, pageSize: 10, userId, expenseType: '', payWay: '' })
const dateRange = ref<[string, string] | null>(null)
const records = ref<any[]>([])
const total = ref(0)
const loading = ref(false)

const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref<number | null>(null)
const saving = ref(false)
const formRef = ref<FormInstance>()
const form = reactive({ expenseAmount: 0, expenseType: '', payWay: '', expenseTime: '', remark: '', attachmentPath: '' })

const previewVisible = ref(false)
const previewUrl = ref('')

const rules: FormRules = {
  expenseAmount: [{ required: true, message: '请输入金额', trigger: 'blur' }],
  expenseType: [{ required: true, message: '请输入支出类型', trigger: 'blur' }],
  payWay: [{ required: true, message: '请选择支付方式', trigger: 'change' }],
  expenseTime: [{ required: true, message: '请选择时间', trigger: 'change' }]
}

async function loadData() {
  loading.value = true
  try {
    const params: any = { page: query.page, pageSize: query.pageSize, userId }
    if (query.expenseType) params.expenseType = query.expenseType
    if (query.payWay) params.payWay = query.payWay
    if (dateRange.value) { params.beginTime = dateRange.value[0]; params.endTime = dateRange.value[1] }
    const res = await getExpensesPage(params)
    records.value = res.data.records
    total.value = res.data.total
  } catch {} finally { loading.value = false }
}

function search() { query.page = 1; loadData() }
function reset() { query.expenseType = ''; query.payWay = ''; dateRange.value = null; query.page = 1; loadData() }

function openAdd() {
  isEdit.value = false; editId.value = null
  form.expenseAmount = 0; form.expenseType = ''; form.payWay = ''; form.expenseTime = ''; form.remark = ''; form.attachmentPath = ''
  if (uploadRef.value) uploadRef.value.clearFiles()
  dialogVisible.value = true
}

async function openEdit(row: any) {
  isEdit.value = true; editId.value = row.expenseId
  const res = await getExpenseById(row.expenseId)
  const d = res.data
  form.expenseAmount = d.expenseAmount
  form.expenseType = d.expenseType
  form.payWay = d.payWay
  form.expenseTime = d.expenseTime
  form.remark = d.remark
  form.attachmentPath = d.attachmentPath || ''
  if (uploadRef.value) uploadRef.value.clearFiles()
  dialogVisible.value = true
}

async function handleDelete(id: number) {
  try {
    await ElMessageBox.confirm('确认删除该支出记录？', '提示', { type: 'warning' })
    await deleteExpense(id)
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
      await updateExpense({ expenseId: editId.value, ...form })
      ElMessage.success('更新成功')
    } else {
      await addExpense({ ...form, userId })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch {} finally { saving.value = false }
}

onMounted(loadData)
</script>