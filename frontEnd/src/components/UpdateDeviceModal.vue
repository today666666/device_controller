<script setup lang="ts">
import { ref, watch } from 'vue'
import type { Device, DeviceType } from '@/api/types'
import { DEVICE_TYPE_LABELS } from '@/api/types'

const props = defineProps<{ visible: boolean; device: Device | null }>()
const emit = defineEmits<{
  close: []
  confirm: [id: number, name: string, type: DeviceType, room: string]
}>()

const name = ref('')
const type = ref<DeviceType>('LIGHT')
const room = ref('')

watch(
  () => props.visible,
  (val) => {
    if (val && props.device) {
      name.value = props.device.name
      type.value = props.device.type
      room.value = props.device.room
    }
  },
)

function handleConfirm() {
  if (!name.value.trim() || !room.value.trim() || !props.device) return
  emit('confirm', props.device.id, name.value.trim(), type.value, room.value.trim())
}
</script>

<template>
  <Transition
    enter-active-class="transition-opacity duration-200"
    leave-active-class="transition-opacity duration-200"
    enter-from-class="opacity-0"
    leave-to-class="opacity-0"
  >
    <div
      v-if="visible"
      class="fixed inset-0 bg-black/40 z-40 flex items-center justify-center"
      @click.self="emit('close')"
    >
      <div class="bg-white rounded-2xl shadow-xl p-6 w-full max-w-md mx-4">
        <h3 class="text-lg font-semibold text-gray-800 mb-5">更新设备</h3>

        <div class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">设备名称</label>
            <input
              v-model="name"
              type="text"
              class="w-full px-4 py-2.5 border border-gray-300 rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
              placeholder="例如：走廊感应灯"
              @keydown.enter="handleConfirm"
            />
          </div>
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">设备类型</label>
            <select
              v-model="type"
              class="w-full px-4 py-2.5 border border-gray-300 rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
            >
              <option v-for="(label, key) in DEVICE_TYPE_LABELS" :key="key" :value="key">
                {{ label }}
              </option>
            </select>
          </div>
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">所在房间</label>
            <input
              v-model="room"
              type="text"
              class="w-full px-4 py-2.5 border border-gray-300 rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
              placeholder="例如：客厅、主卧"
              @keydown.enter="handleConfirm"
            />
          </div>
        </div>

        <div class="flex justify-end gap-3 mt-6">
          <button
            @click="emit('close')"
            class="px-5 py-2 bg-gray-100 hover:bg-gray-200 text-gray-600 text-sm rounded-lg transition cursor-pointer"
          >
            取消
          </button>
          <button
            @click="handleConfirm"
            class="px-5 py-2 bg-blue-600 hover:bg-blue-700 text-white text-sm rounded-lg transition cursor-pointer"
          >
            确认更新
          </button>
        </div>
      </div>
    </div>
  </Transition>
</template>
