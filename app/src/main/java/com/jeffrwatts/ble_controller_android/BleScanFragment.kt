package com.jeffrwatts.ble_controller_android

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.RecyclerView

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [BleDevicesFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class BleDevicesFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null
    private val bleScannerViewModel by viewModels<BleScannerViewModel>()
    private lateinit var devicesList: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment

        val view = inflater.inflate(R.layout.fragment_ble_devices, container, false)

        bleScannerViewModel.getBluetoothDevices().observe(viewLifecycleOwner, Observer{
            val bleDevicesAdapter = devicesList.adapter as BlePeripheralAdapter
            bleDevicesAdapter.data = it
        })

        devicesList = view.findViewById<RecyclerView>(R.id.ble_device_list)
        devicesList.adapter = BlePeripheralAdapter()

        val buttonStartScan = view.findViewById<Button>(R.id.buttonStartScan)
        buttonStartScan.setOnClickListener {
            bleScannerViewModel.startScanning()
        }

        val buttonStopScan = view.findViewById<Button>(R.id.buttonStopScan)
        buttonStopScan.setOnClickListener {
            bleScannerViewModel.stopScanning()
        }

        return view
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment BleDevicesFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            BleDevicesFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
        val TAG = BleDevicesFragment::class.simpleName
    }
}

