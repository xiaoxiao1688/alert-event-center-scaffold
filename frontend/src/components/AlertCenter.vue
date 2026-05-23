<template>
  <section class="panel">
    <div class="panel-head">
      <h2>Alert Center</h2>
      <button class="ghost" @click="$emit('refresh')">Refresh</button>
    </div>

    <div v-if="!events.length" class="empty-state">No active alerts yet.</div>

    <div class="alert-list">
      <article v-for="event in events" :key="event.id" class="alert-item">
        <div class="alert-main">
          <strong>{{ event.host }}</strong>
          <span>{{ event.resourceType }} · {{ event.severity }}</span>
        </div>
        <div class="alert-meta">
          <span>value: {{ event.value }}</span>
          <span>count: {{ event.triggerCount }}</span>
          <span>status: {{ event.status }}</span>
          <span>first: {{ formatTime(event.firstTriggeredAt) }}</span>
          <span>last: {{ formatTime(event.lastTriggeredAt) }}</span>
        </div>
        <div class="alert-actions">
          <button class="ghost" @click="$emit('ack', event)">Ack</button>
          <button class="ghost" @click="$emit('silence', event)">Silence 10m</button>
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

function formatTime(value) {
  return value ? new Date(value).toLocaleString() : '-'
}
</script>
