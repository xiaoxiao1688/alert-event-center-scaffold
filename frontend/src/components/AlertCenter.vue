<template>
  <section class="panel">
    <div class="panel-head">
      <h2>Alert Center</h2>
      <button class="ghost" @click="$emit('refresh')">Refresh</button>
    </div>

    <div v-if="!events.length" class="empty-state">No active alerts yet.</div>

    <div class="alert-list">
      <article
        v-for="event in events"
        :key="event.id"
        class="alert-item"
        :class="severityClass(event)"
      >
        <div class="alert-main">
          <div class="alert-header">
            <span class="severity-dot" :class="severityClass(event)"></span>
            <strong>{{ event.host }}</strong>
            <span class="resource-badge">{{ event.resourceType }}</span>
            <span class="severity-badge" :class="severityClass(event)">{{ event.severity }}</span>
          </div>
          <span class="status-tag" :class="'status-' + displayStatus(event).toLowerCase()">{{ displayStatus(event) }}</span>
        </div>
        <div class="alert-meta">
          <span>value: {{ event.value }}%</span>
          <span>triggers: {{ event.triggerCount }}</span>
          <span>first: {{ formatTime(event.firstTriggeredAt) }}</span>
          <span>last: {{ formatTime(event.lastTriggeredAt) }}</span>
          <span v-if="event.status === 'SILENCED' && event.silencedUntil">until: {{ formatTime(event.silencedUntil) }}</span>
        </div>
        <div class="alert-actions">
          <button class="ghost" @click="$emit('ack', event)" :disabled="event.status === 'ACKED'">Ack</button>
          <button class="ghost" @click="$emit('silence', event)" :disabled="event.status === 'SILENCED' && !silenceExpired(event)">Silence</button>
        </div>
      </article>
    </div>
  </section>
</template>

<script setup>
defineProps({
  events: { type: Array, default: () => [] }
})

defineEmits(['refresh', 'ack', 'silence'])

function severityClass(event) {
  return event.severity === 'CRITICAL' ? 'is-critical' : 'is-warning'
}

function displayStatus(event) {
  if (event.status === 'SILENCED' && silenceExpired(event)) {
    return 'OPEN'
  }
  return event.status
}

function silenceExpired(event) {
  if (!event.silencedUntil) return false
  return new Date(event.silencedUntil) < new Date()
}

function formatTime(value) {
  return value ? new Date(value).toLocaleString() : '-'
}
</script>
