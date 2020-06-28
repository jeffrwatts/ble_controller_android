package com.jeffrwatts.ble_controller_android

import android.bluetooth.*
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.*
import kotlin.experimental.inv

const val ARG_BLE_PERIPHERAL_MAC_ADDRESS = "blePeripheralMacAddress"

/**
 * A simple [Fragment] subclass.
 * Use the [BlePeripheralFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class BlePeripheralFragment : Fragment() {
    private val kUartServiceUUID: UUID = UUID.fromString("6e400001-b5a3-f393-e0a9-e50e24dcca9e")
    private val kUartTxCharacteristicUUID: UUID = UUID.fromString("6e400002-b5a3-f393-e0a9-e50e24dcca9e")
    private val kUartRxCharacteristicUUID: UUID = UUID.fromString("6e400003-b5a3-f393-e0a9-e50e24dcca9e")

    private lateinit var blePeripheralMacAddress: String
    private lateinit var bleGatt: BluetoothGatt
    private lateinit var rootView: View

    val XDefault: Int = 3
    val YDefault: Int = 0
    val thetaDefault: Float = 0F
    val vMaxDefault: Float = 0.5F
    val wMaxDefault: Float = 6.28F
    val RDefault: Float = 0.10991F
    val LDefault: Float = 0.47917F
    val KpDefault: Float = 4.0F
    val KiDefault: Float = 0.01F
    val KdDefault: Float = 0.01F

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            blePeripheralMacAddress = it.getString(ARG_BLE_PERIPHERAL_MAC_ADDRESS, "")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment
        rootView = inflater.inflate(R.layout.fragment_ble_peripheral, container, false)

        val resetButton = rootView.findViewById<Button>(R.id.buttonReset)
        resetButton.setOnClickListener {
            resetDefaults()
        }

        val physButton = rootView.findViewById<Button>(R.id.buttonSetPhys)
        physButton.setOnClickListener {
            sendPhysics()
        }

        val pidButton = rootView.findViewById<Button>(R.id.buttonSetPID)
        pidButton.setOnClickListener {
            sendPID()
        }

        val runButton = rootView.findViewById<Button>(R.id.buttonRun)
        runButton.setOnClickListener {
            sendGoal()
        }

        context?.let {context->
            val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
            val bluetoothDevice = bluetoothManager.adapter.getRemoteDevice(blePeripheralMacAddress)
            bleGatt = bluetoothDevice.connectGatt(context, false, myGattCallback)
        }
        return rootView
    }

    private fun updateUIConnectedState(newState: Int) {
        rootView.findViewById<TextView>(R.id.textConnectedState).text = when(newState)  {
            BluetoothGatt.STATE_DISCONNECTED -> "Disconnected"
            BluetoothGatt.STATE_DISCONNECTING -> "Disconnecting"
            BluetoothGatt.STATE_CONNECTING -> "Connecting"
            BluetoothGatt.STATE_CONNECTED -> "Connected"
            else -> "Unknown"
        }
    }

    private fun updateUIServices(update: String, gatt: BluetoothGatt?) {
        rootView.findViewById<TextView>(R.id.servicesState).text = update
        resetDefaults()
        gatt?.let {
            //val servicesView = rootView.findViewById<RecyclerView>(R.id.services)
            //servicesView.adapter = GattServiceAdapter(it.services)
        }
    }

    private fun resetDefaults() {
        rootView.findViewById<EditText>(R.id.editXValue).setText(XDefault.toString())
        rootView.findViewById<EditText>(R.id.editYValue).setText(YDefault.toString())
        rootView.findViewById<EditText>(R.id.editThetaValue).setText(thetaDefault.toString())
        rootView.findViewById<EditText>(R.id.editVMaxValue).setText(vMaxDefault.toString())
        rootView.findViewById<EditText>(R.id.editWMaxValue).setText(wMaxDefault.toString())
        rootView.findViewById<EditText>(R.id.editRValue).setText(RDefault.toString())
        rootView.findViewById<EditText>(R.id.editLValue).setText(LDefault.toString())
        rootView.findViewById<EditText>(R.id.editKpValue).setText(KpDefault.toString())
        rootView.findViewById<EditText>(R.id.editKiValue).setText(KiDefault.toString())
        rootView.findViewById<EditText>(R.id.editKdValue).setText(KdDefault.toString())
    }

    private fun writeToUART(buffer: ByteBuffer, writeCRC: Boolean = true) {
        if (writeCRC) {
            val packetSize = buffer.capacity()
            // append CRC
            var crc: Byte = 0
            buffer.array().forEachIndexed { index, byte ->
                if (index != packetSize-1) {
                    crc = (crc + byte).toByte()
                }
            }

            crc = crc.inv()
            buffer.put(crc)
        }

        val txCharacteristic = bleGatt.getService(kUartServiceUUID).getCharacteristic(kUartTxCharacteristicUUID).apply {
            value = buffer.array()
        }

        bleGatt.writeCharacteristic(txCharacteristic)
    }

    private fun sendGoal() {
        val packetSize = 2 + 2*2 + 3*4 + 1
        val goToGoalBuffer: ByteBuffer = ByteBuffer.allocate(packetSize).order(ByteOrder.LITTLE_ENDIAN)

        val x = rootView.findViewById<EditText>(R.id.editXValue).text.toString().toShort()
        val y = rootView.findViewById<EditText>(R.id.editYValue).text.toString().toShort()
        val theta = rootView.findViewById<EditText>(R.id.editThetaValue).text.toString().toFloat()
        val vMax = rootView.findViewById<EditText>(R.id.editVMaxValue).text.toString().toFloat()
        val wMax = rootView.findViewById<EditText>(R.id.editWMaxValue).text.toString().toFloat()

        goToGoalBuffer.put(0x21)
        goToGoalBuffer.put(0x47)
        goToGoalBuffer.putShort(x)
        goToGoalBuffer.putShort(y)
        goToGoalBuffer.putFloat(theta)
        goToGoalBuffer.putFloat(vMax)
        goToGoalBuffer.putFloat(wMax)

        writeToUART(goToGoalBuffer)
    }

    private fun sendPhysics() {
        val packetSize = 2 + 2*4 + 1
        val physicsBuffer: ByteBuffer = ByteBuffer.allocate(packetSize).order(ByteOrder.LITTLE_ENDIAN)

        val r = rootView.findViewById<EditText>(R.id.editRValue).text.toString().toFloat()
        val l = rootView.findViewById<EditText>(R.id.editLValue).text.toString().toFloat()

        physicsBuffer.put(0x21)
        physicsBuffer.put(0x50)
        physicsBuffer.putFloat(r)
        physicsBuffer.putFloat(l)

        writeToUART(physicsBuffer)
    }

    private fun sendPID () {
        val packetSize = 2 + 3*4 + 1
        val eidBuffer: ByteBuffer = ByteBuffer.allocate(packetSize).order(ByteOrder.LITTLE_ENDIAN)

        val Kp = rootView.findViewById<EditText>(R.id.editKpValue).text.toString().toFloat()
        val Ki = rootView.findViewById<EditText>(R.id.editKiValue).text.toString().toFloat()
        val Kd = rootView.findViewById<EditText>(R.id.editKdValue).text.toString().toFloat()

        eidBuffer.put(0x21)
        eidBuffer.put(0x45)
        eidBuffer.putFloat(Kp)
        eidBuffer.putFloat(Ki)
        eidBuffer.putFloat(Kd)

        writeToUART(eidBuffer)
    }

    private val myGattCallback = MyGattCallback();

    private inner class MyGattCallback : BluetoothGattCallback() {
        override fun onReadRemoteRssi(gatt: BluetoothGatt?, rssi: Int, status: Int) {
            super.onReadRemoteRssi(gatt, rssi, status)
        }

        override fun onCharacteristicRead(
            gatt: BluetoothGatt?,
            characteristic: BluetoothGattCharacteristic?,
            status: Int
        ) {
            super.onCharacteristicRead(gatt, characteristic, status)
        }

        override fun onCharacteristicWrite(
            gatt: BluetoothGatt?,
            characteristic: BluetoothGattCharacteristic?,
            status: Int
        ) {
            super.onCharacteristicWrite(gatt, characteristic, status)
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt?, status: Int) {
            super.onServicesDiscovered(gatt, status)
            updateUIServices("Services Discovered", gatt)
        }

        override fun onPhyUpdate(gatt: BluetoothGatt?, txPhy: Int, rxPhy: Int, status: Int) {
            super.onPhyUpdate(gatt, txPhy, rxPhy, status)
        }

        override fun onMtuChanged(gatt: BluetoothGatt?, mtu: Int, status: Int) {
            super.onMtuChanged(gatt, mtu, status)
        }

        override fun onReliableWriteCompleted(gatt: BluetoothGatt?, status: Int) {
            super.onReliableWriteCompleted(gatt, status)
        }

        override fun onDescriptorWrite(
            gatt: BluetoothGatt?,
            descriptor: BluetoothGattDescriptor?,
            status: Int
        ) {
            super.onDescriptorWrite(gatt, descriptor, status)
        }

        override fun onCharacteristicChanged(
            gatt: BluetoothGatt?,
            characteristic: BluetoothGattCharacteristic?
        ) {
            super.onCharacteristicChanged(gatt, characteristic)
        }

        override fun onDescriptorRead(
            gatt: BluetoothGatt?,
            descriptor: BluetoothGattDescriptor?,
            status: Int
        ) {
            super.onDescriptorRead(gatt, descriptor, status)
        }

        override fun onPhyRead(gatt: BluetoothGatt?, txPhy: Int, rxPhy: Int, status: Int) {
            super.onPhyRead(gatt, txPhy, rxPhy, status)
        }

        override fun onConnectionStateChange(gatt: BluetoothGatt?, status: Int, newState: Int) {
            super.onConnectionStateChange(gatt, status, newState)
            updateUIConnectedState(newState)
            gatt?.let {
                if ((newState == BluetoothGatt.STATE_CONNECTED) && it.discoverServices()) {
                    updateUIServices("Discovering Services...", null)
                } else {
                    updateUIServices("Can't Discover Services", null)
                }
            }
        }
    }

    class GattServiceAdapter(private val services: List<BluetoothGattService>): RecyclerView.Adapter<GattServiceAdapter.ViewHolder>() {
        private val gattServiceUUIDs = GattServiceUUIDs()
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            return ViewHolder.from(parent)
        }

        override fun getItemCount(): Int = services.size

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = services[position]
            holder.bind(item, gattServiceUUIDs)
        }

        class ViewHolder private constructor(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val serviceName: TextView = itemView.findViewById(R.id.textServiceName)
            fun bind(gattService: BluetoothGattService, gattServiceUUIDs: GattServiceUUIDs) {
                serviceName.text = gattServiceUUIDs.lookup(gattService.uuid.toString(), gattService.uuid.toString())
            }

            companion object {
                fun from(parent: ViewGroup): ViewHolder {
                    val layoutInflater = LayoutInflater.from(parent.context)
                    val view = layoutInflater.inflate(R.layout.ble_service_item, parent, false)
                    return ViewHolder(view)
                }
            }
        }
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
