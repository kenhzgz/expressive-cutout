package com.ekoehler.expressivecutout.events

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class SpeedStatus(
    val bytesPerSecond: Long,   // velocidad de bajada en bytes/s
    val hasInternet: Boolean,   // hay WiFi o datos móviles con conexión
)

object SpeedBus {
    private val _status = MutableStateFlow<SpeedStatus?>(null)
    val status: StateFlow<SpeedStatus?> = _status

    private var job: kotlinx.coroutines.Job? = null

    fun start(scope: CoroutineScope, context: Context) {
        if (job != null) return
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        var lastRx = TrafficStats.getTotalRxBytes()
        var lastTx = TrafficStats.getTotalTxBytes()
        var lastTime = System.currentTimeMillis()
        job = scope.launch(Dispatchers.Default) {
            while (true) {
                delay(1000L)
                val now = System.currentTimeMillis()
                val rx = TrafficStats.getTotalRxBytes()
                val tx = TrafficStats.getTotalTxBytes()
                val elapsed = (now - lastTime) / 1000.0
                val bps = if (elapsed > 0.1) {
                    (((rx - lastRx) + (tx - lastTx)) / elapsed).toLong()
                } else {
                    0L
                }
                lastRx = rx
                lastTx = tx
                lastTime = now
                _status.value = SpeedStatus(
                    bytesPerSecond = bps.coerceAtLeast(0L),
                    hasInternet = checkInternet(cm),
                )
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
        _status.value = null
    }

    private fun checkInternet(cm: ConnectivityManager): Boolean {
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        val hasTransport = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
        return hasTransport && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}