export interface Result<T> {
  code: number
  data: T
  msg: string | null
}

export interface PageResult {
  total: number
  records: any[]
}

export interface UserInfo {
  userId: number
  username: string
  realName: string
  role: string
  token: string
}

export interface User {
  userId: number
  userName: string
  password: string
  realName: string
  phone: string
  email: string
  role: string
  status: number
  createTime: string
  updateTime: string
}

export interface UserPageQuery {
  page: number
  pageSize: number
  username?: string
  realName?: string
  role?: string
  status?: number
}

export interface financeExpense {
  expenseId: number
  userId: number
  expenseAmount: number
  expenseType: string
  payWay: string
  expenseTime: string
  remark: string
  createTime: string
  updateTime: string
  status: string
  attachmentPath: string
  reviewerId: number
  reviewTime: string
  reviewComment: string
}

export interface ExpensePageQuery {
  page: number
  pageSize: number
  userId?: number
  expenseType?: string
  payWay?: string
  beginTime?: string
  endTime?: string
  status?: string
}

export interface financeIncome {
  incomeId: number
  userId: number
  incomeAmount: number
  incomeType: string
  incomeSource: string
  incomeTime: string
  remark: string
  createTime: string
  updateTime: string
  status: string
  attachmentPath: string
  reviewerId: number
  reviewTime: string
  reviewComment: string
}

export interface IncomePageQuery {
  page: number
  pageSize: number
  userId?: number
  incomeType?: string
  incomeSource?: string
  beginTime?: string
  endTime?: string
  status?: string
}

export interface ExpenseVO {
  totalExpense: number
  records: financeExpense[]
}

export interface IncomeVO {
  totalIncome: number
  records: financeIncome[]
}