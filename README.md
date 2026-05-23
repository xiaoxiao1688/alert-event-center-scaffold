# Alert Dashboard Scaffold

Spring Boot + Vue alert dashboard baseline.

## Structure

- `backend/`: API, config persistence, alert event service
- `frontend/`: dashboard shell, threshold editor, alert center
- `scripts/`: local launch helpers
- `data/`: runtime JSON storage

## Start

```powershell
.\scripts\start-backend.ps1
.\scripts\start-frontend.ps1
```

## API

- `GET /api/health`
- `GET /api/dashboard/summary`
- `GET /api/alert-config`
- `PUT /api/alert-config`
- `GET /api/alert-events`
- `POST /api/alert-events/sample`
- `POST /api/alert-events/{id}/ack`
- `POST /api/alert-events/{id}/silence`
- `GET /api/maintenance-windows`
- `GET /api/maintenance-windows/summary`
- `POST /api/maintenance-windows`

## Notes

- Threshold config is persisted as JSON.
- Alert events merge by host + resource + severity.
- The UI already has a dashboard shell, summary cards, a floating alert center, config controls, and a maintenance window workspace.
