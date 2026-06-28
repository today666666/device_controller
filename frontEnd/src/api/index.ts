import axios from 'axios'
import type { AxiosInstance, InternalAxiosRequestConfig } from 'axios'
import type { LoginRequest, LoginResponse, Device, DeviceRequest, ApiResponse } from './types'

const http: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: { 'Content-Type': 'application/json' },
})

http.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const token = localStorage.getItem('jwtToken')
  if (token && config.headers) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('jwtToken')
      if (!window.location.pathname.includes('/login')) {
        window.location.href = '/login'
      }
    }
    return Promise.reject(error)
  },
)

export async function login(data: LoginRequest): Promise<LoginResponse> {
  const resp = await http.post<LoginResponse>('/user/login', data)
  return resp.data
}

export async function getDevices(): Promise<Device[]> {
  const resp = await http.get<Device[]>('/device/list')
  return resp.data
}

export async function getDevicesByRoom(room: string): Promise<Device[]> {
  const resp = await http.get<Device[]>(`/device/room/${encodeURIComponent(room)}`)
  return resp.data
}

export async function getDevicesByType(type: string): Promise<Device[]> {
  const resp = await http.get<Device[]>(`/device/type/${encodeURIComponent(type)}`)
  return resp.data
}

export async function addDevice(data: DeviceRequest): Promise<ApiResponse<Device>> {
  const resp = await http.post<ApiResponse<Device>>('/device/add', data)
  return resp.data
}

export async function toggleDevice(id: number): Promise<ApiResponse<Device>> {
  const resp = await http.post<ApiResponse<Device>>(`/device/toggle/${id}`)
  return resp.data
}

export async function updateDevice(id: number, data: DeviceRequest): Promise<ApiResponse<Device>> {
  const resp = await http.put<ApiResponse<Device>>(`/device/update/${id}`, data)
  return resp.data
}

export async function deleteDevice(id: number): Promise<ApiResponse> {
  const resp = await http.delete<ApiResponse>(`/device/delete/${id}`)
  return resp.data
}
