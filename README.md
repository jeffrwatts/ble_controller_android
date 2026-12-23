# ble_controller_android

An Android app that controls the [ble_robot](https://github.com/jeffrwatts/ble_robot) over
Bluetooth Low Energy: send it a goal and tune its control settings from the phone. Written by
hand in 2020.

## What it does

- Scans for nearby Bluetooth Low Energy devices and lists them.
- Connects to the robot and discovers its GATT services.
- Sends a go-to-goal run (target position) over the robot's UART service, with a checksum.
- Lets you tune the robot's PID and obstacle-avoidance settings between runs.

## How it's built

Kotlin, with Android's Bluetooth LE APIs (`BluetoothLeScanner`, `BluetoothGatt`), a ViewModel
for scan results, a RecyclerView list, and two fragments: scan, and the connected device.

## Status

A learning project from summer 2020, built alongside the robot's firmware.
