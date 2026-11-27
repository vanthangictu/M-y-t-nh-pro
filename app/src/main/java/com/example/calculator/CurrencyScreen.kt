package com.example.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import java.util.Currency
import java.util.Locale

// API miễn phí, không cần key, tỷ giá cơ sở là USD
private const val RATES_URL = "https://open.er-api.com/v6/latest/USD"

suspend fun fetchRates(): Map<String, Double> = withContext(Dispatchers.IO) {
    val json = JSONObject(URL(RATES_URL).readText())
    val rates = json.getJSONObject("rates")
    rates.keys().asSequence().associateWith { rates.getDouble(it) }
}

fun currencyName(code: String): String =
    runCatching { Currency.getInstance(code).getDisplayName(Locale("vi", "VN")) }
        .getOrDefault(code)

@Composable
fun CurrencyScreen(onSettings: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    var rates by remember { mutableStateOf<Map<String, Double>>(emptyMap()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var amount by remember { mutableStateOf("") }
    var from by remember { mutableStateOf("USD") }
    var to by remember { mutableStateOf("VND") }
    val scope = rememberCoroutineScope()

    fun refresh() {
        scope.launch {
            loading = true
            error = null
            try {
                rates = fetchRates()
            } catch (e: Exception) {
                error = "Không tải được tỷ giá: ${e.message}"
            }
            loading = false
        }
    }

    LaunchedEffect(Unit) { refresh() }

    val codes = rates.keys.sorted()
    val converted = remember(amount, from, to, rates) {
        val a = amount.replace(",", ".").toDoubleOrNull()
        val rf = rates[from]
        val rt = rates[to]
        if (a == null || rf == null || rt == null) null else a / rf * rt
    }

    Column(Modifier.fillMaxSize().background(cs.background)) {
        AppHeader(title = "Chuyển đổi tiền tệ", onSettings = onSettings)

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
                if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                error?.let { Text(it, color = cs.error) }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cs.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        OutlinedTextField(
                            value = amount,
                            onValueChange = { amount = it },
                            label = { Text("Số tiền") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        CurrencyPicker("Từ", from, codes) { from = it }

                        FilledTonalButton(
                            onClick = {
                                val t = from
                                from = to
                                to = t
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) { Text("⇅ Đổi chiều") }

                        CurrencyPicker("Sang", to, codes) { to = it }
                    }
                }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cs.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Kết quả", style = MaterialTheme.typography.labelLarge, color = cs.onPrimaryContainer)
                        Text(
                            converted?.let { "${fmt(it)} $to" } ?: "Nhập số tiền hợp lệ",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = cs.onPrimaryContainer
                        )
                        if (converted != null) {
                            Text(
                                "1 $from = ${fmt((rates[to] ?: 0.0) / (rates[from] ?: 1.0), 4)} $to",
                                style = MaterialTheme.typography.bodyMedium,
                                color = cs.onPrimaryContainer
                            )
                        }
                    }
                }

                Button(
                    onClick = { refresh() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Cập nhật tỷ giá", fontWeight = FontWeight.SemiBold)
                }

                AuthorFooter()
            }
        }
    }
}

@Composable
fun CurrencyPicker(label: String, selected: String, codes: List<String>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    Column {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        OutlinedButton(
            onClick = {
                expanded = true
                query = ""
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("$selected · ${countryName(selected)}", fontWeight = FontWeight.Medium)
        }
    }

    if (expanded) {
        val filtered = codes.filter { currencyMatches(it, query) }
        AlertDialog(
            onDismissRequest = { expanded = false },
            confirmButton = {},
            title = { Text("Chọn quốc gia / tiền tệ") },
            text = {
                Column {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text("Tìm quốc gia hoặc mã tiền") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    if (filtered.isEmpty()) {
                        Text("Không tìm thấy kết quả")
                    }
                    LazyColumn(Modifier.heightIn(max = 380.dp)) {
                        items(filtered) { code ->
                            TextButton(
                                onClick = {
                                    onSelect(code)
                                    expanded = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("${countryName(code)} ($code)")
                            }
                        }
                    }
                }
            }
        )
    }
}
