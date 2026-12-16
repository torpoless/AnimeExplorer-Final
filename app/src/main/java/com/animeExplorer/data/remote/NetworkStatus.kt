package com.animeExplorer.data.remote

import android.net.ConnectivityManager
import android.net.NetworkCapabilities

fun interface NetworkStatus {
    fun isOnline(): Boolean
}

class AndroidNetworkStatus(private val manager: ConnectivityManager) : NetworkStatus {
    override fun isOnline(): Boolean {
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}
