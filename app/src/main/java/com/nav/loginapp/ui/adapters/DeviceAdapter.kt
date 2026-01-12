package com.nav.loginapp.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nav.loginapp.models.Device
import androidx.core.graphics.toColorInt
import com.nav.loginapp.R

class DeviceAdapter(
    private var devices: List<Device>,
    private val onItemClick: (Device) -> Unit
) : RecyclerView.Adapter<DeviceAdapter.DeviceViewHolder>() {

    class DeviceViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.deviceName)
        val tvIp: TextView = view.findViewById(R.id.deviceIp)
        val tvStatus: TextView = view.findViewById(R.id.status)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DeviceViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_device, parent, false)
        return DeviceViewHolder(view)
    }

    override fun onBindViewHolder(holder: DeviceViewHolder, position: Int) {
        val device = devices[position]
        holder.tvName.text = device.name
        holder.tvIp.text = device.ip

        holder.tvStatus.text = device.status.uppercase()
        if (device.status.equals("Online", ignoreCase = true)) {
            holder.tvStatus.setTextColor("#2E7D32".toColorInt())
        } else {
            holder.tvStatus.setTextColor("#757575".toColorInt())
        }

        holder.itemView.setOnClickListener { onItemClick(device) }
    }

    override fun getItemCount() = devices.size

    fun updateData(newDevices: List<Device>) {
        this.devices = newDevices
        notifyDataSetChanged()
    }
}