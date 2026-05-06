from pydantic import BaseModel
from typing import Optional, List


class CallDropEventSchema(BaseModel):
    timestamp_ms: int
    network_type: str
    rsrp: Optional[int] = None
    rsrq: Optional[int] = None
    rssnr: Optional[int] = None
    cqi: Optional[int] = None
    cell_id: Optional[str] = None
    mcc: Optional[str] = None
    mnc: Optional[str] = None
    call_duration_ms: int
    root_cause: str


class NetworkSwitchEventSchema(BaseModel):
    timestamp_ms: int
    from_network: str
    to_network: str
    rsrp: Optional[int] = None
    triggered_by_drop: bool = False


class CallSetupFailureSchema(BaseModel):
    timestamp_ms: int
    direction: str
    cause_category: str
    failure_type: str
    rsrp: Optional[int] = None
    network_type: str
    service_state: str
    sim_state: str
    duration_in_state_ms: int
    human_readable_label: str


class UploadBatchSchema(BaseModel):
    device_id: str
    device_model: str
    android_version: int
    app_version: str
    upload_timestamp_ms: int
    call_drop_events: List[CallDropEventSchema] = []
    network_switch_events: List[NetworkSwitchEventSchema] = []
    call_setup_failures: List[CallSetupFailureSchema] = []


class UploadResponseSchema(BaseModel):
    batch_id: str
    received_at: str
    event_count: int


class RootCauseSummarySchema(BaseModel):
    total_drops: int
    total_setup_failures: int
    drops_by_cause: dict
    failures_by_category: dict
    failures_by_type: dict
    network_type_at_drop: dict
