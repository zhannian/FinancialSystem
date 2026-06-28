import request from './request'
import type { ExpenseVO, IncomeVO, Result } from '@/types'

export function getExpenseDate(begin: string, end: string) {
  return request.get<unknown, Result<ExpenseVO>>('/date/expensedate', { params: { begin, end } })
}

export function getIncomeDate(begin: string, end: string) {
  return request.get<unknown, Result<IncomeVO>>('/date/incomedate', { params: { begin, end } })
}

export function exportReport(begin: string, end: string) {
  return request.get('/date/export', {
    params: { begin, end },
    responseType: 'blob'
  })
}