package com.jeffrwatts.ble_controller_android

import android.bluetooth.BluetoothManager
import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

const val ARG_BLE_PERIPHERAL_MAC_ADDRESS = "blePeripheralMacAddress"

/**
 * A simple [Fragment] subclass.
 * Use the [BlePeripheralFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class BlePeripheralFragment : Fragment() {
    private lateinit var blePeripheral: BlePeripheral

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            val blePeripheralMacAddress = it.getString(ARG_BLE_PERIPHERAL_MAC_ADDRESS, "")
            context?.let {context->
                blePeripheral = BlePeripheral.newInstance(context, blePeripheralMacAddress)
                blePeripheral.connect(context)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_ble_peripheral, container, false)

        return view
    }

    companion object {
        @JvmStatic
        fun newInstance(blePeripheralMacAddress: String, param2: String) =
            BlePeripheralFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_BLE_PERIPHERAL_MAC_ADDRESS, blePeripheralMacAddress)
                }
            }
    }
}
