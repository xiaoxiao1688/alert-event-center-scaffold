<template>
  <div class="shell">
    <header class="hero">
      <div>
        <p class="eyebrow">System Resource Dashboard</p>
        <h1>Alert event center scaffold</h1>
        <p class="subcopy">Threshold config, event list, and alert controls are wired as the baseline.</p>
      </div>
      <button class="primary" @click="emitDemo">Trigger demo alert</button>
    </header>

    <section class="stats">
      <div class="stat-card" v-for="item in summaryCards" :key="item.label">
        <span>{{ item.label }}</span>
        <strong>{{ item.value }}</strong>
      </div>
    </section>

    <main class="grid">
      <ThresholdForm :model-value="config" @save="saveConfig" @reload="loadAll" />
      <AlertCenter
        :events="events"
        @refresh="loadEvents"
        @ack="acknowledge"
        @silence="silence"
      />
    </main>

    <button class="floating-center" @click="showCenter = !showCenter">
      Alerts {{ events.length }}
    </button>

    <aside v-if="showCenter" class="drawer">
      <AlertCenter :events="events" @refresh="loadEvents" @ack="acknowledge" @silence="silence" />
    </aside>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import ThresholdForm from './components/ThresholdForm.vue'
import AlertCenter from './components/AlertCenter.vue'
import {
  acknowledgeAlert,
  emitSampleAlert,
  fetchAlertConfig,
  fetchDashboardSummary,
  fetchAlertEvents,
  saveAlertConfig,
  silenceAlert
} from './api/alerts'

const config = ref({
  thresholds: {},
  browserNotificationEnabled: true,
  silentWindowMinutes: 10
})
const events = ref([])
const summary = ref({
  totalAlerts: 0,
  openAlerts: 0,
  ackedAlerts: 0,
  silencedAlerts: 0
})
const showCenter = ref(true)

const summaryCards = computed(() => [
  { label: 'Total', value: summary.value.totalAlerts },
  { label: 'Open', value: summary.value.openAlerts },
  { label: 'Acked', value: summary.value.ackedAlerts },
  { label: 'Silenced', value: summary.value.silencedAlerts }
])

async function loadConfig() {
  config.value = await fetchAlertConfig()
}

async function loadEvents() {
  events.value = await fetchAlertEvents()
}

async function loadSummary() {
  summary.value = await fetchDashboardSummary()
}

async function loadAll() {
  await Promise.all([loadConfig(), loadEvents(), loadSummary()])
}

async function saveConfig(next) {
  await saveAlertConfig(next)
  await loadConfig()
}

async function emitDemo() {
  await emitSampleAlert({
    host: 'node-a',
    resourceType: 'CPU',
    severity: 'WARNING',
    value: 88
  })
  await Promise.all([loadEvents(), loadSummary()])
}

async function acknowledge(event) {
  await acknowledgeAlert(event.id)
  await Promise.all([loadEvents(), loadSummary()])
}

async function silence(event) {
  await silenceAlert(event.id)
  await Promise.all([loadEvents(), loadSummary()])
}

onMounted(loadAll)
</script>
