package com.vitrinevideo.app.foundation.connectivity

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

fun interface ConnectivityProbe {
    /** True only when the phone reports a connection that really reaches the Internet. */
    fun isOnline(): Boolean
}

class AndroidConnectivityProbe(private val context: Context) : ConnectivityProbe {
    override fun isOnline(): Boolean {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = manager.activeNetwork ?: return false
        val caps = manager.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}
