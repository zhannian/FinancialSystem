import request from './request'
import type { UserInfo, User, UserPageQuery, PageResult, Result } from '@/types'

export function login(data: { username: string; password: string }) {
  return request.post<unknown, Result<UserInfo>>('/user/login', data)
}

export function logout() {
  return request.post<unknown, Result<null>>('/user/logout')
}

export function addUser(data: Partial<User>) {
  return request.post<unknown, Result<null>>('/user', data)
}

export function deleteUser(id: number) {
  return request.delete<unknown, Result<null>>(`/user/${id}`)
}

export function updateUser(data: Partial<User>) {
  return request.put<unknown, Result<null>>('/user', data)
}

export function getUserById(id: number) {
  return request.get<unknown, Result<User>>(`/user/${id}`)
}

export function getUsersPage(params: UserPageQuery) {
  return request.get<unknown, Result<PageResult>>('/user/page', { params })
}