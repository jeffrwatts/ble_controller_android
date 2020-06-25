package com.jeffrwatts.ble_controller_android


import android.bluetooth.*
import android.bluetooth.le.ScanResult
import android.content.Context

class BlePeripheral (var device: BluetoothDevice) {
    private var scanResult: ScanResult? = null

    fun replaceScanResult(result: ScanResult) {
        device = result.device
        scanResult = result
    }

    fun name(): String = device.name ?: "unnamed"
    fun address(): String = device.address

    fun connect(context: Context, callback: BluetoothGattCallback) {
        device.connectGatt(context, false, callback)
    }

    companion object {
        @JvmStatic
        fun newInstance(context: Context, blePeripheralMacAddress: String): BlePeripheral {
            val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
            val bluetoothDevice = bluetoothManager.adapter.getRemoteDevice(blePeripheralMacAddress)
            return BlePeripheral(bluetoothDevice)
        }

        @JvmStatic
        fun newInstance(scanResult: ScanResult): BlePeripheral {
            return BlePeripheral(scanResult.device).apply {
                replaceScanResult(scanResult)
            }
        }
    }
}