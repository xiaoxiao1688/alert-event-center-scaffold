import axios from 'axios'

const client = axios.create({
  baseURL: '/api'
})

export async function fetchAlertConfig() {
  const { data } = await client.get('/alert-config')
  return data
}

export async function saveAlertConfig(payload) {
  const { data } = await client.put('/alert-config', payload)
  return data
}

export async function fetchAlertEvents() {
  const { data } = await client.get('/alert-events')
  return data
}

export async function fetchDashboardSummary() {
  const { data } = await client.get('/dashboard/summary')
  return data
}

export async function emitSampleAlert(params) {
  const { data } = await client.post('/alert-events/sample', params)
  return data
}

export async function acknowledgeAlert(id) {
  const { data } = await client.post(`/alert-events/${id}/ack`)
  return data
}

export async function silenceAlert(id) {
  const { data } = await client.post(`/alert-events/${id}/silence`)
  return data
}
