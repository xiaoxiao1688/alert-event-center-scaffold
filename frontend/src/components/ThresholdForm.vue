<template>
  <section class="panel">
    <div class="panel-head">
      <h2>Threshold Settings</h2>
      <button class="ghost" @click="$emit('reload')">Reload</button>
    </div>

    <div class="threshold-grid">
      <label v-for="item in resources" :key="item.key" class="threshold-card">
        <span class="threshold-title">{{ item.label }}</span>
        <div class="threshold-inputs">
          <input v-model.number="draft.thresholds[item.key].warning" type="number" min="0" max="100" />
          <input v-model.number="draft.thresholds[item.key].critical" type="number" min="0" max="100" />
        </div>
        <small>warning / critical</small>
      </label>
    </div>

    <div class="inline-row">
      <label><span>Silent window</span><input v-model.number="draft.silentWindowMinutes" type="number" min="1" /></label>
      <label><span>Browser notify</span><input v-model="draft.browserNotificationEnabled" type="checkbox" /></label>
    </div>

    <div class="actions">
      <button class="primary" @click="save">Save config</button>
    </div>
  </section>
</template>

<script setup>
import { reactive, watch } from 'vue'

const props = defineProps({
  modelValue: { type: Object, required: true }
})

const emit = defineEmits(['update:modelValue', 'save', 'reload'])

const resources = [
  { key: 'CPU', label: 'CPU' },
  { key: 'MEMORY', label: 'MEMORY' },
  { key: 'STORAGE', label: 'STORAGE' }
]

const draft = reactive({
  thresholds: {
    CPU: { warning: 70, critical: 90 },
    MEMORY: { warning: 75, critical: 92 },
    STORAGE: { warning: 80, critical: 95 }
  },
  browserNotificationEnabled: true,
  silentWindowMinutes: 10
})

watch(
  () => props.modelValue,
  value => {
    draft.browserNotificationEnabled = value?.browserNotificationEnabled ?? true
    draft.silentWindowMinutes = value?.silentWindowMinutes ?? 10

    for (const item of resources) {
      draft.thresholds[item.key].warning = value?.thresholds?.[item.key]?.warning ?? draft.thresholds[item.key].warning
      draft.thresholds[item.key].critical = value?.thresholds?.[item.key]?.critical ?? draft.thresholds[item.key].critical
    }
  },
  { immediate: true, deep: true }
)

function save() {
  const next = {
    browserNotificationEnabled: draft.browserNotificationEnabled,
    silentWindowMinutes: draft.silentWindowMinutes,
    thresholds: {}
  }
  for (const item of resources) {
    next.thresholds[item.key] = {
      warning: draft.thresholds[item.key].warning,
      critical: draft.thresholds[item.key].critical,
      browserNotificationEnabled: draft.browserNotificationEnabled,
      silentWindowMinutes: draft.silentWindowMinutes
    }
  }
  emit('save', next)
}
</script>
