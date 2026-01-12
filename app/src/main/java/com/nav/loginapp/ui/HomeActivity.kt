package com.nav.loginapp.ui

import android.content.Context
import android.content.Intent
import android.net.wifi.WifiManager
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.nav.loginapp.ui.adapters.DeviceAdapter
import com.nav.loginapp.storage.DeviceDbHelper
import com.nav.loginapp.DiscoveryManager
import com.nav.loginapp.R
import com.nav.loginapp.models.Device

class HomeActivity : AppCompatActivity() {

    private lateinit var dbHelper: DeviceDbHelper
    private lateinit var adapter: DeviceAdapter
    private val deviceList = mutableListOf<Device>()
    private lateinit var lock: WifiManager.MulticastLock

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        dbHelper = DeviceDbHelper(this)

        deviceList.addAll(dbHelper.getAllDevices())

        val rv = findViewById<RecyclerView>(R.id.rvDevices)
        adapter = DeviceAdapter(deviceList) { device ->
            val intent = Intent(this, DetailsActivity::class.java)
            intent.putExtra("IP_ADDRESS", device.ip)
            startActivity(intent)
        }
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        startNetworkDiscovery()
    }

    override fun onResume() {
        super.onResume()
        val wifi = getSystemService(Context.WIFI_SERVICE) as WifiManager
        lock = wifi.createMulticastLock("mDnsLock")
        lock.setReferenceCounted(true)
        lock.acquire()
    }

    override fun onDestroy() {
        super.onDestroy()
        lock.release()
    }

    private fun startNetworkDiscovery() {
        val discovery = DiscoveryManager(this) { newDevice ->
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
        discovery.start()
    }
}