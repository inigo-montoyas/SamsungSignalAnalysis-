from sqlalchemy import Boolean, Column, Float, Integer, String, BigInteger
from backend.database import Base


class CallDropEventModel(Base):
    __tablename__ = "call_drop_events"

    id = Column(Integer, primary_key=True, index=True)
    device_id = Column(String, index=True, nullable=False)
    timestamp_ms = Column(BigInteger, nullable=False)
    network_type = Column(String)
    rsrp = Column(Integer, nullable=True)
    rsrq = Column(Integer, nullable=True)
    rssnr = Column(Integer, nullable=True)
    cqi = Column(Integer, nullable=True)
    cell_id = Column(String, nullable=True)
    mcc = Column(String, nullable=True)
    mnc = Column(String, nullable=True)
    call_duration_ms = Column(BigInteger)
    root_cause = Column(String)
    ml_root_cause = Column(String, nullable=True)   # backend-assigned label
    ml_confidence = Column(Float, nullable=True)


class NetworkSwitchEventModel(Base):
    __tablename__ = "network_switch_events"

    id = Column(Integer, primary_key=True, index=True)
    device_id = Column(String, index=True, nullable=False)
    timestamp_ms = Column(BigInteger, nullable=False)
    from_network = Column(String)
    to_network = Column(String)
    rsrp = Column(Integer, nullable=True)
    triggered_by_drop = Column(Boolean, default=False)


class CallSetupFailureModel(Base):
    __tablename__ = "call_setup_failures"

    id = Column(Integer, primary_key=True, index=True)
    device_id = Column(String, index=True, nullable=False)
    timestamp_ms = Column(BigInteger, nullable=False)
    direction = Column(String)
    cause_category = Column(String)
    failure_type = Column(String)
    rsrp = Column(Integer, nullable=True)
    network_type = Column(String)
    service_state = Column(String)
    sim_state = Column(String)
    duration_in_state_ms = Column(BigInteger)
    human_readable_label = Column(String)
    ml_root_cause = Column(String, nullable=True)
    ml_confidence = Column(Float, nullable=True)
