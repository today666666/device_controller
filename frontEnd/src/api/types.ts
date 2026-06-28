export interface Device {
  id: number
  name: string
  type: DeviceType
  room: string
  status: boolean
  userId: number
}

export type DeviceType = 'LIGHT' | 'AC' | 'FAN' | 'TV' | 'CAMERA' | 'PLUG' | 'OTHER'

export const DEVICE_TYPE_LABELS: Record<DeviceType, string> = {
  LIGHT: '灯光',
  AC: '空调',
  FAN: '风扇',
  TV: '电视',
  CAMERA: '摄像头',
  PLUG: '插座',
  OTHER: '其他',
}

export interface LoginResponse {
  token: string
  message: string
}

export interface ApiResponse<T = unknown> {
  message: string
  device?: T
  error?: string
}

export interface DeviceRequest {
  name: string
  type: DeviceType
  room: string
}

export interface LoginRequest {
  username: string
  password: string
}
