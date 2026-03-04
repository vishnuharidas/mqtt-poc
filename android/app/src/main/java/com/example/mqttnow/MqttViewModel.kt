package com.example.mqttnow

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.MqttCallback
import org.eclipse.paho.client.mqttv3.MqttClient
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.MqttMessage
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence

data class LogEntry(val text: String, val isOld: Boolean? = null) // null = status line

class MqttViewModel : ViewModel() {

    var connected = mutableStateOf(false)
        private set
    var connecting = mutableStateOf(false)
        private set
    val logs = mutableStateListOf<LogEntry>()

    private var client: MqttClient? = null

    companion object {
        private const val TOPIC = "mqtt-now"
        private const val CLIENT_ID = "android-subscriber"
        private const val OLD_THRESHOLD_SECS = 2L
    }

    fun toggle(brokerIp: String) {
        if (connected.value) disconnect() else connect(brokerIp)
    }

    private fun connect(brokerIp: String) {
        connecting.value = true
        val uri = "tcp://${brokerIp.trim()}:1883"
        log("Connecting to $uri …")

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val c = MqttClient(uri, CLIENT_ID, MemoryPersistence())
                c.setCallback(object : MqttCallback {
                    override fun connectionLost(cause: Throwable?) {
                        log("Connection lost: ${cause?.message}")
                        connected.value = false
                    }

                    override fun messageArrived(topic: String, message: MqttMessage) {
                        handleMessage(String(message.payload))
                    }

                    override fun deliveryComplete(token: IMqttDeliveryToken?) {}
                })

                val opts = MqttConnectOptions().apply { isCleanSession = false }
                c.connect(opts)
                c.subscribe(TOPIC, 1)
                client = c

                log("Connected — subscribed to '$TOPIC'")
                connected.value = true
            } catch (e: Exception) {
                log("Error: ${e.message}")
            } finally {
                connecting.value = false
            }
        }
    }

    private fun disconnect() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                client?.disconnect()
                log("Disconnected (session preserved on broker)")
            } catch (e: Exception) {
                log("Error: ${e.message}")
            }
            connected.value = false
        }
    }

    private fun handleMessage(payload: String) {
        logs.add(LogEntry("[RCV]  $payload", isOld = false))
    }

    private fun log(text: String) {
        logs.add(LogEntry(text))
    }

    override fun onCleared() {
        try {
            client?.disconnect()
        } catch (_: Exception) {
        }
    }
}
