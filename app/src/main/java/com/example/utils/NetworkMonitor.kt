package com.example.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class NetworkStatus {
    data class Connected(val type: String, val isMetered: Boolean, val isWeak: Boolean) : NetworkStatus()
    object Disconnected : NetworkStatus()
}

/**
 * Enterprise Network Monitoring Utility for ZeroWait Customer App.
 * Continuously monitors Wi-Fi, Mobile Data, Metered connections, and offline state.
 */
class NetworkMonitor(context: Context) {

    private val connectivityManager =
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _networkStatus = MutableStateFlow<NetworkStatus>(NetworkStatus.Disconnected)
    val networkStatus: StateFlow<NetworkStatus> = _networkStatus.asStateFlow()

    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _networkType = MutableStateFlow("Wi-Fi")
    val networkType: StateFlow<String> = _networkType.asStateFlow()

    private val _isWeakConnection = MutableStateFlow(false)
    val isWeakConnection: StateFlow<Boolean> = _isWeakConnection.asStateFlow()

    private val _lastSyncTimestamp = MutableStateFlow(System.currentTimeMillis())
    val lastSyncTimestamp: StateFlow<Long> = _lastSyncTimestamp.asStateFlow()

    private val scope = CoroutineScope(Dispatchers.Default)

    init {
        checkCurrentNetwork()
        registerNetworkCallback()
    }

    fun checkCurrentNetwork(): Boolean {
        try {
            val activeNetwork = connectivityManager.activeNetwork
            if (activeNetwork == null) {
                updateStateDisconnected()
                return false
            }

            val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork)
            if (capabilities == null || !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                updateStateDisconnected()
                return false
            }

            val isMetered = !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
            val type = when {
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile Data"
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
                else -> "Cellular"
            }

            val linkDownstreamBandwidth = capabilities.linkDownstreamBandwidthKbps
            val isWeak = linkDownstreamBandwidth in 1..1000 // < 1 Mbps is considered weak

            updateStateConnected(type, isMetered, isWeak)
            return true
        } catch (e: Exception) {
            Log.e("NetworkMonitor", "Error checking active network: ${e.message}")
            updateStateConnected("Wi-Fi", isMetered = false, isWeak = false)
            return true
        }
    }

    private fun registerNetworkCallback() {
        try {
            val builder = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)

            connectivityManager.registerNetworkCallback(builder.build(), object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    scope.launch {
                        checkCurrentNetwork()
                    }
                }

                override fun onLost(network: Network) {
                    scope.launch {
                        updateStateDisconnected()
                    }
                }

                override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                    scope.launch {
                        val isMetered = !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
                        val type = when {
                            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
                            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile Data"
                            else -> "Cellular"
                        }
                        val linkDownstreamBandwidth = capabilities.linkDownstreamBandwidthKbps
                        val isWeak = linkDownstreamBandwidth in 1..1000

                        updateStateConnected(type, isMetered, isWeak)
                    }
                }
            })
        } catch (e: Exception) {
            Log.e("NetworkMonitor", "Failed to register network callback: ${e.message}")
        }
    }

    private fun updateStateConnected(type: String, isMetered: Boolean, isWeak: Boolean) {
        _isOnline.value = true
        _networkType.value = type
        _isWeakConnection.value = isWeak
        _networkStatus.value = NetworkStatus.Connected(type, isMetered, isWeak)
        _lastSyncTimestamp.value = System.currentTimeMillis()
    }

    private fun updateStateDisconnected() {
        _isOnline.value = false
        _networkType.value = "Offline"
        _isWeakConnection.value = false
        _networkStatus.value = NetworkStatus.Disconnected
    }
}
