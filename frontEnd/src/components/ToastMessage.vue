<script setup lang="ts">
defineProps<{
  message: string
  visible: boolean
}>()
</script>

<template>
  <Transition
    enter-active-class="transition-opacity duration-300"
    leave-active-class="transition-opacity duration-300"
    enter-from-class="opacity-0"
    leave-to-class="opacity-0"
  >
    <div
      v-if="visible"
      class="fixed top-5 right-5 bg-gray-800 text-white px-5 py-3 rounded-lg shadow-lg text-sm z-50"
    >
      {{ message }}
    </div>
  </Transition>
</template>
