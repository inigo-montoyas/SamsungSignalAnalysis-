from collections import Counter
from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session

from backend.database import get_db
from backend.models import CallDropEventModel, CallSetupFailureModel
from backend.schemas import RootCauseSummarySchema

router = APIRouter()


@router.get("/analysis/summary", response_model=RootCauseSummarySchema)
def get_global_summary(db: Session = Depends(get_db)):
    drops = db.query(CallDropEventModel).all()
    failures = db.query(CallSetupFailureModel).all()
    return _build_summary(drops, failures)


@router.get("/analysis/{device_id}", response_model=RootCauseSummarySchema)
def get_device_summary(device_id: str, db: Session = Depends(get_db)):
    drops = db.query(CallDropEventModel).filter(
        CallDropEventModel.device_id == device_id
    ).all()
    failures = db.query(CallSetupFailureModel).filter(
        CallSetupFailureModel.device_id == device_id
    ).all()
    return _build_summary(drops, failures)


def _build_summary(drops, failures) -> RootCauseSummarySchema:
    drop_causes = Counter(
        d.ml_root_cause or d.root_cause for d in drops
    )
    failure_categories = Counter(f.cause_category for f in failures)
    failure_types = Counter(f.failure_type for f in failures)
    network_types = Counter(d.network_type for d in drops)

    return RootCauseSummarySchema(
        total_drops=len(drops),
        total_setup_failures=len(failures),
        drops_by_cause=dict(drop_causes),
        failures_by_category=dict(failure_categories),
        failures_by_type=dict(failure_types),
        network_type_at_drop=dict(network_types)
    )
