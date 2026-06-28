<template>
  <div class="dashboard">
    <div class="date-picker-bar">
      <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" @change="onDateChange" style="margin-right:12px" />
      <el-button type="success" :loading="exporting" @click="handleExport">导出 Excel</el-button>
    </div>

    <el-row :gutter="20" class="stat-cards">
      <el-col :span="8">
        <el-card shadow="hover"><div class="stat-item income"><div class="stat-label">收入总计</div><div class="stat-value">¥ {{ formatNum(incomeTotal) }}</div></div></el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover"><div class="stat-item expense"><div class="stat-label">支出总计</div><div class="stat-value">¥ {{ formatNum(expenseTotal) }}</div></div></el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover"><div class="stat-item" :class="netTotal >= 0 ? 'profit' : 'loss'"><div class="stat-label">净收入</div><div class="stat-value">¥ {{ formatNum(netTotal) }}</div></div></el-card>
      </el-col>
    </el-row>

    <el-row style="margin-top:20px">
      <el-col :span="24">
        <el-card>
          <template #header><span>每日收支趋势</span></template>
          <div ref="chartRef" style="width:100%;height:380px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="12">
        <el-card><template #header><span>最新收入</span></template>
          <el-table :data="incomeRecords" size="small" stripe max-height="300" v-loading="loading">
            <el-table-column prop="incomeAmount" label="金额" width="100"><template #default="{row}">¥{{ row.incomeAmount }}</template></el-table-column>
            <el-table-column prop="incomeType" label="类型" width="100" />
            <el-table-column prop="incomeSource" label="来源" />
            <el-table-column prop="incomeTime" label="时间" width="100" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card><template #header><span>最新支出</span></template>
          <el-table :data="expenseRecords" size="small" stripe max-height="300" v-loading="loading">
            <el-table-column prop="expenseAmount" label="金额" width="100"><template #default="{row}">¥{{ row.expenseAmount }}</template></el-table-column>
            <el-table-column prop="expenseType" label="类型" width="100" />
            <el-table-column prop="payWay" label="方式" />
            <el-table-column prop="expenseTime" label="时间" width="100" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { getExpenseDate, getIncomeDate, exportReport } from '@/api/report'

const dateRange = ref<[string, string]>([getFirstDay(), getToday()])
const incomeTotal = ref(0)
const expenseTotal = ref(0)
const netTotal = ref(0)
const incomeRecords = ref<any[]>([])
const expenseRecords = ref<any[]>([])
const loading = ref(false)
const exporting = ref(false)

const chartRef = ref<HTMLDivElement | null>(null)
let chartInstance: echarts.ECharts | null = null

function getFirstDay() { const d = new Date(); return d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-01' }
function getToday() { const d = new Date(); return d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0') }
function formatNum(n: number) { return n.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) }

function pad2(n: number) { return String(n).padStart(2, '0') }

// Aggregate records by date for the chart
function buildChartData() {
  if (!dateRange.value) return
  const [begin, end] = dateRange.value

  // Generate all dates in the range
  const dates: string[] = []
  const cur = new Date(begin + 'T00:00:00')
  const last = new Date(end + 'T00:00:00')
  while (cur <= last) {
    dates.push(cur.getFullYear() + '-' + pad2(cur.getMonth() + 1) + '-' + pad2(cur.getDate()))
    cur.setDate(cur.getDate() + 1)
  }

  // Group by date
  const incMap: Record<string, number> = {}
  const expMap: Record<string, number> = {}
  for (const r of incomeRecords.value) {
    const d = (r.incomeTime || '').substring(0, 10)
    if (d) incMap[d] = (incMap[d] || 0) + r.incomeAmount
  }
  for (const r of expenseRecords.value) {
    const d = (r.expenseTime || '').substring(0, 10)
    if (d) expMap[d] = (expMap[d] || 0) + r.expenseAmount
  }

  const incomeData = dates.map(d => +(incMap[d] || 0).toFixed(2))
  const expenseData = dates.map(d => +(expMap[d] || 0).toFixed(2))
  const netData = dates.map((_, i) => +(incomeData[i] - expenseData[i]).toFixed(2))

  return { dates, incomeData, expenseData, netData }
}

function updateChart() {
  if (!chartInstance) return
  const data = buildChartData()
  if (!data) return
  const { dates, incomeData, expenseData, netData } = data

  chartInstance.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['收入', '支出', '净收入'], top: 0 },
    grid: { left: 60, right: 30, top: 40, bottom: 30 },
    xAxis: { type: 'category', data: dates, axisLabel: { rotate: 45 } },
    yAxis: { type: 'value', name: '金额 (¥)' },
    series: [
      { name: '收入',  type: 'line', data: incomeData, smooth: true, symbol: 'circle', lineStyle: { color: '#67c23a', width: 2 }, itemStyle: { color: '#67c23a' }, areaStyle: { color: 'rgba(103,194,58,0.1)' } },
      { name: '支出',  type: 'line', data: expenseData, smooth: true, symbol: 'circle', lineStyle: { color: '#e6a23c', width: 2 }, itemStyle: { color: '#e6a23c' }, areaStyle: { color: 'rgba(230,162,60,0.1)' } },
      { name: '净收入', type: 'line', data: netData, smooth: true, symbol: 'diamond', lineStyle: { color: '#409eff', width: 3 }, itemStyle: { color: '#409eff' }, areaStyle: { color: 'rgba(64,158,255,0.12)' } }
    ]
  }, true)
}

function handleResize() { chartInstance?.resize() }

async function loadData() {
  if (!dateRange.value) return
  const [b, e] = dateRange.value
  loading.value = true
  try {
    const [ir, er] = await Promise.all([getIncomeDate(b, e), getExpenseDate(b, e)])
    incomeTotal.value = ir.data.totalIncome
    expenseTotal.value = er.data.totalExpense
    netTotal.value = incomeTotal.value - expenseTotal.value
    incomeRecords.value = ir.data.records || []
    expenseRecords.value = er.data.records || []
    await nextTick()
    updateChart()
  } catch {} finally { loading.value = false }
}

function onDateChange() { loadData() }

async function handleExport() {
  if (!dateRange.value) { ElMessage.warning('请先选择日期区间'); return }
  exporting.value = true
  try {
    const [b, e] = dateRange.value
    const res = await exportReport(b, e)
    const blob = res as unknown as Blob
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url; a.download = '运营数据报表.xlsx'; a.click()
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch {} finally { exporting.value = false }
}

onMounted(async () => { await loadData()
  await nextTick()
  if (chartRef.value) {
    chartInstance = echarts.init(chartRef.value)
    updateChart()
    window.addEventListener('resize', handleResize)
  }
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance?.dispose()
})
</script>

<style scoped>
.dashboard { padding: 0; }
.date-picker-bar { margin-bottom: 20px; }
.stat-cards { margin-bottom: 0; }
.stat-item { text-align: center; padding: 10px 0; }
.stat-label { font-size: 14px; color: #909399; margin-bottom: 8px; }
.stat-value { font-size: 28px; font-weight: bold; }
.income .stat-value { color: #67c23a; }
.expense .stat-value { color: #e6a23c; }
.profit .stat-value { color: #67c23a; }
.loss .stat-value { color: #f56c6c; }
</style>