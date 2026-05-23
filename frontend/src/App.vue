<template>
  <div class="shell">
    <header class="hero">
      <div>
        <p class="eyebrow">System Resource Dashboard</p>
        <h1>Alert Event Center</h1>
        <p class="subcopy">Monitor resource thresholds, view alert events, and manage notifications.</p>
      </div>
      <button class="primary" @click="emitDemo">Trigger demo alert</button>
    </header>

    <section class="stats">
      <div class="stat-card" v-for="item in summaryCards" :key="item.label" :class="item.cls">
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

    <section class="maintenance-layout">
      <MaintenanceWindowPanel
        :windows="maintenanceWindows"
        :summary="maintenanceSummary"
        @refresh="loadMaintenance"
        @create="createWindow"
      />
    </section>

    <button class="floating-center" :class="{ 'has-alerts': openCount > 0 }" @click="showCenter = !showCenter">
      <span class="badge" v-if="openCount > 0">{{ openCount }}</span>
      Alerts
    </button>

    <aside v-if="showCenter" class="drawer">
      <div class="drawer-header">
        <h3>Alert Events</h3>
        <button class="ghost" @click="showCenter = false">Close</button>
      </div>
      <AlertCenter :events="events" @refresh="loadEvents" @ack="acknowledge" @silence="silence" />
    </aside>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import ThresholdForm from './components/ThresholdForm.vue'
import AlertCenter from './components/AlertCenter.vue'
import MaintenanceWindowPanel from './components/MaintenanceWindowPanel.vue'
import {
  acknowledgeAlert,
  emitSampleAlert,
  fetchAlertConfig,
  fetchDashboardSummary,
  fetchAlertEvents,
  saveAlertConfig,
  silenceAlert
} from './api/alerts'
import {
  createMaintenanceWindow,
  fetchMaintenanceSummary,
  fetchMaintenanceWindows
} from './api/maintenance'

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
const maintenanceWindows = ref([])
const maintenanceSummary = ref({
  totalWindows: 0,
  scheduledWindows: 0,
  activeWindows: 0
})
const showCenter = ref(false)

const openCount = computed(() => summary.value.openAlerts)

const summaryCards = computed(() => [
  { label: 'Total', value: summary.value.totalAlerts, cls: '' },
  { label: 'Open', value: summary.value.openAlerts, cls: summary.value.openAlerts > 0 ? 'stat-warning' : '' },
  { label: 'Acked', value: summary.value.ackedAlerts, cls: '' },
  { label: 'Silenced', value: summary.value.silencedAlerts, cls: '' }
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
  await Promise.all([loadConfig(), loadEvents(), loadSummary(), loadMaintenance()])
}

async function saveConfig(next) {
  try {
    await saveAlertConfig(next)
    await loadConfig()
  } catch (e) {
    const msg = e.response?.data?.error || 'Failed to save config'
    alert(msg)
  }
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

async function loadMaintenance() {
  const [windows, summary] = await Promise.all([
    fetchMaintenanceWindows(),
    fetchMaintenanceSummary()
  ])
  maintenanceWindows.value = windows
  maintenanceSummary.value = summary
}

async function createWindow(payload) {
  await createMaintenanceWindow(payload)
  await loadMaintenance()
}

onMounted(loadAll)
</script>
