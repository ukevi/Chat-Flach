package com.example.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Monitors live device network connectivity and informs observers
 * when the Internet connection is lost or restored.
 */
class NetworkMonitor(
    private val context: Context,
    private val scope: CoroutineScope,
    private val onNetworkRestored: (() -> Unit)? = null,
    private val onNetworkLost: (() -> Unit)? = null
) {
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    private val _isConnected = MutableStateFlow(checkCurrentConnection())
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    // Keeps track if we were previously offline so we only notify on actual restoration
    private var wasOffline = !checkCurrentConnection()
    private var callbackRegistered = false

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            scope.launch(Dispatchers.Main) {
                _isConnected.value = true
                if (wasOffline) {
                    wasOffline = false
                    onNetworkRestored?.invoke()
                }
            }
        }

        override fun onLost(network: Network) {
            scope.launch(Dispatchers.Main) {
                _isConnected.value = false
                wasOffline = true
                onNetworkLost?.invoke()
            }
        }

        override fun onUnavailable() {
            scope.launch(Dispatchers.Main) {
                _isConnected.value = false
                wasOffline = true
                onNetworkLost?.invoke()
            }
        }
    }

    init {
        register()
    }

    fun checkCurrentConnection(): Boolean {
        val cm = connectivityManager ?: return false
        val activeNetwork = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun register() {
        try {
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            connectivityManager?.registerNetworkCallback(request, networkCallback)
            callbackRegistered = true
        } catch (_: Exception) {
            // Fallback for restricted environments
        }
    }

    fun unregister() {
        if (callbackRegistered) {
            try {
                connectivityManager?.unregisterNetworkCallback(networkCallback)
                callbackRegistered = false
            } catch (_: Exception) {}
        }
    }
}
