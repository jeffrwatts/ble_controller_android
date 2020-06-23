package com.jeffrwatts.ble_controller_android

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import kotlinx.android.synthetic.main.fragment_ble_scan.*

/**
 * A simple [Fragment] subclass.
 * Use the [BleDevicesFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class BleScanFragment : Fragment() {
    private val bleScannerViewModel by viewModels<BleScannerViewModel>()
    private lateinit var buttonStartScan: Button
    private lateinit var buttonStopScan: Button
    private lateinit var devicesList: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_ble_scan, container, false)

        bleScannerViewModel.getBluetoothDevices().observe(viewLifecycleOwner, Observer{
            val bleDevicesAdapter = devicesList.adapter as BlePeripheralAdapter
            bleDevicesAdapter.data = it
        })

        buttonStartScan = view.findViewById<Button>(R.id.buttonStartScan)
        buttonStartScan.setOnClickListener {
            bleScannerViewModel.startScanning()
            updateUI()
        }

        buttonStopScan = view.findViewById<Button>(R.id.buttonStopScan)
        buttonStopScan.setOnClickListener {
            bleScannerViewModel.stopScanning()
            updateUI()
        }

        buttonStartScan.isEnabled = !bleScannerViewModel.isScanning()
        buttonStopScan.isEnabled = bleScannerViewModel.isScanning()

        devicesList = view.findViewById<RecyclerView>(R.id.ble_device_list)
        devicesList.adapter = BlePeripheralAdapter { blePeripheral ->
            bleScannerViewModel.stopScanning()
            val bundle = bundleOf(ARG_BLE_PERIPHERAL_MAC_ADDRESS to blePeripheral.address())
            findNavController().navigate(R.id.blePeripheralFragment, bundle)
        }
        return view
    }

    private fun updateUI() {
        buttonStartScan.isEnabled = !bleScannerViewModel.isScanning()
        buttonStopScan.isEnabled = bleScannerViewModel.isScanning()
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    companion object {
        @JvmStatic
        fun newInstance() = BleScanFragment()
        val TAG = BleScanFragment::class.simpleName
    }
}

