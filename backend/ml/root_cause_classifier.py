from typing import Optional, Tuple


class RootCauseClassifier:
    """
    Rule-based root-cause classifier that mirrors the on-device RootCauseAnalyzer logic.
    Designed to be swapped for a trained sklearn RandomForestClassifier once labelled
    data accumulates.  Returns (label, confidence) where confidence is 1.0 for rule
    matches and 0.5 for the fallback UNKNOWN case.
    """

    # --- Call drop classification ---

    def classify_drop(
        self,
        rsrp: Optional[int],
        rsrq: Optional[int],
        rssnr: Optional[int],
        cqi: Optional[int],
        network_type: str,
        call_duration_ms: int
    ) -> Tuple[str, float]:
        if rsrp is not None and rsrp < -110:
            return "WEAK_SIGNAL", 0.92
        if rsrq is not None and rsrq < -15:
            return "POOR_QUALITY", 0.88
        if rssnr is not None and rssnr < 0 and rsrp is not None and rsrp >= -90:
            return "NETWORK_CONGESTION", 0.80
        if cqi is not None and cqi <= 2:
            return "RADIO_LINK_FAILURE", 0.85
        if call_duration_ms < 3000:
            return "HANDOVER_FAILURE", 0.70
        return "UNKNOWN", 0.50

    # --- Call setup failure classification ---

    def classify_setup_failure(
        self,
        cause_category: str,
        failure_type: str,
        rsrp: Optional[int],
        service_state: str,
        sim_state: str
    ) -> Tuple[str, float]:
        # For setup failures the device-side label is already quite accurate,
        # so we mostly confirm it with high confidence.
        if sim_state != "READY":
            return "DEVICE_SIDE/SIM_ISSUE", 0.95
        if service_state in ("POWER_OFF", "OUT_OF_SERVICE"):
            if rsrp is None or (rsrp is not None and rsrp < -120):
                return "COVERAGE/NO_SIGNAL", 0.93
            return "NETWORK_SIDE/NOT_REGISTERED", 0.88
        if service_state == "EMERGENCY_ONLY":
            return "NETWORK_SIDE/RESTRICTED", 0.90
        if rsrp is not None and rsrp < -110:
            return "COVERAGE/WEAK_SIGNAL", 0.87
        # Fall back to whatever the device said
        return f"{cause_category}/{failure_type}", 0.75
