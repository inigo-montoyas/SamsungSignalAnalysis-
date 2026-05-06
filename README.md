# Samsung Network Diagnostics

Android app + Python backend for detecting, logging, and analysing call drops and call setup failures on Samsung devices.

## Features

- **Call drop detection** — monitors established calls; captures RSRP, RSRQ, RSSNR, CQI at the moment of disconnect
- **Call setup failure detection** — catches calls that never connect with full root-cause classification:
  - `DEVICE_SIDE` — SIM not ready, airplane mode, radio off, VoLTE not registered
  - `NETWORK_SIDE` — not assigned on network, emergency only, carrier rejection
  - `COVERAGE` — no signal, weak signal, roaming restricted
- **Network switch logging** — records LTE ↔ 5G ↔ 3G transitions correlated with drops
- **Export** — share logs as CSV or JSON via the Android share sheet
- **Cloud upload** — batched upload to the FastAPI backend; backend applies ML root-cause classification

## Architecture

```
app/
  core/          Application, ServiceLocator, Constants, AppPreferences
  model/         Room entities: CallDropEvent, CallSetupFailureEvent, NetworkSwitchEvent
  db/            DAOs + EventRepository
  monitor/       TelephonyMonitor (API31 + Legacy), CallStateMachine
  analysis/      RootCauseAnalyzer, SetupFailureAnalyzer
  service/       NetworkMonitorService (foreground), BootReceiver
  api/           Retrofit interface, DTOs, UploadRepository
  export/        LogExporter (CSV + JSON)
  ui/            Dashboard, Logs, Settings fragments + ViewModels

backend/
  main.py        FastAPI app
  models.py      SQLAlchemy ORM
  schemas.py     Pydantic request/response models
  routers/       events.py (upload), analysis.py (summary)
  ml/            RootCauseClassifier (rule-based, sklearn-ready)
```

## Requirements

- Android 8.0+ (API 26)
- `READ_PHONE_STATE` permission (required, prompted on first launch)
- `READ_CALL_LOG` permission (required for call log correlation)

## Building the App

```bash
./gradlew assembleDebug
```

## Running the Backend

```bash
cd backend
pip install -r requirements.txt
uvicorn backend.main:app --reload --port 8000
```

API docs available at `http://localhost:8000/docs`

### Key Endpoints

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/v1/upload` | Receive event batch from device |
| `GET` | `/api/v1/analysis/summary` | Aggregated root-cause breakdown (all devices) |
| `GET` | `/api/v1/analysis/{device_id}` | Per-device summary |
| `GET` | `/health` | Liveness check |

### Example Upload Payload

```json
{
  "device_id": "sha256_of_android_id",
  "device_model": "Samsung SM-S918B",
  "android_version": 34,
  "app_version": "1.0.0",
  "upload_timestamp_ms": 1714000000000,
  "call_drop_events": [...],
  "network_switch_events": [...],
  "call_setup_failures": [...]
}
```

### Example Analysis Response

```json
{
  "total_drops": 12,
  "total_setup_failures": 4,
  "drops_by_cause": {"WEAK_SIGNAL": 7, "HANDOVER_FAILURE": 3, "UNKNOWN": 2},
  "failures_by_category": {"NETWORK_SIDE": 3, "COVERAGE": 1},
  "failures_by_type": {"NOT_REGISTERED_ON_NETWORK": 2, "NETWORK_REJECTION": 1, "NO_COVERAGE": 1},
  "network_type_at_drop": {"LTE": 9, "NR_NSA": 3}
}
```

## Privacy

Device identity is transmitted as a SHA-256 hash of `ANDROID_ID` — never the raw identifier. No PII is collected. A privacy policy is required for Play Store submission citing use of `READ_CALL_LOG`.
