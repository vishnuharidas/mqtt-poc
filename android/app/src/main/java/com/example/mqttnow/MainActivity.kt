package com.example.mqttnow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MqttScreen(MqttViewModel())
            }
        }
    }
}

@Composable
fun MqttScreen(vm: MqttViewModel) {
    var brokerIp by remember { mutableStateOf("10.0.2.2") }
    val listState = rememberLazyListState()
    val connected by vm.connected
    val connecting by vm.connecting

    // auto-scroll to bottom
    LaunchedEffect(vm.logs.size) {
        if (vm.logs.isNotEmpty()) listState.animateScrollToItem(vm.logs.lastIndex)
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // ── top bar: broker ip + button ──
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = brokerIp,
                onValueChange = { brokerIp = it },
                label = { Text("Broker IP") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                enabled = !connected && !connecting,
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = { vm.toggle(brokerIp) },
                enabled = !connecting,
            ) {
                Text(if (connecting) "…" else if (connected) "Disconnect" else "Connect")
            }
        }

        Spacer(Modifier.height(12.dp))

        // ── log panel ──
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF111111))
                .padding(8.dp),
        ) {
            items(vm.logs) { entry ->
                val color = when (entry.isOld) {
                    true -> Color(0xFFFF9800) // orange
                    false -> Color(0xFF4CAF50) // green
                    null -> Color.Gray
                }
                Text(
                    text = entry.text,
                    color = color,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                )
            }
        }
    }
}
