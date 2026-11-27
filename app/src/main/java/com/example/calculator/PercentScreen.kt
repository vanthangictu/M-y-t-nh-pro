package com.example.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PercentScreen(decimals: Int, onSettings: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    var tab by remember { mutableIntStateOf(0) }
    var advMode by remember { mutableStateOf(PercentMode.CHANGE) }
    val mode = when (tab) {
        0 -> PercentMode.OF
        1 -> PercentMode.INCREASE
        2 -> PercentMode.DECREASE
        else -> advMode
    }
    var inputA by remember { mutableStateOf("") }
    var inputB by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<CalcResult?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val history = remember { mutableStateListOf<String>() }

    fun reset() {
        result = null
        error = null
    }

    fun compute(record: Boolean = true) {
        val a = inputA.replace(",", ".").toDoubleOrNull()
        val b = inputB.replace(",", ".").toDoubleOrNull()
        if (a == null || b == null) {
            error = "Vui lòng nhập số hợp lệ"
            result = null
            return
        }
        val r = calculate(mode, a, b, decimals)
        if (r == null) {
            error = "Không thể chia cho 0"
            result = null
            return
        }
        error = null
        result = r
        if (record) {
            history.add(0, "${mode.title}: ${r.main}")
            if (history.size > 10) history.removeAt(history.lastIndex)
        }
    }

    // Đổi số chữ số thập phân thì tính lại kết quả đang hiện, không ghi thêm lịch sử
    LaunchedEffect(decimals) {
        if (result != null) compute(record = false)
    }

    val isPercentField = mode == PercentMode.OF || mode == PercentMode.INCREASE || mode == PercentMode.DECREASE

    Column(Modifier.fillMaxSize().background(cs.background)) {
        AppHeader(title = "Cách tính phần trăm", onSettings = onSettings) {
            HeaderTabs(
                items = listOf(
                    "%" to "ĐƠN GIẢN",
                    "+%" to "TĂNG",
                    "−%" to "GIẢM",
                    "≡" to "NÂNG CAO"
                ),
                selected = tab,
                onSelect = {
                    tab = it
                    reset()
                }
            )
        }

        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (tab == 3) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(PercentMode.CHANGE, PercentMode.PART).forEach { m ->
                            FilterChip(
                                selected = advMode == m,
                                onClick = {
                                    advMode = m
                                    reset()
                                },
                                label = { Text(m.title) }
                            )
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cs.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        InputRow(
                            label = mode.label1,
                            value = inputA,
                            onValueChange = {
                                inputA = it
                                reset()
                            }
                        )
                        InputRow(
                            label = mode.label2,
                            value = inputB,
                            onValueChange = {
                                inputB = it
                                reset()
                            },
                            suffix = if (isPercentField) "%" else null
                        )
                    }
                }

                Button(
                    onClick = { compute() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Tính", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                }

                error?.let { Text(it, color = cs.error) }

                result?.let { r ->
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = cs.primaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Kết quả", style = MaterialTheme.typography.labelLarge, color = cs.onPrimaryContainer)
                            Text(
                                r.main,
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = cs.onPrimaryContainer
                            )
                            when (r.sign) {
                                1 -> Text("▲ Tăng", color = Color(0xFF2E7D32), fontWeight = FontWeight.SemiBold)
                                -1 -> Text("▼ Giảm", color = Color(0xFFC62828), fontWeight = FontWeight.SemiBold)
                            }
                            Text(r.detail, style = MaterialTheme.typography.bodyMedium, color = cs.onPrimaryContainer)
                        }
                    }
                }

                if (history.isNotEmpty()) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = cs.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "Lịch sử",
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                TextButton(onClick = { history.clear() }) { Text("Xóa") }
                            }
                            history.forEach {
                                Text(
                                    it,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = cs.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                AuthorFooter()
            }
        }
    }
}

@Composable
private fun InputRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    suffix: String? = null
) {
    val cs = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            color = cs.onSurfaceVariant
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1.2f),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            textStyle = MaterialTheme.typography.titleMedium,
            placeholder = { Text("0", color = cs.outline) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )
        if (suffix != null) {
            Text(suffix, style = MaterialTheme.typography.titleMedium, color = cs.onSurfaceVariant)
        }
    }
}
