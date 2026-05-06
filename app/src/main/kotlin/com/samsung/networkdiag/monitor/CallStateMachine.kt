package com.samsung.networkdiag.monitor

/**
 * Tracks call state transitions to detect drops vs. normal hang-ups and setup failures.
 *
 * State transitions:
 *   IDLE → RINGING      (incoming call arrives)
 *   IDLE → OFFHOOK      (outgoing call dialled)
 *   RINGING → OFFHOOK   (answered)
 *   RINGING → IDLE      (incoming setup failure or user declined)
 *   OFFHOOK → IDLE      (drop or normal end)
 */
class CallStateMachine {

    enum class State { IDLE, RINGING, OFFHOOK }

    var currentState: State = State.IDLE
        private set

    var callStartMs: Long = 0L
        private set

    var stateEnteredMs: Long = 0L
        private set

    // True when the user explicitly ended the call (set externally before state changes)
    var userInitiatedEnd: Boolean = false

    fun onCallStateChanged(newRawState: Int): Transition {
        val now = System.currentTimeMillis()
        val durationMs = now - stateEnteredMs

        val newState = when (newRawState) {
            android.telephony.TelephonyManager.CALL_STATE_IDLE -> State.IDLE
            android.telephony.TelephonyManager.CALL_STATE_RINGING -> State.RINGING
            android.telephony.TelephonyManager.CALL_STATE_OFFHOOK -> State.OFFHOOK
            else -> return Transition.NoOp
        }

        if (newState == currentState) return Transition.NoOp

        val transition = when {
            currentState == State.IDLE && newState == State.RINGING ->
                Transition.IncomingRinging

            currentState == State.IDLE && newState == State.OFFHOOK -> {
                callStartMs = now
                Transition.OutgoingDialing
            }

            currentState == State.RINGING && newState == State.OFFHOOK -> {
                callStartMs = now
                Transition.CallAnswered
            }

            currentState == State.RINGING && newState == State.IDLE ->
                Transition.IncomingSetupFailure(durationMs)

            currentState == State.OFFHOOK && newState == State.IDLE -> {
                val connected = durationMs
                when {
                    userInitiatedEnd -> Transition.NormalEnd(connected)
                    connected < 3_000L -> Transition.OutgoingSetupFailure(connected)
                    else -> Transition.CallDrop(connected)
                }
            }

            else -> Transition.NoOp
        }

        currentState = newState
        stateEnteredMs = now
        userInitiatedEnd = false
        return transition
    }
}

sealed class Transition {
    object NoOp : Transition()
    object IncomingRinging : Transition()
    object OutgoingDialing : Transition()
    object CallAnswered : Transition()
    data class NormalEnd(val durationMs: Long) : Transition()
    data class CallDrop(val durationMs: Long) : Transition()
    data class IncomingSetupFailure(val durationMs: Long) : Transition()
    data class OutgoingSetupFailure(val durationMs: Long) : Transition()
}
