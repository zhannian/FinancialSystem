import request from './request'
import type { financeIncome, IncomePageQuery, PageResult, Result } from '@/types'

export function addIncome(data: Partial<financeIncome>) {
  return request.post<unknown, Result<null>>('/income', data)
}

export function deleteIncome(id: number) {
  return request.delete<unknown, Result<null>>(`/income/${id}`)
}

export function updateIncome(data: Partial<financeIncome>) {
  return request.put<unknown, Result<null>>('/income', data)
}

export function getIncomeById(id: number) {
  return request.get<unknown, Result<financeIncome>>(`/income/${id}`)
}

export function getIncomesPage(params: IncomePageQuery) {
  return request.get<unknown, Result<PageResult>>('/income/page', { params })
}

export function approveIncome(data: { id: number; status: string; reviewComment?: string }) {
  return request.put<unknown, Result<null>>('/income/approve', data)
}