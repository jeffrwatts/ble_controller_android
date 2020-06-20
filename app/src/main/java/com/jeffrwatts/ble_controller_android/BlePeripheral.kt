package com.jeffrwatts.ble_controller_android


import android.bluetooth.le.ScanResult

class BlePeripheral (private var scanResult: ScanResult) {

    fun replaceScanResult(result: ScanResult) {
        scanResult = result
    }

    fun name(): String = scanResult.device.name ?: "unnamed"
    fun address(): String = scanResult.device.address
}