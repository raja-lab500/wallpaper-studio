package com.arpit.wallpaperstudio.net

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

/** Checks for an internet connection. Needs ACCESS_NETWORK_STATE. */
object Connectivity {
    fun isOnline(context: Context): Boolean {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val caps = manager.getNetworkCapabilities(manager.activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
