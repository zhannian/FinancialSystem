<template>
  <div class="charts-page">
    <div class="filter-bar">
      <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" @change="loadData" style="margin-right:12px" />
      <el-button type="primary" :loading="loading" @click="loadData">刷新数据</el-button>
    </div>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header><span>收入类型分布</span></template>
          <div ref="incomeChartRef" style="width:100%;height:400px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header><span>支出类型分布</span></template>
          <div ref="expenseChartRef" style="width:100%;height:400px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="12">
        <el-card>
          <template #header><span>收入明细（按类型）</span></template>
          <el-table :data="incomeSummary" size="small" stripe border v-loading="loading">
            <el-table-column prop="type" label="收入类型" />
            <el-table-column prop="total" label="金额" width="140">
              <template #default="{row}">¥{{ formatNum(row.total) }}</template>
            </el-table-column>
            <el-table-column prop="count" label="笔数" width="80" align="center" />
            <el-table-column prop="pct" label="占比" width="100">
              <template #default="{row}">{{ row.pct }}%</template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header><span>支出明细（按类型）</span></template>
          <el-table :data="expenseSummary" size="small" stripe border v-loading="loading">
            <el-table-column prop="type" label="支出类型" />
            <el-table-column prop="total" label="金额" width="140">
              <template #default="{row}">¥{{ formatNum(row.total) }}</template>
            </el-table-column>
            <el-table-column prop="count" label="笔数" width="80" align="center" />
            <el-table-column prop="pct" label="占比" width="100">
              <template #default="{row}">{{ row.pct }}%</template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getIncomeDate, getExpenseDate } from '@/api/report'

const dateRange = ref<[string, string]>([getFirstDay(), getToday()])
const loading = ref(false)

const incomeChartRef = ref<HTMLDivElement | null>(null)
const expenseChartRef = ref<HTMLDivElement | null>(null)
let incomeChart: echarts.ECharts | null = null
let expenseChart: echarts.ECharts | null = null

const incomeSummary = ref<{ type: string; total: number; count: number; pct: number }[]>([])
const expenseSummary = ref<{ type: string; total: number; count: number; pct: number }[]>([])

function getFirstDay() {
  const d = new Date()
  return d.getFullYear() + "-" + String(d.getMonth() + 1).padStart(2, "0") + "-01"
}
function getToday() {
  const d = new Date()
  return d.getFullYear() + "-" + String(d.getMonth() + 1).padStart(2, "0") + "-" + String(d.getDate()).padStart(2, "0")
}
function formatNum(n: number) {
  return n.toLocaleString("zh-CN", { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

function groupByType(records: any[], field: string) {
  const map = new Map<string, { total: number; count: number }>()
  for (const r of records) {
    const key = r[field] || "其他"
    const entry = map.get(key) || { total: 0, count: 0 }
    entry.total += r.expenseAmount ?? r.incomeAmount ?? 0
    entry.count++
    map.set(key, entry)
  }
  const totalSum = Array.from(map.values()).reduce((s, v) => s + v.total, 0)
  return Array.from(map.entries())
    .map(([type, v]) => ({
      type,
      total: v.total,
      count: v.count,
      pct: totalSum > 0 ? Number(((v.total / totalSum) * 100).toFixed(1)) : 0
    }))
    .sort((a, b) => b.total - a.total)
}

function buildPieOption(data: { type: string; total: number }[]) {
  const colors = ["#5470c6", "#91cc75", "#fac858", "#ee6666", "#73c0de", "#3ba272", "#fc8452", "#9a60b4", "#ea7ccc", "#2f4554"]
  return {
    tooltip: {
      trigger: "item" as const,
      formatter: "{b}: ¥{c} ({d}%)"
    },
    legend: {
      orient: "vertical" as const,
      right: 10,
      top: 20,
      bottom: 20,
      textStyle: { fontSize: 12 }
    },
    series: [
      {
        type: "pie",
        radius: ["40%", "70%"],
        center: ["40%", "50%"],
        avoidLabelOverlap: true,
        itemStyle: {
          borderRadius: 6,
          borderColor: "#fff",
          borderWidth: 2
        },
        label: {
          show: true,
          formatter: "{b}: {d}%",
          fontSize: 11
        },
        emphasis: {
          label: { show: true, fontSize: 14, fontWeight: "bold" }
        },
        data: data.map((d, i) => ({
          value: d.total,
          name: d.type,
          itemStyle: { color: colors[i % colors.length] }
        }))
      }
    ]
  }
}

function renderCharts() {
  if (incomeChart) {
    incomeChart.setOption(buildPieOption(incomeSummary.value), true)
  }
  if (expenseChart) {
    expenseChart.setOption(buildPieOption(expenseSummary.value), true)
  }
}

function handleResize() {
  incomeChart?.resize()
  expenseChart?.resize()
}

async function loadData() {
  if (!dateRange.value) return
  const [b, e] = dateRange.value
  loading.value = true
  try {
    const [ir, er] = await Promise.all([getIncomeDate(b, e), getExpenseDate(b, e)])
    incomeSummary.value = groupByType(ir.data.records || [], "incomeType")
    expenseSummary.value = groupByType(er.data.records || [], "expenseType")
    await nextTick()
    renderCharts()
  } catch {} finally { loading.value = false }
}

onMounted(async () => {
  await loadData()
  await nextTick()
  if (incomeChartRef.value) {
    incomeChart = echarts.init(incomeChartRef.value)
  }
  if (expenseChartRef.value) {
    expenseChart = echarts.init(expenseChartRef.value)
  }
  renderCharts()
  window.addEventListener("resize", handleResize)
})

onUnmounted(() => {
  window.removeEventListener("resize", handleResize)
  incomeChart?.dispose()
  expenseChart?.dispose()
})
</script>

<style scoped>
.charts-page { padding: 0; }
.filter-bar { margin-bottom: 20px; }
</style>