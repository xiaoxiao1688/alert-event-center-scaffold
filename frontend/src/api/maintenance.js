import axios from 'axios'

const client = axios.create({
  baseURL: '/api'
})

export async function fetchMaintenanceWindows() {
  const { data } = await client.get('/maintenance-windows')
  return data
}

export async function fetchMaintenanceSummary() {
  const { data } = await client.get('/maintenance-windows/summary')
  return data
}

export async function createMaintenanceWindow(payload) {
  const { data } = await client.post('/maintenance-windows', payload)
  return data
}

