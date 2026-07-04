import { http } from './http'

export interface LoginRequest {
  username: string
  password: string
}

export interface LoginUser {
  id: number
  username: string
  realName: string
  roles: string[]
}

export interface LoginResponse {
  accessToken: string
  expiresIn: number
  user: LoginUser
}

export interface MenuItem {
  title: string
  path: string
  permission: string
}

export async function login(payload: LoginRequest): Promise<LoginResponse> {
  const response = await http.post<{ code: string; message: string; data: LoginResponse }>(
    '/auth/login',
    payload,
  )
  return response.data.data
}

export async function fetchProfile(): Promise<LoginUser> {
  const response = await http.get<{ code: string; message: string; data: LoginUser }>('/auth/profile')
  return response.data.data
}

export async function fetchMenus(): Promise<MenuItem[]> {
  const response = await http.get<{ code: string; message: string; data: MenuItem[] }>('/auth/menus')
  return response.data.data
}
