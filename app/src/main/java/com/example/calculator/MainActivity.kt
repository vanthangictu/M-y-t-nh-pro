package com.example.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {
    var page by remember { mutableIntStateOf(0) }
    var decimals by remember { mutableIntStateOf(2) }
    var showSettings by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = page == 0,
                    onClick = { page = 0 },
                    icon = { Text("%", fontWeight = FontWeight.Bold) },
                    label = { Text("Phần trăm") }
                )
                NavigationBarItem(
                    selected = page == 1,
                    onClick = { page = 1 },
                    icon = { Text("$", fontWeight = FontWeight.Bold) },
                    label = { Text("Tiền tệ") }
                )
                NavigationBarItem(
                    selected = page == 2,
                    onClick = { page = 2 },
                    icon = { Text("fx", fontWeight = FontWeight.Bold) },
                    label = { Text("Casio") }
                )
            }
        }
    ) { inner ->
        Box(Modifier.padding(inner).fillMaxSize()) {
            when (page) {
                0 -> PercentScreen(decimals = decimals, onSettings = { showSettings = true })
                1 -> CurrencyScreen(onSettings = { showSettings = true })
                else -> CasioApp(onOpenCurrency = { page = 1 })
            }
        }
    }

    if (showSettings) {
        SettingsDialog(
            decimals = decimals,
            onChange = { decimals = it },
            onDismiss = { showSettings = false }
        )
    }
}

@Composable
fun SettingsDialog(decimals: Int, onChange: (Int) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Xong") }
        },
        title = { Text("Cài đặt", fontWeight = FontWeight.SemiBold) },
        text = {
            Column {
                Text("Làm tròn kết quả phần trăm", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                (0..4).forEach { d ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onChange(d) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = decimals == d, onClick = { onChange(d) })
                        Spacer(Modifier.width(8.dp))
                        Text(if (d == 0) "Số nguyên" else "$d chữ số thập phân")
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "Tác giả: Thắng marketing Ads",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}
