package com.powerly.powersource.charging.timer

import com.powerly.logging.AppLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.core.annotation.Single


@Single
class ChargingTimerManager() {

    private val scope = CoroutineScope(Dispatchers.Default)
    private var timer: Job? = null

    fun release() {
        timer?.cancel()
        timer = null
    }

    fun initTimer(
        isFull: Boolean,
        chargingTime: Int,
        timeShift: Int,
        interval: Int = 5,
        onUpdate: (Int, Int) -> Unit,
        onDone: () -> Unit
    ) {
        AppLog.i(TAG, "time = $chargingTime s , elapsed = $timeShift s")

        timer?.cancel()

        // For full charging, count up from elapsed; for timed charging, count down from remaining.
        var time = if (isFull) timeShift else chargingTime - timeShift
        // Snap to the nearest 5-second tick so ticks line up with server-side intervals.
        time = (time + 2) / 5 * 5
        val period = interval * 1000L

        if (time < 0 || time > chargingTime) {
            timer = null
            onDone()
            return
        }

        timer = scope.launch {
            while (time in 0..chargingTime) {
                if (isFull) {
                    onUpdate(time, time)
                    time += interval
                } else {
                    onUpdate(chargingTime - time, time)
                    time -= interval
                }
                delay(period)
            }
            onDone()
        }
    }

    companion object {
        private const val TAG = "ChargingTimerManager"
    }
}
