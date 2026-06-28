import request from './request'
import type { financeExpense, ExpensePageQuery, PageResult, Result } from '@/types'

export function addExpense(data: Partial<financeExpense>) {
  return request.post<unknown, Result<null>>('/expense', data)
}

export function deleteExpense(id: number) {
  return request.delete<unknown, Result<null>>(`/expense/${id}`)
}

export function updateExpense(data: Partial<financeExpense>) {
  return request.put<unknown, Result<null>>('/expense', data)
}

export function getExpenseById(id: number) {
  return request.get<unknown, Result<financeExpense>>(`/expense/${id}`)
}

export function getExpensesPage(params: ExpensePageQuery) {
  return request.get<unknown, Result<PageResult>>('/expense/page', { params })
}

export function approveExpense(data: { id: number; status: string; reviewComment?: string }) {
  return request.put<unknown, Result<null>>('/expense/approve', data)
}