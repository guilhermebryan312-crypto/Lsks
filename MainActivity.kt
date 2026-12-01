package com.example.blea07diagnostic

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.ParcelUuid
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.UUID

class MainActivity : Activity() {
    private lateinit var status: TextView
    private var callback: AdvertiseCallback? = null
    private val requestCode = 42

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
        }
        status = TextView(this).apply { textSize = 17f; text = "BLE A07 Diagnostic\nPreparando teste…"; setPadding(0,0,0,24) }
        val check = Button(this).apply { text = "Verificar suporte BLE"; setOnClickListener { checkBle() } }
        val start = Button(this).apply { text = "Iniciar anúncio BLE de teste"; setOnClickListener { startTest() } }
        val stop = Button(this).apply { text = "Parar anúncio"; setOnClickListener { stopTest() } }
        layout.addView(status); layout.addView(check); layout.addView(start); layout.addView(stop)
        setContentView(layout)
        checkBle()
    }

    private fun adapter(): BluetoothAdapter? {
        val manager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        return manager.adapter
    }

    private fun hasPermissions(): Boolean {
        if (Build.VERSION.SDK_INT < 31) return true
        return checkSelfPermission(Manifest.permission.BLUETOOTH_ADVERTISE) == PackageManager.PERMISSION_GRANTED &&
            checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
    }

    private fun askPermissions() {
        if (Build.VERSION.SDK_INT >= 31) requestPermissions(
            arrayOf(Manifest.permission.BLUETOOTH_ADVERTISE, Manifest.permission.BLUETOOTH_CONNECT), requestCode
        )
    }

    private fun checkBle() {
        val pm = packageManager
        val hasBle = pm.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)
        val a = adapter()
        val advertiser = try { a?.bluetoothLeAdvertiser } catch (_: SecurityException) { null }
        status.text = "BLE A07 Diagnostic\n" +
            "Recurso BLE: ${if (hasBle) "SIM" else "NÃO"}\n" +
            "Bluetooth ligado: ${try { a?.isEnabled == true } catch (_: SecurityException) { false }}\n" +
            "Anunciante BLE disponível: ${if (advertiser != null) "SIM" else "NÃO / indisponível"}\n" +
            "Permissões: ${if (hasPermissions()) "concedidas" else "precisam ser solicitadas"}\n\n" +
            "Este teste verifica BLE genérico; não imita nem garante compatibilidade com acessórios de jogos."
    }

    private fun startTest() {
        if (!hasPermissions()) { askPermissions(); status.text = "Autorize as permissões Bluetooth e toque novamente."; return }
        val a = adapter()
        if (a == null || !a.isEnabled) { status.text = "Ative o Bluetooth e tente novamente."; return }
        val adv = a.bluetoothLeAdvertiser
        if (adv == null) { status.text = "O Android não disponibilizou BluetoothLeAdvertiser neste aparelho."; return }
        val settings = AdvertiseSettings.Builder()
            .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_POWER)
            .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_LOW)
            .setConnectable(false)
            .build()
        val data = AdvertiseData.Builder()
            .setIncludeDeviceName(false)
            .addServiceUuid(ParcelUuid(UUID.fromString("7d2ea28a-f7bd-485a-bd9d-92ad6ecfe93e")))
            .build()
        callback = object : AdvertiseCallback() {
            override fun onStartSuccess(settingsInEffect: AdvertiseSettings) {
                runOnUiThread { status.text = "SUCESSO: anúncio BLE genérico iniciado.\nIsso confirma transmissão BLE, não compatibilidade com Pokémon GO." }
            }
            override fun onStartFailure(errorCode: Int) {
                runOnUiThread { status.text = "Falha ao iniciar anúncio BLE. Código: $errorCode" }
            }
        }
        try {
            adv.startAdvertising(settings, data, callback)
            status.text = "Solicitando início do anúncio BLE…"
        } catch (e: Exception) {
            status.text = "Erro: ${e.javaClass.simpleName}: ${e.message}"
        }
    }

    private fun stopTest() {
        try {
            val a = adapter()
            val cb = callback
            if (a != null && cb != null) a.bluetoothLeAdvertiser?.stopAdvertising(cb)
            callback = null
            status.text = "Anúncio BLE parado."
        } catch (e: Exception) {
            status.text = "Não foi possível parar: ${e.message}"
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == this.requestCode) checkBle()
    }

    override fun onDestroy() {
        stopTest()
        super.onDestroy()
    }
}
