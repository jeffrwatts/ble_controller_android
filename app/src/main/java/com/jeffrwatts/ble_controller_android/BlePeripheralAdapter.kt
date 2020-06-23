package com.jeffrwatts.ble_controller_android

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BlePeripheralAdapter(val listener: (BlePeripheral)->Unit): RecyclerView.Adapter<BlePeripheralAdapter.ViewHolder>()  {
    var data =  listOf<BlePeripheral>()
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder.from(parent)
    }

    override fun getItemCount() = data.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = data[position]
        holder.bind(item, listener)
    }

    class ViewHolder private constructor(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val deviceName: TextView = itemView.findViewById(R.id.device_name)
        val deviceMacAddress: TextView = itemView.findViewById(R.id.device_mac_address)

        fun bind(blePeripheral: BlePeripheral, listener: (BlePeripheral)->Unit) {
            deviceName.text =  blePeripheral.name()
            deviceMacAddress.text = blePeripheral.address()
            itemView.setOnClickListener {
                listener(blePeripheral)
            }
        }

        companion object {
            fun from(parent: ViewGroup): ViewHolder {
                val layoutInflater = LayoutInflater.from(parent.context)
                val view = layoutInflater
                    .inflate(R.layout.ble_device_item, parent, false)

                return ViewHolder(view)
            }
        }
    }
}