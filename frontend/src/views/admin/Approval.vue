<template>
  <div>
    <el-card>
      <el-tabs v-model="activeTab" @tab-change="loadData">
        <el-tab-pane label="支出审批" name="expense">
          <el-table :data="expenseRecords" stripe border v-loading="loading" empty-text="暂无待审批支出">
            <el-table-column prop="expenseId" label="ID" width="60" />
            <el-table-column prop="userId" label="用户ID" width="70" />
            <el-table-column prop="expenseAmount" label="金额" width="100">
              <template #default="{row}">¥{{ row.expenseAmount }}</template>
            </el-table-column>
            <el-table-column prop="expenseType" label="类型" width="100" />
            <el-table-column prop="payWay" label="支付方式" width="100" />
            <el-table-column prop="expenseTime" label="支出时间" width="170" />
            <el-table-column prop="remark" label="备注" min-width="120" />
            <el-table-column label="附件" width="60">
              <template #default="{row}">
                <el-button v-if="row.attachmentPath" link type="primary" @click="viewAttachment(row.attachmentPath)">
                  <el-icon><Paperclip /></el-icon>
                </el-button>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="160" fixed="right">
              <template #default="{row}">
                <el-button size="small" type="success" @click="handleApprove(row, 'expense')">通过</el-button>
                <el-button size="small" type="warning" @click="openRejectDialog(row, 'expense')">驳回</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination v-if="expenseTotal>0" v-model:page="expensePage" :page-size="10" :total="expenseTotal" layout="total, prev, pager, next" style="margin-top:16px;justify-content:flex-end" @current-change="loadExpenses" />
        </el-tab-pane>
        <el-tab-pane label="收入审批" name="income">
          <el-table :data="incomeRecords" stripe border v-loading="loading" empty-text="暂无待审批收入">
            <el-table-column prop="incomeId" label="ID" width="60" />
            <el-table-column prop="userId" label="用户ID" width="70" />
            <el-table-column prop="incomeAmount" label="金额" width="100">
              <template #default="{row}">¥{{ row.incomeAmount }}</template>
            </el-table-column>
            <el-table-column prop="incomeType" label="类型" width="100" />
            <el-table-column prop="incomeSource" label="来源" width="120" />
            <el-table-column prop="incomeTime" label="收入时间" width="170" />
            <el-table-column prop="remark" label="备注" min-width="120" />
            <el-table-column label="附件" width="60">
              <template #default="{row}">
                <el-button v-if="row.attachmentPath" link type="primary" @click="viewAttachment(row.attachmentPath)">
                  <el-icon><Paperclip /></el-icon>
                </el-button>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="160" fixed="right">
              <template #default="{row}">
                <el-button size="small" type="success" @click="handleApprove(row, 'income')">通过</el-button>
                <el-button size="small" type="warning" @click="openRejectDialog(row, 'income')">驳回</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination v-if="incomeTotal>0" v-model:page="incomePage" :page-size="10" :total="incomeTotal" layout="total, prev, pager, next" style="margin-top:16px;justify-content:flex-end" @current-change="loadIncomes" />
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-dialog v-model="rejectDialogVisible" title="驳回原因" width="420px">
      <p style="margin-bottom:12px;color:#606266">确定驳回该{{ rejectType === 'expense' ? '支出' : '收入' }}申请？请填写驳回原因：</p>
      <el-input v-model="rejectComment" type="textarea" :rows="3" placeholder="请填写驳回原因" />
      <template #footer>
        <el-button @click="rejectDialogVisible=false">取消</el-button>
        <el-button type="primary" @click="handleReject">确认驳回</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="previewVisible" title="附件预览" width="600px">
      <img v-if="previewUrl" :src="previewUrl" style="max-width:100%;display:block;margin:0 auto" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Paperclip } from '@element-plus/icons-vue'
import { getExpensesPage, approveExpense } from '@/api/expense'
import { getIncomesPage, approveIncome } from '@/api/income'

const activeTab = ref('expense')
const loading = ref(false)

const expenseRecords = ref<any[]>([])
const expenseTotal = ref(0)
const expensePage = ref(1)

const incomeRecords = ref<any[]>([])
const incomeTotal = ref(0)
const incomePage = ref(1)

const rejectDialogVisible = ref(false)
const rejectTarget = ref<any>(null)
const rejectType = ref<'expense' | 'income'>('expense')
const rejectComment = ref('')

const previewVisible = ref(false)
const previewUrl = ref('')

function viewAttachment(path: string) {
  previewUrl.value = `/api/file/${path}`
  previewVisible.value = true
}

async function loadExpenses() {
  try {
    const res = await getExpensesPage({ page: expensePage.value, pageSize: 10, status: 'pending' })
    expenseRecords.value = res.data.records
    expenseTotal.value = res.data.total
  } catch {}
}

async function loadIncomes() {
  try {
    const res = await getIncomesPage({ page: incomePage.value, pageSize: 10, status: 'pending' })
    incomeRecords.value = res.data.records
    incomeTotal.value = res.data.total
  } catch {}
}

async function loadData() {
  loading.value = true
  try {
    if (activeTab.value === 'expense') await loadExpenses()
    else await loadIncomes()
  } finally { loading.value = false }
}

async function handleApprove(row: any, type: 'expense' | 'income') {
  try {
    if (type === 'expense') {
      await approveExpense({ id: row.expenseId, status: 'approved' })
    } else {
      await approveIncome({ id: row.incomeId, status: 'approved' })
    }
    ElMessage.success('已通过')
    loadData()
  } catch {}
}

function openRejectDialog(row: any, type: 'expense' | 'income') {
  rejectTarget.value = row
  rejectType.value = type
  rejectComment.value = ''
  rejectDialogVisible.value = true
}

async function handleReject() {
  if (!rejectComment.value) {
    ElMessage.warning('请填写驳回原因')
    return
  }
  try {
    if (rejectType.value === 'expense') {
      await approveExpense({ id: rejectTarget.value.expenseId, status: 'rejected', reviewComment: rejectComment.value })
    } else {
      await approveIncome({ id: rejectTarget.value.incomeId, status: 'rejected', reviewComment: rejectComment.value })
    }
    ElMessage.success('已驳回')
    rejectDialogVisible.value = false
    loadData()
  } catch {}
}

onMounted(loadData)
</script>