package com.example.calculator

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ===== Khung chung =====
@Composable
fun SubBar(title: String, c: CasioColors, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "←", color = c.text, fontSize = 22.sp,
            modifier = Modifier.clip(CircleShape).clickable(onClick = onBack).padding(horizontal = 10.dp, vertical = 4.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(title, color = c.text, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SectionTitle(text: String, c: CasioColors) {
    Text(text, color = c.text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
}

@Composable
fun <T> ChipRow(items: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { item ->
            FilterChip(
                selected = item == selected,
                onClick = { onSelect(item) },
                label = { Text(label(item)) }
            )
        }
    }
}

@Composable
private fun CardBox(c: CasioColors, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.card).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

@Composable
private fun MetaItem(icon: String, label: String, c: CasioColors, onClick: () -> Unit) {
    Column(
        Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(icon, color = c.text, fontSize = 20.sp)
        Text(label, color = c.sub, fontSize = 11.sp)
    }
}

@Composable
private fun MenuRow(icon: String, label: String, c: CasioColors, tag: String? = null, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icon, color = c.sub, fontSize = 18.sp, modifier = Modifier.width(32.dp))
        Text(label, color = c.text, fontSize = 16.sp, modifier = Modifier.weight(1f))
        if (tag != null) {
            Text(
                tag, color = Color(0xFF111111), fontSize = 11.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(c.accent).padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun SegButton(text: String, selected: Boolean, c: CasioColors, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(20.dp))
            .background(if (selected) c.accent else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (selected) Color(0xFF111111) else c.text, fontSize = 14.sp)
    }
}

// ===== Menu ☰ =====
@Composable
fun CasioMenu(
    s: CalcSettings,
    c: CasioColors,
    onBack: () -> Unit,
    onPage: (CasioPage) -> Unit,
    onFormula: (String) -> Unit,
    onCurrency: () -> Unit,
    onInfo: (String, String) -> Unit,
    onSound: () -> Unit,
    onKeyboard: (Boolean) -> Unit,
    onShare: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        SubBar("Menu", c, onBack)
        Column(
            Modifier.padding(horizontal = 12.dp, vertical = 4.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CardBox(c) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    MetaItem("♦", "Nâng cấp", c) { onInfo("Nâng cấp", "Bản này đã mở đầy đủ mọi chức năng.") }
                    MetaItem(if (s.sound) "🔊" else "🔇", "Âm thanh", c, onSound)
                    MetaItem("✉", "Phản hồi", c) {
                        onInfo("Phản hồi", "Hãy gửi nhận xét về máy tính này cho tác giả Thắng marketing Ads.")
                    }
                    MetaItem("↗", "Chia sẻ", c, onShare)
                    MetaItem("☆", "Đánh giá", c) {
                        onInfo("Đánh giá", "Cảm ơn bạn đã dùng ứng dụng. Nếu thấy hữu ích, hãy chia sẻ cho bạn bè.")
                    }
                }
            }

            CardBox(c) {
                MenuRow("🕘", "Lịch sử tính toán", c) { onPage(CasioPage.HISTORY) }
                MenuRow("ABC", "Giá trị của biến", c) { onPage(CasioPage.VARS) }
                MenuRow("🎨", "Giao diện máy tính", c, "MỚI") { onPage(CasioPage.THEME) }
                MenuRow("⚙", "Cài đặt", c) { onPage(CasioPage.SETTINGS) }
                MenuRow("?", "Hướng dẫn sử dụng ứng dụng", c) { onPage(CasioPage.HELP) }
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(c.keyFn).padding(4.dp)) {
                    SegButton("Bàn phím đầy đủ", !s.simple, c, Modifier.weight(1f)) { onKeyboard(false) }
                    SegButton("Bàn phím đơn giản", s.simple, c, Modifier.weight(1f)) { onKeyboard(true) }
                }
            }

            CardBox(c) {
                MenuRow("∿", "Đồ thị", c) { onPage(CasioPage.GRAPH) }
                MenuRow("⇄", "Bộ chuyển đổi đơn vị", c) { onPage(CasioPage.UNITS) }
                MenuRow("$", "Bộ chuyển đổi tiền tệ", c) { onCurrency() }
            }

            CardBox(c) {
                MenuRow("Σ", "Công thức toán", c) { onFormula("math") }
                MenuRow("⚛", "Công thức vật lý", c) { onFormula("phys") }
                MenuRow("⚗", "Phương trình hóa học", c) { onPage(CasioPage.CHEMEQ) }
                MenuRow("◎", "Tra cứu chất hóa học", c) { onPage(CasioPage.CHEMLOOKUP) }
            }
        }
    }
}

// ===== Lịch sử =====
@Composable
fun HistoryPage(m: CasioModel, c: CasioColors, onBack: () -> Unit, onPick: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        SubBar("Lịch sử tính toán", c, onBack)
        if (m.history.isEmpty()) {
            Text("Chưa có phép tính nào", color = c.sub, modifier = Modifier.padding(16.dp))
        } else {
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(m.history) { h ->
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(c.card)
                            .clickable { onPick(h.expr) }.padding(14.dp)
                    ) {
                        Text(h.expr, color = c.sub, fontFamily = FontFamily.Monospace, fontSize = 15.sp)
                        Text("= ${h.result}", color = c.text, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                }
            }
        }
    }
}

// ===== Giá trị biến =====
@Composable
fun VarsPage(m: CasioModel, s: CalcSettings, c: CasioColors, onBack: () -> Unit) {
    val names = listOf("A", "B", "C", "D", "E", "F", "X", "Y", "M")
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        SubBar("Giá trị của biến", c, onBack)
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            names.forEach { n ->
                CardBox(c) {
                    Row {
                        Text(n, color = c.alphaLabel, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
                        Text(
                            formatValue(m.engine.vars[n] ?: 0.0, s), color = c.text,
                            fontFamily = FontFamily.Monospace, fontSize = 18.sp
                        )
                    }
                }
            }
            Text(
                "Cách lưu: nhập biểu thức, bấm STO, rồi bấm ALPHA và chữ cái. Ví dụ: 3+4 STO A",
                color = c.sub, fontSize = 13.sp
            )
        }
    }
}

// ===== Giao diện =====
@Composable
fun ThemePage(s: CalcSettings, c: CasioColors, onChange: (CalcSettings) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        SubBar("Giao diện máy tính", c, onBack)
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            THEME_NAMES.forEach { (key, name) ->
                val tc = casioColors(key)
                CardBox(c) {
                    Row(
                        Modifier.fillMaxWidth().clickable { onChange(s.copy(theme = key)) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(22.dp).clip(CircleShape).background(tc.bg))
                        Spacer(Modifier.width(4.dp))
                        Box(Modifier.size(22.dp).clip(CircleShape).background(tc.accent))
                        Spacer(Modifier.width(12.dp))
                        Text(name, color = c.text, fontSize = 16.sp, modifier = Modifier.weight(1f))
                        if (s.theme == key) Text("✓", color = c.accent, fontSize = 18.sp)
                    }
                }
            }
        }
    }
}

// ===== Cài đặt =====
@Composable
fun SettingsPage(
    s: CalcSettings,
    c: CasioColors,
    onChange: (CalcSettings) -> Unit,
    onBack: () -> Unit,
    onClearHistory: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        SubBar("Cài đặt", c, onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionTitle("Đơn vị góc", c)
            ChipRow(AngleUnit.entries.toList(), s.angle, { it.name }) { onChange(s.copy(angle = it)) }

            SectionTitle("Kiểu hiển thị kết quả", c)
            ChipRow(DisplayFormat.entries.toList(), s.format, { it.name }) { onChange(s.copy(format = it)) }

            SectionTitle("Số chữ số (FIX: số thập phân, SCI: chữ số có nghĩa)", c)
            ChipRow((1..9).toList(), s.digits, { it.toString() }) { onChange(s.copy(digits = it)) }

            SectionTitle("Âm thanh phím", c)
            ChipRow(listOf(true, false), s.sound, { if (it) "Bật" else "Tắt" }) { onChange(s.copy(sound = it)) }

            SectionTitle("Bàn phím", c)
            ChipRow(listOf(false, true), s.simple, { if (it) "Đơn giản" else "Đầy đủ" }) { onChange(s.copy(simple = it)) }

            SectionTitle("Lịch sử", c)
            Button(onClick = onClearHistory, shape = RoundedCornerShape(14.dp)) {
                Text("Xóa lịch sử tính toán")
            }

            Text(
                "Tác giả: Thắng marketing Ads", color = c.sub, fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
            )
        }
    }
}

// ===== Hướng dẫn =====
@Composable
fun HelpPage(c: CasioColors, onBack: () -> Unit) {
    InfoPage(
        "Hướng dẫn sử dụng",
        "Nhập biểu thức rồi bấm = để tính. Ví dụ: 2+3×4.\n" +
            "SHIFT rồi bấm phím để dùng chức năng phụ (sin⁻¹, 10ˣ, nPr, GCD...).\n" +
            "ALPHA rồi bấm phím để nhập biến A, B, C, D, E, F, X, Y, M.\n" +
            "STO lưu kết quả vào biến. Ví dụ: 3+4 STO A.\n" +
            "◀ ▶ di chuyển con trỏ, DEL xóa, AC xóa hết.\n" +
            "DEG, RAD, GRAD đổi đơn vị góc khi bấm nút trên đầu.\n" +
            "Math ERROR là phép tính không hợp lệ, ví dụ chia cho 0.",
        c, onBack
    )
}

@Composable
fun InfoPage(title: String, body: String, c: CasioColors, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        SubBar(title, c, onBack)
        Text(body, color = c.sub, fontSize = 15.sp, modifier = Modifier.padding(16.dp), lineHeight = 22.sp)
    }
}

// ===== Đồ thị =====
@Composable
fun GraphPage(engine: CasioEngine, s: CalcSettings, c: CasioColors, onBack: () -> Unit) {
    var expr by remember { mutableStateOf("X^2-2") }
    var x0 by remember { mutableStateOf("-10") }
    var x1 by remember { mutableStateOf("10") }
    var draw by remember { mutableIntStateOf(0) }

    Column(Modifier.fillMaxSize()) {
        SubBar("Đồ thị", c, onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = expr, onValueChange = { expr = it }, singleLine = true,
                label = { Text("f(X)") }, modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = x0, onValueChange = { x0 = it }, singleLine = true,
                    label = { Text("x min") }, modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = x1, onValueChange = { x1 = it }, singleLine = true,
                    label = { Text("x max") }, modifier = Modifier.weight(1f)
                )
            }
            Button(onClick = { draw++ }, modifier = Modifier.fillMaxWidth()) { Text("Vẽ đồ thị") }

            val a = x0.toDoubleOrNull() ?: -10.0
            val b = x1.toDoubleOrNull() ?: 10.0
            val pts = remember(draw, s) { sampleGraph(engine, expr, s, a, b) }
            Canvas(
                Modifier.fillMaxWidth().height(280.dp).clip(RoundedCornerShape(14.dp)).background(c.card)
            ) {
                drawGraph(pts, a, b, c)
            }
            Text(
                "Dùng ALPHA + X trên bàn phím để nhập X. Góc đo theo cài đặt hiện tại.",
                color = c.sub, fontSize = 13.sp
            )
        }
    }
}

private fun sampleGraph(engine: CasioEngine, expr: String, s: CalcSettings, x0: Double, x1: Double): List<Pair<Double, Double>?> {
    if (x1 <= x0) return emptyList()
    val n = 300
    return (0..n).map { i ->
        val x = x0 + (x1 - x0) * i / n
        try {
            engine.vars["X"] = x
            val y = engine.evaluate(expr, s)
            if (y.isFinite()) x to y else null
        } catch (e: Exception) {
            null
        }
    }
}

private fun DrawScope.drawGraph(pts: List<Pair<Double, Double>?>, x0: Double, x1: Double, c: CasioColors) {
    val ys = pts.filterNotNull().map { it.second }
    if (ys.isEmpty() || x1 <= x0) return
    var y0 = ys.min()
    var y1 = ys.max()
    if (y0 == y1) { y0 -= 1; y1 += 1 }
    fun px(x: Double): Float = ((x - x0) / (x1 - x0) * size.width).toFloat()
    fun py(y: Double): Float = (size.height - (y - y0) / (y1 - y0) * size.height).toFloat()
    if (y0 < 0 && y1 > 0) drawLine(c.sub, Offset(0f, py(0.0)), Offset(size.width, py(0.0)), 2f)
    if (x0 < 0 && x1 > 0) drawLine(c.sub, Offset(px(0.0), 0f), Offset(px(0.0), size.height), 2f)
    val path = Path()
    var pen = false
    for (p in pts) {
        if (p == null) { pen = false; continue }
        if (!pen) { path.moveTo(px(p.first), py(p.second)); pen = true }
        else path.lineTo(px(p.first), py(p.second))
    }
    drawPath(path = path, color = c.accent, style = Stroke(width = 4f))
}

// ===== Đổi đơn vị =====
@Composable
fun UnitsPage(c: CasioColors, onBack: () -> Unit) {
    var group by remember { mutableStateOf("Độ dài") }
    var from by remember { mutableStateOf("m") }
    var to by remember { mutableStateOf("km") }
    var input by remember { mutableStateOf("1") }
    val units = UNIT_GROUPS.getValue(group).keys.toList()

    Column(Modifier.fillMaxSize()) {
        SubBar("Bộ chuyển đổi đơn vị", c, onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ChipRow(UNIT_GROUPS.keys.toList(), group, { it }) { g ->
                group = g
                val u = UNIT_GROUPS.getValue(g).keys.toList()
                from = u[0]
                to = u[1]
            }
            OutlinedTextField(
                value = input, onValueChange = { input = it }, singleLine = true,
                label = { Text("Giá trị") }, modifier = Modifier.fillMaxWidth()
            )
            SectionTitle("Từ", c)
            ChipRow(units, from, { it }) { from = it }
            SectionTitle("Sang", c)
            ChipRow(units, to, { it }) { to = it }

            val v = input.replace(",", ".").toDoubleOrNull()
            CardBox(c) {
                Text("Kết quả", color = c.sub)
                Text(
                    if (v == null) "Nhập số hợp lệ"
                    else formatValue(convertUnit(v, from, to, group), CalcSettings()) + " " + to,
                    color = c.text, fontSize = 26.sp, fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ===== Công thức =====
@Composable
fun FormulasPage(kind: String, c: CasioColors, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        SubBar(if (kind == "math") "Công thức toán" else "Công thức vật lý", c, onBack)
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            FORMULAS.getValue(kind).forEach { (name, f) ->
                CardBox(c) {
                    Text(name, color = c.sub, fontSize = 14.sp)
                    Text(f, color = c.text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// ===== Phương trình hóa học =====
@Composable
fun ChemEqPage(c: CasioColors, onBack: () -> Unit) {
    var input by remember { mutableStateOf("H2 + O2 = H2O") }
    var out by remember { mutableStateOf("") }
    var isErr by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        SubBar("Phương trình hóa học", c, onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = input, onValueChange = { input = it }, singleLine = true,
                label = { Text("Phương trình") }, modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    try {
                        out = balanceEquation(input)
                        isErr = false
                    } catch (e: Exception) {
                        out = e.message ?: "Lỗi"
                        isErr = true
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Cân bằng") }
            CardBox(c) {
                Text("Kết quả", color = c.sub)
                Text(
                    out.ifEmpty { " " },
                    color = if (isErr) c.error else c.text,
                    fontSize = 22.sp, fontWeight = FontWeight.Bold
                )
            }
            Text("Ví dụ: C3H8 + O2 = CO2 + H2O", color = c.sub, fontSize = 13.sp)
        }
    }
}

// ===== Tra cứu chất hóa học =====
@Composable
fun ChemLookupPage(c: CasioColors, onBack: () -> Unit) {
    var q by remember { mutableStateOf("") }
    var sel by remember { mutableStateOf("") }
    val list = COMPOUNDS.filter { (n, f) -> q.isBlank() || n.contains(q, true) || f.contains(q, true) }

    Column(Modifier.fillMaxSize()) {
        SubBar("Tra cứu chất hóa học", c, onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = q,
                onValueChange = { q = it; sel = it.trim() },
                singleLine = true,
                label = { Text("Tên hoặc công thức") },
                modifier = Modifier.fillMaxWidth()
            )
            if (sel.isNotBlank()) {
                CardBox(c) {
                    val info = runCatching { parseFormula(sel) to molarMass(sel) }
                    info.fold(
                        onSuccess = { (comp, m) ->
                            Text(sel, color = c.text, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("M = ${"%.2f".format(m)} g/mol", color = c.text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            comp.forEach { (e, n) ->
                                Text(
                                    "$e × $n: ${"%.2f".format(ATOMIC_MASS.getValue(e) * n / m * 100)} %",
                                    color = c.sub, fontSize = 14.sp
                                )
                            }
                        },
                        onFailure = { Text(it.message ?: "Lỗi", color = c.error) }
                    )
                }
            }
            list.forEach { (name, f) ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(c.card)
                        .clickable { q = f; sel = f }.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(name, color = c.text, modifier = Modifier.weight(1f))
                    Text(f, color = c.sub, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}
