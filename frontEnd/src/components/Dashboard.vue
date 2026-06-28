<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import type { Device, DeviceType } from '@/api/types'
import { DEVICE_TYPE_LABELS } from '@/api/types'
import { getDevices, addDevice, toggleDevice, deleteDevice, updateDevice } from '@/api/index'
import ToastMessage from './ToastMessage.vue'
import AddDeviceModal from './AddDeviceModal.vue'
import UpdateDeviceModal from './UpdateDeviceModal.vue'

const router = useRouter()

const devices = ref<Device[]>([])
const filterRoom = ref('')
const filterType = ref('')
const showAddModal = ref(false)
const showUpdateModal = ref(false)
const selectedDevice = ref<Device | null>(null)
const toastMsg = ref('')
const toastVisible = ref(false)

const nickname = ref(localStorage.getItem('nickname') || '')

const rooms = computed(() => [...new Set(devices.value.map((d) => d.room))])

const filteredDevices = computed(() => {
  return devices.value.filter((d) => {
    if (filterRoom.value && d.room !== filterRoom.value) return false
    if (filterType.value && d.type !== filterType.value) return false
    return true
  })
})

const totalDevices = computed(() => devices.value.length)
const onlineDevices = computed(() => devices.value.filter((d) => d.status).length)

function showToast(msg: string) {
  toastMsg.value = msg
  toastVisible.value = true
  setTimeout(() => { toastVisible.value = false }, 2500)
}

async function fetchDevices() {
  try {
    devices.value = await getDevices()
  } catch {
    showToast('加载设备列表失败')
  }
}

async function handleToggle(device: Device) {
  try {
    const data = await toggleDevice(device.id)
    device.status = !device.status
    showToast(data.message)
  } catch (e: unknown) {
    const err = e as { response?: { data?: { error?: string } } }
    showToast(err?.response?.data?.error || '操作失败')
  }
}

async function handleDelete(device: Device) {
  if (!confirm(`确定要删除设备「${device.name}」吗？`)) return
  try {
    await deleteDevice(device.id)
    showToast('设备已删除')
    await fetchDevices()
  } catch (e: unknown) {
    const err = e as { response?: { data?: { error?: string } } }
    showToast(err?.response?.data?.error || '删除失败')
  }
}

async function handleAdd(name: string, type: DeviceType, room: string) {
  try {
    await addDevice({ name, type, room })
    showToast('设备添加成功')
    showAddModal.value = false
    await fetchDevices()
  } catch (e: unknown) {
    const err = e as { response?: { data?: { error?: string } } }
    showToast(err?.response?.data?.error || '添加失败')
  }
}

async function handleUpdate(id: number, name: string, type: DeviceType, room: string) {
  try {
    await updateDevice(id, { name, type, room })
    showToast('设备更新成功')
    showUpdateModal.value = false
    await fetchDevices()
  } catch (e: unknown) {
    const err = e as { response?: { data?: { error?: string } } }
    showToast(err?.response?.data?.error || '更新失败')
  }
}

function openUpdateModal(device: Device) {
  selectedDevice.value = device
  showUpdateModal.value = true
}

function handleLogout() {
  localStorage.removeItem('jwtToken')
  localStorage.removeItem('nickname')
  router.push('/login')
}

function typeLabel(type: DeviceType): string {
  return DEVICE_TYPE_LABELS[type] || type
}

onMounted(fetchDevices)
</script>

<template>
  <div class="min-h-screen bg-gray-100">
    <header class="bg-white shadow-sm">
      <div class="max-w-6xl mx-auto px-4 py-4 flex items-center justify-between">
        <div class="flex items-center gap-3">
          <svg class="w-8 h-8 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
              d="M12 3v1m0 16v1m8.66-13.66l-.71.71M4.05 19.95l-.71.71M21 12h-1M4 12H3m15.95 7.95l-.71-.71M4.05 4.05l.71.71M16 12a4 4 0 11-8 0 4 4 0 018 0z" />
          </svg>
          <h1 class="text-xl font-bold text-gray-800">我的智能家居</h1>
        </div>
        <div class="flex items-center gap-3">
          <span class="text-sm text-gray-600">{{ nickname }}</span>
          <button
            @click="handleLogout"
            class="px-4 py-2 bg-red-500 hover:bg-red-600 text-white text-sm rounded-lg transition cursor-pointer"
          >
            退出
          </button>
        </div>
      </div>
    </header>

    <main class="max-w-6xl mx-auto px-4 py-6">
      <div class="grid grid-cols-1 sm:grid-cols-3 gap-4 mb-6">
        <div class="bg-white rounded-xl shadow-sm p-5 text-center">
          <div class="text-3xl font-bold text-blue-600">{{ totalDevices }}</div>
          <div class="text-sm text-gray-500 mt-1">设备总数</div>
        </div>
        <div class="bg-white rounded-xl shadow-sm p-5 text-center">
          <div class="text-3xl font-bold text-green-600">{{ onlineDevices }}</div>
          <div class="text-sm text-gray-500 mt-1">已开启</div>
        </div>
        <div class="bg-white rounded-xl shadow-sm p-5 text-center">
          <div class="text-3xl font-bold text-purple-600">{{ rooms.length }}</div>
          <div class="text-sm text-gray-500 mt-1">房间数</div>
        </div>
      </div>

      <div class="bg-white rounded-xl shadow-sm p-4 mb-6 flex flex-wrap gap-3 items-center">
        <select
          v-model="filterRoom"
          class="px-3 py-2 border border-gray-300 rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
        >
          <option value="">全部房间</option>
          <option v-for="r in rooms" :key="r" :value="r">{{ r }}</option>
        </select>
        <select
          v-model="filterType"
          class="px-3 py-2 border border-gray-300 rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
        >
          <option value="">全部类型</option>
          <option v-for="(label, key) in DEVICE_TYPE_LABELS" :key="key" :value="key">{{ label }}</option>
        </select>
        <button
          @click="showAddModal = true"
          class="px-5 py-2 bg-green-500 hover:bg-green-600 text-white text-sm rounded-lg transition cursor-pointer ml-auto"
        >
          + 添加设备
        </button>
      </div>

      <div v-if="filteredDevices.length === 0" class="text-center py-12 text-gray-400">
        <svg class="w-16 h-16 mx-auto mb-3 opacity-30" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
            d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" />
        </svg>
        暂无设备
      </div>

      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
        <div
          v-for="device in filteredDevices"
          :key="device.id"
          class="bg-white rounded-xl shadow-sm p-5 flex flex-col gap-3 hover:shadow-md transition"
        >
          <div class="flex items-center justify-between">
            <span class="font-semibold text-gray-800 truncate">{{ device.name }}</span>
            <span class="text-xs bg-blue-50 text-blue-600 px-2.5 py-0.5 rounded-full">{{ typeLabel(device.type as DeviceType) }}</span>
          </div>
          <div class="text-xs text-gray-400">📍 {{ device.room }}</div>
          <div class="flex items-center justify-between mt-1">
            <label class="relative inline-flex items-center cursor-pointer">
              <input
                type="checkbox"
                class="sr-only peer"
                :checked="device.status"
                @change="handleToggle(device)"
              />
              <div
                class="w-11 h-6 bg-gray-300 peer-checked:bg-green-500 rounded-full peer transition after:content-[''] after:absolute after:top-0.5 after:left-[2px] after:bg-white after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:after:translate-x-full"
              ></div>
            </label>
            <span class="text-xs text-gray-500">{{ device.status ? '已开启' : '已关闭' }}</span>
            <button
              @click="openUpdateModal(device)"
              class="text-xs px-2.5 py-1 border border-green-300 text-green-500 rounded hover:bg-green-50 transition cursor-pointer"
            >
              更新
            </button>
            <button
              @click="handleDelete(device)"
              class="text-xs px-2.5 py-1 border border-red-300 text-red-500 rounded hover:bg-red-50 transition cursor-pointer"
            >
              删除
            </button>
          </div>
        </div>
      </div>
    </main>

    <ToastMessage :message="toastMsg" :visible="toastVisible" />

    <AddDeviceModal
      :visible="showAddModal"
      @close="showAddModal = false"
      @confirm="handleAdd"
    />

    <UpdateDeviceModal
      :visible="showUpdateModal"
      :device="selectedDevice"
      @close="showUpdateModal = false"
      @confirm="handleUpdate"
    />
  </div>
</template>
