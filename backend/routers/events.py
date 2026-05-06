import uuid
from datetime import datetime, timezone
from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session

from backend.database import get_db
from backend.models import CallDropEventModel, NetworkSwitchEventModel, CallSetupFailureModel
from backend.schemas import UploadBatchSchema, UploadResponseSchema
from backend.ml.root_cause_classifier import RootCauseClassifier

router = APIRouter()
classifier = RootCauseClassifier()


@router.post("/upload", response_model=UploadResponseSchema)
def upload_batch(batch: UploadBatchSchema, db: Session = Depends(get_db)):
    total = 0

    for event in batch.call_drop_events:
        ml_cause, ml_conf = classifier.classify_drop(
            rsrp=event.rsrp, rsrq=event.rsrq, rssnr=event.rssnr, cqi=event.cqi,
            network_type=event.network_type, call_duration_ms=event.call_duration_ms
        )
        db.add(CallDropEventModel(
            device_id=batch.device_id,
            timestamp_ms=event.timestamp_ms,
            network_type=event.network_type,
            rsrp=event.rsrp, rsrq=event.rsrq, rssnr=event.rssnr, cqi=event.cqi,
            cell_id=event.cell_id, mcc=event.mcc, mnc=event.mnc,
            call_duration_ms=event.call_duration_ms,
            root_cause=event.root_cause,
            ml_root_cause=ml_cause,
            ml_confidence=ml_conf
        ))
        total += 1

    for event in batch.network_switch_events:
        db.add(NetworkSwitchEventModel(
            device_id=batch.device_id,
            timestamp_ms=event.timestamp_ms,
            from_network=event.from_network,
            to_network=event.to_network,
            rsrp=event.rsrp,
            triggered_by_drop=event.triggered_by_drop
        ))
        total += 1

    for event in batch.call_setup_failures:
        ml_cause, ml_conf = classifier.classify_setup_failure(
            cause_category=event.cause_category,
            failure_type=event.failure_type,
            rsrp=event.rsrp,
            service_state=event.service_state,
            sim_state=event.sim_state
        )
        db.add(CallSetupFailureModel(
            device_id=batch.device_id,
            timestamp_ms=event.timestamp_ms,
            direction=event.direction,
            cause_category=event.cause_category,
            failure_type=event.failure_type,
            rsrp=event.rsrp,
            network_type=event.network_type,
            service_state=event.service_state,
            sim_state=event.sim_state,
            duration_in_state_ms=event.duration_in_state_ms,
            human_readable_label=event.human_readable_label,
            ml_root_cause=ml_cause,
            ml_confidence=ml_conf
        ))
        total += 1

    db.commit()

    return UploadResponseSchema(
        batch_id=str(uuid.uuid4()),
        received_at=datetime.now(timezone.utc).isoformat(),
        event_count=total
    )
