package com.example.calculator

import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class HistEntry(val expr: String, val result: String)

enum class CasioPage { CALC, MENU, HISTORY, VARS, THEME, SETTINGS, HELP, GRAPH, UNITS, FORMULAS, CHEMEQ, CHEMLOOKUP, INFO }

private val CONTINUE_TOKENS = setOf("+", "−", "×", "÷", "^", "!", "²", "³", "⁻¹", "%", "mod", "nPr", "nCr", "GCD", "LCM")

private val DEL_MULTI = listOf(
    "asin(", "acos(", "atan(", "sin(", "cos(", "tan(", "log(", "ln(", "abs(",
    "√(", "∛(", "(-", "×10^", "10^", "e^", "ANS", "Ran#", "nPr", "nCr", "GCD", "LCM", "mod", "⁻¹"
)

// Trạng thái máy tính: biểu thức, con trỏ, kết quả, SHIFT/ALPHA, lịch sử
class CasioModel(val engine: CasioEngine) {
    var expr by mutableStateOf("")
    var cur by mutableStateOf(0)
    var result by mutableStateOf("")
    var isError by mutableStateOf(false)
    var shift by mutableStateOf(false)
    var alpha by mutableStateOf(false)
    val history = mutableStateListOf<HistEntry>()
    private var justEval = false

    fun insert(text: String) {
        if (justEval) {
            expr = if (text in CONTINUE_TOKENS) "ANS" else ""
            cur = expr.length
            justEval = false
        }
        expr = expr.substring(0, cur) + text + expr.substring(cur)
        cur += text.length
    }

    fun delete() {
        if (cur == 0) return
        val before = expr.substring(0, cur)
        val n = DEL_MULTI.firstOrNull { before.endsWith(it) }?.length ?: 1
        expr = expr.removeRange(cur - n, cur)
        cur -= n
    }

    fun left() { if (cur > 0) cur-- }
    fun right() { if (cur < expr.length) cur++ }

    fun clear() {
        expr = ""; cur = 0; result = ""; isError = false
        justEval = false; shift = false; alpha = false
    }

    fun loadExpr(e: String) {
        expr = e; cur = e.length; result = ""; isError = false; justEval = false
    }

    fun equal(s: CalcSettings) {
        if (expr.isBlank()) return
        try {
            val v = engine.evaluate(expr, s)
            engine.ans = v
            result = formatValue(v, s)
            isError = false
            history.add(0, HistEntry(expr, result))
            if (history.size > 50) history.removeAt(history.lastIndex)
        } catch (e: CalcException) {
            result = e.message ?: "Math ERROR"
            isError = true
        }
        justEval = true
    }

    // Trả về true nếu phím MODE được bấm (để mở menu)
    fun press(k: CKey, s: CalcSettings): Boolean {
        when (k.action) {
            "SHIFT" -> { shift = !shift; alpha = false; return false }
            "ALPHA" -> { alpha = !alpha; shift = false; return false }
            "LEFT" -> { left(); shift = false; alpha = false; return false }
            "RIGHT" -> { right(); shift = false; alpha = false; return false }
            "DEL" -> { delete(); shift = false; alpha = false; return false }
            "AC" -> { clear(); return false }
            "EQ" -> { equal(s); shift = false; alpha = false; return false }
            "MODE" -> return true
        }
        val text = if (shift) (k.shiftText ?: k.text) else if (alpha) (k.alphaText ?: k.text) else k.text
        shift = false
        alpha = false
        insert(text)
        return false
    }
}

private fun nextAngle(a: AngleUnit): AngleUnit = when (a) {
    AngleUnit.DEG -> AngleUnit.RAD
    AngleUnit.RAD -> AngleUnit.GRAD
    AngleUnit.GRAD -> AngleUnit.DEG
}

@Composable
fun CasioApp(onOpenCurrency: () -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { CasioPrefs(ctx) }
    var settings by remember { mutableStateOf(prefs.load()) }
    val model = remember { CasioModel(CasioEngine()) }
    var page by remember { mutableStateOf(CasioPage.CALC) }
    var back by remember { mutableStateOf(CasioPage.CALC) }
    var formulaKind by remember { mutableStateOf("math") }
    var infoTitle by remember { mutableStateOf("") }
    var infoBody by remember { mutableStateOf("") }
    val c = casioColors(settings.theme)
    val tone = remember { runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 40) }.getOrNull() }
    DisposableEffect(Unit) { onDispose { tone?.release() } }

    fun update(s: CalcSettings) {
        settings = s
        prefs.save(s)
    }
    fun go(p: CasioPage, from: CasioPage = CasioPage.MENU) {
        back = from
        page = p
    }
    fun goBack() { page = back }
    fun click() { if (settings.sound) tone?.startTone(ToneGenerator.TONE_PROP_BEEP, 30) }
    fun share() {
        val i = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "Thử máy tính Casio fx trên Android")
        }
        ctx.startActivity(Intent.createChooser(i, "Chia sẻ"))
    }

    BackHandler(enabled = page != CasioPage.CALC) { goBack() }

    Column(Modifier.fillMaxSize().background(c.bg)) {
        when (page) {
            CasioPage.CALC -> CalcPage(
                m = model, s = settings, c = c,
                onKey = { click() },
                onMenu = { go(CasioPage.MENU, CasioPage.CALC) },
                onMode = { go(CasioPage.MENU, CasioPage.CALC) },
                onAngle = { update(settings.copy(angle = nextAngle(settings.angle))) },
                onSettings = { go(CasioPage.SETTINGS, CasioPage.CALC) }
            )
            CasioPage.MENU -> CasioMenu(
                s = settings, c = c,
                onBack = { goBack() },
                onPage = { go(it) },
                onFormula = { formulaKind = it; go(CasioPage.FORMULAS) },
                onCurrency = onOpenCurrency,
                onInfo = { t, b -> infoTitle = t; infoBody = b; go(CasioPage.INFO) },
                onSound = { update(settings.copy(sound = !settings.sound)) },
                onKeyboard = { update(settings.copy(simple = it)) },
                onShare = { share() }
            )
            CasioPage.HISTORY -> HistoryPage(
                m = model, c = c,
                onBack = { goBack() },
                onPick = { e -> model.loadExpr(e); go(CasioPage.CALC, CasioPage.CALC) }
            )
            CasioPage.VARS -> VarsPage(model, settings, c, onBack = { goBack() })
            CasioPage.THEME -> ThemePage(settings, c, onChange = { update(it) }, onBack = { goBack() })
            CasioPage.SETTINGS -> SettingsPage(
                s = settings, c = c,
                onChange = { update(it) },
                onBack = { goBack() },
                onClearHistory = { model.history.clear() }
            )
            CasioPage.HELP -> HelpPage(c, onBack = { goBack() })
            CasioPage.GRAPH -> GraphPage(model.engine, settings, c, onBack = { goBack() })
            CasioPage.UNITS -> UnitsPage(c, onBack = { goBack() })
            CasioPage.FORMULAS -> FormulasPage(formulaKind, c, onBack = { goBack() })
            CasioPage.CHEMEQ -> ChemEqPage(c, onBack = { goBack() })
            CasioPage.CHEMLOOKUP -> ChemLookupPage(c, onBack = { goBack() })
            CasioPage.INFO -> InfoPage(infoTitle, infoBody, c, onBack = { goBack() })
        }
    }
}

@Composable
private fun CalcPage(
    m: CasioModel,
    s: CalcSettings,
    c: CasioColors,
    onKey: () -> Unit,
    onMenu: () -> Unit,
    onMode: () -> Unit,
    onAngle: () -> Unit,
    onSettings: () -> Unit
) {
    val shown = m.expr.substring(0, m.cur) + "|" + m.expr.substring(m.cur)
    val rows: List<List<CKey>> =
        if (s.simple) SIMPLE_ROWS.map { row -> row.map { lbl -> ALL_KEYS.first { it.label == lbl } } }
        else CASIO_ROWS

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TopIcon("☰", c, onMenu)
            Spacer(Modifier.weight(1f))
            TopPill(s.angle.name, c, onAngle)
            Spacer(Modifier.width(6.dp))
            TopIcon("⚙", c, onSettings)
        }
        Text(
            statusLine(m, s), color = c.sub, fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Column(
            Modifier
                .weight(0.36f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(c.display)
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                shown,
                modifier = Modifier.fillMaxWidth(),
                color = c.lcdText,
                fontFamily = FontFamily.Monospace,
                fontSize = 18.sp,
                textAlign = TextAlign.End,
                maxLines = 3
            )
            Text(
                m.result.ifEmpty { " " },
                modifier = Modifier.fillMaxWidth(),
                color = if (m.isError) c.error else c.lcdText,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp,
                textAlign = TextAlign.End,
                maxLines = 1,
                softWrap = false
            )
        }
        Column(
            Modifier.weight(0.64f).fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            rows.forEach { row ->
                Row(
                    Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    row.forEach { k ->
                        KeyCell(k, m.shift, m.alpha, c, Modifier.weight(1f).fillMaxHeight()) {
                            onKey()
                            if (m.press(k, s)) onMode()
                        }
                    }
                }
            }
        }
    }
}

private fun statusLine(m: CasioModel, s: CalcSettings): String {
    val fmt = when (s.format) {
        DisplayFormat.NORM -> "NORM"
        DisplayFormat.FIX -> "FIX ${s.digits}"
        DisplayFormat.SCI -> "SCI ${s.digits}"
    }
    return buildString {
        if (m.shift) append("SHIFT  ")
        if (m.alpha) append("ALPHA  ")
        append(s.angle.name).append("  ").append(fmt)
    }
}

@Composable
private fun KeyCell(
    k: CKey,
    shiftOn: Boolean,
    alphaOn: Boolean,
    c: CasioColors,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val bg = when {
        k.action == "SHIFT" -> c.ctlShift
        k.action == "ALPHA" -> c.ctlAlpha
        k.kind == 5 -> c.keyDel
        k.kind == 4 -> c.keyEq
        k.kind == 1 -> c.keyOp
        k.kind == 2 || k.kind == 3 -> c.keyFn
        else -> c.keyNum
    }
    val fg = when {
        k.action == "SHIFT" -> Color(0xFF111111)
        k.action == "ALPHA" -> Color.White
        k.kind == 5 -> Color(0xFF111111)
        else -> c.text
    }
    Box(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            k.label, color = fg, fontSize = 15.sp, fontWeight = FontWeight.Medium,
            maxLines = 1, softWrap = false
        )
        k.shiftLabel?.let {
            Text(
                it, color = c.shiftLabel, fontSize = 9.sp,
                modifier = Modifier.align(Alignment.TopStart).padding(start = 6.dp, top = 3.dp)
            )
        }
        k.alphaLabel?.let {
            Text(
                it, color = c.alphaLabel, fontSize = 9.sp,
                modifier = Modifier.align(Alignment.TopEnd).padding(end = 6.dp, top = 3.dp)
            )
        }
    }
}

@Composable
private fun TopIcon(text: String, c: CasioColors, onClick: () -> Unit) {
    Text(
        text, color = c.text, fontSize = 22.sp,
        modifier = Modifier.clip(CircleShape).clickable(onClick = onClick).padding(8.dp)
    )
}

@Composable
private fun TopPill(text: String, c: CasioColors, onClick: () -> Unit) {
    Text(
        text, color = c.text, fontSize = 13.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(c.keyFn)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}
