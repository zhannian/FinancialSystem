<template>
  <div>
    <el-card>
      <el-form :model="query" inline size="small">
        <el-form-item label="用户名"><el-input v-model="query.username" clearable placeholder="模糊搜索" style="width:150px" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="query.realName" clearable placeholder="模糊搜索" style="width:150px" /></el-form-item>
        <el-form-item label="岗位"><el-input v-model="query.role" clearable placeholder="精确匹配" style="width:120px" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width:100px">
            <el-option label="启用" :value="1" /><el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" @click="search">查询</el-button><el-button @click="reset">重置</el-button></el-form-item>
      </el-form>
    </el-card>
    <el-card style="margin-top:16px">
      <div style="margin-bottom:12px"><el-button type="primary" @click="openAdd">新增用户</el-button></div>
      <el-table :data="records" stripe v-loading="loading" border>
        <el-table-column prop="userId" label="ID" width="60" />
        <el-table-column prop="userName" label="用户名" width="120" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="email" label="邮箱" min-width="160" />
        <el-table-column prop="role" label="岗位" width="100" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{row}"><el-tag :type="row.status===1?'success':'danger'" size="small">{{ row.status===1?'启用':'禁用' }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{row}">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.userId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-if="total>0" v-model:page="query.page" :page-size="query.pageSize" :total="total" layout="total, prev, pager, next" style="margin-top:16px;justify-content:flex-end" @current-change="loadData" />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit?'编辑用户':'新增用户'" width="500px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="用户名" prop="userName"><el-input v-model="form.userName" :disabled="isEdit" /></el-form-item>
        <el-form-item label="密码" :prop="isEdit?'':'password'"><el-input v-model="form.password" type="password" show-password :placeholder="isEdit?'留空则不修改':'请输入密码'" /></el-form-item>
        <el-form-item label="真实姓名" prop="realName"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="手机号" prop="phone"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="邮箱" prop="email"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="岗位" prop="role"><el-input v-model="form.role" /></el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status"><el-radio :value="1">启用</el-radio><el-radio :value="0">禁用</el-radio></el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { getUsersPage, addUser, updateUser, deleteUser } from '@/api/user'

const loading = ref(false), saving = ref(false), dialogVisible = ref(false), isEdit = ref(false)
const formRef = ref<FormInstance>()
const records = ref<any[]>([]), total = ref(0)

const query = reactive({ page: 1, pageSize: 10, username: '', realName: '', role: '', status: undefined as number | undefined })

const defaultForm = { userId: 0, userName: '', password: '', realName: '', phone: '', email: '', role: '', status: 1 }
const form = reactive({ ...defaultForm })

const rules: FormRules = {
  userName: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try { const res = await getUsersPage(query); total.value = res.data.total; records.value = res.data.records } catch {} finally { loading.value = false }
}
function search() { query.page = 1; loadData() }
function reset() { query.page = 1; query.username = ''; query.realName = ''; query.role = ''; query.status = undefined; loadData() }
function openAdd() { isEdit.value = false; Object.assign(form, defaultForm); dialogVisible.value = true; nextTick(() => formRef.value?.clearValidate()) }
function openEdit(row: any) { isEdit.value = true; Object.assign(form, row, { password: '' }); dialogVisible.value = true; nextTick(() => formRef.value?.clearValidate()) }
function resetForm() { formRef.value?.resetFields() }
async function handleSave() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (isEdit.value) { await updateUser(form); ElMessage.success('修改成功') }
    else { await addUser(form); ElMessage.success('新增成功') }
    dialogVisible.value = false; loadData()
  } catch {} finally { saving.value = false }
}
async function handleDelete(id: number) {
  try { await ElMessageBox.confirm('确认删除该用户？', '提示', { type: 'warning' }); await deleteUser(id); ElMessage.success('删除成功'); loadData() } catch {}
}

onMounted(loadData)
</script>