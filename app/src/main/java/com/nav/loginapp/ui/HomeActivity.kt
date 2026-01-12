package com.nav.loginapp.ui

import android.content.Context
import android.content.Intent
import android.net.wifi.WifiManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.nav.loginapp.ui.adapters.DeviceAdapter
import com.nav.loginapp.storage.DeviceDbHelper
import com.nav.loginapp.DiscoveryManager
import com.nav.loginapp.R
import com.nav.loginapp.models.Device

class HomeActivity : AppCompatActivity() {

    private lateinit var discoveryManager: DiscoveryManager
    private lateinit var dbHelper: DeviceDbHelper
    private lateinit var adapter: DeviceAdapter
    private val deviceList = mutableListOf<Device>()
    private lateinit var lock: WifiManager.MulticastLock
    private lateinit var swipeRefresh: SwipeRefreshLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        swipeRefresh = findViewById(R.id.swipeRefresh)
        dbHelper = DeviceDbHelper(this)
        deviceList.addAll(dbHelper.getAllDevices().map {
            it.apply { status = "Offline" }
        })
        val rv = findViewById<RecyclerView>(R.id.rvDevices)
        adapter = DeviceAdapter(deviceList) { device ->
            val intent = Intent(this, DetailsActivity::class.java)
            intent.putExtra("IP_ADDRESS", device.ip)
            startActivity(intent)
        }
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter
        swipeRefresh.setOnRefreshListener {
            refreshDiscovery()
        }
        startNetworkDiscovery()
    }

    private fun refreshDiscovery() {
        swipeRefresh.isRefreshing = true
        deviceList.forEach { it.status = "Offline" }
        adapter.updateData(deviceList)
        if (::discoveryManager.isInitialized) {
            discoveryManager.stop()
        }
        startNetworkDiscovery()
        Handler(Looper.getMainLooper()).postDelayed({
            swipeRefresh.isRefreshing = false
        }, 5000)
    }

    override fun onResume() {
        super.onResume()
        val wifi = getSystemService(Context.WIFI_SERVICE) as WifiManager
        lock = wifi.createMulticastLock("mDnsLock")
        lock.setReferenceCounted(true)
        lock.acquire()
    }

    override fun onPause() {
        super.onPause()
        if (::discoveryManager.isInitialized) {
            discoveryManager.stop()
        }
        if (lock.isHeld) {
            lock.release()
        }
    }

    private fun startNetworkDiscovery() {
        discoveryManager = DiscoveryManager(this) { newDevice ->
            runOnUiThread {
                dbHelper.saveOrUpdateDevice(newDevice)

                val existingIndex = deviceList.indexOfFirst { it.ip == newDevice.ip }
                if (existingIndex != -1) {
                    deviceList[existingIndex].status = "Online"
                    adapter.notifyItemChanged(existingIndex)
                } else {
                    deviceList.add(newDevice)
                    adapter.notifyItemInserted(deviceList.size - 1)
                }
            }
        }
        discoveryManager.start()
    }
}