<template>
  <section class="panel">
    <div class="panel-head">
      <h2>Maintenance Windows</h2>
      <button class="ghost" @click="$emit('refresh')">Refresh</button>
    </div>

    <div class="maintenance-form">
      <input v-model="draft.title" placeholder="Window title" />
      <input v-model="draft.description" placeholder="Description" />
      <div class="threshold-inputs">
        <input v-model="draft.startTime" type="datetime-local" />
        <input v-model="draft.endTime" type="datetime-local" />
      </div>
      <button class="primary" @click="submit">Create window</button>
    </div>

    <div class="maintenance-stats">
      <span>Total {{ summary.totalWindows ?? 0 }}</span>
      <span>Scheduled {{ summary.scheduledWindows ?? 0 }}</span>
      <span>Active {{ summary.activeWindows ?? 0 }}</span>
    </div>

    <div v-if="!windows.length" class="empty-state">No maintenance windows yet.</div>

    <div class="alert-list">
      <article v-for="window in windows" :key="window.id" class="alert-item">
        <div class="alert-main">
          <strong>{{ window.title }}</strong>
          <span class="status-tag" :class="'status-' + (window.status || 'scheduled').toLowerCase()">{{ window.status }}</span>
        </div>
        <div class="alert-meta">
          <span>{{ window.description || 'No description' }}</span>
          <span>start: {{ formatTime(window.startTime) }}</span>
          <span>end: {{ formatTime(window.endTime) }}</span>
        </div>
      </article>
    </div>
  </section>
</template>

<script setup>
import { reactive } from 'vue'

defineProps({
  windows: { type: Array, default: () => [] },
  summary: { type: Object, default: () => ({}) }
})

const emit = defineEmits(['refresh', 'create'])

const draft = reactive({
  title: '',
  description: '',
  startTime: '',
  endTime: ''
})

function submit() {
  emit('create', {
    title: draft.title,
    description: draft.description,
    startTime: draft.startTime ? new Date(draft.startTime).toISOString() : null,
    endTime: draft.endTime ? new Date(draft.endTime).toISOString() : null,
    scopes: ['CPU']
  })
}

function formatTime(value) {
  return value ? new Date(value).toLocaleString() : '-'
}
</script>
