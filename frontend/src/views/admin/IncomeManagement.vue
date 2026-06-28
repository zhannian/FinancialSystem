<template>
  <div>
    <el-card>
      <el-form :model="query" inline size="small">
        <el-form-item label="用户ID"><el-input v-model="query.userId" clearable placeholder="精确" style="width:120px" /></el-form-item>
        <el-form-item label="类型"><el-input v-model="query.incomeType" clearable placeholder="精确" style="width:120px" /></el-form-item>
        <el-form-item label="来源"><el-input v-model="query.incomeSource" clearable placeholder="精确" style="width:120px" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width:110px">
            <el-option label="待审批" value="pending" />
            <el-option label="已通过" value="approved" />
            <el-option label="已驳回" value="rejected" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间"><el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始" end-placeholder="结束" value-format="YYYY-MM-DD HH:mm:ss" style="width:260px" /></el-form-item>
        <el-form-item><el-button type="primary" @click="search">查询</el-button><el-button @click="reset">重置</el-button></el-form-item>
      </el-form>
    </el-card>
    <el-card style="margin-top:16px">
      <div style="margin-bottom:12px"><el-button type="primary" @click="openAdd">新增收入</el-button></div>
      <el-table :data="records" stripe v-loading="loading" border>
        <el-table-column prop="incomeId" label="ID" width="60" />
        <el-table-column prop="userId" label="用户ID" width="70" />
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
        <el-table-column label="状态" width="80">
          <template #default="{row}">
            <el-tag v-if="row.status==='pending'" type="warning" size="small">待审批</el-tag>
            <el-tag v-else-if="row.status==='approved'" type="success" size="small">通过</el-tag>
            <el-tag v-else-if="row.status==='rejected'" type="danger" size="small">驳回</el-tag>
            <el-tag v-else type="info" size="small">-</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="120" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{row}">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.incomeId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-if="total>0" v-model:page="query.page" :page-size="query.pageSize" :total="total" layout="total, prev, pager, next" style="margin-top:16px;justify-content:flex-end" @current-change="loadData" />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit?'编辑收入':'新增收入'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="用户ID" prop="userId"><el-input-number v-model="form.userId" :min="1" /></el-form-item>
        <el-form-item label="收入金额" prop="incomeAmount"><el-input-number v-model="form.incomeAmount" :min="0.01" :precision="2" style="width:100%" /></el-form-item>
        <el-form-item label="收入类型" prop="incomeType"><el-input v-model="form.incomeType" /></el-form-item>
        <el-form-item label="收入来源" prop="incomeSource"><el-input v-model="form.incomeSource" /></el-form-item>
        <el-form-item label="收入时间" prop="incomeTime"><el-date-picker v-model="form.incomeTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" /></el-form-item>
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
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { Paperclip } from '@element-plus/icons-vue'
import { getIncomesPage, addIncome, updateIncome, deleteIncome } from '@/api/income'

const loading = ref(false), saving = ref(false), dialogVisible = ref(false), isEdit = ref(false)
const formRef = ref<FormInstance>()
const records = ref<any[]>([]), total = ref(0)
const dateRange = ref<any>(null)

const query = reactive({ page: 1, pageSize: 10, userId: undefined as number | undefined, incomeType: '', incomeSource: '', beginTime: undefined as string | undefined, endTime: undefined as string | undefined, status: '' })

const defaultForm = { incomeId: 0, userId: 1, incomeAmount: 0, incomeType: '', incomeSource: '', incomeTime: '', remark: '' }
const form = reactive({ ...defaultForm })

const previewVisible = ref(false)
const previewUrl = ref('')

const rules: FormRules = {
  userId: [{ required: true, message: '请输入用户ID', trigger: 'blur' }],
  incomeAmount: [{ required: true, message: '请输入收入金额', trigger: 'blur' }]
}

async function loadData() {
  if (dateRange.value) { query.beginTime = dateRange.value[0]; query.endTime = dateRange.value[1] }
  else { query.beginTime = undefined; query.endTime = undefined }
  loading.value = true
  try {
    const params: any = { page: query.page, pageSize: query.pageSize }
    if (query.userId) params.userId = query.userId
    if (query.incomeType) params.incomeType = query.incomeType
    if (query.incomeSource) params.incomeSource = query.incomeSource
    if (query.beginTime) params.beginTime = query.beginTime
    if (query.endTime) params.endTime = query.endTime
    if (query.status) params.status = query.status
    const res = await getIncomesPage(params)
    total.value = res.data.total
    records.value = res.data.records
  } catch {} finally { loading.value = false }
}
function search() { query.page = 1; loadData() }
function reset() { query.page = 1; query.userId = undefined; query.incomeType = ''; query.incomeSource = ''; query.status = ''; dateRange.value = null; query.beginTime = undefined; query.endTime = undefined; loadData() }
function openAdd() { isEdit.value = false; Object.assign(form, defaultForm); dialogVisible.value = true; nextTick(() => formRef.value?.clearValidate()) }
function openEdit(row: any) { isEdit.value = true; Object.assign(form, row); dialogVisible.value = true; nextTick(() => formRef.value?.clearValidate()) }

function viewAttachment(path: string) { previewUrl.value = `/api/file/${path}`; previewVisible.value = true }

async function handleSave() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (isEdit.value) { await updateIncome(form); ElMessage.success('修改成功') }
    else { await addIncome(form); ElMessage.success('新增成功') }
    dialogVisible.value = false; loadData()
  } catch {} finally { saving.value = false }
}
async function handleDelete(id: number) {
  try { await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' }); await deleteIncome(id); ElMessage.success('删除成功'); loadData() } catch {}
}
onMounted(loadData)
</script>