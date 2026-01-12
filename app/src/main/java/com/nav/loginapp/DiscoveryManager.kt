package com.nav.loginapp

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import com.nav.loginapp.models.Device

class DiscoveryManager(context: Context, private val onDeviceFound: (Device) -> Unit) {
    private val nsdManager = context.getSystemService(Context.NSD_SERVICE) as NsdManager
    private val SERVICE_TYPE = "_googlecast._tcp."

    private val discoveryListener = object : NsdManager.DiscoveryListener {
        override fun onServiceFound(service: NsdServiceInfo) {
            nsdManager.resolveService(service, object : NsdManager.ResolveListener {
                override fun onServiceResolved(resolvedInfo: NsdServiceInfo) {
                    val device = Device(
                        name = resolvedInfo.serviceName,
                        ip = resolvedInfo.host.hostAddress ?: "Unknown",
                        status = "Online"
                    )
                    onDeviceFound(device)
                }
                override fun onResolveFailed(si: NsdServiceInfo, err: Int) {}
            })
        }

        override fun onDiscoveryStarted(regType: String) {}
        override fun onServiceLost(service: NsdServiceInfo) {}
        override fun onDiscoveryStopped(regType: String) {}
        override fun onStartDiscoveryFailed(regType: String, err: Int) { nsdManager.stopServiceDiscovery(this) }
        override fun onStopDiscoveryFailed(regType: String, err: Int) { nsdManager.stopServiceDiscovery(this) }
    }

    fun start() {
        nsdManager.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, discoveryListener)
    }

    fun stop() {
        try {
            nsdManager.stopServiceDiscovery(discoveryListener)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}