package com.jeffrwatts.ble_controller_android

import android.app.Application
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData


class BleScannerViewModel(application: Application) : AndroidViewModel(application) {
    private val blePeripherals : MutableList<BlePeripheral> = ArrayList<BlePeripheral>()
    private val blePeripheralsLiveData: MutableLiveData<List<BlePeripheral>> = MutableLiveData<List<BlePeripheral>>()
    private val bluetoothManager = application.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private var scanning = false

    fun getBluetoothDevices(): LiveData<List<BlePeripheral>> {
        return blePeripheralsLiveData
    }

    fun startScanning() {
        bluetoothManager.adapter.bluetoothLeScanner.startScan(myScanCallback)
        scanning = true
    }

    fun stopScanning() {
        bluetoothManager.adapter.bluetoothLeScanner.stopScan(myScanCallback)
        scanning = false
    }

    fun isScanning(): Boolean {
        return scanning
    }

    override fun onCleared() {
        super.onCleared()
        bluetoothManager.adapter.bluetoothLeScanner.stopScan(myScanCallback)
    }

    private fun peripheralDiscovered(result: ScanResult) {
        var found = false
        blePeripherals.forEach {
            if (it.address() == result.device.address) {
                it.replaceScanResult(result)
                found = true // TODO Break early
            }
        }

        if (!found) {
            blePeripherals.add(BlePeripheral.newInstance(result))
        }
        blePeripheralsLiveData.value = blePeripherals
    }

    private val myScanCallback = MyScanCallback();

    inner class MyScanCallback : ScanCallback() {
        override fun onScanFailed(errorCode: Int) {
            super.onScanFailed(errorCode)
        }

        override fun onScanResult(callbackType: Int, result: ScanResult?) {
            super.onScanResult(callbackType, result)
            Log.d(TAG, "onScanResult: ${result?.device?.address}")
            result?.let {
                peripheralDiscovered(it)
            }
        }

        override fun onBatchScanResults(results: MutableList<ScanResult>?) {
            super.onBatchScanResults(results)
        }
    }

    companion object {
        val TAG = BleScannerViewModel::class.simpleName
    }
}